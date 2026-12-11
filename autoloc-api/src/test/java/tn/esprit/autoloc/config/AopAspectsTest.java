package tn.esprit.autoloc.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AopAspectsTest {

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private ProceedingJoinPoint proceedingJoinPoint;

    @Mock
    private Signature signature;

    @Test
    void testLoggingAspectAdvices() {
        LoggingAspect aspect = new LoggingAspect();
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("findAll");
        when(joinPoint.getTarget()).thenReturn("VehiculeServiceImpl");

        aspect.logMethodEntry(joinPoint);
        aspect.logMethodReturn(joinPoint, "ok");
        aspect.logMethodException(joinPoint, new IllegalArgumentException("Donnee invalide"));
        aspect.logMethodExit(joinPoint);

        verify(signature, org.mockito.Mockito.times(4)).getName();
    }

    @Test
    void testPerformanceAspectAround() throws Throwable {
        PerformanceAspect aspect = new PerformanceAspect();
        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("findAll");
        when(proceedingJoinPoint.proceed()).thenReturn("resultat");

        Object result = aspect.profile(proceedingJoinPoint);

        assertEquals("resultat", result);
        verify(proceedingJoinPoint).proceed();
    }
}
