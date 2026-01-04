# Guide de Démarrage Rapide - Newsletter System

## 🚀 Démarrage avec Docker

### 1. Démarrer PostgreSQL
```bash
docker-compose up -d postgres
```

### 2. Vérifier que PostgreSQL est prêt
```bash
docker-compose logs -f postgres
```

### 3. (Optionnel) Démarrer pgAdmin
```bash
docker-compose up -d pgadmin
```
Accéder à pgAdmin: http://localhost:5050
- Email: admin@newsletter.com
- Password: admin

### 4. Compiler et lancer l'application
```bash
mvn clean install
mvn spring-boot:run
```

## 🧪 Tester l'API

### Test rapide avec curl

```bash
# 1. Créer un lecteur
curl -X POST http://localhost:8080/api/v1/lecteurs \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test@example.com",
    "password": "password123",
    "preferences": ["TECHNOLOGIE"],
    "newsletterActive": true,
    "notificationEmail": true
  }'

# 2. Récupérer tous les lecteurs
curl http://localhost:8080/api/v1/lecteurs

# 3. Vérifier les logs
tail -f logs/newsletter-system.log
```

## 📊 Vérifier la Base de Données

### Avec psql
```bash
docker exec -it newsletter-postgres psql -U postgres -d newsletter_db

# Lister les tables
\dt

# Voir le schéma des lecteurs
\d lecteurs

# Compter les lecteurs
SELECT COUNT(*) FROM lecteurs;

# Voir les abonnements actifs
SELECT l.email, c.name, a.date_abonnement 
FROM abonnements a
JOIN lecteurs l ON a.lecteur_id = l.id
JOIN categories c ON a.categorie_id = c.id
WHERE a.actif = true;

# Quitter
\q
```

### Avec pgAdmin
1. Ouvrir http://localhost:5050
2. Ajouter un nouveau serveur:
   - Name: Newsletter DB
   - Host: postgres
   - Port: 5432
   - Database: newsletter_db
   - Username: postgres
   - Password: postgres

## 🔧 Commandes Utiles

### Maven
```bash
# Compiler sans tests
mvn clean install -DskipTests

# Exécuter les tests uniquement
mvn test

# Créer le JAR
mvn package

# Nettoyer le projet
mvn clean
```

### Docker
```bash
# Démarrer tous les services
docker-compose up -d

# Voir les logs
docker-compose logs -f

# Arrêter tous les services
docker-compose down

# Arrêter et supprimer les volumes
docker-compose down -v

# Reconstruire les images
docker-compose build --no-cache
```

### PostgreSQL
```bash
# Se connecter à la base
docker exec -it newsletter-postgres psql -U postgres -d newsletter_db

# Exporter la base
docker exec newsletter-postgres pg_dump -U postgres newsletter_db > backup.sql

# Importer une sauvegarde
docker exec -i newsletter-postgres psql -U postgres newsletter_db < backup.sql
```

## 🐛 Débogage

### Vérifier l'état de l'application
```bash
# Health check (à implémenter)
curl http://localhost:8080/actuator/health

# Vérifier les logs
tail -f logs/spring.log
```

### Problèmes courants

#### Erreur de connexion à PostgreSQL
```bash
# Vérifier que PostgreSQL est en cours d'exécution
docker ps | grep postgres

# Vérifier les logs PostgreSQL
docker-compose logs postgres

# Redémarrer PostgreSQL
docker-compose restart postgres
```

#### Port 8080 déjà utilisé
```bash
# Trouver le processus utilisant le port
lsof -i :8080

# Tuer le processus
kill -9 <PID>

# Ou changer le port dans application.yml
server:
  port: 8081
```

#### Erreur Liquibase
```bash
# Supprimer les tables et recommencer
docker exec -it newsletter-postgres psql -U postgres -d newsletter_db -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"

# Relancer l'application
mvn spring-boot:run
```

## 📝 Scripts de Test de Charge

### Créer plusieurs lecteurs
```bash
#!/bin/bash
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/v1/lecteurs \
    -H "Content-Type: application/json" \
    -d "{
      \"firstName\": \"User\",
      \"lastName\": \"$i\",
      \"email\": \"user$i@example.com\",
      \"password\": \"password123\",
      \"preferences\": [\"TECHNOLOGIE\"],
      \"newsletterActive\": true,
      \"notificationEmail\": true
    }"
  echo ""
done
```

### Tester les performances
```bash
# Installer Apache Bench
sudo apt-get install apache2-utils

# Test de charge sur l'endpoint GET
ab -n 1000 -c 10 http://localhost:8080/api/v1/lecteurs
```

## 🔍 Monitoring

### Logs en temps réel
```bash
# Logs de l'application
tail -f logs/spring.log | grep ERROR

# Logs de PostgreSQL
docker-compose logs -f postgres
```

### Métriques de la base de données
```sql
-- Taille de la base
SELECT pg_size_pretty(pg_database_size('newsletter_db'));

-- Nombre de connexions actives
SELECT count(*) FROM pg_stat_activity WHERE datname = 'newsletter_db';

-- Statistiques des tables
SELECT schemaname, tablename, n_live_tup 
FROM pg_stat_user_tables 
ORDER BY n_live_tup DESC;
```

## 🎯 Scénarios de Test Complets

### Scénario 1: Cycle de vie d'un lecteur
```bash
# 1. Créer
RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/lecteurs \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Marie",
    "lastName": "Test",
    "email": "marie.test@example.com",
    "password": "securepass123",
    "preferences": ["SCIENCE"],
    "newsletterActive": true,
    "notificationEmail": true
  }')

LECTEUR_ID=$(echo $RESPONSE | jq -r '.id')
echo "Lecteur créé: $LECTEUR_ID"

# 2. Autoriser
curl -X PATCH http://localhost:8080/api/v1/lecteurs/$LECTEUR_ID/autoriser

# 3. Désactiver newsletter
curl -X PATCH http://localhost:8080/api/v1/lecteurs/$LECTEUR_ID/newsletter/desactiver

# 4. Réactiver
curl -X PATCH http://localhost:8080/api/v1/lecteurs/$LECTEUR_ID/newsletter/activer

# 5. Bloquer
curl -X PATCH http://localhost:8080/api/v1/lecteurs/$LECTEUR_ID/bloquer
```

### Scénario 2: Gestion des abonnements
```bash
# Supposons que LECTEUR_ID et CATEGORIE_ID existent

# 1. S'abonner
curl -X POST http://localhost:8080/api/v1/abonnements \
  -H "Content-Type: application/json" \
  -d "{
    \"lecteurId\": \"$LECTEUR_ID\",
    \"categorieId\": \"$CATEGORIE_ID\"
  }"

# 2. Vérifier
curl http://localhost:8080/api/v1/abonnements/lecteur/$LECTEUR_ID/actifs

# 3. Se désabonner
curl -X DELETE http://localhost:8080/api/v1/abonnements/lecteur/$LECTEUR_ID/categorie/$CATEGORIE_ID

# 4. Réactiver
curl -X PATCH http://localhost:8080/api/v1/abonnements/lecteur/$LECTEUR_ID/categorie/$CATEGORIE_ID/reactiver
```

## 📚 Ressources Additionnelles

- [Documentation Spring WebFlux](https://docs.spring.io/spring-framework/reference/web/webflux.html)
- [R2DBC Documentation](https://r2dbc.io/)
- [Liquibase Best Practices](https://www.liquibase.org/get-started/best-practices)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
