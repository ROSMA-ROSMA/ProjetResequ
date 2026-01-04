# Architecture du Système Newsletter

## Vue d'ensemble

Le système Newsletter est construit sur une architecture réactive utilisant Spring WebFlux et R2DBC pour un traitement non-bloquant des requêtes.

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                             │
│  (Applications Web, Mobile, Services externes)                   │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP/REST
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                     CONTROLLER LAYER                             │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │   Lecteur    │  │  Abonnement  │  │  Categorie   │          │
│  │  Controller  │  │  Controller  │  │  Controller  │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│         │                  │                  │                  │
│         │    Validation    │                  │                  │
│         └──────────────────┴──────────────────┘                  │
└────────────────────────────┬────────────────────────────────────┘
                             │ Mono<T> / Flux<T>
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      SERVICE LAYER                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │   Lecteur    │  │  Abonnement  │  │  Categorie   │          │
│  │   Service    │  │   Service    │  │   Service    │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│         │                  │                  │                  │
│         │  Business Logic  │                  │                  │
│         └──────────────────┴──────────────────┘                  │
└────────────────────────────┬────────────────────────────────────┘
                             │ Mono<Entity> / Flux<Entity>
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                   REPOSITORY LAYER (R2DBC)                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │   Lecteur    │  │  Abonnement  │  │  Categorie   │          │
│  │  Repository  │  │  Repository  │  │  Repository  │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│         │                  │                  │                  │
│         │  R2DBC Queries   │                  │                  │
│         └──────────────────┴──────────────────┘                  │
└────────────────────────────┬────────────────────────────────────┘
                             │ Reactive Streams
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    DATABASE LAYER                                │
│                   PostgreSQL 13+                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │  redacteurs  │  │ abonnements  │  │  categories  │          │
│  │    table     │  │    table     │  │    table     │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│  ┌──────────────┐                                                │
│  │   lecteurs   │     Migrations gérées par Liquibase           │
│  │    table     │                                                │
│  └──────────────┘                                                │
└─────────────────────────────────────────────────────────────────┘
```

## Flux de Données Réactifs

### Exemple: Création d'un Abonnement

```
Client
  │
  │ POST /api/v1/abonnements
  │ { lecteurId, categorieId }
  ▼
AbonnementController
  │
  │ validate(@Valid AbonnementRequest)
  ▼
AbonnementService
  │
  ├─► lecteurRepository.findById(lecteurId)
  │   │ Mono<Lecteur>
  │   ▼
  │   Validation: status == AUTORISED
  │
  ├─► categorieRepository.findById(categorieId)
  │   │ Mono<Categorie>
  │   ▼
  │   Validation: exists
  │
  ├─► abonnementRepository.existsActiveAbonnement(...)
  │   │ Mono<Boolean>
  │   ▼
  │   Validation: !exists
  │
  └─► abonnementRepository.save(abonnement)
      │ Mono<Abonnement>
      ▼
      toResponse(abonnement)
      │ Mono<AbonnementResponse>
      ▼
Client (201 Created + AbonnementResponse)
```

## Modèle de Données Relationnel

```
┌─────────────────────────────────────────────────────────────────┐
│                        USERS (Abstract)                          │
│  • id (UUID, PK)                                                 │
│  • firstName                                                     │
│  • lastName                                                      │
│  • email (UNIQUE)                                                │
│  • password                                                      │
│  • status (ENUM)                                                 │
│  • userType                                                      │
│  • createdAt                                                     │
│  • updatedAt                                                     │
└──────────────┬────────────────────────────┬─────────────────────┘
               │                            │
               │                            │
       ┌───────▼───────┐            ┌───────▼────────┐
       │  REDACTEURS   │            │   LECTEURS     │
       ├───────────────┤            ├────────────────┤
       │ + bio         │            │ + preferences  │
       │ + specialite  │            │ + newsletter   │
       │ + nbArticles  │            │   Active       │
       └───────────────┘            │ + notification │
                                    │   Email        │
                                    └────────┬───────┘
                                             │
                                             │ 1:N
                                             │
                                    ┌────────▼────────┐
                                    │  ABONNEMENTS    │
                                    ├─────────────────┤
                                    │ • id (PK)       │
                                    │ • lecteur_id FK │
                                    │ • categorie_id  │
                                    │   FK            │
                                    │ • dateAbonnement│
                                    │ • dateDesabonn. │
                                    │ • actif         │
                                    └────────┬────────┘
                                             │
                                             │ N:1
                                             │
                                    ┌────────▼────────┐
                                    │  CATEGORIES     │
                                    ├─────────────────┤
                                    │ • id (PK)       │
                                    │ • name (UNIQUE) │
                                    │ • description   │
                                    │ • domain (ENUM) │
                                    │ • createdAt     │
                                    │ • updatedAt     │
                                    └─────────────────┘
```

## Pattern de Programmation Réactive

### Mono<T> - Un élément ou vide
Utilisé pour les opérations qui retournent 0 ou 1 élément:
```java
Mono<Lecteur> findById(UUID id)
Mono<Boolean> existsByEmail(String email)
Mono<Void> delete(Lecteur lecteur)
```

### Flux<T> - Zéro à N éléments
Utilisé pour les opérations qui retournent plusieurs éléments:
```java
Flux<Lecteur> findAll()
Flux<Abonnement> findByLecteurId(UUID lecteurId)
Flux<Categorie> findByDomain(Domain domain)
```

### Chaînage d'Opérations
```java
return lecteurRepository.findById(id)
    .switchIfEmpty(Mono.error(new ResourceNotFoundException(...)))
    .flatMap(lecteur -> {
        lecteur.setNewsletterActive(true);
        return lecteurRepository.save(lecteur);
    })
    .map(this::toResponse)
    .doOnSuccess(response -> log.info("Newsletter activée"))
    .doOnError(error -> log.error("Erreur", error));
```

## Gestion des Transactions

Les transactions sont gérées avec l'annotation `@Transactional`:

```java
@Transactional
public Mono<LecteurResponse> createLecteur(CreateLecteurRequest request) {
    // Toutes les opérations dans cette méthode 
    // sont exécutées dans une même transaction
    return lecteurRepository.existsByEmail(request.getEmail())
        .flatMap(exists -> {
            if (exists) {
                return Mono.error(new DuplicateResourceException(...));
            }
            return lecteurRepository.save(buildLecteur(request));
        })
        .map(this::toResponse);
}
```

## Gestion des Erreurs

### Hiérarchie des Exceptions
```
Exception
  └─ RuntimeException
      ├─ ResourceNotFoundException (404)
      ├─ DuplicateResourceException (409)
      └─ BusinessException (400)
```

### GlobalExceptionHandler
Centralise la gestion des erreurs et retourne des réponses cohérentes:

```java
@ExceptionHandler(ResourceNotFoundException.class)
public Mono<ResponseEntity<ErrorResponse>> handleResourceNotFound(...) {
    return Mono.just(ResponseEntity.status(404).body(errorResponse));
}
```

## Sécurité (À implémenter)

### Architecture de Sécurité Recommandée
```
1. Authentication Layer
   - JWT Token Generation
   - Token Validation
   
2. Authorization Layer
   - Role-based Access Control (RBAC)
   - Roles: ADMIN, REDACTEUR, LECTEUR
   
3. Password Security
   - BCrypt Encoding
   - Password Policy Validation
```

## Performance et Scalabilité

### Pool de Connexions R2DBC
```yaml
spring:
  r2dbc:
    pool:
      initial-size: 10    # Connexions initiales
      max-size: 50        # Maximum de connexions
      max-idle-time: 30m  # Temps d'inactivité max
```

### Index de Base de Données
- Index sur `email` pour les recherches rapides
- Index sur `status` pour filtrer les utilisateurs
- Index composés sur `lecteur_id, actif` pour les abonnements

### Caching (À implémenter)
- Spring Cache avec Redis
- Cache des catégories (lecture intensive)
- Cache des statistiques

## Monitoring et Observabilité

### Logs Structurés
```java
@Slf4j
public class LecteurService {
    log.info("Création d'un nouveau lecteur avec l'email: {}", email);
    log.error("Erreur lors de la création", exception);
}
```

### Métriques (À implémenter avec Actuator)
- Nombre de requêtes par endpoint
- Temps de réponse moyen
- Taux d'erreur
- Connexions R2DBC actives

## Déploiement

### Environnements Recommandés

1. **Development**
   - Base de données locale avec Docker
   - Hot reload activé
   - Logs en mode DEBUG

2. **Staging**
   - Base de données PostgreSQL partagée
   - Configuration similaire à la production
   - Tests d'intégration automatisés

3. **Production**
   - PostgreSQL géré (AWS RDS, Azure PostgreSQL)
   - Load balancer
   - Haute disponibilité
   - Monitoring avec Prometheus/Grafana

### Configuration par Environnement
```
application.yml           # Configuration commune
application-dev.yml       # Développement
application-staging.yml   # Staging
application-prod.yml      # Production
```

## Évolutions Futures

1. **Microservices**
   - Service d'authentification séparé
   - Service de notification email
   - Service d'analytics

2. **Event-Driven Architecture**
   - Kafka/RabbitMQ pour les événements
   - Event Sourcing pour l'historique

3. **API Gateway**
   - Spring Cloud Gateway
   - Rate limiting
   - Circuit breaker

4. **Containerisation**
   - Dockerisation de l'application
   - Orchestration avec Kubernetes
   - CI/CD avec GitLab/GitHub Actions
