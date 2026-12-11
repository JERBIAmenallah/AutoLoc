# Atelier 10 - Programmation Orientee Aspect (Spring AOP)

Projet : AutoLoc (`autoloc-api`)  
Etudiant : Amenallah Jerbi (4CC14 - Groupe 1)

## 1. Configuration AOP

- Ajout de la dependance `spring-boot-starter-aop` dans `pom.xml`.
- Activation avec `@EnableAspectJAutoProxy` sur `AutolocApiApplication`.

## 2. Classes d'aspect ajoutees (`tn.esprit.autoloc.config`)

1. **`LoggingAspect`** (`@Aspect`, `@Component`, `@Slf4j`) sur `execution(* tn.esprit.autoloc.service.*.*(..))` :
   - `@Before` (`logMethodEntry`) : affiche un log a l'entree de chaque methode de la couche service.
   - `@After` (`logMethodExit`) : affiche un log a la sortie de la methode (meme en cas d'exception).
   - `@AfterReturning` (`logMethodReturn`) : affiche un log quand la methode se termine sans erreur.
   - `@AfterThrowing` (`logMethodException`) : affiche un log d'erreur avec le message de l'exception levee.

2. **`PerformanceAspect`** (`@Aspect`, `@Component`, `@Slf4j`) sur `execution(* tn.esprit.autoloc.service.*.*(..))` :
   - `@Around` (`profile`) : mesure et affiche le temps d'execution en millisecondes de chaque methode de service.

## 3. Tests et captures

- Tests unitaires dans `AopAspectsTest` (2 tests) + ensemble des tests du projet passes avec Maven (`mvnw test`).
- Captures des logs reels de la console et du code source dans `docs/captures_atelier10/`.
