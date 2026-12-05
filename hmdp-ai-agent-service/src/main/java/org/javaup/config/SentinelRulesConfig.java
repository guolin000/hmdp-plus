package org.javaup.config;

import com.alibaba.csp.sentinel.slots.block.RuleConstant; // 规定可以使用哪些限流方式
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule; // 描述一个具体的限流规则
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;// 将规则加载到 Sentinel 中，使其参与运行时的流量判断
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class SentinelRulesConfig {

    /**
     * AI搜索接口QPS阈值
     */
    @Value("${sentinel-rules.search-qps:50}")
    private double searchQps;

    /**
     * 优惠券推荐接口QPS阈值
     */
    @Value("${sentinel-rules.voucher-qps:30}")
    private double voucherQps;

    /**
     * 商铺推荐接口QPS阈值
     */
    @Value("${sentinel-rules.shop-qps:30}")
    private double shopQps;
    /**
     * LLM统一QPS阈值（示例）
     */
    @Value("${sentinel-rules.llm-qps:40}")
    private double llmQps;

    /**
     * LLM最大并发调用数量（示例）
     */
    @Value("${sentinel-rules.llm-concurrency:100}")
    private int llmConcurrency;


    @PostConstruct //当 Spring 创建 SentinelRulesConfig 对象后，会自动执行这个方法
    public void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        rules.add(
                buildQpsRule("POST:/ai/search", searchQps)
        );

        rules.add(
                buildQpsRule("POST:/ai/recommend/voucher", voucherQps)
        );

        rules.add(
                buildQpsRule("POST:/ai/recommend/shop", shopQps)
        );
        // 真正让限流配置参与 Sentinel 运行时判断的关键方法
        // 加载一份新的流控规则列表，而不是简单地向原有规则中追加新规则


        FlowRule llmRule = new FlowRule();
        // 无论是 AI 搜索、商铺推荐还是优惠券推荐，只要调用同一个 LLM 客户端，就都会受到统一的流量限制。
        llmRule.setResource("deepseek-api");

        llmRule.setGrade(
                RuleConstant.FLOW_GRADE_QPS
        );

        llmRule.setCount(llmQps);

        rules.add(llmRule);

        //再增加一条并发控制规则
        FlowRule llmThreadRule = new FlowRule();

        llmThreadRule.setResource("deepseek-api");

        llmThreadRule.setGrade(
                RuleConstant.FLOW_GRADE_THREAD
        );

        llmThreadRule.setCount(llmConcurrency);

        rules.add(llmThreadRule);

        FlowRuleManager.loadRules(rules);
    }

    private FlowRule buildQpsRule(
            String resource,
            double qps) {

        FlowRule rule = new FlowRule();
        //如果存在一个名称为 POST:/ai/search 的 Sentinel 资源，就对它应用对应规则。
        //指定限流资源，Sentinel根据该资源的实时通过QPS判断是否允许新的请求进入
        rule.setResource(resource);
        // 设置限流阈值类型
        rule.setGrade(
                RuleConstant.FLOW_GRADE_QPS
        );
        // 将当前资源的限流阈值设置为 50。系统中平均正在处理或等待的请求数量=50 * 平均响应时间
        rule.setCount(qps);

        //流控效果由 controlBehavior 控制，用于决定当请求流量达到限流条件时，如何处理请求。
        // 前代码使用的默认流控效果。超出阈值的请求会立即被阻止，并在 Sentinel 核心调用层产生 FlowException。适合当前业务
        // Warm Up 模式适合系统长时间处于低负载状态后，突然面临大量请求的场景。会逐步提高允许通过的流量，使系统逐渐达到目标阈值。
        // 匀速排队模式控制请求通过资源的时间间隔，将突发流量转化为相对均匀的流量。
        return rule;
    }
}
