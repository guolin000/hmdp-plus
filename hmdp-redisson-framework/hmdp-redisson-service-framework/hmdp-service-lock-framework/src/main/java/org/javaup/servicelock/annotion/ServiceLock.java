package org.javaup.servicelock.annotion;

import org.javaup.servicelock.LockType;// 定义锁的类型
import org.javaup.servicelock.info.LockTimeOutStrategy; //定义锁获取超时策略

import java.lang.annotation.ElementType; //定义注解使用位置
import java.lang.annotation.Retention; //定义注解生命周期
import java.lang.annotation.RetentionPolicy; //注解生命周期枚举
import java.lang.annotation.Target; //限制注解使用范围
import java.util.concurrent.TimeUnit; //定义时间单位

// 当前 @ServiceLock 只允许用于 TYPE 和 METHOD。
@Target(value= {ElementType.TYPE, ElementType.METHOD})
//注解会被保留到程序运行阶段，可以通过 Java 反射读取。
// 因为分布式锁不是在编译阶段获取的，而是在业务方法实际运行时获取的。
@Retention(value= RetentionPolicy.RUNTIME)
public @interface ServiceLock {
    //不是普通成员变量，也不是用于编写业务逻辑的普通方法，而是用于声明注解可以接收哪些配置参数。
    LockType lockType() default LockType.Reentrant;
    
    String name() default "";
   
    String [] keys();
    
    long waitTime() default 10;  //获取锁的最大等待时间
    
    TimeUnit timeUnit() default TimeUnit.SECONDS;
    
    LockTimeOutStrategy lockTimeoutStrategy() default LockTimeOutStrategy.FAIL;
    //自定义锁超时策略
    String customLockTimeoutStrategy() default "";

}
