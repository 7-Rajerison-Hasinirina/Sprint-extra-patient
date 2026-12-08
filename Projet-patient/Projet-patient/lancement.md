# Lancement de l'application et du message broker

Ouvrir trois terminaux. Dans chacun, commencer par se placer dans le dossier du
projet :

```bash
cd /home/hasina/Musique/Sprint-extra-patient/Projet-patient/Projet-patient
```

Avant le lancement, vérifier que MariaDB est démarré et que la base `patient`
est accessible. Si nécessaire, démarrer également le service MariaDB utilisé
par votre installation XAMPP.

## Terminal 1 — Démarrer RabbitMQ

```bash
docker compose up -d --wait rabbitmq
docker compose ps
```

Attendre que RabbitMQ affiche l'état `healthy`. Le broker écoute sur le port
`5672`. Son interface de gestion est disponible à
[http://localhost:15672](http://localhost:15672) (identifiants de développement
par défaut : `patient` / `patient`).

## Terminal 2 — Démarrer le consommateur de QR codes

```bash
./run-qr-consumer.sh
```

Garder ce terminal ouvert. Le consommateur doit afficher qu'il attend les
messages dans la file `patient.qr-code`. Après une modification du code du
consommateur, arrêter l'ancien processus avec `Ctrl+C` et relancer cette commande
pour charger la nouvelle version.

## Terminal 3 — Démarrer l'application

```bash
./run.sh
```

Garder ce terminal ouvert. L'application démarre sur
[http://localhost:8080](http://localhost:8080). Au démarrage, elle publie dans
RabbitMQ les identifiants des patients existants dont le QR code manque.

## Vérifier la génération

Ajouter un patient avec le rôle `patient`, ou attendre que le consommateur traite
les anciens patients. L'application publie l'identifiant du nouveau patient et
le consommateur génère le QR code s'il n'existe pas déjà. Il le crée dans
`generated-cdn` puis le copie automatiquement vers `/usr/local/cdn/patient`
avant de confirmer le message à RabbitMQ :

```text
generated-cdn/patient/<id>/QR-code/<id>-qr-code.jpeg
/usr/local/cdn/patient/<id>/QR-code/<id>-qr-code.jpeg
```

Les dossiers peuvent être configurés avec `PATIENT_CDN_ROOT` (sortie
`generated-cdn`) et `PATIENT_CDN_PUBLISH_ROOT` (sortie `/usr/local/cdn/patient`),
à définir avant de démarrer l'application et le consommateur.

## Synchronisation manuelle (rattrapage exceptionnel uniquement)

La copie est automatique pour les nouveaux patients : aucune commande de
synchronisation n'est à lancer après une insertion. Cette commande est seulement
utile pour rattraper manuellement des fichiers déjà générés avant le démarrage du
consommateur mis à jour :

```bash
./qr-code-sync.sh
```

Cette commande copie les QR codes de `generated-cdn/patient/` vers
`/usr/local/cdn/patient/`. Si le système refuse l'accès à ce répertoire, corriger
ses permissions ou exécuter la synchronisation avec les droits nécessaires.

## Arrêt

Arrêter l'application et le consommateur avec `Ctrl+C` dans leurs terminaux.
Pour arrêter RabbitMQ :

```bash
docker compose down
```

## OK MESAAGE BROKER fer