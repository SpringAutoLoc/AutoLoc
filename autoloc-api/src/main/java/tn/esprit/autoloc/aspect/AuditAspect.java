package tn.esprit.autoloc.aspect;

import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@Order(3)
public class AuditAspect {

    /** Journal d'audit des opérations d'écriture (création, modification, suppression, affectation). */
    @AfterReturning("tn.esprit.autoloc.aspect.CommonPointcuts.writeOperations()")
    public void auditerEcriture(JoinPoint jp) {
        log.info("[AUDIT] {} | opération d'écriture : {}.{}()",
                LocalDateTime.now(ZoneId.of("Africa/Tunis")),
                jp.getSignature().getDeclaringType().getSimpleName(),
                jp.getSignature().getName());
    }

    /** Advice ciblé avec liaison des arguments (args) : alerte avant la mise en maintenance d'un véhicule. */
    @Before("execution(* tn.esprit.autoloc.service.AffectationServiceImpl.affecterMaintenanceAvehicule(..))"
            + " && args(description, immatriculation)")
    public void avantMaintenance(String description, String immatriculation) {
        log.warn("[AUDIT] Le véhicule {} va passer en MAINTENANCE ({})", immatriculation, description);
    }
}