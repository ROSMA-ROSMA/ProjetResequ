# Exemples de Requêtes API - Newsletter System

## Variables d'environnement
```bash
export API_URL="http://localhost:8080/api/v1"
export LECTEUR_ID=""
export CATEGORIE_ID=""
```

## Rédacteurs

### 1. Créer un nouveau rédacteur
```bash
curl -X POST "${API_URL}/redacteurs" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Paul",
    "lastName": "Dubois",
    "email": "paul.dubois@example.com",
    "password": "motdepasse123",
    "bio": "Journaliste technologique avec 10 ans d expérience",
    "specialite": "Intelligence Artificielle"
  }'
```

### 2. Récupérer un rédacteur par ID
```bash
curl -X GET "${API_URL}/redacteurs/${REDACTEUR_ID}"
```

### 3. Récupérer un rédacteur par email
```bash
curl -X GET "${API_URL}/redacteurs/email/paul.dubois@example.com"
```

### 4. Récupérer tous les rédacteurs
```bash
curl -X GET "${API_URL}/redacteurs"
```

### 5. Récupérer les rédacteurs par statut
```bash
curl -X GET "${API_URL}/redacteurs/status/AUTORISED"
```

### 6. Récupérer les rédacteurs actifs
```bash
curl -X GET "${API_URL}/redacteurs/actifs"
```

### 7. Compter les rédacteurs actifs
```bash
curl -X GET "${API_URL}/redacteurs/actifs/count"
```

### 8. Mettre à jour un rédacteur
```bash
curl -X PUT "${API_URL}/redacteurs/${REDACTEUR_ID}" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Paul",
    "lastName": "Dubois",
    "email": "paul.dubois@example.com",
    "password": "nouveaumotdepasse123",
    "bio": "Expert en IA et Machine Learning",
    "specialite": "Deep Learning"
  }'
```

### 9. Autoriser un rédacteur
```bash
curl -X PATCH "${API_URL}/redacteurs/${REDACTEUR_ID}/autoriser"
```

### 10. Refuser un rédacteur
```bash
curl -X PATCH "${API_URL}/redacteurs/${REDACTEUR_ID}/refuser"
```

### 11. Bloquer un rédacteur
```bash
curl -X PATCH "${API_URL}/redacteurs/${REDACTEUR_ID}/bloquer"
```

### 12. Incrémenter le nombre d'articles
```bash
curl -X PATCH "${API_URL}/redacteurs/${REDACTEUR_ID}/articles/increment"
```

### 13. Supprimer un rédacteur
```bash
curl -X DELETE "${API_URL}/redacteurs/${REDACTEUR_ID}"
```

## Lecteurs

### 1. Créer un nouveau lecteur
```bash
curl -X POST "${API_URL}/lecteurs" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jean",
    "lastName": "Dupont",
    "email": "jean.dupont@example.com",
    "password": "motdepasse123",
    "preferences": ["TECHNOLOGIE", "SCIENCE"],
    "newsletterActive": true,
    "notificationEmail": true
  }'
```

### 2. Récupérer un lecteur par ID
```bash
curl -X GET "${API_URL}/lecteurs/${LECTEUR_ID}"
```

### 3. Récupérer tous les lecteurs
```bash
curl -X GET "${API_URL}/lecteurs"
```

### 4. Mettre à jour un lecteur
```bash
curl -X PUT "${API_URL}/lecteurs/${LECTEUR_ID}" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jean",
    "lastName": "Martin",
    "email": "jean.martin@example.com",
    "password": "nouveaumotdepasse123",
    "preferences": ["BUSINESS", "EDUCATION"],
    "newsletterActive": true,
    "notificationEmail": false
  }'
```

### 5. Activer la newsletter
```bash
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/newsletter/activer"
```

### 6. Désactiver la newsletter
```bash
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/newsletter/desactiver"
```

### 7. Activer les notifications email
```bash
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/notifications/activer"
```

### 8. Désactiver les notifications email
```bash
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/notifications/desactiver"
```

### 9. Autoriser un lecteur
```bash
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/autoriser"
```

### 10. Bloquer un lecteur
```bash
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/bloquer"
```

### 11. Supprimer un lecteur
```bash
curl -X DELETE "${API_URL}/lecteurs/${LECTEUR_ID}"
```

### 12. Récupérer les abonnés actifs
```bash
curl -X GET "${API_URL}/lecteurs/active-subscribers"
```

### 13. Compter les abonnés actifs
```bash
curl -X GET "${API_URL}/lecteurs/active-subscribers/count"
```

## Abonnements

### 1. S'abonner à une catégorie
```bash
curl -X POST "${API_URL}/abonnements" \
  -H "Content-Type: application/json" \
  -d '{
    "lecteurId": "'"${LECTEUR_ID}"'",
    "categorieId": "'"${CATEGORIE_ID}"'"
  }'
```

### 2. Se désabonner d'une catégorie
```bash
curl -X DELETE "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/categorie/${CATEGORIE_ID}"
```

### 3. Réactiver un abonnement
```bash
curl -X PATCH "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/categorie/${CATEGORIE_ID}/reactiver"
```

### 4. Récupérer les abonnements actifs d'un lecteur
```bash
curl -X GET "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/actifs"
```

### 5. Récupérer tous les abonnements d'un lecteur
```bash
curl -X GET "${API_URL}/abonnements/lecteur/${LECTEUR_ID}"
```

### 6. Récupérer les abonnés d'une catégorie
```bash
curl -X GET "${API_URL}/abonnements/categorie/${CATEGORIE_ID}/abonnes"
```

### 7. Compter les abonnements d'un lecteur
```bash
curl -X GET "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/count"
```

### 8. Compter les abonnés d'une catégorie
```bash
curl -X GET "${API_URL}/abonnements/categorie/${CATEGORIE_ID}/count"
```

### 9. Vérifier si un lecteur est abonné
```bash
curl -X GET "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/categorie/${CATEGORIE_ID}/is-abonne"
```

### 10. Désabonner de toutes les catégories
```bash
curl -X DELETE "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/tout"
```

## Scénario Complet d'Utilisation

### Workflow Complet 1: Création d'un rédacteur et publication d'articles

```bash
# 1. Créer un rédacteur
RESPONSE=$(curl -X POST "${API_URL}/redacteurs" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Sophie",
    "lastName": "Martin",
    "email": "sophie.martin@example.com",
    "password": "securepwd456",
    "bio": "Rédactrice spécialisée en technologies web",
    "specialite": "Développement Web"
  }')

# Extraire l'ID du rédacteur (nécessite jq)
REDACTEUR_ID=$(echo $RESPONSE | jq -r '.id')
echo "Rédacteur créé avec ID: ${REDACTEUR_ID}"

# 2. Autoriser le rédacteur
curl -X PATCH "${API_URL}/redacteurs/${REDACTEUR_ID}/autoriser"
echo "Rédacteur autorisé"

# 3. Incrémenter le nombre d'articles (simuler une publication)
curl -X PATCH "${API_URL}/redacteurs/${REDACTEUR_ID}/articles/increment"
echo "Article publié - compteur incrémenté"

# 4. Vérifier le profil du rédacteur
curl -X GET "${API_URL}/redacteurs/${REDACTEUR_ID}"

# 5. Bloquer le rédacteur (si nécessaire)
curl -X PATCH "${API_URL}/redacteurs/${REDACTEUR_ID}/bloquer"
```

### Workflow Complet 2: Création d'un lecteur et abonnement

```bash
# 1. Créer un lecteur
RESPONSE=$(curl -X POST "${API_URL}/lecteurs" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Marie",
    "lastName": "Durand",
    "email": "marie.durand@example.com",
    "password": "securepwd123",
    "preferences": ["TECHNOLOGIE"],
    "newsletterActive": true,
    "notificationEmail": true
  }')

# Extraire l'ID du lecteur (nécessite jq)
LECTEUR_ID=$(echo $RESPONSE | jq -r '.id')
echo "Lecteur créé avec ID: ${LECTEUR_ID}"

# 2. Autoriser le lecteur
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/autoriser"
echo "Lecteur autorisé"

# 3. Créer une catégorie (si nécessaire - endpoint à implémenter)
# Supposons que la catégorie existe déjà
CATEGORIE_ID="your-category-uuid"

# 4. S'abonner à la catégorie
curl -X POST "${API_URL}/abonnements" \
  -H "Content-Type: application/json" \
  -d '{
    "lecteurId": "'"${LECTEUR_ID}"'",
    "categorieId": "'"${CATEGORIE_ID}"'"
  }'
echo "Abonnement créé"

# 5. Vérifier l'abonnement
curl -X GET "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/actifs"

# 6. Compter les abonnements
curl -X GET "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/count"

# 7. Désactiver la newsletter temporairement
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/newsletter/desactiver"

# 8. Réactiver la newsletter
curl -X PATCH "${API_URL}/lecteurs/${LECTEUR_ID}/newsletter/activer"

# 9. Se désabonner de la catégorie
curl -X DELETE "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/categorie/${CATEGORIE_ID}"

# 10. Réactiver l'abonnement
curl -X PATCH "${API_URL}/abonnements/lecteur/${LECTEUR_ID}/categorie/${CATEGORIE_ID}/reactiver"
```

## Tests avec HTTPie (alternative à curl)

### Installation
```bash
pip install httpie
```

### Exemples

```bash
# Créer un lecteur
http POST ${API_URL}/lecteurs \
  firstName="Pierre" \
  lastName="Martin" \
  email="pierre.martin@example.com" \
  password="testpassword123" \
  preferences:='["BUSINESS", "TECHNOLOGIE"]' \
  newsletterActive:=true \
  notificationEmail:=true

# S'abonner
http POST ${API_URL}/abonnements \
  lecteurId="${LECTEUR_ID}" \
  categorieId="${CATEGORIE_ID}"

# Récupérer les abonnements
http GET ${API_URL}/abonnements/lecteur/${LECTEUR_ID}/actifs
```

## Gestion des Erreurs

### Erreur 404 - Ressource non trouvée
```bash
curl -X GET "${API_URL}/lecteurs/00000000-0000-0000-0000-000000000000"
# Response:
# {
#   "status": 404,
#   "message": "Lecteur non trouvé(e) avec id : '00000000-0000-0000-0000-000000000000'",
#   "timestamp": "2024-01-15T10:30:00"
# }
```

### Erreur 409 - Conflit (doublon)
```bash
curl -X POST "${API_URL}/lecteurs" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jean",
    "lastName": "Dupont",
    "email": "existing@example.com",
    "password": "password123"
  }'
# Response:
# {
#   "status": 409,
#   "message": "Lecteur existe déjà avec email : 'existing@example.com'",
#   "timestamp": "2024-01-15T10:30:00"
# }
```

### Erreur 400 - Validation
```bash
curl -X POST "${API_URL}/lecteurs" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "J",
    "lastName": "D",
    "email": "invalid-email",
    "password": "123"
  }'
# Response:
# {
#   "status": 400,
#   "message": "Erreur de validation",
#   "timestamp": "2024-01-15T10:30:00",
#   "errors": {
#     "firstName": "Le prénom doit contenir entre 2 et 50 caractères",
#     "lastName": "Le nom doit contenir entre 2 et 50 caractères",
#     "email": "L'email doit être valide",
#     "password": "Le mot de passe doit contenir au moins 8 caractères"
#   }
# }
```
