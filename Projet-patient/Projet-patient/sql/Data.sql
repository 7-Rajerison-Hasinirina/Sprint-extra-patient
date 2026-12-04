USE patient;

INSERT INTO role (id, libelle)
VALUES
    (1, 'patient'),
    (2, 'medecin');

INSERT INTO user (id, nom, date_naissance, adresse, cin, telephone, mdp)
VALUES
    (1, 'patient1', '1990-01-01', 'Antananarivo', '123456789', '0341234567', 'patient'),
    (2, 'medecin', '1980-01-01', 'Antananarivo', '987654321', '0347654321', 'medecin'),
    (3, 'patient2', '2000-01-01', 'Antananarivo', '456789123', '0344567891', 'patient'),
    (4, 'patient3', '2001-01-01', 'Antananarivo', '789123456', '0347891234', 'patient');

INSERT INTO user_role (id, id_user, id_role)
VALUES
    (1, 1, 1),
    (2, 2, 2),
    (3, 3, 1),
    (4, 4, 1);


INSERT INTO user_role ( id_user, id_role)
VALUES
    ( 8, 1);