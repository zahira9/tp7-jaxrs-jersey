# TP 7 — JAX-RS / Jersey

Microservice bancaire `ms-banque` : API REST exposée par **Jersey** (JAX-RS) dans Spring Boot, persistance H2/JPA, réponses **JSON et XML**.

**Cours** : Architecture Microservices : Conception, Déploiement et Orchestration
**Lab** : https://mliaedu.toubkalit.com/student/courses/7/labs/161

---

## Objectifs

- Générer un projet Spring Boot avec Jersey, JPA, H2, Lombok
- Créer l'entité `Compte` et l'énumération `TypeCompte`
- Exposer un CRUD REST avec les annotations JAX-RS
- Servir les mêmes ressources en JSON **et** en XML
- Tester avec `curl` (en-tête `Accept`)

---

## Structure

```
ms-banque/
├── pom.xml
└── src
    ├── main
    │   ├── java/ma/banque/msbanque/
    │   │   ├── MsBanqueApplication.java       (+ CommandLineRunner)
    │   │   ├── entities/Compte.java
    │   │   ├── entities/TypeCompte.java
    │   │   ├── repositories/CompteRepository.java
    │   │   ├── web/CompteRestJaxRSAPI.java    (@Path, @GET, ...)
    │   │   └── config/JerseyConfig.java       (ResourceConfig)
    │   └── resources/application.properties
    └── test/java/ma/banque/msbanque/
        └── CompteJerseyTest.java
```

---

## Étapes

### 1. Dépendances (`pom.xml`)

Starters : `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-jersey`,
`h2`, `lombok`, `spring-boot-starter-test`.

Support XML :

```xml
<dependency>
    <groupId>jakarta.xml.bind</groupId>
    <artifactId>jakarta.xml.bind-api</artifactId>
    <version>4.0.0</version>
</dependency>
<dependency>
    <groupId>org.glassfish.jaxb</groupId>
    <artifactId>jaxb-runtime</artifactId>
    <version>4.0.5</version>
</dependency>
<dependency>
    <groupId>org.glassfish.jersey.media</groupId>
    <artifactId>jersey-media-jaxb</artifactId>
    <version>3.1.9</version>
</dependency>
```

> Les versions Jersey JAXB doivent suivre la même ligne 3.1.x que Jersey apporté par Spring Boot 3.3,
> sinon le `MessageBodyWriter` XML n'est pas détecté.

### 2. Base H2 + port

```properties
spring.datasource.url=jdbc:h2:mem:banque
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8087

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

Console H2 : **http://localhost:8087/h2-console** — JDBC URL `jdbc:h2:mem:banque`, user `sa`, mot de passe vide.

> Le TP indique le port 8082 ; il est ici fixé à **8087** car 8080 est occupé par Jenkins et 8082 par un autre service.

### 3. Entité

```java
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double solde;

    @XmlTransient
    private LocalDate dateCreation;

    @Enumerated(EnumType.ORDINAL)
    private TypeCompte type;

    public String getDateCreationFormatted() {
        return dateCreation == null ? null : dateCreation.toString();
    }
}
```

`@XmlRootElement` rend la classe sérialisable en XML. `LocalDate` n'étant pas géré nativement
par JAXB, le champ est marqué `@XmlTransient` et une propriété texte en lecture seule est exposée.

### 4. Énumération

```java
public enum TypeCompte {
    COURANT,
    EPARGNE
}
```

Avec `@Enumerated(EnumType.ORDINAL)`, la colonne est `tinyint` (0 = COURANT, 1 = EPARGNE).
En JSON, Jackson expose le nom (`"COURANT"`), ce qui est plus lisible.

### 5. Repository

```java
public interface CompteRepository extends JpaRepository<Compte, Long> {
}
```

### 6. Initialisation des données

```java
@Bean
CommandLineRunner start(CompteRepository compteRepository) {
    return args -> {
        if (compteRepository.count() == 0) {
            compteRepository.save(new Compte(null, 5200.0, LocalDate.now(), TypeCompte.EPARGNE));
            compteRepository.save(new Compte(null, 1250.5, LocalDate.now(), TypeCompte.COURANT));
            compteRepository.save(new Compte(null, 8800.0, LocalDate.now(), TypeCompte.EPARGNE));
        }
        compteRepository.findAll().forEach(System.out::println);
    };
}
```

### 7. Configuration Jersey

```java
@Component
@ApplicationPath("/api")
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        packages("ma.banque.msbanque.web");
        register(CompteRestJaxRSAPI.class);
    }
}
```

`@ApplicationPath("/api")` évite le conflit entre l'URL JAX-RS (`/banque`) et le chemin racine de Tomcat.
URL finale : `http://localhost:8087/api/banque/comptes`.

### 8. Service REST JAX-RS

```java
@Component
@Path("/banque")
public class CompteRestJaxRSAPI {

    @Path("/comptes")
    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public List<Compte> getComptes() {
        return compteRepository.findAll();
    }

    @Path("/comptes/{id}")
    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response getCompte(@PathParam("id") Long id) { ... }

    @Path("/comptes")
    @POST
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response addCompte(Compte compte) { ... }

    @Path("/comptes/{id}")
    @PUT
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response updateCompte(@PathParam("id") Long id, Compte compte) { ... }

    @Path("/comptes/{id}")
    @DELETE
    public Response deleteCompte(@PathParam("id") Long id) { ... }
}
```

Amélioration par rapport au TP : les méthodes renvoient `jakarta.ws.rs.core.Response`, ce qui permet
de distinguer `201 Created`, `204 No Content` et `404 Not Found`. Le TP renvoyait `null` pour un id absent,
soit une réponse `200` vide.

---

## Résultats réels

### GET en JSON

```bash
curl -H "Accept: application/json" http://localhost:8087/api/banque/comptes
```

```json
[{"id":1,"solde":5200.0,"type":"EPARGNE"},{"id":2,"solde":1250.5,"type":"COURANT"},{"id":3,"solde":8800.0,"type":"EPARGNE"}]
```

### GET en XML

```bash
curl -H "Accept: application/xml" http://localhost:8087/api/banque/comptes
```

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<comptes>
  <compte><id>1</id><solde>5200.0</solde><type>EPARGNE</type></compte>
  <compte><id>2</id><solde>1250.5</solde><type>COURANT</type></compte>
  <compte><id>3</id><solde>8800.0</solde><type>EPARGNE</type></compte>
</comptes>
```

![Réponse XML renvoyée par Jersey](./01-reponse-xml.png)

### Autres opérations

| Test | Résultat |
|---|---|
| `POST` JSON `{"solde":3000.0,"type":"COURANT"}` | `{"id":4,"solde":3000.0,"type":"COURANT"}` |
| `POST` XML `<compte><solde>780.5</solde><type>EPARGNE</type></compte>` | `<compte><id>5</id><solde>780.5</solde><type>EPARGNE</type></compte>` |
| `PUT /comptes/1` solde 9999 | `{"id":1,"solde":9999.0,"type":"COURANT"}` |
| `DELETE /comptes/3` | `204 No Content` |
| `GET /comptes/999` | `404 Not Found` |

### Tests automatisés

```text
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- CompteJerseyTest
```

| Test | Vérifie |
|---|---|
| `generateurEnJson` | `Accept: application/json` → `Content-Type` JSON, 200 |
| `generateurEnXml` | `Accept: application/xml` → corps XML, 200 |
| `cycleCrudComplet` | POST → GET → PUT → DELETE |
| `compteInexistantRenvoie404` | Code 404 sur id absent |
| `creationEnXml` | `Content-Type: application/xml` accepté, entité persistée |

> Les tests utilisent `@SpringBootTest(webEnvironment = RANDOM_PORT)` avec `TestRestTemplate`
> pour dialoguer réellement avec le servlet Jersey.

---

## Exécution

```bash
mvn clean test
mvn spring-boot:run
```

- API : http://localhost:8087/api/banque/comptes
- Console H2 : http://localhost:8087/h2-console

---

## Écarts et corrections

| Point | TP d'origine | Version livrée |
|---|---|---|
| Port | 8082 | 8087 (8080/8082 déjà utilisés) |
| `javax.xml.bind` | `@XmlRootElement` de `javax` | `jakarta.xml.bind` (Spring Boot 3) |
| `java.util.Date` + `@Temporal` | utilisé dans l'entité | `LocalDate` + `@XmlTransient` + getter texte |
| Code HTTP | `null` renvoyé, donc `200` | `Response` avec `201` / `204` / `404` |
| Préfixe JAX-RS | absent | `@ApplicationPath("/api")` |
| Version `jersey-media-jaxb` | 3.1.1 | 3.1.9 (aligné sur Jersey de Spring Boot 3.3) |
| Dépendance `spring-boot-starter-web` | non listée | ajoutée : nécessaire pour le serveur embarqué |

---

## Ce qu'on a appris

- Intégrer Jersey (JAX-RS) dans une application Spring Boot.
- Déclarer des ressources avec `@Path`, `@GET`, `@POST`, `@PUT`, `@DELETE`, `@PathParam`.
- Négocier le format via `@Produces` / `@Consumes` et l'en-tête `Accept`.
- Rendre une entité JPA sérialisable en XML avec `@XmlRootElement` et JAXB.
- Contrôler finement les codes HTTP grâce à `Response`.
