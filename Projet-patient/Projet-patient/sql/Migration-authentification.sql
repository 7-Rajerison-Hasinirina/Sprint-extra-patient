USE patient;

ALTER TABLE user ADD COLUMN IF NOT EXISTS mdp VARCHAR(50) NULL;

UPDATE user SET mdp = 'patient' WHERE cin = '123456789' AND mdp IS NULL;
UPDATE user SET mdp = 'medecin' WHERE cin = '987654321' AND mdp IS NULL;
