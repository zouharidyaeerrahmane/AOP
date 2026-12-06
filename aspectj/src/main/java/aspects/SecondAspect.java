package aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class SecondAspect {
    @Pointcut("execution(* test.DemoApplication.main(..))")
    public void mainPointcut() {
    }

    @Around("mainPointcut()")
    public Object aroundMain(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("Before main - syntaxe classe");
        try {
            return joinPoint.proceed();
        } finally {
            System.out.println("After main - syntaxe classe");
        }
    }
}
