INSERT INTO batiment (nom, description) VALUES
 ('Bâtiment A', 'Salles de cours : rez-de-chaussée et 3 étages'),
 ('Bâtiment B', 'Salles de cours : rez-de-chaussée et 3 étages');

-- 3) Salles : lettre du bâtiment + niveau (0, 1, 2) + numéro (1 à 6)  =>  A01, A02, ..., A26
INSERT INTO salle (numero, etage, batiment_id)
SELECT right(b.nom, 1) || e || n, e, b.id
FROM batiment b
CROSS JOIN generate_series(0, 3) AS e
CROSS JOIN generate_series(1, 6) AS n;

-- 4) Équipements : un projecteur, un climatiseur et un PC enseignant par salle
INSERT INTO equipement (libelle, type, numero_serie, statut, date_installation, salle_id)
SELECT t.lib || ' ' || s.numero, t.typ, t.pref || '-' || s.numero, 'EN_SERVICE', DATE '2023-09-01', s.id
FROM salle s
CROSS JOIN (VALUES
   ('Projecteur',    'PROJECTEUR',    'PRJ'),
   ('Climatiseur',   'CLIMATISATION', 'CLM'),
   ('PC enseignant', 'PC',            'PC')
) AS t(lib, typ, pref);

-- Vérification : attendu 2 bâtiments, 36 salles, 108 équipements
SELECT (SELECT count(*) FROM batiment)   AS batiments,
       (SELECT count(*) FROM salle)      AS salles,
       (SELECT count(*) FROM equipement) AS equipements;
