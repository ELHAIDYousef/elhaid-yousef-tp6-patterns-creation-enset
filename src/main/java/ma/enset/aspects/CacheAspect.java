package ma.enset.aspects;

import ma.enset.model.Agent;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 *
 * @author Yousef ELHAID
 */
@Aspect
public class CacheAspect {

    // Clé extérieure : l'objet cible (comparé par identité) ; clé intérieure : méthode + arguments
    private final Map<Object, Map<String, Object>> cache = new IdentityHashMap<>();

    @Around("execution(* *(..)) && @annotation(ma.enset.annotations.Cachable)")
    public Object cacher(ProceedingJoinPoint jp) throws Throwable {
        Object cible = jp.getTarget();
        String cle = jp.getSignature().toLongString() + Arrays.toString(jp.getArgs());
        String methode = jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName() + "()";
        Map<String, Object> cacheCible = cache.get(cible);
        if (cacheCible != null && cacheCible.containsKey(cle)) {
            System.out.println("[CACHE] " + methode + " sur " + cible + " : trouvé dans le cache");
            return cacheCible.get(cle);
        }
        Object resultat = jp.proceed(); // en cas d'exception, rien n'est mis en cache
        cache.computeIfAbsent(cible, k -> new HashMap<>()).put(cle, resultat);
        System.out.println("[CACHE] " + methode + " sur " + cible + " : calculé puis mis en cache");
        return resultat;
    }

    // Invalidation : sans elle, le cache renverrait un ancien maximum après un nouvel ajout
    @AfterReturning(pointcut = "execution(* ma.enset.model.Agent.addTransaction(..)) && this(agent)", argNames = "agent")
    public void invalider(Agent agent) {
        if (cache.remove(agent) != null) {
            System.out.println("[CACHE] cache vidé pour " + agent + " (nouvelle transaction)");
        }
    }
}
