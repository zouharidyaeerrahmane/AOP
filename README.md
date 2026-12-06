# Programmation orientée aspect

1. Découverte des deux syntaxes AspectJ.
2. Gestion de comptes bancaires, journalisation, patch de retrait et authentification.
3. Spring AOP : service métier, `@Log` et autorisations avec `@SecuredByAspect`.


## 1. Les deux syntaxes AspectJ

```sh
mvn -pl aspectj compile exec:java "-Dexec.mainClass=test.DemoApplication"
```

`FirstAspect.aj` utilise `before` et `after`. `SecondAspect` utilise les
annotations `@Aspect`, `@Pointcut` et `@Around`, avec un appel à `proceed()`.
Le tissage est effectué à la compilation par le plugin Maven AspectJ.
La précédence est explicite : `SecondAspect` enveloppe `FirstAspect`.

```text
Before main - syntaxe classe
Before main - syntaxe AspectJ
Message from main application
After main - syntaxe AspectJ
After main - syntaxe classe
```

## 2. Application bancaire

```sh
mvn -pl aspectj compile exec:java "-Dexec.mainClass=test.Application"
```

L'application crée un compte en mémoire puis propose des versements (`V`),
des retraits (`R`) et la commande `quitter`. Les quatre opérations sont définies
par `IMetierBanque`. L'implémentation utilise une `HashMap`.

Le retrait métier ne contrôle volontairement pas le solde : comme dans le cours,
la vérification est ajoutée par un aspect, sans modifier le métier.

- `LoggingAspect` journalise les quatre méthodes et leur durée dans `log.xml`,
  créé dans le répertoire courant et ignoré par Git. Le journal est fermé à
  l'arrêt de la JVM pour terminer le document XML.
- `PatchRetraitAspect` récupère la cible avec `getTarget()`, lie les paramètres
  avec `args(code, montant)` et refuse un retrait supérieur au solde.
- `SecurityAspect` authentifie avant `start` : utilisateur `root`, mot de passe
  `1234`, comme dans la transcription.

La journalisation enveloppe le patch pour tracer aussi les retraits refusés.
Un seul `Scanner` est transmis à `start` et partagé avec l'aspect de sécurité :
cela évite que deux lecteurs concurrents consomment l'entrée console.

Exemple de saisie : `root`, `1234`, code `1`, solde `100`, `V`, `50`, `R`, `200`,
`R`, `150`, `quitter`. Le solde passe à `150`, le retrait de `200` est refusé,
puis le retrait de `150` ramène le solde à `0`.

Le patch est une démonstration pédagogique : dans une application bancaire
réelle, le contrôle du solde appartient au métier. La validation générale des
montants et la persistance ne sont pas implémentées dans cet exemple du cours.

## 3. Spring AOP

```sh
mvn -pl spring-aop compile exec:java "-Dexec.mainClass=ma.enset.Main"
```

`IMetier` expose `process()` et `compute()`. `MetierImpl` est un `@Service`
obtenu par son interface dans un `AnnotationConfigApplicationContext`.
`MyConfig`, déclarée dans `Main.java`, configure le scan des composants.
`@EnableAspectJAutoProxy` active les proxies Spring. Le bean affiché est
désormais un proxy JDK implémentant `IMetier`, et non directement `MetierImpl`.
`compute()` retourne toujours `78.0`.

### Journalisation

L'annotation `@Log` est retenue à l'exécution et cible uniquement les méthodes.
`LogAspect` intercepte les méthodes annotées, journalise leur signature et leur
durée avec `java.util.logging`, puis restitue le résultat de `proceed()`.
Le bloc `finally` termine la trace même lorsqu'une exception remonte.

### Authentification et autorisations

`SecurityContext.authenticate("root", "1234", roles)` simule l'authentification.
Comme dans le cours, les rôles sont fournis par l'application, pas par un
utilisateur via la console. Le contexte ne conserve pas le mot de passe et
efface les anciens rôles avant chaque tentative d'authentification.

`AuthorizationAspect` récupère `@SecuredByAspect` avec `@annotation` et
`argNames`. Posséder **au moins un** des rôles déclarés autorise l'appel :

| Rôles du contexte | `process()` | `compute()` |
| --- | --- | --- |
| Aucun | Refusé | Refusé |
| `USER` | Autorisé | Refusé |
| `ADMIN` | Autorisé | Autorisé |
| `USER`, `ADMIN` | Autorisé | Autorisé |

`Main` utilise les deux rôles. Pour reproduire le refus de `compute()` montré
en cours, remplacer le tableau de rôles dans `Main` par `new String[]{"USER"}`.
Des identifiants incorrects produisent `Access denied`. Un rôle insuffisant
produit `Unauthorized: 403` avec la signature de la méthode, sans exécuter
son corps. Il s'agit d'un message console, pas d'une réponse HTTP.

L'ordre est déclaré par `@Order` : autorisation (`0`), puis journalisation
(`1`), puis métier. Un appel refusé n'entre donc pas dans l'aspect de log.
Ce contexte statique mono-utilisateur illustre le cours ; il ne remplace pas
Spring Security pour une application réelle.

Spring 5.3.39 conserve les techniques du cours tout en prenant en charge Java 21.
`spring-context` fournit transitivement les modules core, beans et AOP :
ils ne sont pas déclarés une seconde fois. `aspectjweaver` fournit les annotations
et l'analyse des pointcuts. `spring-aspects`, utilisé dans le dépôt d'exemple,
n'est pas nécessaire ici. Aucun tissage AspectJ ni agent Java n'est activé dans
ce module : il est compilé par `javac`.

## UML

Diagrammes simplifiés : les accesseurs de `Compte` et les signatures des
advices sont omis pour garder l'architecture lisible.

### Banque — AspectJ

```mermaid
classDiagram
    class IMetierBanque {
        <<interface>>
        +addCompte(Compte compte) void
        +verser(Long code, double montant) void
        +retirer(Long code, double montant) void
        +consulter(Long code) Compte
    }
    class Compte {
        -Long code
        -double solde
    }
    class LoggingAspect {
        <<aspect>>
    }
    class PatchRetraitAspect {
        <<aspect>>
    }
    class SecurityAspect {
        <<aspect>>
    }
    MetierBanqueImpl ..|> IMetierBanque
    MetierBanqueImpl o-- "0..*" Compte : comptes
    Application ..> IMetierBanque : utilise
    Application ..> MetierBanqueImpl : instancie
    LoggingAspect ..> MetierBanqueImpl : journalise
    PatchRetraitAspect ..> MetierBanqueImpl : intercepte retirer
    PatchRetraitAspect ..> IMetierBanque : consulte le solde
    SecurityAspect ..> Application : intercepte start
```

### Service — Spring AOP

```mermaid
classDiagram
    class IMetier {
        <<interface>>
        +process() void
        +compute() double
    }
    class Log {
        <<annotation>>
    }
    class SecuredByAspect {
        <<annotation>>
        +roles() String[]
    }
    class LogAspect {
        <<aspect>>
    }
    class AuthorizationAspect {
        <<aspect>>
    }
    Main ..> MyConfig : initialise le contexte
    Main ..> IMetier : obtient le bean
    Main ..> SecurityContext : authenticate
    MetierImpl ..|> IMetier
    MetierImpl ..> Log : marque les methodes
    MetierImpl ..> SecuredByAspect : declare les roles
    LogAspect ..> Log : interprete
    AuthorizationAspect ..> SecuredByAspect : interprete
    AuthorizationAspect ..> SecurityContext : hasRole
```

Le proxy est généré par Spring ; aucune classe de proxy n'est écrite à la main.
La séquence suivante représente la chaîne des advices pour `compute()` :

```mermaid
sequenceDiagram
    participant Main
    participant Proxy as Proxy JDK
    participant Auth as AuthorizationAspect
    participant Context as SecurityContext
    participant Log as LogAspect
    participant Metier as MetierImpl
    Main->>Proxy: compute()
    Proxy->>Auth: secure(joinPoint, securedByAspect)
    Auth->>Context: hasRole("ADMIN")
    Context-->>Auth: resultat du controle
    alt role present
        Auth->>Log: proceed() vers le prochain advice
        Note over Log: journalisation avant / apres et duree
        Log->>Metier: proceed() vers compute()
        Metier-->>Log: 78.0
        Log-->>Auth: 78.0
        Auth-->>Proxy: 78.0
        Proxy-->>Main: 78.0
    else role absent
        Auth-->>Proxy: SecurityException
        Proxy-->>Main: SecurityException
    end
```

## Vérifications effectuées

Compilation des deux modules et exécution des trois points d'entrée.
Vérifications console des versements, retraits autorisés/refusés,
identifiants incorrects et droits `USER` / `ADMIN`. Le fichier `log.xml`
produit par la banque a également été lu comme document XML.
Aucun fichier de test ni dépendance de test n'a été ajouté.
