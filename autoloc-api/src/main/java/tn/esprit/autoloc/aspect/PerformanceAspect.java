package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@Order(2)
public class PerformanceAspect {

    @Value("${autoloc.aop.seuil-ms:500}")
    private long seuilMs;

    /** Entoure la méthode : mesure son temps d'exécution, que la méthode réussisse ou échoue. */
    @Around("tn.esprit.autoloc.aspect.CommonPointcuts.serviceMethods()")
    public Object mesurerTemps(ProceedingJoinPoint pjp) throws Throwable {
        String methode = pjp.getSignature().getDeclaringType().getSimpleName()
                + "." + pjp.getSignature().getName() + "()";
        long debut = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            long dureeMs = (System.nanoTime() - debut) / 1_000_000;
            if (dureeMs > seuilMs) {
                log.warn("[AOP-AROUND] {} a duré {} ms (seuil {} ms dépassé)", methode, dureeMs, seuilMs);
            } else {
                log.info("[AOP-AROUND] {} exécutée en {} ms", methode, dureeMs);
            }
        }
    }
}