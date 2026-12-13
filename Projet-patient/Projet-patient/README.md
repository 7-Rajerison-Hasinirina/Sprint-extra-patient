# Patient

Projet Spring Boot Maven pour la gestion de patients.

## Technologies

- Java 17
- Spring Boot 4.2
- Spring Web MVC
- Spring Data JPA
- Bean Validation
- MariaDB
- Lombok

## Structure prévue

- `entity` : entités JPA
- `repository` : accès aux données
- `service` : logique métier
- `controller` : API REST

## Base de données

La base MariaDB utilisée est `patient`.

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/patient
spring.datasource.username=root
spring.datasource.password=
```

Les paramètres peuvent être remplacés avec les variables d’environnement `DB_URL`, `DB_USERNAME` et `DB_PASSWORD`.

## Démarrage

```bash
./mvnw spring-boot:run
```

Le serveur démarre par défaut sur `http://localhost:8080`.

## Connexion

Ouvrir `http://localhost:8080/login` et se connecter avec le CIN et le mot de passe.
Dans les données d’exemple, `123456789 / patient` ouvre la fiche du patient et
`987654321 / medecin` ouvre la liste des patients. Les QR codes sont générés de façon asynchrone par un consommateur RabbitMQ séparé.
Après l'enregistrement du patient, l'application publie son identifiant dans la
queue durable `patient.qr-code`. Le consommateur crée le QR code dans
`generated-cdn/patient/{id}/QR-code/{id}-qr-code.jpeg`, puis le copie vers
`/usr/local/cdn/patient/{id}/QR-code/{id}-qr-code.jpeg` avant de confirmer le
message. Les répertoires peuvent être remplacés avec `PATIENT_CDN_ROOT` et
`PATIENT_CDN_PUBLISH_ROOT`. Le QR code ouvre la page PHP
`/patient/fiche-patient.php?id={id}` ; le patient doit saisir son CIN et son mot
de passe pour consulter sa fiche.

Au démarrage de l'application, les patients déjà présents en base sont réconciliés :
chaque patient sans QR code dans l'un des deux répertoires est publié dans RabbitMQ.
Les QR codes déjà présents ne sont pas réécrits. Lorsqu'un utilisateur ayant le rôle
`patient` est créé depuis l'écran utilisateur, son identifiant est également publié
immédiatement.

### Génération asynchrone des QR codes

Démarrer RabbitMQ avec Docker Compose :

```bash
docker compose up -d --wait rabbitmq
```

L'interface de gestion est disponible sur `http://localhost:15672` (identifiants
locaux par défaut : `patient` / `patient`). Ces identifiants sont destinés au
développement ; les remplacer avec `RABBITMQ_USER` et `RABBITMQ_PASS` avant tout
déploiement partagé.

Dans un terminal, démarrer le consommateur :

```bash
./run-qr-consumer.sh
```

Dans un autre terminal, démarrer l'application :

```bash
./run.sh
```

Les processus utilisent `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER`,
`RABBITMQ_PASS`, `PATIENT_QR_QUEUE` et `PATIENT_QR_DLQ` pour se connecter au broker.
La destination des nouveaux QR codes se configure avec `PATIENT_URL`. Par défaut,
elle est `http://localhost/patient/fiche-patient.php`. Pour un téléphone sur le
réseau local, remplacer `localhost` par l'adresse IP de l'ordinateur XAMPP.
Le consommateur confirme un message uniquement après avoir généré (si nécessaire)
le QR code et l'avoir copié dans les deux répertoires ; les messages qui échouent
sont envoyés vers la queue durable
`patient.qr-code.dead-letter`.

Pour une base existante, exécuter `sql/Migration-authentification.sql` puis définir
un mot de passe pour les autres comptes avant leur connexion.

### Consultations et ordonnances

Un médecin connecté peut ouvrir la fiche d'un patient depuis la liste puis cliquer
sur **Nouvelle consultation**. Le formulaire enregistre les mesures (tension,
poids, température et BPM) ainsi qu'une ordonnance contenant plusieurs
médicaments du catalogue, avec les prises du matin, du midi et du soir et la
durée de chaque traitement. Chaque consultation est liée au médecin qui l'a
créée et au patient.

Le patient peut être choisi dans la liste ou recherché par son identifiant au
format `PAT:1`. Les médicaments existants sont disponibles dans une liste
déroulante et peuvent aussi être recherchés par identifiant (`MED:1`). Le bouton
**Ajouter un médicament au catalogue** permet d'enregistrer un nouveau nom; son
identifiant est ensuite disponible pour les ordonnances. Une ordonnance peut
recevoir autant de lignes que nécessaire.

La fiche patient affiche le QR code, les médecins associés et l'historique des
consultations avec les mesures et les médicaments prescrits. Un médecin est
associé à un patient dès sa première consultation ; l'association est conservée
pour ses consultations suivantes.

Les tables `medecin_patient`, `consultation`, `ordonnance`, `medicament` et
`ordonnance_medicament` sont créées par JPA au démarrage. Pour les créer
manuellement ou préparer une base existante, exécuter :

```bash
mariadb -u root -p patient < sql/Migration-consultations-ordonnances.sql
```

Le formulaire vérifie les valeurs obligatoires, les doses non négatives et une
durée de traitement de 1 à 365 jours. Les données médicales sont conservées dans
la base afin de préserver l'historique des consultations et des ordonnances.

### Page PHP pour le scan du QR code

Copier `htdocs/patient/` dans le dossier `htdocs` de XAMPP et démarrer Apache et
MariaDB. La page `fiche-patient.php` se connecte directement à la base `patient`
avec PDO, exige le CIN et le mot de passe du patient correspondant au QR code,
puis affiche les informations personnelles, le QR code, les médecins associés,
les consultations et leurs ordonnances. Les valeurs de connexion MySQL peuvent
être configurées avec `PATIENT_DB_HOST`, `PATIENT_DB_PORT`, `PATIENT_DB_NAME`,
`PATIENT_DB_USER` et `PATIENT_DB_PASSWORD` dans l'environnement Apache ou dans
`fiche-patient.php`.

Les QR codes déjà créés pointent encore vers l'ancienne URL. Après avoir copié la
page dans XAMPP, les régénérer et les republier vers le CDN avec une commande
comme celle-ci (remplacer l'adresse IP) :

```bash
PATIENT_URL=http://192.168.1.20/patient/fiche-patient.php \
PATIENT_QR_FORCE_REGENERATE=true ./generate-patient-qrcodes.sh
```

Sans `PATIENT_QR_FORCE_REGENERATE=true`, les QR codes existants ne sont pas
remplacés. L'application Spring doit rester accessible sur le port 8080 pour
servir les images QR dans la page PHP ; si son adresse diffère de l'hôte de la
page, configurer `PATIENT_JAVA_BASE_URL` dans l'environnement Apache.
