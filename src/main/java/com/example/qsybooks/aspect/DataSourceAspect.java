package com.example.qsybooks.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.example.qsybooks.annotation.ReadOnly;
import com.example.qsybooks.config.DataSourceContextHolder;

@Aspect
@Component
@Order(1)
public class DataSourceAspect {
    
    @Around("@annotation(readonly)")
    public Object setReadDataSource (ProceedingJoinPoint joinPoint, ReadOnly readonly) throws Throwable {
        try {
            DataSourceContextHolder.setDataSource(DataSourceContextHolder.SLAVE);
            return joinPoint.proceed();
        } finally {
            DataSourceContextHolder.clearDataSource();
        }
    }

    @Around("@annotation(org.springframework.transaction.annotation.Transactional)")
    public Object setWriteDataSourceType(ProceedingJoinPoint point) throws Throwable {
        try {
            // 检查方法是否有 @ReadOnly 注解
            boolean isReadOnly = point.getTarget().getClass()
                .getMethod(point.getSignature().getName(), 
                    ((org.aspectj.lang.reflect.MethodSignature) point.getSignature()).getParameterTypes())
                .isAnnotationPresent(ReadOnly.class);
            
            if (!isReadOnly) {
                DataSourceContextHolder.setDataSource(DataSourceContextHolder.MASTER);
            }
            return point.proceed();
        } finally {
            DataSourceContextHolder.clearDataSource();
        }
    }
}
