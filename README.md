# order-management-microservices

**Order Management : plateforme de gestion de commandes en micro-services (CQRS, Event Sourcing, Axon, Kafka)**

*Projet réalisé dans le cadre de l'examen de Systèmes Distribués, ENSET*

**Nom** EL BARNAOUI · **Prénom** maroua · **Filières de l'énoncé** GLSID / II-BDCC · **Enseignant** Pr M. Youssfi · **Date** 4 décembre 2026

## Sommaire

- [Couverture des 11 questions](#couverture-des-11-questions)
- [Prérequis et versions](#prérequis-et-versions)
- [Structure du dépôt](#structure-du-dépôt)
- [Q1 — Architecture technique](#q1--architecture-technique)
- [Q2 — Diagrammes de classes](#q2--diagrammes-de-classes)
- [Q3 — Axon Server, Kafka et MySQL](#q3--axon-server-kafka-et-mysql)
- [Q4 — Customer-Service](#q4--customer-service)
- [Q5 — Inventory-Service](#q5--inventory-service)
- [Q6 — Order-Service](#q6--order-service)
- [Q7 — Config, Eureka et Gateway](#q7--config-eureka-et-gateway)
- [Q8 — Real-Time Data Analytics](#q8--real-time-data-analytics)
- [Q9 — Frontend Angular](#q9--frontend-angular)
- [Q10 — Sécurité OAuth2 et OIDC](#q10--sécurité-oauth2-et-oidc)
- [Q11 — Déploiement Docker](#q11--déploiement-docker)

## Couverture des 11 questions

| Question | État | Réalisation |
| --- | --- | --- |
| Q1 — Architecture technique | Fait | Topologie, ports, choix CQRS et Event Sourcing, socle Maven |
| Q2 — Diagrammes de classes | Fait | Modèle métier, agrégats et messages, séquence de création |
| Q3 — Axon Server, Kafka et MySQL | Fait | Compose partiel, contrôle gRPC Axon, aller-retour Kafka et isolation MySQL |
| Q4 — Customer-Service | Fait | Deux JAR, API REST, cinq tests d'agrégat et replay MySQL vérifié |
| Q5 — Inventory-Service | Fait | Catégories et produits en CQRS, contrôle des stocks, 16 tests d'agrégats et API vérifiée |
| Q6 — Order-Service | Fait | Création et cycle de vie, requêtes Axon, projection des lignes et 14 tests d'agrégat |
| Q7 — Config, Eureka et Gateway | Fait | Configuration native des neuf applications, huit clients Eureka, six routes et parcours HTTP vérifiés |
| Q8 — Real-Time Data Analytics | Fait | Fenêtres Kafka Streams de 5 s, flux SSE, historique REST et reprise de publication vérifiés |
| Q9 — Frontend Angular | Fait | Parcours Keycloak, écrans métier et tableau de bord SSE testés en navigateur avec les deux rôles |
| Q10 — Sécurité OAuth2 / OIDC | Fait | Realm Keycloak, connexion PKCE, contrôle des rôles et validation JWT locale et dans un Gateway Docker |
| Q11 — Déploiement Docker | Fait | 15 conteneurs sains et parcours métier, JWT et SSE reproduits dans Docker |

## Prérequis et versions

### Environnement vérifié

| Outil ou ressource | Relevé sous PowerShell le 4 décembre 2026 |
| --- | --- |
| Système | Windows 11 x64, build 26300 |
| Java et Maven | JDK Oracle 21.0.2 · Maven 3.9.12, exécuté avec Java 21 |
| Node.js et npm | Node.js 24.15.0 · npm 11.12.1 |
| Angular CLI | 21.2.10 globalement. Le frontend utilise sa CLI locale 22.2.0 |
| Docker et Compose | Client et moteur Linux Docker 29.8.0 · Docker Compose v5.5.1. Moteur démarré et vérifié à la Q3 |
| RAM | 15,65 Gio sur l'hôte, dont 2,31 Gio libres au relevé initial. Moteur Docker à 7,58 Gio lors de la Q3 |
| Export PDF | Pandoc et LibreOffice non détectés sur le PATH ni, pour LibreOffice, à l'emplacement d'installation standard vérifié |

### Versions retenues

| Composant | Version | Compatibilité vérifiée sur les documentations et registres |
| --- | --- | --- |
| Spring Boot | 3.5.16 | Java 21 est pris en charge. [Prérequis Spring Boot](https://docs.spring.io/spring-boot/3.5/system-requirements.html) |
| Spring Cloud | 2025.0.3 (Northfields) | Ce train cible Spring Boot 3.5.x. La publication 2025.0.3 est basée sur 3.5.15. [Matrice Spring Cloud](https://spring.io/projects/spring-cloud/#overview) · [Annonce 2025.0.3](https://spring.io/blog/2026/06/11/spring-cloud-2025-0-3-aka-northfields-has-been-released/) |
| Axon Framework | 4.13.2 · BOM 4.13.3 · Connecteur Java 2026.0.0 | La série 4.13 prend en charge Spring Boot 3. Le BOM sélectionne le connecteur requis par le Framework 4.13.2. [Intégration Spring Boot d'Axon](https://docs.axoniq.io/axon-framework-reference/4.13/spring-boot-integration/) · [BOM Axon](https://central.sonatype.com/artifact/org.axonframework/axon-bom/4.13.3) |
| Axon Server | `axoniq/axonserver:2025.2.14` | Série LTS. Instance autonome en développement. [Versions Axon Server](https://docs.axoniq.io/axon-server-reference/v2025.2/release-notes/) |
| Kafka Broker et Streams | `apache/kafka:4.2.2` · Streams 3.9.2 | Le broker 4.2 fonctionne en KRaft. Spring Boot 3.5.16 gère les bibliothèques Kafka 3.9.2. Leurs versions d'API sont négociées avec le broker. [Apache Kafka](https://kafka.apache.org/42/getting-started/upgrade/) · [Dépendances Spring Boot](https://docs.spring.io/spring-boot/3.5/appendix/dependency-versions/coordinates.html) |
| MySQL | `mysql:8.4.13` · Connector/J 9.7.0 | Serveur 8.4 LTS. Le pilote géré par Spring Boot prend en charge MySQL 8.0 et supérieur. [Notes MySQL 8.4](https://dev.mysql.com/doc/relnotes/mysql/8.4/en/) · [Connector/J](https://dev.mysql.com/doc/relnotes/connector-j/en/news-9-7-0.html) |
| Keycloak | `quay.io/keycloak/keycloak:26.8.2` | Import automatique du realm `order-realm` à la Q10. [Conteneur Keycloak](https://www.keycloak.org/server/containers) · [Publication](https://www.keycloak.org/2026/11/keycloak-2682-released) |
| Angular et intégration Keycloak | Angular 22.2.0 · `keycloak-angular` 22.0.0 · `keycloak-js` 26.2.5 | Angular 22 accepte Node.js 24 à partir de 24.15.0. `keycloak-angular` 22 cible Angular 22 et accepte `keycloak-js` 26. [Matrice Angular](https://angular.dev/reference/versions) · [Matrice Keycloak Angular](https://github.com/mauriciovigolo/keycloak-angular#versions) · [Adaptateur JavaScript](https://www.keycloak.org/downloads) |
| Graphique Analytics | Chart.js 4.5.1 | Chargé avec la route Analytics. [Intégration Chart.js](https://www.chartjs.org/docs/latest/getting-started/integration.html) |
| Springdoc OpenAPI | 2.10.1 | Swagger UI pour les services Spring MVC sous Spring Boot 3.5. [Matrice Springdoc](https://springdoc.org/v2/) |

Les tags des images ont été vérifiés dans Docker Hub et Quay. Le Compose utilise les images épinglées d'Axon Server, Kafka, MySQL et Keycloak.

## Structure du dépôt

Le répertoire de travail est la racine du monorepo. Le POM parent fixe Java et importe les BOM Spring Cloud et Axon. Il déclare au fur et à mesure les modules qui compilent sous Maven. Le package racine est `ma.enset.ordermanagement`.

| Répertoire ou fichier | Rôle |
| --- | --- |
| `pom.xml` | Parent Maven `order-management-microservices` |
| `common-api/` | Contrats partagés des clients, du catalogue et des commandes |
| `security-support/` | Conversion des rôles du JWT et règles HTTP communes aux API servlet |
| `docs/img/` | Rendus des diagrammes et captures d'exécution |
| `docker-compose.yml`, `.env.example`, `infra/mysql/init/` | Orchestration locale et initialisation des schémas |
| `infra/keycloak/` | Realm OIDC de développement et comptes de démonstration |
| `customer-command/`, `customer-query/` | Deux applications Spring Boot autonomes pour l'écriture et la lecture des clients |
| `inventory-command/`, `inventory-query/` | Deux applications Spring Boot autonomes pour l'écriture et la lecture du catalogue |
| `order-command/`, `order-query/` | Deux applications Spring Boot autonomes pour l'écriture et la lecture des commandes |
| `config-service/`, `discovery-service/`, `gateway-service/` | Configuration native, découverte Eureka et routage HTTP |
| `config-repo/` | Configuration Spring commune et fichiers propres à chaque application |
| `analytics-service/`, `scripts/New-AnalyticsOrders.ps1` | Agrégation par fenêtres, API REST et SSE, générateur de commandes de démonstration |
| `frontend/` | Application Angular, écrans métier, accès Keycloak et tableau de bord Analytics |

## Q1 — Architecture technique

Le diagramme présente l'architecture cible. Dans chaque domaine, deux applications Spring Boot peuvent démarrer, évoluer et se déployer indépendamment. Une application Command reçoit les écritures REST, envoie les commandes via Axon et exécute les règles de ses agrégats. La suite d'événements JSON sérialisés avec Jackson, conservée dans Axon Server, est la source de vérité. Les agrégats la rejouent pour rétablir leur état après un redémarrage. Les applications Command n'ont aucune connexion MySQL.

Chaque application Query consomme les événements Axon, tient à jour sa projection et répond à deux types de lecture. Le Gateway expose les lectures REST au frontend. Les requêtes distribuées Axon permettent à `order-command` de vérifier un client auprès de `customer-query` et de récupérer les données d'un produit auprès d'`inventory-query`. Chaque projection dispose de son propre schéma dans la même instance MySQL. La lecture est cohérente à terme et peut refléter une écriture avec un léger décalage.

Kafka porte le flux analytique. Après projection, un composant d'`order-query` publie un message JSON contenant l'identifiant, la date et le montant total de chaque commande créée. `analytics-service` agrège le flux en fenêtres fixes de cinq secondes, conserve les résultats dans un state store et les écrit dans un topic de sortie. Le frontend obtient les dernières fenêtres en REST et suit les mises à jour en SSE via le Gateway.

Keycloak assure l'authentification OIDC du navigateur avec PKCE. Le Gateway transmet le JWT aux services exposés, qui vérifient aussi sa validité. Le Config Service démarre en profil `native` sur les fichiers versionnés du monorepo. Les applications Spring chargent leur configuration par une URL d'amorçage connue. Le Config Service s'enregistre dans Eureka une fois celui-ci disponible. Eureka héberge le registre, et le Gateway résout les routes `lb://` à partir de ce registre.

![Architecture technique du système CQRS et Event Sourcing](docs/img/q1-architecture.png)

<details>
<summary>Source Mermaid de l'architecture</summary>

```mermaid
flowchart TB
    UI["Angular · 4200"]
    KC["Keycloak · 8180"]
    GW["Gateway · 8080"]
    CONFIG["Config Service · 8888<br/>Profil native"]
    EUREKA["Eureka · 8761"]
    UI <-->|"OIDC + PKCE"| KC
    UI <-->|"REST + JWT · flux SSE"| GW
    GW -.->|"Clés publiques JWKS"| KC

    subgraph WRITE["Écriture · applications Command"]
        CC["customer-command<br/>8081"]
        IC["inventory-command<br/>8083"]
        OC["order-command<br/>8085"]
    end

    AXON["Axon Server · 8024 / 8124<br/>Event Store JSON + routage gRPC"]

    subgraph READ["Lecture · applications Query"]
        CQ["customer-query<br/>8082"]
        IQ["inventory-query<br/>8084"]
        OQ["order-query<br/>8086"]
    end

    subgraph MYSQL["MySQL · 3306"]
        CDB[("customer_db")]
        IDB[("inventory_db")]
        ODB[("order_db")]
    end

    subgraph KAFKA["Kafka KRaft · 9092"]
        CREATED[("orders.created")]
        WINDOWS[("orders.analytics.windows")]
    end

    ANALYTICS["analytics-service<br/>8087 · Kafka Streams<br/>Fenêtres de 5 s"]

    GW -->|"REST /api/command/… · lb://"| WRITE
    GW -->|"REST /api/query/… · lb://"| READ
    GW <-->|"REST / SSE · lb://"| ANALYTICS

    CC <-->|"Commandes et événements"| AXON
    IC <-->|"Commandes et événements"| AXON
    OC <-->|"Commandes, événements et requêtes client / produits"| AXON
    AXON <-->|"Événements et requêtes client"| CQ
    AXON <-->|"Événements et requêtes catalogue"| IQ
    AXON <-->|"Événements et requêtes commande"| OQ

    CQ <-->|JPA| CDB
    IQ <-->|JPA| IDB
    OQ <-->|JPA| ODB
    OQ -->|"Publication JSON"| CREATED
    CREATED -->|"Consommation"| ANALYTICS
    ANALYTICS -->|"Publication des fenêtres"| WINDOWS

    GW -.->|"Découverte"| EUREKA
    CONFIG -.->|"Enregistrement"| EUREKA
    EUREKA -.->|"Chargement de la configuration"| CONFIG
    GW -.->|"Chargement de la configuration"| CONFIG

    classDef entry fill:#dcecff,color:#12345a,stroke:#5179a8
    classDef infra fill:#e4f2e9,color:#183a2a,stroke:#4a8064
    classDef stream fill:#fff0d8,color:#583b18,stroke:#ad7b39
    class UI,KC,GW entry
    class AXON,CONFIG,EUREKA,CDB,IDB,ODB infra
    class CREATED,WINDOWS,ANALYTICS stream
```

</details>

Les six applications métier et `analytics-service` chargent aussi leur configuration depuis Config Service et s'enregistrent dans Eureka. Les Resource Servers récupèrent les clés de signature Keycloak via JWKS. Les flèches correspondantes sont représentées pour le Gateway afin de garder le schéma lisible.

### Ports locaux

Tous les ports TCP listés ci-dessous étaient disponibles au moment du contrôle du 4 décembre 2026.

| Composant | Port | Composant | Port |
| --- | ---: | --- | ---: |
| Gateway | 8080 | Customer Command | 8081 |
| Customer Query | 8082 | Inventory Command | 8083 |
| Inventory Query | 8084 | Order Command | 8085 |
| Order Query | 8086 | Analytics | 8087 |
| Angular | 4200 | Keycloak | 8180 |
| Config Service | 8888 | Eureka | 8761 |
| Axon Server UI | 8024 | Axon Server gRPC | 8124 |
| Kafka | 9092 | MySQL | 3306 |

### Validation du socle Maven

Depuis la racine du projet, la commande PowerShell suivante a terminé avec `BUILD SUCCESS`. Le réacteur a compilé les deux contrats Java 21 et empaqueté le JAR `common-api-0.1.0-SNAPSHOT.jar`.

```powershell
mvn -B -ntp clean verify
```

Un programme de contrôle exécuté avec ce JAR a chargé les quatre états produit et les six statuts de commande attendus. `jdeps -s` a confirmé que le JAR dépend uniquement de `java.base`. Le build n'exécute pas encore de tests d'agrégats. Ces tests accompagneront les services métier.

## Q2 — Diagrammes de classes

### Modèle métier global

Le modèle utilise des identifiants UUID. Les montants et les remises utilisent `BigDecimal`. La remise est un pourcentage de 0 à 100 et le calcul du total l'applique comme fraction sur chaque ligne. La date de commande est un instant UTC. La date de livraison est une date civile facultative. Les relations entre domaines sont matérialisées par des identifiants dans `order_db`. Les associations JPA directes relient une ligne à sa commande et un produit à sa catégorie, au sein de leurs schémas respectifs.

![Diagramme de classes global et cardinalités](docs/img/q2-classes.png)

<details>
<summary>Source Mermaid du diagramme de classes</summary>

```mermaid
classDiagram
    direction LR

    class Customer {
        +UUID id
        +String name
        +String address
        +String email
        +String phone
    }
    class Category {
        +UUID id
        +String name
        +String description
    }
    class Product {
        +UUID id
        +String name
        +BigDecimal price
        +int stockQuantity
        +ProductStatus status
    }
    class Order {
        +UUID id
        +Instant orderDate
        +LocalDate deliveryDate
        +String deliveryAddress
        +OrderStatus status
    }
    class OrderLine {
        +UUID id
        +int quantity
        +BigDecimal unitPrice
        +BigDecimal discountPercent
    }
    class ProductStatus {
        <<enumeration>>
        AVAILABLE
        OUT_OF_STOCK
        IN_PRODUCTION
        DISCONTINUED
    }
    class OrderStatus {
        <<enumeration>>
        CREATED
        ACTIVATED
        ABANDONED
        IN_PREPARATION
        SHIPPED
        DELIVERED
    }

    Product "0..*" --> "1" Category : appartient à
    Order "0..*" --> "1" Customer : concerne
    Order "1" *-- "1..*" OrderLine : contient
    OrderLine "0..*" --> "1" Product : référence
    Product ..> ProductStatus : état
    Order ..> OrderStatus : statut
```

</details>

| État produit | Libellé de l'énoncé | Statut commande | Libellé de l'énoncé |
| --- | --- | --- | --- |
| `AVAILABLE` | Disponible | `CREATED` | Créé |
| `OUT_OF_STOCK` | Rupture | `ACTIVATED` | Activée |
| `IN_PRODUCTION` | Production | `ABANDONED` | Abandonnée |
| `DISCONTINUED` | Abandon | `IN_PREPARATION` | En préparation |
| | | `SHIPPED` | Expédiée |
| | | `DELIVERED` | Livrée |

### Agrégats et messages CQRS

Les agrégats restent dans leur module Command. Les commandes, événements, requêtes, DTO et énumérations sont les seuls types partagés dans `common-api`. Ce module est une bibliothèque Java. Les messages de chaque domaine sont introduits avec le service qui les utilise. L'abandon d'une commande est une transition explicite vers `ABANDONED`.

![Agrégats, commandes et événements par service](docs/img/q2-agregats.png)

<details>
<summary>Source Mermaid des agrégats et messages</summary>

```mermaid
flowchart TB
    subgraph CUSTOMER["Customer-Service"]
        direction TB
        Ccommand["CreateCustomerCommand<br/>UpdateCustomerCommand"]
        Caggregate["Customer · agrégat"]
        Cevent["CustomerCreatedEvent<br/>CustomerUpdatedEvent"]
        Ccommand -->|traitées par| Caggregate -->|émet| Cevent
    end

    subgraph INVENTORY["Inventory-Service"]
        direction TB
        CatCommand["CreateCategoryCommand"]
        CatAggregate["Category · agrégat"]
        CatEvent["CategoryCreatedEvent"]
        Pcommand["CreateProductCommand<br/>UpdateProductCommand<br/>ChangeProductStatusCommand<br/>AdjustProductStockCommand"]
        Paggregate["Product · agrégat"]
        Pevent["ProductCreatedEvent<br/>ProductUpdatedEvent<br/>ProductStatusChangedEvent<br/>ProductStockAdjustedEvent"]
        CatCommand -->|traitée par| CatAggregate -->|émet| CatEvent
        Pcommand -->|traitées par| Paggregate -->|émet| Pevent
    end

    subgraph ORDER["Order-Service"]
        direction TB
        Ocommand["CreateOrderCommand<br/>UpdateOrderStatusCommand<br/>AbandonOrderCommand"]
        Oaggregate["Order · agrégat<br/>inclut les lignes de commande"]
        Oevent["OrderCreatedEvent<br/>OrderStatusUpdatedEvent"]
        Ocommand -->|traitées par| Oaggregate -->|émet| Oevent
    end

    classDef command fill:#dcecff,color:#12345a,stroke:#5179a8
    classDef aggregate fill:#e4f2e9,color:#183a2a,stroke:#4a8064
    classDef event fill:#fff0d8,color:#583b18,stroke:#ad7b39
    class Ccommand,CatCommand,Pcommand,Ocommand command
    class Caggregate,CatAggregate,Paggregate,Oaggregate aggregate
    class Cevent,CatEvent,Pevent,Oevent event
```

</details>

### Séquence de création d'une commande

![Séquence de création, projection et analyse d'une commande](docs/img/q2-sequence-commande.png)

<details>
<summary>Source Mermaid de la séquence de création</summary>

```mermaid
sequenceDiagram
    autonumber
    actor U as Angular
    participant G as Gateway
    participant O as order-command
    participant A as Axon Server
    participant C as customer-query
    participant I as inventory-query
    participant Q as order-query
    participant D as order_db
    participant K as Kafka
    participant S as analytics-service

    U->>G: POST /api/command/orders + JWT
    G->>O: Requête REST authentifiée
    O->>A: CommandGateway · CreateOrderCommand
    A->>O: Routage vers le gestionnaire de l'agrégat Order
    O->>A: QueryGateway · GetCustomerByIdQuery
    A->>C: Requête distribuée
    C-->>A: Résultat client
    A-->>O: Résultat client
    loop Pour chaque produit distinct
        O->>A: QueryGateway · GetProductByIdQuery
        A->>I: Requête distribuée
        I-->>A: État, stock et prix
        A-->>O: État, stock et prix
    end
    alt Données valides
        O->>A: Persiste OrderCreatedEvent en JSON
        A-->>O: Confirmation d'enregistrement
        O-->>G: 201 Created, identifiant de commande
        G-->>U: 201 Created
        A-->>Q: Diffusion asynchrone de OrderCreatedEvent
        Q->>D: Projette la commande et ses lignes
        D-->>Q: Projection enregistrée
        Q->>K: Publie orders.created avec id, date et total
        K-->>S: Consomme orders.created
        S->>S: Calcule le nombre et le total dans la fenêtre de 5 s
        S->>K: Publie orders.analytics.windows
    else Données invalides
        O-->>G: Réponse 4xx
        G-->>U: Présente le détail de l'erreur
    end
```

</details>

### Validation des diagrammes

Mermaid CLI 12.2.0 a rendu les quatre diagrammes du README en PNG. Les versions rendues ont été ouvertes pour contrôler les libellés et les associations.

## Q3 — Axon Server, Kafka et MySQL

### Démarrage de l'infrastructure

Le fichier [`docker-compose.yml`](docker-compose.yml) lance les trois conteneurs sur le réseau `order-network`. Les ports publiés écoutent sur la boucle locale de Windows. Le stockage utilise des volumes nommés pour les données, les événements et le journal Axon, les données Kafka et les données MySQL.

Depuis la racine du projet, préparer `.env` à partir de [`.env.example`](.env.example) au premier lancement. Les valeurs d'exemple sont réservées au développement. Remplacer ces valeurs si l'instance est utilisée au-delà d'un essai local. Le fichier `.env` est ignoré par Git.

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
docker compose config --quiet
docker compose up -d --wait --wait-timeout 300
docker compose ps
```

| Composant | Depuis Windows | Depuis un service Compose |
| --- | --- | --- |
| Console Axon Server | [localhost:8024](http://localhost:8024) | `http://axonserver:8024` |
| Axon Server gRPC | `localhost:8124` | `axonserver:8124` |
| Kafka | `localhost:9092` | `kafka:29092` |
| MySQL | `localhost:3306` | `mysql:3306` |

### Configuration et choix

- **Axon Server** démarre en mode autonome, initialise le contexte `default` et expose une sonde HTTP sur `/actuator/health`. Le plafond de tas Java est de 256 Mio. L'Event Store réside dans le volume monté sur `/axonserver/events`. [Installation autonome Axon](https://docs.axoniq.io/axon-server-reference/v2025.2/axon-server/installation/local-installation/) · [Sondes Axon](https://docs.axoniq.io/axon-server-reference/v2025.1/axon-server/administration/monitoring/actuator-endpoints/)
- **Kafka** cumule les rôles de broker et contrôleur en KRaft. Le listener `INTERNAL` annonce `kafka:29092` au réseau Docker et le listener `HOST` annonce `localhost:9092` aux clients Windows. Le quorum utilise `1@kafka:9093`. La réplication des topics internes est fixée à un seul nœud et le plafond de tas Java est de 384 Mio. Les topics applicatifs seront créés explicitement en Q8. [Configuration KRaft](https://kafka.apache.org/42/operations/kraft/) · [Exemples Docker d'Apache Kafka](https://github.com/apache/kafka/blob/trunk/docker/examples/README.md)
- **MySQL** exécute [le script d'initialisation](infra/mysql/init/01-create-schemas.sh) au premier démarrage sur un volume vide. Il crée `customer_db`, `inventory_db` et `order_db` en UTF-8 (`utf8mb4`). Chaque application Query recevra les identifiants de son propre compte, respectivement `customer_app`, `inventory_app` et `order_app`. Les droits sont bornés à son schéma. [Initialisation de l'image officielle MySQL](https://github.com/docker-library/docs/blob/master/mysql/README.md#initializing-a-fresh-instance)

### Résultats et captures

**Compose.** `docker compose config --quiet` a validé le fichier. `docker compose up -d --wait --wait-timeout 300` a terminé avec les trois conteneurs sains. Le moteur Linux disposait de 7,58 Gio et les trois conteneurs occupaient environ 1,45 Gio au relevé `docker stats --no-stream`. La RAM libre sur Windows était de 1,36 Gio pendant la validation. La capacité à démarrer les applications ensemble reste à mesurer lors du déploiement complet.

![État réel et consommation mémoire des conteneurs Axon, Kafka et MySQL](docs/img/q3-compose-ps.png)

**Axon.** L'API HTTP a retourné `UP`. Le connecteur Java 2025.2.1 a ouvert six connexions gRPC avec des noms distincts dans `default`. Chaque client a enregistré un gestionnaire et reçu une commande de diagnostic. La console a affiché les six clients de test, et le dernier index d'événement lu valait `-1`. La capture des événements métier accompagnera la Q4.

![Console Axon Server avec les six clients de diagnostic connectés](docs/img/q3-axon-console.png)

**Kafka.** Le listener Docker a répondu à `kafka-metadata-quorum … describe --status` avec un quorum actif de leader 1. Le client Java Kafka 3.9.2 a obtenu l'adresse annoncée `localhost:9092`, publié un JSON sur `q3.validation` et relu le même message à l'offset 1 de la partition 0. Ce topic de diagnostic d'une partition conserve les messages pendant une heure.

![Quorum Kafka et message JSON publié puis relu sur le topic de diagnostic](docs/img/q3-kafka-topic.png)

**MySQL.** Les trois comptes ont chacun exécuté `SELECT DATABASE(), CURRENT_USER()` dans leur schéma. Les six tentatives d'accès à un schéma d'un autre domaine ont retourné l'erreur MySQL `1044`. La capture des tables de projection accompagnera les services métier.

![Connexions MySQL aux trois schémas et refus des six accès croisés](docs/img/q3-mysql-schemas.png)

**Redémarrage.** Après `docker compose restart`, les trois conteneurs sont redevenus sains. Le message Kafka publié avant le redémarrage a été relu à l'offset 1. Les accès et les refus MySQL ont été vérifiés de nouveau, et les six clients Axon ont réenregistré leurs gestionnaires et traité les commandes de diagnostic. Le socle Maven a également recompilé avec `mvn -o -B -ntp clean verify`.

Les captures de console ont été prises avec Playwright Chromium en 1440 × 900, facteur 2. Les images de terminal rendent les sorties réelles de Docker, Kafka, MySQL et du client Kafka de diagnostic.

## Q4 — Customer-Service

### Écriture et lecture

`customer-command` expose les écritures sur le port 8081. Le `CommandGateway` transmet `CreateCustomerCommand` et `UpdateCustomerCommand` à l'agrégat. La création attribue un UUID et l'agrégat vérifie le nom et le format de l'e-mail via Jakarta Validation. L'adresse et le téléphone sont facultatifs. Une mise à jour identique à l'état reconstitué se termine sans ajouter d'événement. Les écritures sont conservées dans Axon Server en JSON avec Jackson. L'application Command n'a pas de dépendance JPA ni de connexion MySQL.

`customer-query` écoute les événements dans le groupe de suivi `customer-projection`. Il matérialise les cinq attributs du client dans la table `customer_db.customers` et persiste la position du flux dans `token_entry`. En cas d'échec de projection, le processeur propage l'erreur pour reprendre depuis la dernière position validée. Les deux gestionnaires `GetAllCustomersQuery` et `GetCustomerByIdQuery` restent accessibles via le `QueryGateway`. La liste transite dans un contrat `CustomerList` qui conserve le type des éléments après désérialisation Jackson. L'API REST expose directement le tableau de clients. [Projection et erreurs de traitement Axon](https://docs.axoniq.io/axon-framework-reference/4.13/events/event-processors/)

| Application | Méthode et route | Résultat |
| --- | --- | --- |
| Command | `POST /api/command/customers` | `201`, UUID et en-tête `Location` |
| Command | `PUT /api/command/customers/{id}` | `204` après exécution, `404` si l'agrégat est absent |
| Query | `GET /api/query/customers` | `200`, tableau trié par nom puis UUID |
| Query | `GET /api/query/customers/{id}` | `200` avec les cinq attributs, `404` si le client est absent de la projection |

La validation du corps renvoie `400` si le nom est vide ou si l'e-mail est invalide. Les tests Q4 utilisent les ports locaux des applications. Le routage via Gateway et la validation JWT seront ajoutés en Q7 et Q10.

```java
@CommandHandler
public void handle(UpdateCustomerCommand command, Validator validator) {
    validate(command, validator);
    if (!details.equals(command.details())) {
        apply(new CustomerUpdatedEvent(id, command.details()));
    }
}
```

```java
@EventHandler
public void on(CustomerUpdatedEvent event) {
    customers.save(new Customer(event.id(), event.details()));
}
```

### Lancement local

Préparer d'abord l'infrastructure et les JAR en suivant le [démarrage local de la Q7](#démarrage-local-des-services-techniques).

Dans un premier terminal PowerShell, lancer la partie écriture.

```powershell
java -jar .\customer-command\target\customer-command-0.1.0-SNAPSHOT.jar
```

Dans un second terminal, charger le mot de passe applicatif depuis le fichier `.env` local et lancer la lecture.

```powershell
$setting = Get-Content .env | Where-Object { $_ -match '^MYSQL_CUSTOMER_PASSWORD=' } | Select-Object -First 1
$env:MYSQL_CUSTOMER_PASSWORD = $setting.Split('=', 2)[1]
java -jar .\customer-query\target\customer-query-0.1.0-SNAPSHOT.jar
```

Les deux applications acceptent `AXON_SERVER` pour surcharger l'adresse gRPC. La lecture accepte `CUSTOMER_JDBC_URL` si le port publié de MySQL est modifié. Les endpoints Actuator se trouvent à [8081/actuator/health](http://localhost:8081/actuator/health) et [8082/actuator/health](http://localhost:8082/actuator/health). Swagger est disponible sur [Customer Command](http://localhost:8081/swagger-ui/index.html) et [Customer Query](http://localhost:8082/swagger-ui/index.html).

### Résultats

- `mvn clean verify` a produit les deux JAR exécutables et exécuté cinq tests `AggregateTestFixture`. Ils couvrent la création, la mise à jour, le nom vide, l'e-mail invalide et une mise à jour identique après relecture.
- En exécution, les deux endpoints Actuator ont répondu. Le POST a renvoyé `201`, le PUT `204` et les lectures `200`. Les deux validations ont renvoyé `400` et l'UUID inconnu a renvoyé `404` en lecture et en écriture.
- Un troisième processus Spring Boot a envoyé les requêtes à Axon Server avec `QueryGateway`. Il a obtenu le client de test, une réponse vide pour un UUID inconnu et une liste typée contenant le client.
- Après redémarrage de `customer-command`, le PUT avec les mêmes données a renvoyé `204` et l'historique est resté aux séquences 0 et 1. Un PUT avec un autre nom a ensuite enregistré un `CustomerUpdatedEvent` de séquence 2, dont le JSON a été relu depuis Axon Server.
- Pour tester la reconstruction, seule la ligne du client de démonstration a été retirée de `customers` pendant l'arrêt de `customer-query`. Le token du groupe `customer-projection` a été remis à zéro. Au redémarrage, la projection a reconstruit cette ligne avec le dernier nom. Les séquences 0, 1 et 2 sont restées intactes dans Axon Server.
- Le BOM Axon initial sélectionnait un connecteur trop ancien pour confirmer l'écriture du Framework 4.13.2. Le BOM 4.13.3 résout le connecteur 2026.0.0 et conserve le Framework 4.13.2. Les tests d'intégration utilisent le serveur 2025.2.14 démarré en Q3. [Coordonnées du BOM corrigé](https://central.sonatype.com/artifact/org.axonframework/axon-bom/4.13.3)

### Captures de validation

![Swagger UI de Customer Command avec les routes POST et PUT](docs/img/q4-swagger.png)

![Customer Command et Customer Query connectés à Axon Server dans le contexte default](docs/img/q4-axon-applications.png)

![Événements CustomerCreatedEvent et CustomerUpdatedEvent isolés par identifiant dans Axon Server](docs/img/q4-axon-events.png)

![Réponses HTTP réelles et vérification du QueryGateway depuis un processus distinct](docs/img/q4-customer-api.png)

![Vérification de l'état après redémarrage et reconstruction de la ligne de lecture MySQL](docs/img/q4-mysql-replay.png)

## Q5 — Inventory-Service

### Agrégats et règles

`inventory-command` fonctionne sur le port 8083. Il gère deux agrégats (**Category** et **Product**). `CategoryAggregate` traite `CreateCategoryCommand` et émet `CategoryCreatedEvent`. `ProductAggregate` traite la création, la modification des détails, le changement d'état et l'ajustement du stock. Il publie un événement propre à chaque opération.

Pour valider la catégorie, le côté Command charge son agrégat dans le dépôt Axon à partir de l'Event Store. Une catégorie fraîchement créée peut donc être référencée avant que sa projection soit disponible. Un UUID inexistant ou appartenant à un autre type d'agrégat est refusé. [Dépôts d'agrégats Axon](https://docs.axoniq.io/axon-framework-reference/4.13/axon-framework-commands/configuration/)

Le prix est strictement positif et stocké avec deux décimales au plus. Le stock est un entier positif ou nul. L'arrivée à zéro produit l'état `OUT_OF_STOCK` lors de la création ou d'un ajustement. Le réapprovisionnement d'un produit en rupture rétablit `AVAILABLE`. Une modification d'état peut définir `IN_PRODUCTION` ou `DISCONTINUED`. Un produit ne peut être forcé en `AVAILABLE` à zéro, ni en `OUT_OF_STOCK` quand son stock est positif. Un ajustement qui rendrait le stock négatif ou dépasserait la plage d'un entier Java est refusé.

```java
var updatedStatus = status;
if (adjusted == 0) {
    updatedStatus = OUT_OF_STOCK;
} else if (status == OUT_OF_STOCK) {
    updatedStatus = AVAILABLE;
}
apply(new ProductStockAdjustedEvent(id, (int) adjusted, updatedStatus));
```

### Projections et API

`inventory-query` fonctionne sur le port 8084. Le groupe de suivi `inventory-projection` projette les événements Axon dans `inventory_db.categories` et `inventory_db.products`. Chaque produit est rattaché par une association JPA plusieurs-à-un et une clé étrangère `fk_products_category`. Les deux applications communiquent via Axon Server.

| Méthode et route | Résultat |
| --- | --- |
| `POST /api/command/categories` | Crée la catégorie, renvoie `201` et son identifiant |
| `POST /api/command/products` | Crée le produit avec `name`, `price`, `categoryId`, `stockQuantity` et `status`, renvoie `201` |
| `PUT /api/command/products/{id}` | Modifie `name`, `price` et `categoryId`, renvoie `204` |
| `PATCH /api/command/products/{id}/status` | Modifie `status`, renvoie `204` |
| `PATCH /api/command/products/{id}/stock` | Applique le `delta` signé, renvoie `204` |
| `GET /api/query/categories` et `GET /api/query/categories/{id}` | Liste triée ou détail de la catégorie |
| `GET /api/query/products` et `GET /api/query/products/{id}` | Liste triée ou détail du produit |
| `GET /api/query/categories/{id}/products` | Produits de la catégorie, ou liste vide si aucun produit ne correspond |

Les validations d'écriture renvoient `400`. Un produit introuvable à la modification, ou un produit ou une catégorie introuvable à la lecture par identifiant, renvoie `404`. Les listes sont triées par nom puis UUID. La requête Axon `GetProductByIdQuery` renvoie un `ProductDto` contenant notamment le prix, le stock et l'état dont la Q6 aura besoin.

### Lancement local

Préparer d'abord l'infrastructure et les JAR en suivant le [démarrage local de la Q7](#démarrage-local-des-services-techniques).

Lancer Command dans un terminal PowerShell.

```powershell
java -jar .\inventory-command\target\inventory-command-0.1.0-SNAPSHOT.jar
```

Dans un second terminal, charger le mot de passe du compte `inventory_app` depuis le fichier `.env` local et lancer Query.

```powershell
$setting = Get-Content .env | Where-Object { $_ -match '^MYSQL_INVENTORY_PASSWORD=' } | Select-Object -First 1
$env:MYSQL_INVENTORY_PASSWORD = $setting.Split('=', 2)[1]
java -jar .\inventory-query\target\inventory-query-0.1.0-SNAPSHOT.jar
```

Les deux services acceptent la variable `AXON_SERVER`. Le service Query accepte `INVENTORY_JDBC_URL`. Les descriptions OpenAPI sont accessibles sur les deux ports. [Swagger Command](http://localhost:8083/swagger-ui/index.html) · [Swagger Query](http://localhost:8084/swagger-ui/index.html)

### Validation

- `mvn -o -B -ntp clean verify` a terminé avec 21 tests réussis, dont 2 pour Category et 14 pour Product.
- En exécution, deux catégories et deux produits ont été créés pendant que le port Query était fermé. Au démarrage de Query, MySQL a projeté les événements et les lectures par liste, identifiant et catégorie ont répondu.
- Le même produit de test est passé de 5 unités disponibles à 0 en rupture, puis à 3 unités disponibles. Les états `IN_PRODUCTION` et `DISCONTINUED` ont été vérifiés avant un retour à `AVAILABLE`. Les refus couvrent le prix nul, le stock initial négatif, une référence de catégorie invalide, les ajustements hors limites et l'état disponible avec un stock nul.
- L'Event Store a livré les sept événements du produit, aux séquences 0 à 6. L'événement de séquence 2 contient ensemble le stock zéro et l'état `OUT_OF_STOCK`. Une requête distribuée envoyée depuis une JVM distincte a retrouvé le produit à 149,25, en stock à 3 unités et disponible.
- La jointure MySQL a confirmé le rattachement du produit modifié à la seconde catégorie. La clé étrangère et le token de suivi ont aussi été vérifiés. Les services Customer et Kafka ont été arrêtés pendant cette validation pour libérer de la mémoire.

### Captures de validation

![Swagger UI des lectures Inventory et du filtre par catégorie](docs/img/q5-inventory-swagger.png)

![Événements du produit de test enregistrés dans Axon Server](docs/img/q5-inventory-axon.png)

![Réponses REST et transitions de stock du produit de test](docs/img/q5-inventory-api.png)

![Tables Inventory, clé étrangère et token de suivi dans MySQL](docs/img/q5-inventory-mysql.png)

## Q6 — Order-Service

### Création et validation distribuée

`order-command` expose les écritures sur le port 8085. L'agrégat vérifie le corps de `CreateOrderCommand`, puis le composant `OrderCatalog` envoie `GetCustomerByIdQuery` à `customer-query` et `GetProductByIdQuery` à `inventory-query` via le `QueryGateway` d'Axon. Les produits distincts sont interrogés en parallèle. Le délai d'attente est borné à trois secondes pour la recherche du client et à trois secondes pour le groupe de produits. Une dépendance indisponible renvoie `503`. [Requêtes Axon](https://docs.axoniq.io/axon-framework-reference/4.13/queries/query-dispatchers/)

L'agrégat exige au moins une ligne, une quantité entière strictement positive et une remise entre 0 et 100 %, avec deux décimales au plus. Il cumule les quantités lorsque plusieurs lignes concernent le même produit. Chaque produit doit être `AVAILABLE` et disposer d'un stock suffisant pour le cumul. Le prix unitaire provient de la réponse Inventory. Le calcul utilise `BigDecimal` et arrondit le total à deux décimales une fois les lignes additionnées.

```java
var total = lines.stream()
        .map(OrderAggregate::lineTotal)
        .reduce(BigDecimal.ZERO, BigDecimal::add)
        .setScale(2, RoundingMode.HALF_UP);
```

`OrderCreatedEvent` contient le client, l'adresse, l'instant de commande UTC, les lignes avec leurs prix et le total. Les commandes de statut produisent `OrderStatusUpdatedEvent`. La date civile de livraison en UTC est renseignée au passage en `DELIVERED`.

| Statut actuel | Transitions autorisées |
| --- | --- |
| `CREATED` | `ACTIVATED`, `ABANDONED` |
| `ACTIVATED` | `IN_PREPARATION`, `ABANDONED` |
| `IN_PREPARATION` | `SHIPPED`, `ABANDONED` |
| `SHIPPED` | `DELIVERED` |
| `ABANDONED`, `DELIVERED` | États terminaux |

Renvoyer le statut actuel réussit sans produire de nouvel événement. L'abandon est disponible via `AbandonOrderCommand` ou le changement explicite de statut. La validation consulte le stock projeté. La réservation et la décrémentation du stock font partie du bonus à traiter après le parcours principal.

### Projection et routes

`order-query` expose les lectures sur le port 8086. Le groupe `order-projection` écrit l'en-tête et les lignes dans `order_db.orders` et `order_db.order_lines`. Une clé étrangère relie les lignes à leur commande. Les UUID du client et des produits sont conservés comme références inter-domaines. La projection maintient l'ordre des lignes reçues.

| Méthode et route | Résultat |
| --- | --- |
| `POST /api/command/orders` | Crée la commande, renvoie `201`, un UUID et l'en-tête `Location` |
| `PATCH /api/command/orders/{id}/status` | Applique une transition de statut, renvoie `204` |
| `POST /api/command/orders/{id}/abandon` | Abandonne la commande, renvoie `204` |
| `GET /api/query/orders` | Liste des commandes les plus récentes en premier |
| `GET /api/query/orders/{id}` | Détail avec toutes les lignes |
| `GET /api/query/orders/by-customer/{customerId}` | Liste filtrée par client |
| `GET /api/query/orders/by-status/{status}` | Liste filtrée par statut |

Une commande invalide ou une référence inconnue renvoie `400`. Un produit indisponible, un stock insuffisant ou une transition interdite renvoie `409`. Une commande inexistante renvoie `404`.

### Lancement local

Après le [démarrage local de la Q7](#démarrage-local-des-services-techniques), lancer les applications de lecture Customer et Inventory selon les Q4 et Q5. Pour créer de nouvelles données dans ces deux domaines, lancer aussi leurs applications Command.

Dans un premier terminal PowerShell, démarrer l'application Command.

```powershell
java -jar .\order-command\target\order-command-0.1.0-SNAPSHOT.jar
```

Dans un second terminal, charger le mot de passe du compte de lecture puis démarrer Query.

```powershell
$setting = Get-Content .env | Where-Object { $_ -match '^MYSQL_ORDER_PASSWORD=' } | Select-Object -First 1
$env:MYSQL_ORDER_PASSWORD = $setting.Split('=', 2)[1]
java -jar .\order-query\target\order-query-0.1.0-SNAPSHOT.jar
```

Les deux applications acceptent `AXON_SERVER`. Query accepte `ORDER_JDBC_URL`. [Swagger Command](http://localhost:8085/swagger-ui/index.html) · [Swagger Query](http://localhost:8086/swagger-ui/index.html)

### Validation

- Le réacteur a terminé `mvn -o -B -ntp clean verify` avec 35 tests réussis, dont 14 pour Order. Les fixtures couvrent le calcul et l'arrondi du total, les quantités cumulées, les remises, les transitions, la date de livraison et la répétition d'un changement de statut.
- Les quatre applications nécessaires au parcours ont répondu sur leurs ports locaux. Une commande comportant deux lignes pour le même produit a utilisé le prix Inventory de 149,25 par unité. Les remises de 10 % et de 12,5 % ont donné un total de 399,24. Une autre commande, avec deux produits distincts et sans remise, a été projetée avec un total de 279,15.
- Le parcours `CREATED → ACTIVATED → IN_PREPARATION → SHIPPED → DELIVERED` a renseigné le 4 décembre 2026 comme date de livraison UTC. Une commande avec remise de 100 % a totalisé zéro et a été abandonnée. Les listes par client et par statut ont retrouvé les commandes attendues.
- Les refus HTTP ont été observés pour un client ou un produit inconnu, un produit indisponible, un stock cumulé insuffisant, une remise hors limites, une quantité nulle ou fractionnaire, une commande vide et une transition interdite. L'arrêt de `customer-query` a donné `503`. Une création a de nouveau réussi après son redémarrage.
- MySQL a conservé les deux lignes avec leur position, leur prix et leur remise. La clé étrangère et le token de suivi ont été vérifiés. Axon Server a restitué les séquences 0 à 4 de la commande livrée. La commande abandonnée est restée à deux événements après répétition de l'abandon.

### Captures de validation

![Swagger UI des lectures Order et des filtres par client et statut](docs/img/q6-order-swagger.png)

![Réponses REST, prix Inventory, transitions et refus distribués](docs/img/q6-order-api.png)

![Événement de création et événements de statut de la commande livrée dans Axon Server](docs/img/q6-order-axon.png)

![Commandes, lignes, clé étrangère et token de suivi dans MySQL](docs/img/q6-order-mysql.png)

## Q7 — Config, Eureka et Gateway

### Configuration et découverte

`config-service` utilise le profil `native` et sert les fichiers versionnés de `config-repo/`. Le fichier `application.yml` fournit les réglages communs, puis chaque fichier `<application>.yml` fournit les propriétés propres à l'application. Le serveur lit sa propre configuration dans ce dossier en accès direct pour démarrer avant Eureka. Eureka et les autres applications obtiennent leurs paramètres au démarrage par un import `configserver:` obligatoire. [Backend natif de Spring Cloud Config](https://docs.spring.io/spring-cloud-config/reference/server/environment-repository/file-system-backend.html) · [Client Spring Cloud Config](https://docs.spring.io/spring-cloud-config/reference/4.3/client.html)

Eureka fonctionne en mode autonome. Les six applications métier, Config Service et Gateway s'enregistrent auprès de lui. Gateway récupère le registre et utilise Spring Cloud LoadBalancer pour résoudre les noms `lb://` vers les instances. Ce routage prend en charge les appels REST. Les échanges distribués de commandes, d'événements et de requêtes entre les composants métier passent par Axon Server. [Mode autonome d'Eureka](https://docs.spring.io/spring-cloud-netflix/reference/spring-cloud-netflix.html) · [Résolution des routes `lb://`](https://docs.spring.io/spring-cloud-gateway/reference/spring-cloud-gateway-server-webflux/global-filters.html)

### Routes REST et CORS

| Préfixes sous `/api` | Écriture | Lecture |
| --- | --- | --- |
| `/command/customers`, `/query/customers` | `lb://customer-command` | `lb://customer-query` |
| `/command/categories`, `/command/products`, `/query/categories`, `/query/products` | `lb://inventory-command` | `lb://inventory-query` |
| `/command/orders`, `/query/orders` | `lb://order-command` | `lb://order-query` |

Chaque route conserve le chemin reçu. L'extrait suivant de `config-repo/gateway-service.yml` montre le prédicat de la route des commandes et de leurs actions.

```yaml
- id: order-command
  uri: lb://order-command
  predicates:
    - Path=/api/command/orders,/api/command/orders/**
```

La politique CORS autorise `http://localhost:4200` sur `/api/**` et permet notamment les en-têtes `Authorization` et `Content-Type`. Le point de gestion `/actuator/gateway/routes` expose la configuration des routes en lecture seule. Les applications écoutent par défaut sur la boucle locale à ce stade. [Configuration CORS de Spring Cloud Gateway](https://docs.spring.io/spring-cloud-gateway/reference/spring-cloud-gateway-server-webflux/cors-configuration.html) · [Point de gestion Gateway](https://docs.spring.io/spring-cloud-gateway/reference/4.3/spring-cloud-gateway-server-webflux/actuator-api.html)

### Démarrage local des services techniques

Depuis la racine du projet, préparer l'infrastructure et construire les JAR.

```powershell
docker compose up -d --wait axonserver mysql
mvn -B -ntp clean verify
```

Pour utiliser les API authentifiées, démarrer également [Keycloak](#realm-et-comptes-de-développement).

Lancer chaque JAR depuis la racine dans un terminal distinct, dans cet ordre. Vérifier le premier lien de chaque ligne avant de démarrer le service suivant.

| Service | Commande PowerShell | Vérification |
| --- | --- | --- |
| Config Service | `java -jar .\config-service\target\config-service-0.1.0-SNAPSHOT.jar` | [Configuration d'Eureka](http://localhost:8888/discovery-service/default) |
| Eureka | `java -jar .\discovery-service\target\discovery-service-0.1.0-SNAPSHOT.jar` | [Registre et dashboard](http://localhost:8761/) |
| Gateway | `java -jar .\gateway-service\target\gateway-service-0.1.0-SNAPSHOT.jar` | [Santé](http://localhost:8080/actuator/health) · [Routes](http://localhost:8080/actuator/gateway/routes) |

Démarrer ensuite les six applications des Q4 à Q6 avec les mots de passe MySQL de `.env` dans les terminaux Query. Attendre l'apparition des instances dans Eureka avant d'envoyer les requêtes REST au Gateway sur `http://localhost:8080`. `CONFIG_REPO_LOCATION` désigne le dossier natif et se termine par `/`. `CONFIG_SERVER_URL` et `EUREKA_URL` permettent de remplacer les deux adresses techniques. `FRONTEND_ORIGIN` permet d'adapter l'origine CORS.

### Validation et captures

- `mvn clean verify` a réussi sur les onze éléments du réacteur Maven avec 35 tests. Les neuf applications démarrées ont répondu `200` et `UP` sur Actuator, avec Axon Server et MySQL sains. Kafka était arrêté pendant ce scénario. Le relevé après démarrage indiquait 1,74 Gio libres sur l'hôte Windows.
- Config Service a répondu `200` pour les neuf noms d'application. Les fichiers natifs et les ports attendus ont été vérifiés dans les réponses. Eureka a signalé les huit clients `UP` et le Gateway a exposé ses six routes `lb://`.
- Sur le port `8080`, les créations du client, de la catégorie, du produit et de la commande ont répondu `201`. Les lectures Query ont retrouvé les données attendues. La commande de deux unités à 19,90 avec une remise de 10 % a totalisé 35,82. Le passage à `ACTIVATED` a répondu `204` puis est apparu en lecture. Une tentative de livraison directe a été rejetée avec `409`.
- La prérequête `OPTIONS` provenant de `http://localhost:4200` a répondu `200` avec les en-têtes CORS attendus. La même prérequête depuis `https://example.test` a répondu `403`. La validation des JWT relève de la Q10.

![Dashboard Eureka avec les huit applications enregistrées](docs/img/q7-eureka.png)

![Configurations natives, destinations des six routes et statut des clients Eureka relevés par PowerShell](docs/img/q7-config-routes.png)

![Parcours REST et prérequêtes CORS effectués sur le Gateway](docs/img/q7-gateway-api.png)

## Q8 — Real-Time Data Analytics

### Publication des commandes créées

Lors de la projection d'un `OrderCreatedEvent`, `order-query` enregistre la commande et son message dans `order_outbox`, au sein de la même transaction MySQL. Un traitement planifié envoie les messages à `orders.created` avec l'UUID de commande comme clé et la date de création comme horodatage Kafka. Il efface les entrées après acquittement du broker. Une erreur laisse les entrées prêtes à être reprises. Le replay Axon reconstruit les commandes projetées sans remettre leurs messages dans la file. Les commandes antérieures à la mise en place de cette file restent consultables dans Order Query.

Le contrat `OrderCreatedMessage` contient uniquement l'identifiant, la date et le total de la commande. La date est encodée en secondes Unix, avec une fraction de seconde si nécessaire. Kafka Streams déduplique les envois répétés sur la clé et la date de création, avec un store conservé une heure. `exactly_once_v2` coordonne les offsets, les écritures d'état et les publications à l'intérieur de Kafka Streams. [Garanties de traitement Kafka Streams](https://kafka.apache.org/39/streams/core-concepts/)

### Fenêtres et résultats

La fenêtre est fixe et non chevauchante. Les événements sont affectés par date de création UTC à des intervalles de cinq secondes `[début, fin)`. Le délai de grâce de 30 secondes s'applique au temps des événements. Le store `order-totals-by-window` conserve le nombre de commandes et la somme de leurs montants en `BigDecimal`. [Fenêtres Kafka Streams](https://kafka.apache.org/39/javadoc/org/apache/kafka/streams/kstream/TimeWindows.html)

```java
.groupBy((key, order) -> GROUP_KEY, Grouped.with(Serdes.String(), orderJson))
.windowedBy(TimeWindows.ofSizeAndGrace(WINDOW_SIZE, GRACE))
.aggregate(OrderTotals::empty, (key, order, totals) -> totals.add(order.total()),
        Materialized.<String, OrderTotals, WindowStore<Bytes, byte[]>>as(WINDOW_STORE)
                .withKeySerde(Serdes.String()).withValueSerde(aggregateJson)
                .withRetention(RETENTION))
```

Chaque mise à jour est publiée en JSON sur `orders.analytics.windows`, avec le début de fenêtre comme clé. Le topic compacté conserve la dernière valeur pour chaque clé dans la période de rétention configurée. La lecture d'Analytics reconstitue les 60 dernières fenêtres à partir des messages validés par Kafka. Le client SSE reçoit cet historique, puis les mises à jour nommées `window`. Plusieurs mises à jour d'une même fenêtre partagent le même `windowStart`. Une fenêtre sans commande ne produit aucun message.

| Méthode et endpoint via Gateway | Résultat |
| --- | --- |
| `GET /api/query/analytics/windows?limit=20` | Fenêtres récentes en JSON, par date décroissante. Limite autorisée de 1 à 60 |
| `GET /api/query/analytics/stream` | Flux `text/event-stream` avec `windowStart`, `windowEnd`, `count` et `total` |

Les deux topics sont créés au démarrage d'Analytics avec une partition et une réplique pour le broker local. Analytics écoute sur `8087`, charge sa configuration via Config Service et publie son enregistrement dans Eureka. Le Gateway découvre sa route `lb://analytics-service` sous `/api/query/analytics/**`.

### Démarrage local et génération

Démarrer l'infrastructure des Q3 et Q7 et lancer les applications du parcours de commande. Depuis la racine du projet, démarrer Kafka puis Analytics dans un terminal PowerShell. Le JAR est produit par le `mvn clean verify` de la Q7.

```powershell
docker compose up -d --wait kafka
java -jar .\analytics-service\target\analytics-service-0.1.0-SNAPSHOT.jar
```

`KAFKA_BOOTSTRAP_SERVERS` surcharge l'adresse Kafka pour Analytics et Order Query. `ANALYTICS_STATE_DIR` permet de déplacer l'état local de Streams. Attendre [la santé de la topologie](http://localhost:8087/actuator/health) et la présence d'Analytics dans [Eureka](http://localhost:8761/). Connecter le flux SSE dans un second terminal et placer un jeton d'accès d'une session `USER` ou `ADMIN` dans la variable d'environnement `ORDER_API_TOKEN` des terminaux d'essai.

```powershell
curl.exe -N -H "Authorization: Bearer $env:ORDER_API_TOKEN" http://localhost:8080/api/query/analytics/stream
```

Utiliser l'identifiant d'un client et celui d'un produit disponible. Le générateur appelle l'API de création et affiche les UUID renvoyés. Adapter les variables aux données de test existantes.

```powershell
.\scripts\New-AnalyticsOrders.ps1 -CustomerId $customerId -ProductId $productId -Count 12 -DelayMilliseconds 1200
Invoke-RestMethod 'http://localhost:8080/api/query/analytics/windows?limit=20' -Headers @{ Authorization = "Bearer $env:ORDER_API_TOKEN" }
```

### Validation et captures

- `mvn clean verify` a réussi avec 36 tests. `TopologyTestDriver` a vérifié le calcul exact des montants, la frontière à cinq secondes, la déduplication, la mise à jour d'une fenêtre par une arrivée tardive admissible et le rejet d'un événement hors délai de grâce.
- Dix commandes à 35,82, toutes créées via le Gateway sur le port `8080`, ont donné trois fenêtres de 4, 5 et 1 commandes, soit 143,28, 179,10 et 35,82. Les mêmes résultats ont été lus sur `orders.analytics.windows`, en SSE et dans la réponse REST. Une limite de 61 a renvoyé `400`.
- Pendant l'arrêt du broker Kafka, une nouvelle commande a reçu `201` et sa projection était disponible avec un message en attente dans `order_outbox`. Après redémarrage du broker, cette entrée a été retirée et la fenêtre attendue est apparue. Après un redémarrage distinct d'Analytics, les quatre fenêtres REST d'avant l'arrêt ont été retrouvées à l'identique.
- Kafka Streams a signalé sous Windows qu'il ne pouvait pas modifier les permissions de son répertoire d'état. Les stores se sont ouverts et la topologie a atteint l'état `RUNNING`. Le relevé après redémarrage indiquait 0,59 Gio libres sur l'hôte avec huit applications Spring et les trois conteneurs d'infrastructure. Le tableau de bord est testé en [Q9](#q9--frontend-angular).

![Topics Kafka et messages JSON lus après le scénario de création](docs/img/q8-kafka-topics.png)

![Messages SSE et réponses REST correspondant aux mêmes fenêtres](docs/img/q8-sse-rest.png)

![Message conservé dans la file MySQL pendant la panne puis publié après reprise de Kafka](docs/img/q8-outbox-retry.png)

## Q9 — Frontend Angular

### Écrans et accès

Les routes Angular chargent les écrans à la demande. Le navigateur appelle le Gateway sur le port `8080`. La barre de navigation affiche le compte et son rôle et donne accès à la connexion et à la déconnexion via Keycloak.

| Écran | Opérations disponibles |
| --- | --- |
| Clients | Liste et recherche. Création et modification pour `ADMIN` |
| Catalogue | Catégories, produits et filtre. Création des catégories, création et mise à jour des produits, du stock et de l'état pour `ADMIN` |
| Commandes | Liste, filtre par statut, détail et création avec plusieurs lignes. Changement de statut pour `ADMIN` |
| Analytics | Compteur et total pour la dernière fenêtre, graphique et historique des fenêtres de 5 s |

`provideKeycloak` initialise la session OIDC avec PKCE `S256`. La garde `accessGuard` exige `ADMIN` ou `USER` pour les écrans métier, et `ADMIN` pour les routes d'ajout de clients et de catalogue. L'intercepteur HTTP ajoute le jeton uniquement aux appels API du Gateway et demande son renouvellement à Keycloak si l'expiration approche. Les API continuent d'appliquer les autorisations côté serveur. [Keycloak Angular](https://github.com/mauriciovigolo/keycloak-angular) · [Adaptateur Keycloak JavaScript](https://www.keycloak.org/securing-apps/javascript-adapter)

```typescript
provideKeycloak({
  config: { url: config.keycloakUrl, realm: config.realm, clientId: config.clientId },
  initOptions: { onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false },
})
```

Après une écriture, le formulaire attend que Query restitue la donnée avant d'afficher la confirmation. Le total affiché pendant la saisie d'une commande est une estimation. L'écran détail utilise le total, les quantités, les prix et les remises de la projection Order Query.

### Tableau de bord en temps réel

Analytics charge les 20 fenêtres les plus récentes en REST, puis ouvre le flux `text/event-stream` avec `fetch` pour transmettre l'en-tête `Authorization`. Un événement `window` met à jour la ligne et le point du graphique identifiés par `windowStart`. L'écran tente une reconnexion après une interruption et ferme le flux à la navigation. Les heures des fenêtres sont affichées en UTC.

### Démarrage local

Démarrer les applications des Q7 et Q8 et le conteneur Keycloak de la Q10. Dans `frontend/`, exécuter les commandes suivantes avec Node.js 24.15.0.

```powershell
npm ci
npm run build
npm start
```

Ouvrir [Order Management](http://localhost:4200) et utiliser l'un des [comptes fictifs de développement](#realm-et-comptes-de-développement). Le fichier `frontend/public/config.json` contient les adresses publiques du Gateway et de Keycloak, le realm et l'identifiant du client OIDC. Le navigateur charge ce fichier au démarrage.

### Validation et captures

- `npm run build` a terminé `ng build` avec Angular CLI 22.2.0. Playwright a exercé l'application dans Chromium à 1440 × 900, avec un facteur d'échelle de 2, via les API réelles et les deux comptes Keycloak.
- `admin1` a créé et modifié un client, créé une catégorie et un produit, puis ajusté le stock de 0 à 12. Une commande à 37,50 a été créée et activée. `user1` a consulté les écrans et créé sa propre commande. L'ouverture directe des deux routes réservées aux formulaires d'administration a affiché « Accès refusé » et le changement de statut était absent du détail en vue `USER`.
- Une fenêtre du tableau de bord `USER` s'est mise à jour pendant la création de commandes dans la session `ADMIN`, sans rechargement du tableau de bord. La déconnexion de `user1` a ramené l'utilisateur à l'accueil et l'accès direct à une route privée l'a redirigé de nouveau.

![Écran Keycloak ouvert par la connexion Angular](docs/img/q9-keycloak-login.png)

![Répertoire des clients avec les actions de la vue ADMIN](docs/img/q9-clients-admin.png)

![Même répertoire consulté avec le rôle USER](docs/img/q9-clients-user.png)

![Produits et catégories remontés par Inventory Query](docs/img/q9-catalogue.png)

![Formulaire de création d'une commande avec produit, quantité, remise et total estimé](docs/img/q9-commande-creation.png)

![Détail de la commande et formulaire de statut après activation](docs/img/q9-commande-admin.png)

![Graphique Analytics et fenêtres mises à jour en SSE](docs/img/q9-analytics-live.png)

## Q10 — Sécurité OAuth2 et OIDC

### Realm et comptes de développement

Le conteneur Keycloak 26.8.2 importe `infra/keycloak/order-realm-realm.json`. Le client public `order-angular` utilise Authorization Code et PKCE `S256`. L'origine autorisée est `http://localhost:4200` et les redirections sont limitées à `http://localhost:4200/*`. Le flux direct par mot de passe est désactivé. Un mapper ajoute l'audience `order-api` aux jetons d'accès. [Import de realm Keycloak](https://www.keycloak.org/server/importExport) · [Configuration des clients OIDC](https://www.keycloak.org/docs/latest/server_admin/index.html)

| Compte fictif | Mot de passe de démonstration | Rôles du realm |
| --- | --- | --- |
| `admin1` | `Dev-Admin1-Q10!` | `ADMIN`, `USER` |
| `user1` | `Dev-User1-Q10!` | `USER` |

Ces deux mots de passe appartiennent au realm de développement versionné. Pour ouvrir la console d'administration Keycloak, renseigner `KEYCLOAK_ADMIN_USER` et `KEYCLOAK_ADMIN_PASSWORD` dans `.env` à partir de `.env.example`. Le compte de la console appartient au realm `master`.

```powershell
docker compose up -d --wait keycloak
```

[Console Keycloak](http://localhost:8180/admin/) · [Configuration OIDC du realm](http://localhost:8180/realms/order-realm/.well-known/openid-configuration)

### Règles d'accès

Le Gateway WebFlux et les applications servlet valident la signature, l'issuer, l'audience et les dates du JWT. Le `JwtAuthenticationConverter` dans `security-support` convertit les valeurs de `realm_access.roles` en autorités Spring `ROLE_*`. Le Gateway transmet l'en-tête `Authorization` aux API, qui appliquent leurs propres règles. Les routes d'erreur et les retours asynchrones Spring MVC conservent les réponses des API métier. [Resource Server Servlet](https://docs.spring.io/spring-security/reference/6.5/servlet/oauth2/resource-server/jwt.html) · [Resource Server WebFlux](https://docs.spring.io/spring-security/reference/6.5/reactive/oauth2/resource-server/jwt.html)

| Opération | `ADMIN` | `USER` |
| --- | :---: | :---: |
| Lire clients, catégories, produits, commandes et résultats Analytics | Oui | Oui |
| Créer une commande avec `POST /api/command/orders` | Oui | Oui |
| Modifier des commandes, les abandonner, gérer clients, catégories ou produits | Oui | 403 |
| Accéder aux endpoints Actuator exposés, hors santé | Oui | 403 |

Un appel à une API protégée sans JWT reçoit `401`. La santé Actuator, la documentation Swagger locale et les prérequêtes CORS restent accessibles pour le démarrage et le développement. Le téléchargement de configuration et le protocole d'enregistrement Eureka restent disponibles sur le réseau technique. En exécution locale, Config et Eureka écoutent sur la boucle locale. Les fichiers distribués utilisent des références aux variables d'environnement pour les mots de passe MySQL.

### Issuer public et JWKS interne

En local, la valeur d'issuer et les clés de signature sont accessibles via `localhost:8180`. Dans Docker, Keycloak conserve cet issuer public avec `KC_HOSTNAME`. Le Gateway et les autres Resource Servers peuvent récupérer les clés via le nom DNS `keycloak` du réseau Docker.

```dotenv
OIDC_ISSUER_URI=http://localhost:8180/realms/order-realm
OIDC_JWK_SET_URI=http://keycloak:8080/realms/order-realm/protocol/openid-connect/certs
```

`OIDC_JWK_SET_URI` utilise par défaut la valeur dérivée de `OIDC_ISSUER_URI` pour les JVM locales. Dans un conteneur, définir explicitement l'URL interne des clés ci-dessus. En cas de changement du port publié, ajuster `KEYCLOAK_PORT`, `OIDC_ISSUER_URI` et la configuration frontend. [Hostname de Keycloak](https://www.keycloak.org/server/hostname)

### Validation et captures

- `mvn clean verify` a réussi le 5 décembre 2026 avec 42 tests. Les six nouveaux `@WebMvcTest` passent par le filtre JWT et le convertisseur de rôles avec un `JwtDecoder` simulé. Ils vérifient les écritures Customer et Order, la création par `USER`, et le refus de changer le statut ou d'abandonner en `USER`.
- Deux sessions Chromium ont exécuté Authorization Code avec PKCE `S256` et obtenu de vrais JWT Keycloak pour `admin1` et `user1`. L'issuer, l'audience et les rôles ont été vérifiés. Via le Gateway, `admin1` a créé un client, une catégorie et un produit. `user1` a lu les projections et créé une commande de 34,35. Seul `admin1` a pu faire passer son statut à `ACTIVATED`. Les refus métier ont été reproduits pour un client inconnu (`400`), un stock insuffisant (`409`), une remise invalide (`400`) et une transition interdite (`409`).
- Les sept API ont chacune renvoyé `401` en accès direct anonyme. Elles ont aussi vérifié le rôle `USER` lors des appels directs. Le flux SSE a renvoyé `401` sans jeton et `200` avec le jeton de `user1`, suivi d'un premier message. La prérequête CORS Angular a répondu `200`.
- Un Gateway de test a été lancé dans un conteneur sur le réseau de Keycloak, avec ses services de découverte et de configuration désactivés pour cet essai. `/actuator/info` a renvoyé `401` sans jeton, `403` pour `user1` et `200` pour `admin1`, en conservant l'issuer public et en récupérant les JWKS sur `http://keycloak:8080`. Le déploiement Compose complet relève de la Q11.

![Paramètres du realm order-realm dans la console Keycloak](docs/img/q10-keycloak-realm.png)

![Client order-angular enregistré dans Keycloak](docs/img/q10-keycloak-client.png)

![Rôles ADMIN et USER importés dans le realm](docs/img/q10-keycloak-roles.png)

![Comptes de démonstration admin1 et user1 dans le realm](docs/img/q10-keycloak-users.png)

![Résultats des appels via le Gateway et directement sur les applications, sans jeton et selon le rôle](docs/img/q10-api-access.png)

![Contrôle des JWT par un Gateway conteneurisé avec un issuer public et une URL JWKS interne](docs/img/q10-docker-jwks.png)

## Q11 — Déploiement Docker

### Construction des images

Chaque application a un Dockerfile multi-stage. Les dix images Spring utilisent Maven 3.9.12 pour empaqueter le réacteur, puis copient le JAR de l'application dans une image Eclipse Temurin Java 21. Les Dockerfiles partagent les étapes Maven et son cache BuildKit. L'image Angular utilise Node.js 24.15.0, `npm ci` puis `npm run build`. Nginx 1.28 sert le résultat statique. Les images de base sont épinglées par digest. Les applications Spring tournent avec l'UID `10001`, Nginx avec l'UID `101`. [Builds multi-stage Docker](https://docs.docker.com/build/building/multi-stage/)

### Orchestration et réseau

`docker-compose.yml` déclare les quatre composants d'infrastructure, les dix applications Spring et le frontend. Les conteneurs communiquent par leurs noms de service sur `order-network`. Les ports de développement sont publiés sur `127.0.0.1`. Les dépendances de démarrage utilisent `condition: service_healthy`. Au premier lancement, Config lit les fichiers natifs embarqués dans son image, puis Eureka charge sa configuration auprès de Config. Les clients obtiennent leur configuration et s'enregistrent en annonçant leur nom DNS Docker. [Ordre de démarrage Compose](https://docs.docker.com/compose/how-tos/startup-order/)

```yaml
depends_on:
  config-service:
    condition: service_healthy
  discovery-service:
    condition: service_healthy
  keycloak:
    condition: service_healthy
```

Les volumes nommés conservent le stockage Axon, Kafka, les trois schémas MySQL, le realm Keycloak et les stores locaux Kafka Streams. L'initialisation MySQL s'applique à la création du volume. Les mots de passe des comptes MySQL doivent correspondre à ceux avec lesquels ce volume a été initialisé. Le tas des JVM Spring est plafonné par `SPRING_MAX_HEAP`, à 192 Mio par défaut. Les JVM Axon, Kafka et Keycloak ont leurs propres plafonds.

L'interface servie par Nginx utilise un `config.json` adapté au conteneur. Le chemin `/api/` est transmis au Gateway avec l'en-tête `Authorization`. La mise en tampon de la réponse est désactivée pour que les événements SSE arrivent au navigateur au fil de l'eau. Keycloak fournit les jetons depuis l'URL publique `http://localhost:8180` et les Resource Servers vérifient leurs signatures via le DNS interne `keycloak:8080`.

### Comment lancer le projet

Depuis la racine, copier `.env.example` vers `.env` si celui-ci n'existe pas et renseigner les mots de passe de développement. Libérer les ports occupés par un démarrage local des applications Spring ou par `ng serve`. Pour déployer les images et démarrer l'ensemble des services, exécuter la commande suivante.

```powershell
docker compose up -d --build
```

`docker compose ps` permet de suivre l'état des services. Utiliser `docker compose stop` pour les arrêter en conservant leurs données.

| Interface ou API | URL locale par défaut |
| --- | --- |
| Portail Angular | [localhost:4200](http://localhost:4200/) |
| Gateway | [localhost:8080/actuator/health](http://localhost:8080/actuator/health) |
| Console Keycloak | [localhost:8180/admin/](http://localhost:8180/admin/) |
| Tableau Eureka | [localhost:8761](http://localhost:8761/) |
| Dépôt Config natif | [localhost:8888/gateway-service/default](http://localhost:8888/gateway-service/default) |
| Console Axon Server | [localhost:8024](http://localhost:8024/) |
| Swagger Customer Query | [localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html) |
| Analytics | [localhost:8087/actuator/health](http://localhost:8087/actuator/health) |

Le port frontal `4200` correspond aux redirections enregistrées dans le realm de développement. Les autres ports publics configurables sont listés dans `.env.example`. Pour exécuter les applications directement sur l'hôte, suivre l'ordre des Q7, Q8, Q10 et Q9. Dans ce mode, Angular appelle le port public du Gateway.

### Validation et captures

- `docker compose config --quiet` a validé le manifeste et les onze images d'application ont été construites. `docker compose up -d --build --wait --wait-timeout 270` a démarré la pile avec **15 conteneurs sains**. Les volumes d'infrastructure des questions précédentes ont été réutilisés. Eureka a affiché neuf clients `UP`. Les UID `10001` pour le Gateway et `101` pour Nginx ont été vérifiés dans les conteneurs.
- Le test a utilisé un hôte Windows avec 15,65 Gio et une limite Docker de 7,58 Gio. Le relevé effectué après le démarrage indiquait 0,84 Gio libres sur l'hôte. La pile entière a été validée avec un plafond de 192 Mio pour chaque tas Spring. `mvn clean verify` a réussi avec 42 tests et `ng build` a réussi à l'intérieur du build Docker.
- Le scénario via le Gateway conteneurisé a donné `401` sans jeton, `403` lorsqu'un `USER` a tenté des écritures d'administration, `201` pour les créations autorisées et `204` pour l'activation par `ADMIN`. La projection a confirmé un montant de 34,35. Les quatre refus métier de la Q10 ont été reproduits.
- Les essais Chromium sur l'interface servie par Nginx ont confirmé les connexions et les gardes des deux rôles, le total projeté d'une commande à 37,50, son activation et la mise à jour d'une fenêtre Analytics par SSE sans rechargement.

![Les quinze conteneurs sains et les contrôles d'exécution locale](docs/img/q11-docker-ps.png)

![Parcours JWT et réponses des API depuis le Gateway conteneurisé](docs/img/q11-docker-api.png)

![Commande activée dans l'interface Angular servie par Nginx](docs/img/q11-commande-admin.png)

![Fenêtres Kafka reçues et affichées en direct depuis Docker](docs/img/q11-analytics-live.png)
