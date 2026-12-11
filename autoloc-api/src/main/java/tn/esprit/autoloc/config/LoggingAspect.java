package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Component
@Aspect
@Slf4j
public class LoggingAspect {

    @Before("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        String name = joinPoint.getSignature().getName();
        log.info("In method {} : {}", joinPoint.getTarget().getClass().getSimpleName(), name);
    }

    @After("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void logMethodExit(JoinPoint joinPoint) {
        String name = joinPoint.getSignature().getName();
        log.info("Out of method {} : {}", joinPoint.getTarget().getClass().getSimpleName(), name);
    }

    @AfterReturning(pointcut = "execution(* tn.esprit.autoloc.service.*.*(..))", returning = "result")
    public void logMethodReturn(JoinPoint joinPoint, Object result) {
        String name = joinPoint.getSignature().getName();
        log.info("Methode {} executee avec succes", name);
    }

    @AfterThrowing(pointcut = "execution(* tn.esprit.autoloc.service.*.*(..))", throwing = "ex")
    public void logMethodException(JoinPoint joinPoint, Exception ex) {
        String name = joinPoint.getSignature().getName();
        log.error("Exception dans la methode {} : {}", name, ex.getMessage());
    }
}
