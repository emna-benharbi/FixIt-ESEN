-- 1. pour générer les mots de passe hachés.
-- =====================================================
CREATE EXTENSION IF NOT EXISTS pgcrypto;
-- 2. UTILISATEURS
-- =====================================================

INSERT INTO utilisateur
(id, nom, email, motdepasse, role, specialite)
VALUES
(1, 'Administrateur ESEN', 'admin@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'ADMIN', NULL),

(2, 'Ahmed Ben Ali', 'ahmed.pc@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'TECHNICIEN', 'PC'),

(3, 'Sami Trabelsi', 'sami.proj@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'TECHNICIEN', 'PROJECTEUR'),

(4, 'Youssef Mansour', 'youssef.clim@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'TECHNICIEN', 'CLIMATISATION'),

(5, 'Aya Ben Salem', 'aya@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'DEMANDEUR', NULL),

(6, 'Mariem Gharbi', 'mariem@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'DEMANDEUR', NULL),

(7, 'Nour Haddad', 'nour@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'DEMANDEUR', NULL),

(8, 'Amine Jlassi', 'amine@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'DEMANDEUR', NULL),

(9, 'Salma Kefi', 'salma@esen.tn',
 crypt('Fixit@2026', gen_salt('bf', 10)), 'DEMANDEUR', NULL);


-- 3. BATIMENTS
-- =====================================================

INSERT INTO batiment (id, nom, description)
VALUES
(1, 'A', 'Batiment A de l ESEN'),
(2, 'B', 'Batiment B de l ESEN'),
(3, 'Annexe', 'Annexe de l ESEN');


-- 4. SALLES
-- =====================================================
-- Batiments A et B :
-- Etages 0, 1, 2 et 3
-- 6 salles par etage
--
-- Exemple :
-- A01 = batiment A, etage 0, salle 1
-- B32 = batiment B, etage 3, salle 2
--
-- L Annexe ne possede aucune salle.

INSERT INTO salle (numero, etage, batiment_id)
SELECT
    b.code || e.etage::TEXT || s.numero::TEXT,
    e.etage,
    b.id
FROM
    (VALUES
        (1, 'A'),
        (2, 'B')
    ) AS b(id, code)
CROSS JOIN generate_series(0, 3) AS e(etage)
CROSS JOIN generate_series(1, 6) AS s(numero)
ORDER BY b.id, e.etage, s.numero;


-- 5. EQUIPEMENTS
-- =====================================================

INSERT INTO equipement
(id, libelle, type, numero_serie, statut, date_installation, salle_id)
SELECT
    v.id,
    v.libelle,
    v.type,
    v.numero_serie,
    v.statut,
    v.date_installation,
    s.id
FROM (
    VALUES
    (1, 'PC enseignant A01', 'PC', 'PC-ESEN-001',
     'EN_SERVICE', DATE '2024-09-01', 'A01'),

    (2, 'Projecteur A01', 'PROJECTEUR', 'PROJ-ESEN-001',
     'EN_PANNE', DATE '2023-09-01', 'A01'),

    (3, 'Climatiseur A11', 'CLIMATISATION', 'CLIM-ESEN-001',
     'EN_SERVICE', DATE '2024-06-15', 'A11'),

    (4, 'PC laboratoire B11', 'PC', 'PC-ESEN-002',
     'EN_PANNE', DATE '2023-10-10', 'B11'),

    (5, 'Projecteur B11', 'PROJECTEUR', 'PROJ-ESEN-002',
     'EN_SERVICE', DATE '2024-02-20', 'B11'),

    (6, 'Climatiseur B12', 'CLIMATISATION', 'CLIM-ESEN-002',
     'A_REMPLACER', DATE '2020-05-12', 'B12'),

    (7, 'PC salle A21', 'PC', 'PC-ESEN-003',
     'EN_SERVICE', DATE '2024-01-10', 'A21'),

    (8, 'Projecteur A31', 'PROJECTEUR', 'PROJ-ESEN-003',
     'EN_SERVICE', DATE '2022-09-01', 'A31'),

    (9, 'Climatiseur B21', 'CLIMATISATION', 'CLIM-ESEN-003',
     'EN_SERVICE', DATE '2023-06-01', 'B21'),

    (10, 'Imprimante B31', 'AUTRE', 'IMP-ESEN-001',
     'EN_SERVICE', DATE '2024-03-15', 'B31')
) AS v(id, libelle, type, numero_serie, statut, date_installation, numero_salle)
JOIN salle s ON s.numero = v.numero_salle
JOIN batiment b ON b.id = s.batiment_id
WHERE b.nom = LEFT(v.numero_salle, 1);


-- 6. TICKETS
-- =====================================================

INSERT INTO ticket
(id, titre, description, priorite, statut,
 datecreation, datelimite, dateresolution,
 equipement_id, demandeur_id, technicien_id)
VALUES

-- Ticket 1 : Projecteur A01 en panne, non encore pris en charge
(1, 'Projecteur ne fonctionne plus',
 'Le projecteur ne s allume plus pendant le cours.',
 'CRITIQUE', 'OUVERT',
 NOW() - INTERVAL '2 days',
 NOW() + INTERVAL '1 day',
 NULL,
 2, 5, NULL),

-- Ticket 2 : PC laboratoire B11, intervention en cours
(2, 'PC laboratoire ne demarre pas',
 'Le PC du laboratoire ne demarre plus.',
 'HAUTE', 'EN_COURS',
 NOW() - INTERVAL '2 days',
 NOW() + INTERVAL '1 day',
 NULL,
 4, 6, 2),

-- Ticket 3 : Climatiseur B12, remplacement nécessaire
(3, 'Climatiseur a remplacer',
 'Le diagnostic indique que le climatiseur doit etre remplace.',
 'HAUTE', 'EN_COURS',
 NOW() - INTERVAL '3 days',
 NOW() + INTERVAL '3 days',
 NULL,
 6, 7, 4),

-- Ticket 4 : Imprimante B31, ancienne panne réparée et clôturée
(4, 'Panne imprimante B31',
 'Une panne a ete signalee puis reparee. L imprimante fonctionne de nouveau.',
 'MOYENNE', 'CLOTURE',
 NOW() - INTERVAL '10 days',
 NOW() - INTERVAL '7 days',
 NOW() - INTERVAL '8 days',
 10, 8, 2);


-- 7. INTERVENTIONS
-- =====================================================

INSERT INTO intervention
(id, datedebut, datefin, rapport, ticket_id, technicien_id)
VALUES

-- Intervention du ticket 2 : en cours
(1, NOW() - INTERVAL '1 day', NULL,
 'Diagnostic du PC effectue. Verification du materiel en cours.',
 2, 2),

-- Intervention du ticket 3 : remplacement nécessaire
(2, NOW() - INTERVAL '2 days', NULL,
 'Diagnostic confirme. Remplacement du climatiseur recommande.',
 3, 4),

-- Intervention du ticket 4 : réparation terminée
(3, NOW() - INTERVAL '9 days', NOW() - INTERVAL '8 days',
 'Reparation de l imprimante effectuee avec succes.',
 4, 2);
-- 8. Comentaires
-- =====================================================

INSERT INTO commentaire
(id, contenu, datecreation, ticket_id, auteur_id)
VALUES
(1, 'Le projecteur ne fonctionne plus depuis le debut du cours.',
 NOW() - INTERVAL '2 days', 1, 5),

(2, 'Le technicien a commence le diagnostic du PC.',
 NOW() - INTERVAL '1 day', 2, 2),

(3, 'Le remplacement du climatiseur est recommande.',
 NOW() - INTERVAL '2 days', 3, 4),

(4, 'L imprimante fonctionne de nouveau apres la reparation.',
 NOW() - INTERVAL '8 days', 4, 2);
-- 9. REINITIALISER LES SEQUENCES
-- =====================================================

SELECT setval(pg_get_serial_sequence('utilisateur', 'id'),
              (SELECT MAX(id) FROM utilisateur));

SELECT setval(pg_get_serial_sequence('batiment', 'id'),
              (SELECT MAX(id) FROM batiment));

SELECT setval(pg_get_serial_sequence('salle', 'id'),
              (SELECT MAX(id) FROM salle));

SELECT setval(pg_get_serial_sequence('equipement', 'id'),
              (SELECT MAX(id) FROM equipement));

SELECT setval(pg_get_serial_sequence('ticket', 'id'),
              (SELECT MAX(id) FROM ticket));

SELECT setval(pg_get_serial_sequence('intervention', 'id'),
              (SELECT MAX(id) FROM intervention));

SELECT setval(pg_get_serial_sequence('commentaire', 'id'),
              (SELECT MAX(id) FROM commentaire));


-- 10. VERIFICATION DES DONNEES
-- =====================================================

SELECT 'utilisateur' AS table_name, COUNT(*) AS total FROM utilisateur
UNION ALL
SELECT 'batiment', COUNT(*) FROM batiment
UNION ALL
SELECT 'salle', COUNT(*) FROM salle
UNION ALL
SELECT 'equipement', COUNT(*) FROM equipement
UNION ALL
SELECT 'ticket', COUNT(*) FROM ticket
UNION ALL
SELECT 'intervention', COUNT(*) FROM intervention
UNION ALL
SELECT 'commentaire', COUNT(*) FROM commentaire;


-- Verification des salles par batiment et etage

SELECT
    b.nom AS batiment,
    s.etage,
    COUNT(s.id) AS nombre_salles,
    STRING_AGG(s.numero, ', ' ORDER BY s.numero) AS salles
FROM batiment b
LEFT JOIN salle s ON s.batiment_id = b.id
GROUP BY b.id, b.nom, s.etage
ORDER BY b.id, s.etage;