package ma.enset.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
@Order(1)
public class LogAspect {
    private final Logger logger = Logger.getLogger(LogAspect.class.getName());

    @Around("@annotation(ma.enset.aspects.Log)")
    public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
        long t1 = System.currentTimeMillis();
        logger.info("Before " + joinPoint.getSignature());
        try {
            return joinPoint.proceed();
        } finally {
            long t2 = System.currentTimeMillis();
            logger.info("After " + joinPoint.getSignature());
            logger.info("Duration : " + (t2 - t1) + " ms");
        }
    }
}
