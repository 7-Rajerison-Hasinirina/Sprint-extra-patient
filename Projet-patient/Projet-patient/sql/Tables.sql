CREATE DATABASE patient;
USE patient;

CREATE TABLE IF NOT EXISTS user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    date_naissance DATE NOT NULL,
    adresse VARCHAR(255) NOT NULL,
    cin VARCHAR(50) NOT NULL UNIQUE,
    telephone VARCHAR(20) NOT NULL,
    mdp VARCHAR(50) NOT NULL
);

CREATE TABLE role (
    id INT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(50) NOT NULL
);

CREATE TABLE user_role (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    id_role INT NOT NULL,
    FOREIGN KEY (id_user) REFERENCES user(id),
    FOREIGN KEY (id_role) REFERENCES role(id)
);

CREATE TABLE medecin_patient (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_medecin INT NOT NULL,
    id_patient INT NOT NULL,
    date_association DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_medecin_patient_patient (id_patient),
    CONSTRAINT uq_medecin_patient UNIQUE (id_medecin, id_patient),
    CONSTRAINT fk_medecin_patient_medecin FOREIGN KEY (id_medecin) REFERENCES user(id),
    CONSTRAINT fk_medecin_patient_patient FOREIGN KEY (id_patient) REFERENCES user(id)
);

CREATE TABLE consultation (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_medecin INT NOT NULL,
    id_patient INT NOT NULL,
    date_consultation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tension VARCHAR(30) NOT NULL,
    poids DECIMAL(5, 2) NOT NULL,
    temperature DECIMAL(4, 1) NOT NULL,
    bpm INT NOT NULL,
    CONSTRAINT fk_consultation_medecin FOREIGN KEY (id_medecin) REFERENCES user(id),
    CONSTRAINT fk_consultation_patient FOREIGN KEY (id_patient) REFERENCES user(id),
    INDEX idx_consultation_patient_date (id_patient, date_consultation)
);

CREATE TABLE ordonnance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_consultation INT NOT NULL UNIQUE,
    date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ordonnance_consultation FOREIGN KEY (id_consultation) REFERENCES consultation(id)
);

CREATE TABLE medicament (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE ordonnance_medicament (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_ordonnance INT NOT NULL,
    id_medicament INT NOT NULL,
    matin DECIMAL(5, 2) NOT NULL DEFAULT 0,
    midi DECIMAL(5, 2) NOT NULL DEFAULT 0,
    soir DECIMAL(5, 2) NOT NULL DEFAULT 0,
    duree_jours SMALLINT UNSIGNED NOT NULL,
    CONSTRAINT fk_ordonnance_medicament_ordonnance FOREIGN KEY (id_ordonnance) REFERENCES ordonnance(id),
    CONSTRAINT fk_ordonnance_medicament_medicament FOREIGN KEY (id_medicament) REFERENCES medicament(id)
);
