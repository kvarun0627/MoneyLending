package com.bankingapp.moneylending.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceLoggingAspect
{

    private static final Logger log =
            LoggerFactory.getLogger(PerformanceLoggingAspect.class);

    // named pointcut — all service methods
    @Pointcut("execution(* com.bankingapp.moneylending.service.*.*(..))")
    public void serviceLayer() {}

    @Around("serviceLayer()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable
    {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();

        long start = System.currentTimeMillis();
        log.info("→ {}.{}() called with {} args", className, methodName, args.length);

        try {
            Object result = joinPoint.proceed();  // actual method runs here
            long duration = System.currentTimeMillis() - start;
            log.info("← {}.{}() completed in {}ms", className, methodName, duration);
            return result;

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;
            log.error("✗ {}.{}() failed in {}ms — {}",
                    className, methodName, duration, e.getMessage());
            throw e;  // rethrow — don't swallow exceptions
        }
    }
}
