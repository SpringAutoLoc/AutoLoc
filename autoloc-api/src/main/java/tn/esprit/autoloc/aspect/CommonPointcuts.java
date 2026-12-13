package tn.esprit.autoloc.aspect;

import org.aspectj.lang.annotation.Pointcut;

public class CommonPointcuts {

    /** Toutes les méthodes publiques des implémentations de services (schedulers exclus). */
    @Pointcut("execution(* tn.esprit.autoloc.service.*ServiceImpl.*(..))")
    public void serviceMethods() {
    }

    /** Opérations qui modifient les données. */
    @Pointcut("execution(* tn.esprit.autoloc.service.*ServiceImpl.create*(..))"
            + " || execution(* tn.esprit.autoloc.service.*ServiceImpl.creer*(..))"
            + " || execution(* tn.esprit.autoloc.service.*ServiceImpl.update*(..))"
            + " || execution(* tn.esprit.autoloc.service.*ServiceImpl.deleteById(..))"
            + " || execution(* tn.esprit.autoloc.service.*ServiceImpl.affecter*(..))")
    public void writeOperations() {
    }
}