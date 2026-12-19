CREATE TABLE utilisateur (
    id          BIGSERIAL PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    motdepasse  VARCHAR(100) NOT NULL,           -- hash BCrypt (60 caractères)
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('DEMANDEUR','TECHNICIEN','ADMIN')),
    specialite VARCHAR(20)    CHECK (specialite IS NULL OR specialite IN ('PROJECTEUR', 'CLIMATISATION', 'PC', 'AUTRE')),
    etat VARCHAR(20) NOT NULL DEFAULT 'ACTIF'
        CHECK (etat IN ('ACTIF', 'INACTIF'))
);

CREATE TABLE batiment (
    id          BIGSERIAL PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE salle (
    id          BIGSERIAL PRIMARY KEY,
    numero      VARCHAR(50) NOT NULL,
    etage       INT NOT NULL DEFAULT 0,
    batiment_id BIGINT NOT NULL REFERENCES batiment(id) ON DELETE RESTRICT,
    UNIQUE (batiment_id, numero)
);

CREATE TABLE equipement (
    id                BIGSERIAL PRIMARY KEY,
    libelle           VARCHAR(150) NOT NULL,
    type              VARCHAR(20)  NOT NULL CHECK (type IN ('PROJECTEUR','CLIMATISATION','PC','AUTRE')),
    numero_serie      VARCHAR(100) UNIQUE,
    statut            VARCHAR(20)  NOT NULL DEFAULT 'EN_SERVICE'
                      CHECK (statut IN ('EN_SERVICE','EN_PANNE','A_REMPLACER')),
    date_installation DATE,
    salle_id          BIGINT NOT NULL REFERENCES salle(id) ON DELETE RESTRICT
);

CREATE TABLE ticket (
    id             BIGSERIAL PRIMARY KEY,
    titre          VARCHAR(200) NOT NULL,
    description    TEXT,
    priorite       VARCHAR(20) NOT NULL CHECK (priorite IN ('CRITIQUE','HAUTE','MOYENNE','BASSE')),
    statut         VARCHAR(20) NOT NULL DEFAULT 'OUVERT'
                   CHECK (statut IN ('OUVERT','EN_COURS','RESOLU','CLOTURE')),
    datecreation   TIMESTAMP NOT NULL DEFAULT now(),
    datelimite     TIMESTAMP,                    -- fin du délai d'intervention (SLA)
    dateresolution TIMESTAMP,
    equipement_id  BIGINT NOT NULL REFERENCES equipement(id),
    demandeur_id   BIGINT NOT NULL REFERENCES utilisateur(id),
    technicien_id  BIGINT REFERENCES utilisateur(id)
);

CREATE TABLE intervention (
    id            BIGSERIAL PRIMARY KEY,
    datedebut     TIMESTAMP NOT NULL,
    datefin       TIMESTAMP,
    rapport       TEXT,
    ticket_id     BIGINT NOT NULL REFERENCES ticket(id),
    technicien_id BIGINT NOT NULL REFERENCES utilisateur(id)
);

CREATE TABLE commentaire (
    id           BIGSERIAL PRIMARY KEY,
    contenu      TEXT NOT NULL,
    datecreation TIMESTAMP NOT NULL DEFAULT now(),
    ticket_id    BIGINT NOT NULL REFERENCES ticket(id),
    auteur_id    BIGINT NOT NULL REFERENCES utilisateur(id)
);

CREATE INDEX idx_ticket_equipement ON ticket(equipement_id);
CREATE INDEX idx_ticket_statut     ON ticket(statut);
CREATE INDEX idx_ticket_demandeur  ON ticket(demandeur_id);
CREATE INDEX idx_ticket_technicien ON ticket(technicien_id);
CREATE TABLE invitation_admin (
    id BIGSERIAL PRIMARY KEY,

    utilisateur_id BIGINT NOT NULL
        REFERENCES utilisateur(id) ON DELETE CASCADE,

    token_hash VARCHAR(64) NOT NULL UNIQUE,

    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    date_expiration TIMESTAMP NOT NULL,

    date_utilisation TIMESTAMP
);