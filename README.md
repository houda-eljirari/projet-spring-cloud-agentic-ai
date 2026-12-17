# E-Bank : demande de crédit sécurisée (Angular et Telegram via MCP)

Projet de groupe, Pr. Mohamed YOUSSFI. Un client dépose une demande de crédit depuis Angular ou depuis un chatbot Telegram. Un conseiller l'accepte ou la refuse avec un motif. Le client est notifié via Kafka.

**Extension choisie :** suivi des demandes via Telegram (`/statut`, outil MCP `list_my_requests`).

## Architecture

```mermaid
flowchart LR
    C([Client]) --> A[Angular 4200]
    V([Conseiller]) --> A
    C --> T[Telegram]
    A -- "connexion OpenID Connect (PKCE)" --> K[Keycloak 8180]
    A -- "REST + token JWT" --> G[API Gateway 8080]
    T --> B[Chatbot 8083]
    B -- "client credentials" --> K
    B -- "outils MCP + token CHATBOT" --> CR[credit-service 8084]
    G --> CR
    G --> N[notification-service 8085]
    G --> CU[customer-service 8081]
    G --> EB[ebank-service 8082]
    EB -- Feign --> CU
    CR --> DB1[(PostgreSQL 5434)]
    CR -- "credit.created / credit.decided, clé = référence" --> KF[[Kafka 9092]]
    KF -- "credit.decided" --> N
    N --> DB2[(PostgreSQL 5435)]
    B --> O[Ollama 11434]
```

Tous les services Spring s'enregistrent dans Eureka (`discovery-service`, port 8761). Chaque API vérifie le token Keycloak et applique les rôles côté serveur.

### Les deux parcours de dépôt

- **Angular :** le client se connecte, saisit le montant et la durée, confirme et reçoit la référence.
- **Telegram :** le client génère un code dans Angular, l'envoie avec `/lier CODE`, puis utilise `/credit`. Le dialogue est géré en Java et l'outil MCP n'est appelé qu'après un `OUI`.

Les deux canaux passent par la même validation (`CreditService`). L'identité vient du token Keycloak ou de la liaison enregistrée, jamais du message saisi.

## Prérequis

Java 17, Node.js avec npm, Docker Desktop, Ollama avec le modèle `llama3.2:3b`, un bot Telegram créé avec `@BotFather`.

## Lancement (PowerShell)

1. Conteneurs, depuis la racine :

```powershell
docker compose up -d keycloak postgres-credit postgres-notification kafka
ollama pull llama3.2:3b
```

2. Services, un terminal chacun, dans cet ordre : `discovery-service`, `customer-service`, `ebank-service`, `gateway-service`, `credit-service`, `notification-service`.

```powershell
cd <dossier-du-service>
.\mvnw.cmd spring-boot:run
```

3. Chatbot (le token n'est jamais écrit dans un fichier) :

```powershell
cd ebank-chatbot-service
$env:TELEGRAM_BOT_TOKEN="<token>"
$env:TELEGRAM_BOT_NAME="<nom_du_bot>"
.\mvnw.cmd spring-boot:run
```

4. Angular :

```powershell
cd angular-frontend
npm install
npm start
```

## Configuration Kafka

| Élément | Valeur |
| --- | --- |
| Image | `apache/kafka:3.9.1` (conteneur `ebank-kafka`) |
| Serveur | `localhost:9092` |
| Topics | `credit.created`, `credit.decided` (créés automatiquement) |
| Clé | référence de la demande |
| Groupe consommateur | `notification-service`, `auto-offset-reset=earliest` |
| Anti-doublon | `eventId` unique en base |

Les événements sont publiés après le commit en base.

## Comptes de démonstration (données fictives)

| Utilisateur | Mot de passe | Rôle |
| --- | --- | --- |
| `client1` | `1234` | CLIENT |
| `client2` | `1234` | CLIENT |
| `conseiller` | `1234` | CONSEILLER |

Console Keycloak : `http://localhost:8180` (`admin` / `admin`). Le secret du client `ebank-chatbot` défini dans le realm est réservé à la démonstration.

## Scénario de démonstration

| # | Action | Résultat attendu |
| --- | --- | --- |
| 1 | `client1` dépose une demande dans Angular | Référence, statut `EN_ATTENTE` |
| 2 | `client1` lie Telegram, puis dépose avec `/credit` et `OUI` | Seconde référence, canal `TELEGRAM` |
| 3 | `/credit` puis `/annuler` avant confirmation | Aucune demande créée |
| 4 | `powershell -ExecutionPolicy Bypass -File .\test-etape3.ps1` | 201, 403, 403, 403, 200, 409, 200 |
| 5 | Arrêter `notification-service` | Le consommateur est indisponible |
| 6 | `conseiller` traite la demande Telegram avec un motif | Tableau de bord et statut mis à jour |
| 7 | Redémarrer `notification-service` | `client1` reçoit la notification |
| 8 | Rejouer les événements (commande ci-dessous) | `Doublon ignore`, aucun doublon |
| 9 | Envoyer `/statut` au bot (extension) | Liste des demandes du client avec leur statut |

```powershell
docker exec ebank-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group notification-service --topic credit.decided --reset-offsets --to-earliest --execute
```

### Captures d'écran

### Dépôt depuis Angular
![Dépôt Angular](./Capture/01-depot-angular.png)

### Dépôt depuis Telegram et annulation
![Dépôt Telegram](./Capture/02-depot-telegram.png)
![Annulation](./Capture/03-annulation.png)

### Espace conseiller et notification
![Tableau de bord](./Capture/04-tableau-conseiller.png)
![Notification](./Capture/05-notification.png)

### Sécurité et anti-doublon
![Accès refusé au client](./Capture/06-securite.png)
![Doublon ignoré](./Capture/07-doublon.png)

## Limites connues

- Si Kafka est indisponible au moment de l'enregistrement, la demande est conservée mais l'événement est perdu (piste : Transactional Outbox).
- La saisie Telegram en cours est gardée en mémoire : un redémarrage du chatbot l'abandonne, sans créer de demande.
- `customer-service` et `ebank-service` utilisent H2 en mémoire.
- Les mots de passe et secrets fournis ne conviennent pas à une mise en production.