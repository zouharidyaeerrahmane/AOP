package aspects;

public aspect FirstAspect {
    declare precedence: SecondAspect, FirstAspect;

    pointcut mainPointcut(): execution(* test.DemoApplication.main(..));

    before(): mainPointcut() {
        System.out.println("Before main - syntaxe AspectJ");
    }

    after(): mainPointcut() {
        System.out.println("After main - syntaxe AspectJ");
    }
}
