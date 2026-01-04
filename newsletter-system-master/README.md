# Newsletter System - API Spring WebFlux avec Liquibase

Système de gestion de newsletter avec Spring WebFlux (réactif), R2DBC PostgreSQL et Liquibase.

## 🏗️ Architecture

### Structure du Projet
```
newsletter-system/
├── src/main/java/com/newsletter/
│   ├── config/              # Configurations Spring
│   ├── controller/          # Contrôleurs REST
│   ├── domain/
│   │   ├── entity/         # Entités JPA
│   │   ├── enums/          # Énumérations
│   │   └── repository/     # Repositories R2DBC
│   ├── dto/
│   │   ├── request/        # DTOs de requête
│   │   └── response/       # DTOs de réponse
│   ├── exception/          # Exceptions personnalisées
│   └── service/            # Services métier
├── src/main/resources/
│   ├── db/changelog/       # Scripts Liquibase
│   └── application.yml     # Configuration
└── pom.xml
```

### Technologies Utilisées
- **Spring Boot 3.2.1** - Framework principal
- **Spring WebFlux** - Framework réactif
- **Spring Data R2DBC** - Accès réactif à la base de données
- **PostgreSQL** - Base de données
- **Liquibase** - Gestion des migrations de base de données
- **Lombok** - Réduction du code boilerplate
- **Jackson** - Sérialisation JSON
- **Bean Validation** - Validation des données

## 📊 Modèle de Données

### Hiérarchie des Utilisateurs
```
User (abstract class)
├── Redacteur
│   ├── bio: String
│   ├── specialite: String
│   └── nombreArticles: Integer
└── Lecteur
    ├── preferences: String (JSON)
    ├── newsletterActive: Boolean
    └── notificationEmail: Boolean
```

### Entités Principales
- **User** (abstract) - Classe de base pour tous les utilisateurs
- **Redacteur** - Rédacteurs de contenu
- **Lecteur** - Lecteurs/Abonnés
- **Categorie** - Catégories de newsletter
- **Abonnement** - Relation entre Lecteur et Categorie

### Énumérations
- **UserStatus**: PENDING, AUTORISED, REFUSED, BLOCKED
- **Domain**: TECHNOLOGIE, BUSINESS, SCIENCE, EDUCATION, SANTE, SPORT, CULTURE, ACTUALITE

## 🚀 Installation

### Prérequis
- Java 17+
- Maven 3.8+
- PostgreSQL 13+

### Configuration de la Base de Données

1. Créer la base de données :
```sql
CREATE DATABASE newsletter_db;
```

2. Configurer les identifiants dans `application.yml` :
```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/newsletter_db
    username: votre_username
    password: votre_password
  datasource:
    url: jdbc:postgresql://localhost:5432/newsletter_db
    username: votre_username
    password: votre_password
```

### Démarrage

1. Compiler le projet :
```bash
mvn clean install
```

2. Lancer l'application :
```bash
mvn spring-boot:run
```

L'application démarre sur `http://localhost:8080`

## 📝 API Endpoints

### Rédacteurs

#### Créer un rédacteur
```http
POST /api/v1/redacteurs
Content-Type: application/json

{
  "firstName": "Paul",
  "lastName": "Dubois",
  "email": "paul.dubois@example.com",
  "password": "motdepasse123",
  "bio": "Journaliste technologique avec 10 ans d'expérience",
  "specialite": "Intelligence Artificielle"
}
```

#### Récupérer un rédacteur
```http
GET /api/v1/redacteurs/{id}
GET /api/v1/redacteurs/email/{email}
```

#### Récupérer les rédacteurs actifs
```http
GET /api/v1/redacteurs/actifs
```

#### Autoriser un rédacteur
```http
PATCH /api/v1/redacteurs/{id}/autoriser
```

#### Refuser un rédacteur
```http
PATCH /api/v1/redacteurs/{id}/refuser
```

#### Bloquer un rédacteur
```http
PATCH /api/v1/redacteurs/{id}/bloquer
```

#### Incrémenter le nombre d'articles
```http
PATCH /api/v1/redacteurs/{id}/articles/increment
```

### Lecteurs

#### Créer un lecteur
```http
POST /api/v1/lecteurs
Content-Type: application/json

{
  "firstName": "Jean",
  "lastName": "Dupont",
  "email": "jean.dupont@example.com",
  "password": "motdepasse123",
  "preferences": ["TECHNOLOGIE", "SCIENCE"],
  "newsletterActive": true,
  "notificationEmail": true
}
```

#### Récupérer un lecteur
```http
GET /api/v1/lecteurs/{id}
```

#### Activer la newsletter
```http
PATCH /api/v1/lecteurs/{id}/newsletter/activer
```

#### Désactiver la newsletter
```http
PATCH /api/v1/lecteurs/{id}/newsletter/desactiver
```

#### Autoriser un lecteur
```http
PATCH /api/v1/lecteurs/{id}/autoriser
```

#### Bloquer un lecteur
```http
PATCH /api/v1/lecteurs/{id}/bloquer
```

### Abonnements

#### S'abonner à une catégorie
```http
POST /api/v1/abonnements
Content-Type: application/json

{
  "lecteurId": "uuid-du-lecteur",
  "categorieId": "uuid-de-la-categorie"
}
```

#### Se désabonner
```http
DELETE /api/v1/abonnements/lecteur/{lecteurId}/categorie/{categorieId}
```

#### Réactiver un abonnement
```http
PATCH /api/v1/abonnements/lecteur/{lecteurId}/categorie/{categorieId}/reactiver
```

#### Récupérer les abonnements actifs d'un lecteur
```http
GET /api/v1/abonnements/lecteur/{lecteurId}/actifs
```

#### Vérifier si abonné
```http
GET /api/v1/abonnements/lecteur/{lecteurId}/categorie/{categorieId}/is-abonne
```

#### Compter les abonnements
```http
GET /api/v1/abonnements/lecteur/{lecteurId}/count
```

## 🔍 Logique Métier Implémentée

### Gestion des Lecteurs

1. **Création de compte**
   - Validation des données (email unique, mot de passe sécurisé)
   - Statut initial : PENDING
   - Préférences stockées en JSON

2. **Activation/Désactivation de la newsletter**
   - Nécessite statut AUTORISED
   - Gestion du flag `newsletterActive`

3. **Gestion des notifications**
   - Activation/Désactivation des emails
   - Indépendant de l'abonnement aux catégories

4. **Autorisation/Blocage**
   - Workflow d'approbation (PENDING → AUTORISED)
   - Blocage automatique avec désactivation newsletter
   - Refus possible

### Gestion des Abonnements

1. **Abonnement à une catégorie**
   - Vérification que le lecteur existe et est autorisé
   - Vérification que la catégorie existe
   - Prévention des doublons (un seul abonnement actif par catégorie)
   - Date d'abonnement automatique

2. **Désabonnement**
   - Marquage comme inactif (soft delete)
   - Conservation de l'historique
   - Date de désabonnement enregistrée

3. **Réactivation**
   - Réutilisation de l'abonnement existant
   - Réinitialisation des dates

4. **Statistiques**
   - Comptage des abonnés par catégorie
   - Comptage des abonnements par lecteur
   - Vérification de l'état d'abonnement

### Règles Métier

✅ **Validations**
- Email unique par utilisateur
- Mot de passe minimum 8 caractères
- Prénom/Nom minimum 2 caractères
- Un seul abonnement actif par catégorie et lecteur

✅ **Contraintes**
- Seuls les lecteurs AUTORISED peuvent s'abonner
- Les abonnements sont liés aux catégories existantes
- Cascade de suppression (lecteur → abonnements)

✅ **Sécurité**
- Mot de passe encodé (à améliorer avec BCrypt)
- Validation des entrées avec Bean Validation
- Gestion des erreurs avec messages explicites

## 🗄️ Migrations Liquibase

Les migrations sont exécutées automatiquement au démarrage :

1. `001-create-users-tables.yaml` - Tables redacteurs et lecteurs
2. `002-create-categories-table.yaml` - Table categories
3. `003-create-abonnements-table.yaml` - Table abonnements avec FK
4. `004-create-indexes.yaml` - Index pour optimisation

## 🧪 Tests

Pour exécuter les tests :
```bash
mvn test
```

## 📦 Build de Production

```bash
mvn clean package -DskipTests
java -jar target/newsletter-system-1.0.0.jar
```

## 🔧 Configuration Avancée

### Pool de connexions R2DBC
```yaml
spring:
  r2dbc:
    pool:
      initial-size: 10
      max-size: 50
      max-idle-time: 30m
```

### Logs
```yaml
logging:
  level:
    com.newsletter: DEBUG
    org.springframework.r2dbc: DEBUG
```

## 📋 Roadmap

- [ ] Authentification JWT
- [ ] Encryption BCrypt des mots de passe
- [ ] Envoi d'emails avec templates
- [ ] Gestion des newsletters (création, publication)
- [ ] Dashboard analytics
- [ ] Tests unitaires et d'intégration
- [ ] Documentation OpenAPI/Swagger
- [ ] Containerisation Docker

## 🤝 Contribution

Les contributions sont les bienvenues ! Veuillez créer une issue avant de soumettre une PR.

## 📄 Licence

Ce projet est sous licence MIT.
