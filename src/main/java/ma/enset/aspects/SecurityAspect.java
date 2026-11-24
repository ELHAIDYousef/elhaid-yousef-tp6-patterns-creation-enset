package ma.enset.aspects;

import ma.enset.annotations.SecuredBy;
import ma.enset.security.SecurityContext;
import ma.enset.security.User;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
@Aspect
public class SecurityAspect {

    @Around(value = "execution(* *(..)) && @annotation(securedBy)", argNames = "jp,securedBy")
    public Object secure(ProceedingJoinPoint jp, SecuredBy securedBy) throws Throwable {
        String methode = jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName() + "()";
        List<String> roles = List.of(securedBy.roles());
        if (!SecurityContext.isAuthenticated()) {
            throw new SecurityException("Non authentifié : " + methode + " exige l'un des rôles " + roles);
        }
        if (!SecurityContext.hasAnyRole(securedBy.roles())) {
            User u = SecurityContext.getCurrentUser();
            throw new SecurityException("Accès refusé (403) : " + methode + " exige l'un des rôles " + roles
                    + " (utilisateur = " + u.username() + ", rôles = " + u.roles() + ")");
        }
        return jp.proceed();
    }
}
