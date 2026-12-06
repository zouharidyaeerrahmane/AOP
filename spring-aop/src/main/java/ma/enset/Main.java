package ma.enset;

import ma.enset.service.IMetier;
import ma.enset.service.SecurityContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

public class Main {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(MyConfig.class)) {
            SecurityContext.authenticate("root", "1234", new String[]{"USER", "ADMIN"});
            IMetier metier = context.getBean(IMetier.class);
            System.out.println("Classe du bean : " + metier.getClass().getName());
            metier.process();
            System.out.println("Résultat : " + metier.compute());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}

@Configuration
@ComponentScan("ma.enset")
@EnableAspectJAutoProxy
class MyConfig {
}
