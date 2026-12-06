package aspects;

import metier.Compte;
import metier.IMetierBanque;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class PatchRetraitAspect {
    @Pointcut("execution(void metier.MetierBanqueImpl.retirer(java.lang.Long, double))")
    public void retirerPointcut() {
    }

    @Around(value = "retirerPointcut() && args(code, montant)",
            argNames = "joinPoint,code,montant")
    public Object verifierSolde(ProceedingJoinPoint joinPoint, Long code, double montant)
            throws Throwable {
        IMetierBanque metier = (IMetierBanque) joinPoint.getTarget();
        Compte compte = metier.consulter(code);
        if (compte.getSolde() < montant) {
            throw new RuntimeException("Solde insuffisant");
        }
        return joinPoint.proceed();
    }
}
