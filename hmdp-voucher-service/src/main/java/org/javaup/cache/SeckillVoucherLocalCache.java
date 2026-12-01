package org.javaup.cache;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import org.javaup.model.SeckillVoucherFullModel;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Component
public class SeckillVoucherLocalCache {
    private static final long MAXIMUM_SIZE = 10000L;

    private static final long DEFAULT_TTL_SECONDS = 60L;
    
    private final Cache<String, SeckillVoucherFullModel> cache = Caffeine.newBuilder()
            .maximumSize(MAXIMUM_SIZE)
            // 开启缓存统计
            .recordStats()
            .expireAfter(new Expiry<String, SeckillVoucherFullModel>() {
                @Override
                public long expireAfterCreate(String key, SeckillVoucherFullModel value, long currentTime) {
                    return calculateTtl(value);
                }
                // 这样设计的好处是，即使优惠券频繁更新，也不会因为更新操作不断延长缓存生命周期。
                // 假设运营人员修改了秒杀活动的结束时间。但是 expireAfterUpdate() 返回的仍然是原有的剩余时长，return expireAfterCreate(key, value, currentTime);
                // 如果业务规定活动结束时间一旦确定就不会修改，那么原来的实现也是合理的。
                @Override
                public long expireAfterUpdate(String key, SeckillVoucherFullModel value, long currentTime, long currentDuration) {
                    return currentDuration;
                }
                
                @Override
                public long expireAfterRead(String key, SeckillVoucherFullModel value, long currentTime, long currentDuration) {
                    return currentDuration;
                }
            })
            .build();
    
    public SeckillVoucherFullModel get(String voucherId) {
        if (voucherId == null) {
            return null;
        }
        return cache.getIfPresent(voucherId);
    }
    /**
     * 查询缓存，未命中时原子加载
     */
    public SeckillVoucherFullModel getOrLoad(
            String voucherId,
            Function<String, SeckillVoucherFullModel> loader) {

        if (voucherId == null) {
            return null;
        }

        return cache.get(voucherId, loader);
    }
    public void put(String voucherId, SeckillVoucherFullModel voucher) {
        if (voucherId != null && voucher != null) {
            cache.put(voucherId, voucher);
        }
    }
    
    public void invalidate(String voucherId) {
        if (voucherId != null) {
            cache.invalidate(voucherId);
        }
    }
    /**
     * 清空缓存
     */
    public void invalidateAll() {
        cache.invalidateAll();
    }
    /**
     * 获取缓存命中率
     */
    public double getHitRate() {
        return cache.stats().hitRate();
    }
    /**
     * 根据活动结束时间计算 TTL，单位为纳秒
     */
    private long calculateTtl(SeckillVoucherFullModel voucher) {

        if (voucher.getEndTime() == null) {
            return TimeUnit.SECONDS.toNanos(DEFAULT_TTL_SECONDS);
        }

        Duration remaining = Duration.between(
                LocalDateTime.now(),
                voucher.getEndTime()
        );

        // 活动已结束，不再保留缓存
        if (remaining.isNegative() || remaining.isZero()) {
            return 0L;
        }

        return remaining.toNanos();
    }
}