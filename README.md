# 📚 Bibliothèque Numérique - DIT

## Description du Projet

Application de gestion de bibliothèque basée sur une architecture microservices développée pour le Dakar Institute of Technology (DIT).

## 🏗️ Architecture

- **Frontend**: React.js
- **Backend Services**: Spring Boot
- **Base de données**: PostgreSQL
- **Conteneurisation**: Docker
- **Orchestration**: Docker Compose
- **CI/CD**: Jenkins

## 📋 Microservices

### 1. Livre Service (Port 8081)
- Gestion des livres (CRUD)
- Recherche par titre, auteur, ISBN
- Gestion des exemplaires

### 2. Utilisateur Service (Port 8082)
- Gestion des utilisateurs
- Types: Étudiant, Professeur, Personnel administratif

### 3. Emprunt Service (Port 8083)
- Gestion des emprunts
- Retours et pénalités
- Détection des retards

## 🚀 Installation

### Prérequis
- Docker
- Docker Compose
- Git

### Lancement rapide

```bash
# Cloner le dépôt
git clone https://github.com/votre-repo/bibliotheque-numerique.git
cd bibliotheque-numerique

# Lancer avec Docker Compose
docker-compose up -d

# Vérifier les services
docker-compose ps