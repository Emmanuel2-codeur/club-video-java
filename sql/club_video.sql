-- ============================================================
--  CLUB VIDÉO — Script de création de la base de données
--  Formation Facile — HIT-T | formationfacile.hitt.tg@gmail.com
-- ============================================================
--  Exécuter ce script dans MySQL Workbench ou en ligne de commande :
--    mysql -u root -p < club_video.sql
-- ============================================================

DROP DATABASE IF EXISTS club_video;
CREATE DATABASE club_video CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE club_video;

-- ── Table CATEGORIE ──────────────────────────────────────────
CREATE TABLE categorie (
    id_categorie INT AUTO_INCREMENT PRIMARY KEY,
    libelle      VARCHAR(60) NOT NULL UNIQUE
);

-- ── Table CASSETTE ────────────────────────────────────────────
CREATE TABLE cassette (
    num_cassette INT AUTO_INCREMENT PRIMARY KEY,
    titre        VARCHAR(150) NOT NULL,
    auteur       VARCHAR(100),
    duree        INT NOT NULL,              -- en minutes
    prix         DECIMAL(10,2) NOT NULL,
    date_achat   DATE NOT NULL,
    id_categorie INT NOT NULL,
    FOREIGN KEY (id_categorie) REFERENCES categorie(id_categorie)
);

-- ── Table ABONNE ──────────────────────────────────────────────
CREATE TABLE abonne (
    num_abonne       INT AUTO_INCREMENT PRIMARY KEY,
    nom_abonne       VARCHAR(120) NOT NULL,
    adresse_abonne   VARCHAR(200),
    date_abonnement  DATE NOT NULL,
    date_entree      DATE NOT NULL,
    nombre_location  INT NOT NULL DEFAULT 0  -- max 3, contrôlé par l'application
);

-- ── Table LOCATION (locations en cours) ──────────────────────
CREATE TABLE location (
    num_abonne    INT NOT NULL,
    num_cassette  INT NOT NULL,
    date_location DATE NOT NULL,
    PRIMARY KEY (num_abonne, num_cassette),
    FOREIGN KEY (num_abonne)   REFERENCES abonne(num_abonne)     ON DELETE CASCADE,
    FOREIGN KEY (num_cassette) REFERENCES cassette(num_cassette) ON DELETE CASCADE
);

-- ── Table UTILISATEUR (authentification) ─────────────────────
CREATE TABLE utilisateur (
    id_user   INT AUTO_INCREMENT PRIMARY KEY,
    login     VARCHAR(50) NOT NULL UNIQUE,
    mot_passe VARCHAR(255) NOT NULL,         -- haché en SHA-256
    role      ENUM('ADMIN','EMPLOYE','CLIENT') NOT NULL DEFAULT 'CLIENT'
);

-- ── Table CONFIG (paramètres système modifiables par l'admin) ─
CREATE TABLE config (
    cle    VARCHAR(50) PRIMARY KEY,
    valeur VARCHAR(100) NOT NULL
);

-- ── Vue VUE_LOCATIONS (jointure utilisée par LocationDAO) ────
CREATE VIEW vue_locations AS
SELECT
    l.num_abonne,
    a.nom_abonne,
    l.num_cassette,
    c.titre,
    cat.libelle AS categorie,
    l.date_location
FROM location l
JOIN abonne    a   ON l.num_abonne   = a.num_abonne
JOIN cassette  c   ON l.num_cassette = c.num_cassette
JOIN categorie cat ON c.id_categorie = cat.id_categorie;

-- ============================================================
--  DONNÉES DE DÉMONSTRATION
-- ============================================================

-- Catégories
INSERT INTO categorie (libelle) VALUES
('Action'), ('Comédie'), ('Drame'), ('Horreur'), ('Documentaire'), ('Animation');

-- Cassettes
INSERT INTO cassette (titre, auteur, duree, prix, date_achat, id_categorie) VALUES
('Le Parrain',        'Francis Ford Coppola', 175, 2000, '2023-01-15', 3),
('Terminator',         'James Cameron',         108, 1500, '2023-02-10', 1),
('Titanic',            'James Cameron',         194, 2500, '2023-03-05', 3),
('Kung Fu Panda',      'Mark Osborne',           92, 1000, '2023-04-20', 6),
('The Conjuring',      'James Wan',             112, 1500, '2023-05-12', 4),
('Mr. Bean',           'Sue Vertue',             89,  800, '2023-06-01', 2),
('Planète Bleue',      'Alastair Fothergill',    79, 1200, '2023-07-18', 5),
('Avengers',           'Anthony Russo',         149, 2200, '2023-08-22', 1);

-- Abonnés
INSERT INTO abonne (nom_abonne, adresse_abonne, date_abonnement, date_entree, nombre_location) VALUES
('Koffi A. Jean',     'Lomé, Tokoin',      '2024-03-12', '2024-03-12', 0),
('Mensah Komlan',     'Lomé, Adidogomé',   '2024-02-20', '2024-02-20', 0),
('Akakpo Sarah',      'Lomé, Agoé',        '2024-01-05', '2024-01-05', 0),
('Agbeko Kossi',      'Lomé, Baguida',     '2024-04-18', '2024-04-18', 0),
('Yao M. Emmanuel',   'Lomé, Hedzranawoé', '2024-03-11', '2024-03-11', 0);

-- Utilisateurs (mots de passe hachés en SHA-256)
-- admin / admin123
-- employe1 / employe1
-- client1 / client123
INSERT INTO utilisateur (login, mot_passe, role) VALUES
('admin',    SHA2('admin123',  256), 'ADMIN'),
('employe1', SHA2('employe1',  256), 'EMPLOYE'),
('client1',  SHA2('client123', 256), 'CLIENT');

-- Paramètres système
INSERT INTO config (cle, valeur) VALUES
('limite_location', '3');

-- Quelques locations en cours (exemples)
INSERT INTO location (num_abonne, num_cassette, date_location) VALUES
(1, 1, CURDATE()),
(2, 3, CURDATE() - INTERVAL 2 DAY),
(3, 5, CURDATE() - INTERVAL 1 DAY);

UPDATE abonne SET nombre_location = 1 WHERE num_abonne IN (1, 2, 3);
