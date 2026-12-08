-- =====================================================================
-- Jeu de donnees de test - Location de voitures
-- MODE D'EMPLOI :
--   1. Lancer l'application Spring Boot UNE FOIS (Hibernate cree les tables), puis l'arreter.
--   2. phpMyAdmin > onglet SQL > coller TOUT ce fichier > Go.
-- Le script peut etre relance autant de fois que voulu : il vide les tables
-- puis remet les memes donnees. Resultat attendu en bas : 5, 15, 15, 30, 20, 25.
-- =====================================================================
USE location_voitures;
SET NAMES utf8mb4;

-- Ordre logique des colonnes de la table client (cosmetique, sans effet sur l'application)
ALTER TABLE client
  MODIFY nom varchar(255) NOT NULL AFTER id,
  MODIFY prenom varchar(255) NOT NULL AFTER nom,
  MODIFY cin varchar(255) NOT NULL AFTER prenom,
  MODIFY num_permis varchar(255) NOT NULL AFTER cin,
  MODIFY date_expiration_permis date NOT NULL AFTER num_permis,
  MODIFY email varchar(255) NULL AFTER date_expiration_permis,
  MODIFY telephone varchar(255) NULL AFTER email;

DELETE FROM paiements;
DELETE FROM contrats;
DELETE FROM reservation;
DELETE FROM vehicule;
DELETE FROM client;
DELETE FROM categorie;

ALTER TABLE paiements AUTO_INCREMENT = 1;
ALTER TABLE contrats AUTO_INCREMENT = 1;
ALTER TABLE reservation AUTO_INCREMENT = 1;
ALTER TABLE vehicule AUTO_INCREMENT = 1;
ALTER TABLE client AUTO_INCREMENT = 1;
ALTER TABLE categorie AUTO_INCREMENT = 1;

-- categorie (5 lignes)
INSERT INTO categorie (id, libelle, description, prix_par_jour) VALUES
(1, 'Economique', 'Vehicules economiques pour les trajets quotidiens', 80.00),
(2, 'Compacte', 'Vehicules compacts polyvalents', 100.00),
(3, 'Berline', 'Berlines confortables pour les longs trajets', 130.00),
(4, 'SUV', 'Vehicules spacieux et polyvalents', 160.00),
(5, 'Premium', 'Vehicules haut de gamme', 220.00);

-- client (15 lignes)
INSERT INTO client (id, nom, prenom, cin, email, telephone, num_permis, date_expiration_permis) VALUES
(1, 'Ben Ali', 'Amine', 'TESTCIN000001', 'client01@example.test', '2000000001', 'TESTPERMIS0001', '2029-02-15'),
(2, 'Trabelsi', 'Yasmine', 'TESTCIN000002', 'client02@example.test', '2000000002', 'TESTPERMIS0002', '2030-03-15'),
(3, 'Mansour', 'Sami', 'TESTCIN000003', 'client03@example.test', '2000000003', 'TESTPERMIS0003', '2031-04-15'),
(4, 'Gharbi', 'Ines', 'TESTCIN000004', 'client04@example.test', '2000000004', 'TESTPERMIS0004', '2028-05-15'),
(5, 'Jaziri', 'Karim', 'TESTCIN000005', 'client05@example.test', '2000000005', 'TESTPERMIS0005', '2029-06-15'),
(6, 'Khaldi', 'Meriem', 'TESTCIN000006', 'client06@example.test', '2000000006', 'TESTPERMIS0006', '2030-07-15'),
(7, 'Saidi', 'Nour', 'TESTCIN000007', 'client07@example.test', '2000000007', 'TESTPERMIS0007', '2031-08-15'),
(8, 'Haddad', 'Ahmed', 'TESTCIN000008', 'client08@example.test', '2000000008', 'TESTPERMIS0008', '2028-09-15'),
(9, 'Bouzid', 'Salma', 'TESTCIN000009', 'client09@example.test', '2000000009', 'TESTPERMIS0009', '2029-10-15'),
(10, 'Mejri', 'Rayan', 'TESTCIN000010', 'client10@example.test', '2000000010', 'TESTPERMIS0010', '2030-11-15'),
(11, 'Kefi', 'Lina', 'TESTCIN000011', 'client11@example.test', '2000000011', 'TESTPERMIS0011', '2031-12-15'),
(12, 'Chaabane', 'Omar', 'TESTCIN000012', 'client12@example.test', '2000000012', 'TESTPERMIS0012', '2028-01-15'),
(13, 'Hamdi', 'Farah', 'TESTCIN000013', 'client13@example.test', '2000000013', 'TESTPERMIS0013', '2029-02-15'),
(14, 'Ayari', 'Youssef', 'TESTCIN000014', 'client14@example.test', '2000000014', 'TESTPERMIS0014', '2030-03-15'),
(15, 'Mabrouk', 'Aya', 'TESTCIN000015', 'client15@example.test', '2000000015', 'TESTPERMIS0015', '2031-04-15');

-- vehicule (15 lignes) : kilometrage = dernier kilometrage connu (retour du dernier contrat)
INSERT INTO vehicule (id, immatriculation, marque, modele, annee, kilometrage, statut, categorie_id) VALUES
(1, 'TN-TEST-001', 'Toyota', 'Yaris', 2022, 32900, 'LOUE', 1),
(2, 'TN-TEST-002', 'Hyundai', 'i20', 2021, 41400, 'DISPONIBLE', 1),
(3, 'TN-TEST-003', 'Kia', 'Picanto', 2023, 18400, 'DISPONIBLE', 1),
(4, 'TN-TEST-004', 'Renault', 'Clio', 2022, 29850, 'LOUE', 2),
(5, 'TN-TEST-005', 'Peugeot', '208', 2023, 21420, 'DISPONIBLE', 2),
(6, 'TN-TEST-006', 'Volkswagen', 'Polo', 2021, 47550, 'DISPONIBLE', 2),
(7, 'TN-TEST-007', 'Toyota', 'Corolla', 2022, 35600, 'DISPONIBLE', 3),
(8, 'TN-TEST-008', 'Skoda', 'Octavia', 2021, 52600, 'DISPONIBLE', 3),
(9, 'TN-TEST-009', 'Hyundai', 'Elantra', 2023, 16400, 'DISPONIBLE', 3),
(10, 'TN-TEST-010', 'Dacia', 'Duster', 2022, 39480, 'LOUE', 4),
(11, 'TN-TEST-011', 'Kia', 'Sportage', 2023, 24500, 'DISPONIBLE', 4),
(12, 'TN-TEST-012', 'Nissan', 'Qashqai', 2021, 58600, 'DISPONIBLE', 4),
(13, 'TN-TEST-013', 'BMW', 'Serie 3', 2022, 30350, 'DISPONIBLE', 5),
(14, 'TN-TEST-014', 'Mercedes', 'Classe A', 2023, 19400, 'DISPONIBLE', 5),
(15, 'TN-TEST-015', 'Audi', 'A3', 2022, 27500, 'DISPONIBLE', 5);

-- reservation (30 lignes)
INSERT INTO reservation (id, date_debut, date_fin, date_reservation, statut, client_id, vehicule_id) VALUES
(1, '2026-01-05', '2026-01-09', '2026-01-02', 'TERMINEE', 1, 1),
(2, '2026-01-12', '2026-01-16', '2026-01-08', 'TERMINEE', 2, 4),
(3, '2026-02-03', '2026-02-08', '2026-01-28', 'TERMINEE', 3, 7),
(4, '2026-02-15', '2026-02-19', '2026-02-10', 'TERMINEE', 4, 10),
(5, '2026-03-04', '2026-03-07', '2026-02-27', 'TERMINEE', 5, 13),
(6, '2026-03-12', '2026-03-16', '2026-03-05', 'TERMINEE', 6, 2),
(7, '2026-04-02', '2026-04-06', '2026-03-28', 'TERMINEE', 7, 5),
(8, '2026-04-14', '2026-04-20', '2026-04-08', 'TERMINEE', 8, 8),
(9, '2026-05-03', '2026-05-08', '2026-04-27', 'TERMINEE', 9, 11),
(10, '2026-05-17', '2026-05-21', '2026-05-10', 'TERMINEE', 10, 14),
(11, '2026-06-01', '2026-06-05', '2026-05-26', 'TERMINEE', 11, 3),
(12, '2026-06-12', '2026-06-17', '2026-06-06', 'TERMINEE', 12, 6),
(13, '2026-07-03', '2026-07-07', '2026-06-27', 'TERMINEE', 13, 9),
(14, '2026-07-15', '2026-07-20', '2026-07-09', 'TERMINEE', 14, 12),
(15, '2026-08-04', '2026-08-09', '2026-07-29', 'TERMINEE', 15, 15),
(16, '2026-09-02', '2026-09-06', '2026-08-27', 'TERMINEE', 1, 1),
(17, '2026-10-10', '2026-10-14', '2026-10-04', 'TERMINEE', 2, 4),
(18, '2026-12-01', '2026-12-10', '2026-11-20', 'CONFIRMEE', 3, 1),
(19, '2026-12-03', '2026-12-12', '2026-11-25', 'CONFIRMEE', 4, 4),
(20, '2026-12-05', '2026-12-15', '2026-11-28', 'CONFIRMEE', 5, 10),
(21, '2026-01-20', '2026-01-23', '2026-01-15', 'ANNULEE', 6, 2),
(22, '2026-03-20', '2026-03-24', '2026-03-12', 'ANNULEE', 7, 3),
(23, '2026-05-25', '2026-05-29', '2026-05-18', 'ANNULEE', 8, 5),
(24, '2026-08-15', '2026-08-18', '2026-08-08', 'ANNULEE', 9, 6),
(25, '2026-11-10', '2026-11-14', '2026-11-02', 'EN_ATTENTE', 10, 7),
(26, '2026-11-18', '2026-11-22', '2026-11-10', 'CONFIRMEE', 11, 8),
(27, '2026-12-18', '2026-12-22', '2026-12-01', 'EN_ATTENTE', 12, 9),
(28, '2026-12-20', '2026-12-24', '2026-12-02', 'CONFIRMEE', 13, 11),
(29, '2026-09-20', '2026-09-24', '2026-09-12', 'EN_ATTENTE', 14, 12),
(30, '2026-10-22', '2026-10-26', '2026-10-15', 'CONFIRMEE', 15, 14);

-- contrats (20 lignes) : montant = (date_fin - date_debut) x prix par jour de la categorie, comme ContratService
INSERT INTO contrats (id, date_debut, date_fin, montant_total, kilometrage_depart, kilometrage_retour, statut, reservation_id) VALUES
(1, '2026-01-05', '2026-01-09', 320.00, 32000, 32450, 'TERMINE', 1),
(2, '2026-01-12', '2026-01-16', 400.00, 29000, 29420, 'TERMINE', 2),
(3, '2026-02-03', '2026-02-08', 650.00, 35000, 35600, 'TERMINE', 3),
(4, '2026-02-15', '2026-02-19', 640.00, 39000, 39480, 'TERMINE', 4),
(5, '2026-03-04', '2026-03-07', 660.00, 30000, 30350, 'TERMINE', 5),
(6, '2026-03-12', '2026-03-16', 320.00, 41000, 41400, 'TERMINE', 6),
(7, '2026-04-02', '2026-04-06', 400.00, 21000, 21420, 'TERMINE', 7),
(8, '2026-04-14', '2026-04-20', 780.00, 52000, 52600, 'TERMINE', 8),
(9, '2026-05-03', '2026-05-08', 800.00, 24000, 24500, 'TERMINE', 9),
(10, '2026-05-17', '2026-05-21', 880.00, 19000, 19400, 'TERMINE', 10),
(11, '2026-06-01', '2026-06-05', 320.00, 18000, 18400, 'TERMINE', 11),
(12, '2026-06-12', '2026-06-17', 500.00, 47000, 47550, 'TERMINE', 12),
(13, '2026-07-03', '2026-07-07', 520.00, 16000, 16400, 'TERMINE', 13),
(14, '2026-07-15', '2026-07-20', 800.00, 58000, 58600, 'TERMINE', 14),
(15, '2026-08-04', '2026-08-09', 1100.00, 27000, 27500, 'TERMINE', 15),
(16, '2026-09-02', '2026-09-06', 320.00, 32450, 32900, 'TERMINE', 16),
(17, '2026-10-10', '2026-10-14', 400.00, 29420, 29850, 'TERMINE', 17),
(18, '2026-12-01', '2026-12-10', 720.00, 32900, NULL, 'EN_COURS', 18),
(19, '2026-12-03', '2026-12-12', 900.00, 29850, NULL, 'EN_COURS', 19),
(20, '2026-12-05', '2026-12-15', 1600.00, 39480, NULL, 'EN_COURS', 20);

-- paiements (25 lignes) : somme des paiements = montant du contrat, jamais avant le debut du contrat
INSERT INTO paiements (id, montant, date_paiement, mode, contrat_id) VALUES
(1, 128.00, '2026-01-05', 'ESPECES', 1),
(2, 192.00, '2026-01-09', 'CARTE', 1),
(3, 160.00, '2026-01-12', 'VIREMENT', 2),
(4, 240.00, '2026-01-16', 'ESPECES', 2),
(5, 260.00, '2026-02-03', 'CARTE', 3),
(6, 390.00, '2026-02-08', 'VIREMENT', 3),
(7, 256.00, '2026-02-15', 'ESPECES', 4),
(8, 384.00, '2026-02-19', 'CARTE', 4),
(9, 264.00, '2026-03-04', 'VIREMENT', 5),
(10, 396.00, '2026-03-07', 'ESPECES', 5),
(11, 320.00, '2026-03-16', 'CARTE', 6),
(12, 400.00, '2026-04-06', 'VIREMENT', 7),
(13, 780.00, '2026-04-20', 'ESPECES', 8),
(14, 800.00, '2026-05-08', 'CARTE', 9),
(15, 880.00, '2026-05-21', 'VIREMENT', 10),
(16, 320.00, '2026-06-05', 'ESPECES', 11),
(17, 500.00, '2026-06-17', 'CARTE', 12),
(18, 520.00, '2026-07-07', 'VIREMENT', 13),
(19, 800.00, '2026-07-20', 'ESPECES', 14),
(20, 1100.00, '2026-08-09', 'CARTE', 15),
(21, 320.00, '2026-09-06', 'VIREMENT', 16),
(22, 400.00, '2026-10-14', 'ESPECES', 17),
(23, 720.00, '2026-12-01', 'CARTE', 18),
(24, 900.00, '2026-12-03', 'VIREMENT', 19),
(25, 1600.00, '2026-12-05', 'ESPECES', 20);

-- Verification
SELECT 'categorie' AS table_name, COUNT(*) AS nb FROM categorie
UNION SELECT 'client', COUNT(*) FROM client
UNION SELECT 'vehicule', COUNT(*) FROM vehicule
UNION SELECT 'reservation', COUNT(*) FROM reservation
UNION SELECT 'contrats', COUNT(*) FROM contrats
UNION SELECT 'paiements', COUNT(*) FROM paiements;
