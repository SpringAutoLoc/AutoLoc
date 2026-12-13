package tn.esprit.autoloc.aspect;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Active le support des annotations AspectJ (@Aspect, @Before, @Around...).
 * Spring Boot le ferait automatiquement, mais on le déclare explicitement
 * pour l'atelier. proxyTargetClass = true correspond au comportement par défaut de Boot (CGLIB).
 */
@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AopConfig {
}