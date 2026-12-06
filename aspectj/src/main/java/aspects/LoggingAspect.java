package aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.XMLFormatter;

@Aspect
@DeclarePrecedence("aspects.LoggingAspect, aspects.PatchRetraitAspect")
public class LoggingAspect {
    private final Logger logger = Logger.getLogger(LoggingAspect.class.getName());

    public LoggingAspect() {
        try {
            FileHandler handler = new FileHandler("log.xml");
            handler.setEncoding("UTF-8");
            handler.setFormatter(new XMLFormatter());
            logger.setUseParentHandlers(false);
            logger.addHandler(handler);
            Runtime.getRuntime().addShutdownHook(new Thread(handler::close));
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'ouvrir le journal", e);
        }
    }

    @Around("execution(* metier.MetierBanqueImpl.*(..))")
    public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
        long t1 = System.currentTimeMillis();
        logger.info("Avant l'exécution de " + joinPoint.getSignature());
        try {
            return joinPoint.proceed();
        } finally {
            long t2 = System.currentTimeMillis();
            logger.info("Fin de l'appel à " + joinPoint.getSignature());
            logger.info("Durée d'exécution : " + (t2 - t1) + " ms");
        }
    }
}
