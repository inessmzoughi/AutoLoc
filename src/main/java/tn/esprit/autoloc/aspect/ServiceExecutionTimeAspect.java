package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.io.AgenceLoggerReporter;

@Aspect
@Component
public class ServiceExecutionTimeAspect {

    @Around("execution(public * tn.esprit.autoloc.service..*(..))")
    public Object measureServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedNanos = System.nanoTime() - start;
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            AgenceLoggerReporter.LOGGER.info("Durée de {}.{} : {} ms",
                    signature.getDeclaringType().getSimpleName(), signature.getName(),
                    elapsedNanos / 1_000_000.0);
        }
    }
}
