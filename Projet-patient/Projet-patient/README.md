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
`987654321 / medecin` ouvre la liste des patients. Les fiches incluent le QR code
généré dans `generated-cdn/patient`.

L’API `GET /api/patients` reste publique pour que `PatientQrCodeGenerator` puisse
continuer à récupérer la liste des patients sans session. Le répertoire utilisé
pour servir les QR codes peut être défini avec `PATIENT_CDN_ROOT`.

Pour une base existante, exécuter `sql/Migration-authentification.sql` puis définir
un mot de passe pour les autres comptes avant leur connexion.
