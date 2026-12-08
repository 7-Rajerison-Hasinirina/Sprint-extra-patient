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
`PATIENT_CDN_PUBLISH_ROOT`. Le QR code contient l'identifiant du patient.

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
Le consommateur confirme un message uniquement après avoir généré (si nécessaire)
le QR code et l'avoir copié dans les deux répertoires ; les messages qui échouent
sont envoyés vers la queue durable
`patient.qr-code.dead-letter`.

Pour une base existante, exécuter `sql/Migration-authentification.sql` puis définir
un mot de passe pour les autres comptes avant leur connexion.
