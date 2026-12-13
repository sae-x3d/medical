CREATE TABLE IF NOT EXISTS utilisateur (
    id BIGSERIAL PRIMARY KEY,
    login TEXT NOT NULL UNIQUE,
    mot_de_passe TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('MEDECIN', 'PATIENT')),
    nom TEXT
);

CREATE TABLE IF NOT EXISTS patient (
    id_patient TEXT PRIMARY KEY,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    date_naissance TEXT,
    sexe TEXT CHECK (sexe IN ('M', 'F')),
    adresse TEXT,
    etat_civil TEXT,
    cree_le TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS compteur (
    nom TEXT PRIMARY KEY,
    valeur INTEGER NOT NULL
);

INSERT INTO compteur (nom, valeur) VALUES ('patient', 0)
ON CONFLICT (nom) DO NOTHING;

-- Comptes de demonstration (mots de passe hashes en PBKDF2).
-- medecin1 / medecin123
-- patient1 / patient123
INSERT INTO utilisateur (login, mot_de_passe, role, nom) VALUES
    ('medecin1',
     '120000:PzTIiu6FmT2uB0J126MBxw==:ts13dizq47UlR7FkS3a6TKIq+9qYKXcO5okrcG3VxHM=',
     'MEDECIN', 'Docteur Rakoto'),
    ('patient1',
     '120000:FK7podMdgGCJ+uWthrrKtg==:bZsr58wDK3zU9PLGzLklIjXP+Q+ZIGee6jf7O7oeb68=',
     'PATIENT', 'Patient Rasoa')
ON CONFLICT (login) DO NOTHING;
