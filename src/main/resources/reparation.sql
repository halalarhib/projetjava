-- Plateforme de gestion de boutiques de réparation
-- Lancé automatiquement par l'application si la base n'existe pas.
-- Peut aussi être importé à la main dans phpMyAdmin (onglet Importer).

CREATE DATABASE IF NOT EXISTS larbi_reparation CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE larbi_reparation;

-- Utilisateur est abstrait : une seule table, la colonne role distingue les sous-classes
CREATE TABLE utilisateur (
  id INT AUTO_INCREMENT PRIMARY KEY,
  role ENUM('PROPRIETAIRE','REPARATEUR') NOT NULL,
  nom VARCHAR(60) NOT NULL,
  prenom VARCHAR(60) NOT NULL,
  cin VARCHAR(20) NOT NULL,
  age INT NOT NULL,
  login VARCHAR(120) NOT NULL,
  mot_de_passe VARCHAR(200) NOT NULL,
  premiere_connexion BOOLEAN NOT NULL DEFAULT TRUE,
  actif BOOLEAN NOT NULL DEFAULT TRUE,
  pourcentage DECIMAL(5,2) NULL,
  boutique_id INT NULL,
  CONSTRAINT uk_cin UNIQUE (cin),
  CONSTRAINT uk_login UNIQUE (login)
) ENGINE=InnoDB;

CREATE TABLE boutique (
  id INT AUTO_INCREMENT PRIMARY KEY,
  numero_patente VARCHAR(30) NOT NULL,
  nom VARCHAR(100) NOT NULL,
  ville VARCHAR(60) NOT NULL,
  adresse VARCHAR(200) NOT NULL,
  logo MEDIUMTEXT NULL,
  proprietaire_id INT NOT NULL,
  CONSTRAINT uk_patente UNIQUE (numero_patente),
  CONSTRAINT fk_boutique_proprietaire FOREIGN KEY (proprietaire_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

ALTER TABLE utilisateur ADD CONSTRAINT fk_reparateur_boutique FOREIGN KEY (boutique_id) REFERENCES boutique(id);

CREATE TABLE client (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  telephone VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE reparation (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code_suivi VARCHAR(20) NOT NULL,
  date_creation DATETIME NOT NULL,
  date_maj DATETIME NOT NULL,
  total DECIMAL(10,2) NOT NULL DEFAULT 0,
  etat ENUM('EN_COURS','BLOQUE','ANNULE','TERMINE','LIVRE') NOT NULL DEFAULT 'EN_COURS',
  client_id INT NOT NULL,
  reparateur_id INT NOT NULL,
  CONSTRAINT uk_code_suivi UNIQUE (code_suivi),
  CONSTRAINT fk_reparation_client FOREIGN KEY (client_id) REFERENCES client(id),
  CONSTRAINT fk_reparation_reparateur FOREIGN KEY (reparateur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

CREATE TABLE appareil (
  id INT AUTO_INCREMENT PRIMARY KEY,
  reparation_id INT NOT NULL,
  type ENUM('TELEPHONE','TABLETTE','PC','AUTRE') NOT NULL,
  modele VARCHAR(100) NOT NULL,
  cause VARCHAR(255) NOT NULL,
  cout DECIMAL(10,2) NOT NULL,
  avance DECIMAL(10,2) NOT NULL DEFAULT 0,
  etat ENUM('EN_COURS','BLOQUE','ANNULE','TERMINE','LIVRE') NOT NULL DEFAULT 'EN_COURS',
  CONSTRAINT fk_appareil_reparation FOREIGN KEY (reparation_id) REFERENCES reparation(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE caisse (
  id INT AUTO_INCREMENT PRIMARY KEY,
  reparateur_id INT NOT NULL,
  solde DECIMAL(10,2) NOT NULL DEFAULT 0,
  cloturee BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT uk_caisse_reparateur UNIQUE (reparateur_id),
  CONSTRAINT fk_caisse_reparateur FOREIGN KEY (reparateur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

-- Historique des clôtures de fin de journée
CREATE TABLE cloture (
  id INT AUTO_INCREMENT PRIMARY KEY,
  caisse_id INT NOT NULL,
  date_cloture DATETIME NOT NULL,
  solde DECIMAL(10,2) NOT NULL,
  recettes DECIMAL(10,2) NOT NULL,
  part_proprietaire DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_cloture_caisse FOREIGN KEY (caisse_id) REFERENCES caisse(id)
) ENGINE=InnoDB;

-- cloture_id vide = mouvement de la journée en cours
CREATE TABLE mouvement (
  id INT AUTO_INCREMENT PRIMARY KEY,
  caisse_id INT NOT NULL,
  date_mouvement DATETIME NOT NULL,
  montant DECIMAL(10,2) NOT NULL,
  type ENUM('ENCAISSEMENT','RETRAIT','REMBOURSEMENT_CLIENT','PRET_RECU','REMBOURSEMENT_PRET') NOT NULL,
  libelle VARCHAR(150) NOT NULL,
  reparation_id INT NULL,
  cloture_id INT NULL,
  CONSTRAINT fk_mouvement_caisse FOREIGN KEY (caisse_id) REFERENCES caisse(id),
  CONSTRAINT fk_mouvement_reparation FOREIGN KEY (reparation_id) REFERENCES reparation(id),
  CONSTRAINT fk_mouvement_cloture FOREIGN KEY (cloture_id) REFERENCES cloture(id)
) ENGINE=InnoDB;

-- caisse_preteuse_id vide = argent prêté par une autre personne (colonne preteur)
CREATE TABLE pret (
  id INT AUTO_INCREMENT PRIMARY KEY,
  caisse_id INT NOT NULL,
  caisse_preteuse_id INT NULL,
  preteur VARCHAR(120) NOT NULL,
  montant DECIMAL(10,2) NOT NULL,
  date_pret DATETIME NOT NULL,
  rembourse BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_pret_caisse FOREIGN KEY (caisse_id) REFERENCES caisse(id),
  CONSTRAINT fk_pret_preteuse FOREIGN KEY (caisse_preteuse_id) REFERENCES caisse(id)
) ENGINE=InnoDB;

-- ===== Données de démonstration =====
INSERT INTO utilisateur (id, role, nom, prenom, cin, age, login, mot_de_passe, premiere_connexion, actif) VALUES
  (1, 'PROPRIETAIRE', 'El Amrani', 'Nadia', 'AB100001', 42, 'nadia@larbimoultilifonate.ma', '120000:5bI1Nlf4+AGxJZI6J40Asw==:CgVuIIpJa4Vf8VbJ1CyYEf9JcPSJ6p4qr6VkpLEX0L0=', FALSE, TRUE);

INSERT INTO boutique (id, numero_patente, nom, ville, adresse, proprietaire_id) VALUES
  (1, '28471635', 'Boutique Agdal', 'Rabat', '24, avenue Fal Ould Oumeir, Rabat', 1),
  (2, '37150286', 'Boutique Maârif', 'Casablanca', '18, rue Ibnou Mounir, Casablanca', 1),
  (3, '45268174', 'Boutique Guéliz', 'Marrakech', '52, avenue Mohammed V, Marrakech', 1);

INSERT INTO utilisateur (id, role, nom, prenom, cin, age, login, mot_de_passe, premiere_connexion, actif, pourcentage, boutique_id) VALUES
  (2, 'REPARATEUR', 'Benali', 'Youssef', 'AB200002', 29, 'youssef.benali', '120000:5bI1Nlf4+AGxJZI6J40Asw==:CgVuIIpJa4Vf8VbJ1CyYEf9JcPSJ6p4qr6VkpLEX0L0=', FALSE, TRUE, 75, 1),
  (3, 'REPARATEUR', 'Idrissi', 'Salma', 'AB200003', 31, 'salma.idrissi', '120000:5bI1Nlf4+AGxJZI6J40Asw==:CgVuIIpJa4Vf8VbJ1CyYEf9JcPSJ6p4qr6VkpLEX0L0=', FALSE, TRUE, 70, 2),
  (4, 'REPARATEUR', 'Tazi', 'Karim', 'AB200004', 26, 'karim.tazi', '120000:5bI1Nlf4+AGxJZI6J40Asw==:CgVuIIpJa4Vf8VbJ1CyYEf9JcPSJ6p4qr6VkpLEX0L0=', TRUE, TRUE, 70, 3),
  (5, 'REPARATEUR', 'Fassi', 'Omar', 'AB200005', 35, 'omar.fassi', '120000:5bI1Nlf4+AGxJZI6J40Asw==:CgVuIIpJa4Vf8VbJ1CyYEf9JcPSJ6p4qr6VkpLEX0L0=', FALSE, FALSE, 65, 1);

INSERT INTO caisse (id, reparateur_id) VALUES (1, 2), (2, 3), (3, 4), (4, 5);

INSERT INTO client (id, nom, telephone) VALUES
  (1, 'Imane Chraibi', '0612345601'), (2, 'Rachid Alaoui', '0612345602'), (3, 'Sara Bennis', '0612345603'),
  (4, 'Mehdi Lahlou', '0612345604'), (5, 'Khadija Naciri', '0612345605'), (6, 'Anas Berrada', '0612345606');

INSERT INTO reparation (id, code_suivi, date_creation, date_maj, etat, client_id, reparateur_id) VALUES
  (1, 'REP-2026-0036', CURDATE() - INTERVAL 6 DAY, CURDATE() - INTERVAL 4 DAY, 'LIVRE', 2, 2),
  (2, 'REP-2026-0037', CURDATE() - INTERVAL 5 DAY, CURDATE() - INTERVAL 2 DAY, 'ANNULE', 3, 2),
  (3, 'REP-2026-0038', CURDATE() - INTERVAL 5 DAY, CURDATE() - INTERVAL 3 DAY, 'LIVRE', 4, 3),
  (4, 'REP-2026-0039', CURDATE() - INTERVAL 3 DAY, CURDATE() - INTERVAL 1 DAY, 'LIVRE', 5, 2),
  (5, 'REP-2026-0040', CURDATE() - INTERVAL 2 DAY, CURDATE() - INTERVAL 1 DAY, 'TERMINE', 6, 3),
  (6, 'REP-2026-0041', CURDATE() - INTERVAL 1 DAY, CURDATE() - INTERVAL 1 DAY, 'BLOQUE', 1, 3),
  (7, 'REP-2026-0042', CURDATE(), CURDATE(), 'EN_COURS', 1, 2),
  (8, 'REP-2026-0043', CURDATE(), CURDATE(), 'EN_COURS', 3, 3),
  (9, 'REP-2026-0044', CURDATE(), CURDATE(), 'TERMINE', 2, 2);

INSERT INTO appareil (reparation_id, type, modele, cause, cout, avance, etat) VALUES
  (1, 'PC', 'Dell Latitude 5420', 'Clavier défectueux', 900, 300, 'LIVRE'),
  (2, 'TELEPHONE', 'Xiaomi Redmi Note 12', 'Carte mère endommagée', 700, 200, 'ANNULE'),
  (3, 'TELEPHONE', 'Samsung Galaxy S22', 'Écran cassé', 1400, 500, 'LIVRE'),
  (4, 'TABLETTE', 'iPad Air 5', 'Batterie', 850, 250, 'LIVRE'),
  (5, 'TELEPHONE', 'Samsung Galaxy A54', 'Connecteur de charge', 350, 150, 'TERMINE'),
  (6, 'PC', 'HP Pavilion 15', 'Pièce en attente', 1200, 400, 'BLOQUE'),
  (7, 'TELEPHONE', 'iPhone 13', 'Écran fissuré', 950, 300, 'EN_COURS'),
  (7, 'PC', 'Lenovo ThinkPad T14', 'Batterie défectueuse', 400, 100, 'TERMINE'),
  (8, 'AUTRE', 'Manette PS5', 'Joystick', 250, 250, 'EN_COURS'),
  (9, 'TELEPHONE', 'Oppo Reno 8', 'Haut-parleur', 300, 100, 'TERMINE');

UPDATE reparation r SET total = (SELECT SUM(a.cout) FROM appareil a WHERE a.reparation_id = r.id);

-- Les mouvements et les soldes sont calculés à partir des réparations ci-dessus
INSERT INTO mouvement (caisse_id, date_mouvement, montant, type, libelle, reparation_id)
  SELECT c.id, r.date_creation, SUM(a.avance), 'ENCAISSEMENT', CONCAT('Avance ', r.code_suivi), r.id
  FROM reparation r JOIN appareil a ON a.reparation_id = r.id JOIN caisse c ON c.reparateur_id = r.reparateur_id GROUP BY r.id;
INSERT INTO mouvement (caisse_id, date_mouvement, montant, type, libelle, reparation_id)
  SELECT c.id, r.date_maj, SUM(a.cout - a.avance), 'ENCAISSEMENT', CONCAT('Solde ', r.code_suivi), r.id
  FROM reparation r JOIN appareil a ON a.reparation_id = r.id JOIN caisse c ON c.reparateur_id = r.reparateur_id
  WHERE r.etat = 'LIVRE' GROUP BY r.id;
INSERT INTO mouvement (caisse_id, date_mouvement, montant, type, libelle, reparation_id)
  SELECT c.id, r.date_maj, SUM(a.avance), 'REMBOURSEMENT_CLIENT', CONCAT('Avance rendue ', r.code_suivi), r.id
  FROM reparation r JOIN appareil a ON a.reparation_id = r.id JOIN caisse c ON c.reparateur_id = r.reparateur_id
  WHERE r.etat = 'ANNULE' GROUP BY r.id;
UPDATE caisse c SET solde = (SELECT COALESCE(SUM(IF(m.type IN ('ENCAISSEMENT','PRET_RECU'), m.montant, -m.montant)), 0)
  FROM mouvement m WHERE m.caisse_id = c.id);
