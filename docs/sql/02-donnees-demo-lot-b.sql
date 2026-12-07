INSERT INTO batiment (nom, description) VALUES
 ('Bloc A', 'Salles de cours'),
 ('Bloc B', 'Laboratoires informatique'),
 ('Amphithéâtre', 'Amphis principaux')
ON CONFLICT DO NOTHING;

INSERT INTO salle (numero, etage, batiment_id) VALUES
 ('A101', 1, (SELECT id FROM batiment WHERE nom='Bloc A')),
 ('A102', 1, (SELECT id FROM batiment WHERE nom='Bloc A')),
 ('A201', 2, (SELECT id FROM batiment WHERE nom='Bloc A')),
 ('B01',  0, (SELECT id FROM batiment WHERE nom='Bloc B')),
 ('B02',  0, (SELECT id FROM batiment WHERE nom='Bloc B')),
 ('AMPHI1', 0, (SELECT id FROM batiment WHERE nom='Amphithéâtre'))
ON CONFLICT DO NOTHING;

INSERT INTO equipement (libelle, type, numero_serie, statut, date_installation, salle_id) VALUES
 ('Projecteur Epson A101', 'PROJECTEUR',    'EPS-0001', 'EN_SERVICE', '2022-09-01', (SELECT id FROM salle WHERE numero='A101')),
 ('Climatiseur A101',      'CLIMATISATION', 'CLM-0001', 'EN_SERVICE', '2021-06-15', (SELECT id FROM salle WHERE numero='A101')),
 ('Projecteur Epson A102', 'PROJECTEUR',    'EPS-0002', 'EN_SERVICE', '2022-09-01', (SELECT id FROM salle WHERE numero='A102')),
 ('Climatiseur A201',      'CLIMATISATION', 'CLM-0002', 'EN_SERVICE', '2020-05-20', (SELECT id FROM salle WHERE numero='A201')),
 ('PC Enseignant B01',     'PC',            'PC-0001',  'EN_SERVICE', '2023-02-10', (SELECT id FROM salle WHERE numero='B01')),
 ('PC Poste 1 B02',        'PC',            'PC-0002',  'EN_SERVICE', '2023-02-10', (SELECT id FROM salle WHERE numero='B02')),
 ('Vidéoprojecteur Amphi 1','PROJECTEUR',   'EPS-0003', 'EN_SERVICE', '2019-10-01', (SELECT id FROM salle WHERE numero='AMPHI1'))
ON CONFLICT DO NOTHING;