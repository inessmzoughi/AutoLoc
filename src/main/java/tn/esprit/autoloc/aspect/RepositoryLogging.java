package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.io.AgenceLoggerReporter;

@Aspect
@Component
public class RepositoryLogging {

    @Around("execution(public * tn.esprit.autoloc.repository..*(..))")
    public Object logRepositoryCalls(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();
        AgenceLoggerReporter.LOGGER.info("Début {}.{}", className, methodName);
        try {
            return joinPoint.proceed();
        } finally {
            AgenceLoggerReporter.LOGGER.info("Fin {}.{}", className, methodName);
        }
    }
}
