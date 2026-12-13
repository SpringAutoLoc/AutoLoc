package tn.esprit.autoloc.aspect;

import java.util.Arrays;
import java.util.Collection;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@Order(1)
public class LoggingAspect {

    private static final String SERVICES = "tn.esprit.autoloc.aspect.CommonPointcuts.serviceMethods()";

    /** S'exécute AVANT la méthode : trace l'entrée et les arguments. */
    @Before(SERVICES)
    public void avantMethode(JoinPoint jp) {
        log.info("[AOP-BEFORE] -> {}.{}() | args = {}",
                jp.getSignature().getDeclaringType().getSimpleName(),
                jp.getSignature().getName(),
                Arrays.toString(jp.getArgs()));
    }

    /** S'exécute seulement si la méthode se termine SANS exception. */
    @AfterReturning(pointcut = SERVICES, returning = "resultat")
    public void apresSucces(JoinPoint jp, Object resultat) {
        log.info("[AOP-AFTER-RETURNING] <- {}() terminée avec succès | résultat : {}",
                jp.getSignature().getName(), resumer(resultat));
    }

    /** S'exécute seulement si la méthode lève une exception (l'exception n'est pas avalée). */
    @AfterThrowing(pointcut = SERVICES, throwing = "ex")
    public void apresException(JoinPoint jp, Throwable ex) {
        log.warn("[AOP-AFTER-THROWING] !! {}() a levé {} : {}",
                jp.getSignature().getName(), ex.getClass().getSimpleName(), ex.getMessage());
    }

    /** S'exécute TOUJOURS après la méthode (équivalent d'un finally). */
    @After(SERVICES)
    public void apresTout(JoinPoint jp) {
        log.info("[AOP-AFTER] == fin d'exécution de {}.{}()",
                jp.getSignature().getDeclaringType().getSimpleName(),
                jp.getSignature().getName());
    }

    private String resumer(Object resultat) {
        if (resultat == null) {
            return "void / null";
        }
        if (resultat instanceof Collection<?> c) {
            return c.size() + " élément(s)";
        }
        return resultat.getClass().getSimpleName();
    }
}