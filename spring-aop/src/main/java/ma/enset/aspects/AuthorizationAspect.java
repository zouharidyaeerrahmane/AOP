package ma.enset.aspects;

import ma.enset.service.SecurityContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(0)
public class AuthorizationAspect {
    @Around(value = "@annotation(securedByAspect)", argNames = "joinPoint,securedByAspect")
    public Object secure(ProceedingJoinPoint joinPoint, SecuredByAspect securedByAspect)
            throws Throwable {
        for (String role : securedByAspect.roles()) {
            if (SecurityContext.hasRole(role)) {
                return joinPoint.proceed();
            }
        }
        throw new SecurityException("Unauthorized: 403 - " + joinPoint.getSignature());
    }
}
