package aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

import java.util.Scanner;

@Aspect
public class SecurityAspect {
    @Pointcut("execution(void test.Application.start(java.util.Scanner))")
    public void startApplicationPointcut() {
    }

    @Around(value = "startApplicationPointcut() && args(scanner)",
            argNames = "joinPoint,scanner")
    public Object authentifier(ProceedingJoinPoint joinPoint, Scanner scanner) throws Throwable {
        System.out.println("Username :");
        String username = scanner.next();
        System.out.println("Password :");
        String password = scanner.next();
        if ("root".equals(username) && "1234".equals(password)) {
            return joinPoint.proceed();
        }
        throw new SecurityException("Access denied");
    }
}
