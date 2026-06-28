<div align="center">

# 🎬 Club Vidéo

### Système de gestion d'un club de location de cassettes vidéo

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue?style=for-the-badge&logo=mysql&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-green?style=for-the-badge)
![License](https://img.shields.io/badge/Licence-MIT-purple?style=for-the-badge)
![Status](https://img.shields.io/badge/Statut-En%20cours-yellow?style=for-the-badge)

*Projet réalisé dans le cadre du cours de Bases de données & POO — Formation Facile HIT-T, Lomé, Togo*

</div>

---

## 📋 Table des matières

- [Aperçu](#-aperçu)
- [Fonctionnalités](#-fonctionnalités)
- [Architecture](#-architecture)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
- [Utilisation](#-utilisation)
- [Structure du projet](#-structure-du-projet)
- [Base de données](#-base-de-données)
- [Comptes de démonstration](#-comptes-de-démonstration)
- [Contributeurs](#-contributeurs)

---

## 🖥 Aperçu

Club Vidéo est une application de bureau développée en **Java Swing** avec une base de données **MySQL**. Elle permet de gérer intégralement un club de location de cassettes vidéo : catalogue, abonnés, locations, retours, statistiques et administration.

L'interface suit un design moderne (thème clair, sidebar bleu marine, cartes blanches, graphiques dynamiques) inspiré des dashboards SaaS actuels.

> 📸 **Captures d'écran** — placez vos captures dans `docs/screenshots/` puis décommentez les lignes ci-dessous :
>
> <!-- ![Connexion](docs/screenshots/login.png) -->
> <!-- ![Dashboard](docs/screenshots/dashboard.png) -->
> <!-- ![Cassettes](docs/screenshots/cassettes.png) -->

---

## ✨ Fonctionnalités

| Module | Description |
|--------|-------------|
| 🔐 **Authentification** | Connexion, inscription, 3 niveaux de rôle (Admin / Employé / Client) |
| 📊 **Tableau de bord** | Statistiques en temps réel, courbe mensuelle, graphique en anneau par catégorie |
| 📼 **Cassettes** | CRUD complet, badge Disponible / Louée, recherche instantanée |
| 👥 **Abonnés** | Gestion des abonnés, limite de 3 cassettes simultanées |
| 📋 **Locations** | Enregistrement des locations et des retours, historique |
| ⚙ **Administration** | Gestion des catégories, des utilisateurs, paramètres système |
| ✉ **Contact** | Formulaire de contact intégré |

---

## 🏗 Architecture

Le projet suit le pattern **MVC (Modèle - Vue - Contrôleur)** avec une couche DAO pour l'accès aux données.

```
┌─────────────────────────────────────────────┐
│               INTERFACE (View)              │
│  LoginFrame  MainFrame  CassettePanel  ...  │
└────────────────────┬────────────────────────┘
                     │
┌────────────────────▼────────────────────────┐
│               COUCHE DAO                    │
│  CassetteDAO  AbonneDAO  LocationDAO  ...   │
└────────────────────┬────────────────────────┘
                     │  JDBC
┌────────────────────▼────────────────────────┐
│           BASE DE DONNÉES MySQL             │
│    cassette / abonne / location / ...       │
└─────────────────────────────────────────────┘
```

---

## 📦 Prérequis

Avant de commencer, assurez-vous d'avoir installé :

- **Java JDK 17+** → [Télécharger Adoptium](https://adoptium.net)
- **MySQL 8.x** ou **XAMPP** (inclut MySQL + phpMyAdmin) → [Télécharger XAMPP](https://www.apachefriends.org/fr/index.html)
- *(Optionnel)* **NetBeans / IntelliJ IDEA / Eclipse**

Vérification :
```bash
java -version    # doit afficher 17 ou supérieur
javac -version   # idem
```

---

## 🚀 Installation

### 1. Cloner le dépôt

```bash
git clone https://github.com/VOTRE-USERNAME/club-video-java.git
cd club-video-java
```

### 2. Créer la base de données

**Avec XAMPP (recommandé)**

1. Ouvrez le **Panneau de contrôle XAMPP** → démarrez **MySQL** et **Apache**
2. Ouvrez votre navigateur → [http://localhost/phpmyadmin](http://localhost/phpmyadmin)
3. Cliquez sur **Importer** → **Choisir un fichier** → sélectionnez `sql/club_video.sql`
4. Cliquez sur **Exécuter**

**En ligne de commande**
```bash
mysql -u root -p < sql/club_video.sql
```

### 3. Configurer la connexion

```bash
# Copier le fichier exemple
cp db.properties.example db.properties
```

Puis éditez `db.properties` :
```properties
db.host=localhost
db.port=3306
db.name=club_video
db.user=root
db.pass=          # Vide par défaut avec XAMPP
```

### 4. Compiler et lancer

**Windows**
```cmd
scripts\run.bat
```

**Linux / macOS**
```bash
chmod +x scripts/run.sh
./scripts/run.sh
```

**Manuellement**
```bash
# Compiler
javac -encoding UTF-8 -cp "lib/mysql-connector-j-9.6.0.jar" -d out -sourcepath src src/clubvideo/Main.java

# Lancer (Windows)
java -cp "out;lib/mysql-connector-j-9.6.0.jar" clubvideo.Main

# Lancer (Linux/Mac)
java -cp "out:lib/mysql-connector-j-9.6.0.jar" clubvideo.Main
```

---

## 🎮 Utilisation

### Comptes de démonstration

| Rôle | Login | Mot de passe | Accès |
|------|-------|-------------|-------|
| 👑 Admin | `admin` | `admin123` | Accès complet |
| 🛠 Employé | `employe1` | `employe1` | Gestion cassettes, abonnés, locations |
| 👤 Client | `client1` | `client123` | Consultation seule |

### Règles métier

- ⚠ Un abonné ne peut pas avoir plus de **3 cassettes** louées simultanément
- 🔄 La date de location est **mise à jour** si l'abonné loue à nouveau la même cassette
- 🗑 La suppression d'une cassette/abonné est **bloquée** si une location est en cours

---

## 📁 Structure du projet

```
club-video-java/
│
├── 📄 README.md                    ← Ce fichier
├── 📄 .gitignore                   ← Fichiers exclus de Git
├── 📄 db.properties.example        ← Template de configuration (à copier)
│
├── 📂 src/clubvideo/
│   ├── 📄 Main.java                ← Point d'entrée
│   │
│   ├── 📂 model/                   ← Entités métier
│   │   ├── Cassette.java
│   │   ├── Abonne.java
│   │   ├── Location.java
│   │   └── Categorie.java
│   │
│   ├── 📂 dao/                     ← Accès base de données (JDBC)
│   │   ├── CassetteDAO.java
│   │   ├── AbonneDAO.java
│   │   ├── LocationDAO.java
│   │   ├── CategorieDAO.java
│   │   ├── UtilisateurDAO.java
│   │   └── ConfigDAO.java
│   │
│   ├── 📂 ui/                      ← Interface graphique (Swing)
│   │   ├── LoginFrame.java         ← Écran de connexion
│   │   ├── InscriptionFrame.java   ← Création de compte
│   │   ├── MainFrame.java          ← Fenêtre principale (sidebar + dashboard + contact)
│   │   ├── CassettePanel.java      ← Gestion des cassettes
│   │   ├── AbonnePanel.java        ← Gestion des abonnés
│   │   ├── LocationPanel.java      ← Locations & Retours
│   │   └── AdminPanel.java         ← Administration (catégories, users, paramètres)
│   │
│   ├── 📂 util/                    ← Utilitaires transversaux
│   │   ├── Theme.java              ← Palette de couleurs et composants stylés
│   │   ├── Charts.java             ← Graphiques (courbe + anneau) en Graphics2D
│   │   ├── UI.java                 ← Helpers UI (FormCard, StatCard, pageHeader...)
│   │   ├── StyledTable.java        ← JTable thème clair
│   │   ├── Session.java            ← Session utilisateur (login + rôle)
│   │   └── DatabaseConnection.java ← Connexion MySQL (singleton)
│   │
│   └── 📂 test/                    ← Tests unitaires
│       ├── TestCassette.java
│       ├── TestAbonne.java
│       ├── TestLocation.java
│       ├── TestAuth.java
│       └── TestRunner.java
│
├── 📂 sql/
│   └── club_video.sql              ← Script de création BDD + données de démo
│
├── 📂 lib/
│   └── mysql-connector-j-9.6.0.jar ← Driver JDBC MySQL
│
├── 📂 scripts/
│   ├── run.bat                     ← Lancement Windows
│   └── run.sh                      ← Lancement Linux/Mac
│
└── 📂 docs/
    └── screenshots/                ← Captures d'écran de l'application
```

---

## 🗄 Base de données

### Schéma (MLD)

```sql
CATEGORIE   (id_categorie PK, libelle)
CASSETTE    (num_cassette PK, titre, auteur, duree, prix, date_achat, #id_categorie)
ABONNE      (num_abonne PK, nom_abonne, adresse_abonne, date_abonnement, date_entree, nombre_location)
LOCATION    (#num_abonne PK, #num_cassette PK, date_location)
UTILISATEUR (id_user PK, login, mot_passe, role)
CONFIG      (cle PK, valeur)
```

### Tables créées par le script SQL

| Table | Description |
|-------|-------------|
| `categorie` | Catégories de cassettes (Action, Drame, etc.) |
| `cassette` | Catalogue des cassettes vidéo |
| `abonne` | Membres du club |
| `location` | Locations en cours |
| `utilisateur` | Comptes d'accès à l'application |
| `config` | Paramètres système (ex: limite de location) |
| `vue_locations` | Vue JOIN pour l'affichage des locations |

---

## 🔧 Dépannage

| Erreur | Cause | Solution |
|--------|-------|----------|
| `Communications link failure` | MySQL non démarré | Démarrer MySQL dans XAMPP |
| `Access denied for user 'root'` | Mauvais mot de passe | Vérifier `db.properties` |
| `Unknown database 'club_video'` | Base non créée | Importer `sql/club_video.sql` |
| `java: command not found` | JDK non installé | Installer JDK 17+ |
| `Driver MySQL introuvable` | JAR absent du classpath | Vérifier que `lib/mysql-connector-j-9.6.0.jar` existe |

---

## 👨‍💻 Contributeurs

| Nom | Rôle |
|-----|------|
| **[Votre Nom]** | Développeur principal |

---

## 📞 Contact

**Formation Facile — HIT-T**
- 📧 Email : formationfacile.hitt.tg@gmail.com
- 📞 Tél : 97 31 77 52
- 📍 Lomé, Togo

---

<div align="center">

*Projet scolaire — Formation Facile HIT-T | Lomé, Togo 🇹🇬*

</div>
