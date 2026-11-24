package ma.enset.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

import java.util.Locale;

/**
 *
 * @author Yousef ELHAID
 */
@Aspect
@DeclarePrecedence("ma.enset.aspects.SecurityAspect, ma.enset.aspects.LogAspect, ma.enset.aspects.CacheAspect")
public class LogAspect {

    // execution(...) évite l'interception du join point « call » (double advice)
    @Around("execution(* *(..)) && @annotation(ma.enset.annotations.Log)")
    public Object log(ProceedingJoinPoint jp) throws Throwable {
        String methode = jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName() + "()";
        long debut = System.nanoTime();
        try {
            Object resultat = jp.proceed();
            System.out.println("[LOG] " + methode + " exécutée en " + duree(debut));
            return resultat;
        } catch (Throwable e) {
            System.out.println("[LOG] " + methode + " : exception " + e.getClass().getSimpleName() + " après " + duree(debut));
            throw e;
        }
    }

    private String duree(long debut) {
        return String.format(Locale.FRANCE, "%.3f ms", (System.nanoTime() - debut) / 1_000_000.0);
    }
}
