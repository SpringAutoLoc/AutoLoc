# Atelier 5 : API REST, tests Postman et documentation Swagger

Projet : AutoLoc (`autoloc-api`), Spring Boot, port 8081.
Les neuf contrôleurs REST sont documentés avec SpringDoc / Swagger UI :
`/api/swagger-ui.html` et `/api/v3/api-docs`.
Une collection Postman (cas nominaux, cas 404 et cas 400) couvre les neuf
contrôleurs.

## A. Endpoints

| Contrôleur | Verbe et route | Service appelé | Succès | Erreurs |
|---|---|---|---|---|
| AgenceController | GET /api/agences | `findAll()` | 200 | — |
| AgenceController | GET /api/agences/{id} | `findById(id)` | 200 | 404 |
| AgenceController | POST /api/agences | `create(agence)` | 201 | 400 |
| AgenceController | PUT /api/agences/{id} | `update(id, agence)` | 200 | 404, 400 |
| AgenceController | DELETE /api/agences/{id} | `deleteById(id)` | 204 | 404 |
| ClientController | GET /api/clients | `findAll()` | 200 | — |
| ClientController | GET /api/clients/{id} | `findById(id)` | 200 | 404 |
| ClientController | POST /api/clients | `create(client)` | 201 | 400 |
| ClientController | PUT /api/clients/{id} | `update(id, client)` | 200 | 404, 400 |
| ClientController | DELETE /api/clients/{id} | `deleteById(id)` | 204 | 404 |
| ContratController | GET /api/contrats | `findAll()` | 200 | — |
| ContratController | GET /api/contrats/{id} | `findById(id)` | 200 | 404 |
| ContratController | POST /api/contrats | `create(contrat)` | 201 | 400 |
| ContratController | PUT /api/contrats/{id} | `update(id, contrat)` | 200 | 404, 400 |
| ContratController | DELETE /api/contrats/{id} | `deleteById(id)` | 204 | 404 |
| EmployeController | GET /api/employes | `findAll()` | 200 | — |
| EmployeController | GET /api/employes/{id} | `findById(id)` | 200 | 404 |
| EmployeController | POST /api/employes | `create(employe)` | 201 | 400 |
| EmployeController | PUT /api/employes/{id} | `update(id, employe)` | 200 | 404, 400 |
| EmployeController | DELETE /api/employes/{id} | `deleteById(id)` | 204 | 404 |
| EquipementController | GET /api/equipements | `findAll()` | 200 | — |
| EquipementController | GET /api/equipements/{id} | `findById(id)` | 200 | 404 |
| EquipementController | POST /api/equipements | `create(equipement)` | 201 | 400 |
| EquipementController | PUT /api/equipements/{id} | `update(id, equipement)` | 200 | 404, 400 |
| EquipementController | DELETE /api/equipements/{id} | `deleteById(id)` | 204 | 404 |
| MaintenanceController | GET /api/maintenances | `findAll()` | 200 | — |
| MaintenanceController | GET /api/maintenances/{id} | `findById(id)` | 200 | 404 |
| MaintenanceController | POST /api/maintenances | `create(maintenance)` | 201 | 400 |
| MaintenanceController | PUT /api/maintenances/{id} | `update(id, maintenance)` | 200 | 404, 400 |
| MaintenanceController | DELETE /api/maintenances/{id} | `deleteById(id)` | 204 | 404 |
| PaiementController | GET /api/paiements | `findAll()` | 200 | — |
| PaiementController | GET /api/paiements/{id} | `findById(id)` | 200 | 404 |
| ReservationController | GET /api/reservations | `findAll()` | 200 | — |
| ReservationController | GET /api/reservations/{id} | `findById(id)` | 200 | 404 |
| ReservationController | POST /api/reservations | `create(reservation)` | 201 | 400 |
| ReservationController | PUT /api/reservations/{id} | `update(id, reservation)` | 200 | 404, 400 |
| ReservationController | DELETE /api/reservations/{id} | `deleteById(id)` | 204 | 404 |
| VehiculeController | GET /api/vehicules | `findAll()` | 200 | — |
| VehiculeController | GET /api/vehicules/{id} | `findById(id)` | 200 | 404 |
| VehiculeController | POST /api/vehicules | `create(vehicule)` | 201 | 400 |
| VehiculeController | PUT /api/vehicules/{id} | `update(id, vehicule)` | 200 | 404, 400 |
| VehiculeController | DELETE /api/vehicules/{id} | `deleteById(id)` | 204 | 404 |

Le préfixe `/api` est défini une seule fois par
`server.servlet.context-path=/api` dans `application.properties`.
`PaiementController` est en lecture seule : un `POST /api/paiements`
renvoie 405. Les paiements sont créés via le contrat (cascade).

Les contrôleurs ne contiennent aucune logique métier : ils dépendent des
interfaces `I...Service`, injectées par constructeur. Les erreurs sont
traduites par le `GlobalExceptionHandler` : `ResourceNotFoundException`
en 404 et `IllegalArgumentException` en 400.

## B. Annotations Jackson

| Association | Annotation retenue | Justification |
|---|---|---|
| `Contrat.paiements` (côté liste) | `@JsonManagedReference("contrat-paiements")` | Composition : les paiements sont créés dans le JSON de leur contrat (`cascade = ALL`). |
| `Paiement.contrat` (côté parent) | `@JsonBackReference("contrat-paiements")` | Évite la boucle Contrat → Paiement → Contrat (`StackOverflowError`). À la désérialisation, Jackson renseigne `paiement.contrat`, donc `id_contrat` est bien enregistré en base. |
| `Agence.vehicules`, `Agence.employes` | `@JsonIgnore` | Listes du côté inverse (`mappedBy`) : véhicules et employés sont créés seuls et désignent leur agence par un identifiant. |
| `Vehicule.maintenances` | `@JsonIgnore` | Liste du côté inverse : une maintenance désigne son véhicule par un identifiant. |
| `Equipement.vehicules` | `@JsonIgnore` | Côté inverse de l'association `@ManyToMany` (le propriétaire est `Vehicule.equipements`). |
| `Client.reservations` | `@JsonIgnore` | Liste du côté inverse : une réservation désigne son client par un identifiant. |
| `Reservation.contrat` | `@JsonIgnore` | Côté inverse du `@OneToOne` (le propriétaire est `Contrat.reservation`). |

Les deux annotations de la paire Contrat / Paiement portent le même nom
(`contrat-paiements`). Les attributs propriétaires (par exemple
`Vehicule.agence`, `Employe.agence`, `Reservation.client`) ne reçoivent
aucune annotation. `@JsonBackReference` n'est volontairement pas utilisé sur
`Reservation.client` : la propriété serait ignorée à la lecture et le POST
créerait une réservation sans client.

**Différence entre `@JsonBackReference` et `@JsonIgnore`** :

- `@JsonBackReference` fonctionne avec `@JsonManagedReference` : la propriété
  est omise à l'écriture du JSON mais reconstruite à la lecture. Elle convient
  quand l'enfant est créé dans le JSON de son parent.
- `@JsonIgnore` ignore simplement la propriété, dans les deux sens. Elle
  convient quand l'enfant est créé seul et désigne son parent par un
  identifiant (ex. `{ "agence": { "idAgence": 1 } }`).

## C. Postman et Swagger

**Postman** sert à tester l'API : les requêtes sont rejouables et les
réponses vérifiées par des scripts (`pm.test`).

La collection « AutoLoc » contient un dossier par entité. Chaque dossier
comprend la liste, la création (l'identifiant créé est mémorisé dans une
variable d'environnement), la consultation, la modification, la
suppression, un cas 404 (identifiant 9999) et au moins un cas 400 (par
exemple création avec un identifiant fourni). Le dossier Contrats contient
aussi le scénario de cascade (création d'un contrat avec ses paiements, puis
`GET /api/paiements`) et le dossier Paiements une requête `POST` refusée
(405). L'environnement « local » définit la variable `baseUrl`.

Exemples rencontrés pendant les tests :

- `GET /api/contrats/9999` a d'abord renvoyé un 500 au lieu du 404 attendu.
  La trace montrait que `ResourceNotFoundException` n'était pas interceptée :
  le `GlobalExceptionHandler` manquait. Après son ajout, la même requête a
  renvoyé un 404 avec un corps JSON (statut, message, horodatage).
- La création d'un véhicule a renvoyé un 500 (`foreign key constraint
  fails`) : la variable `agenceId` pointait vers une agence supprimée
  auparavant. Il fallait recréer une agence avant de relancer la requête.
- La création d'une maintenance a renvoyé un 500 (`Detached entity passed to
  persist: Vehicule`). L'association `Maintenance.vehicule` portait
  `cascade = CascadeType.PERSIST` : Hibernate tentait de recréer un véhicule
  déjà existant. Correction : retrait du cascade, car une maintenance ne fait
  que référencer un véhicule.

**Swagger UI** sert à documenter et explorer l'API : la description est
générée à partir des contrôleurs et reste synchronisée avec le code.
Exemple rencontré : les neuf groupes (« Agences », « Clients », « Contrats »,
« Employés », « Équipements », « Maintenances », « Paiements »,
« Réservations », « Véhicules »), avec résumés et réponses documentées
(`@Tag`, `@Operation`, `@ApiResponse`), visibles sur `/api/swagger-ui.html`.

Les deux outils sont complémentaires : Postman vérifie le comportement,
Swagger le décrit.

## D. Anomalies SonarQube

Analyse réalisée avec SonarQube for IDE (clic droit sur `web.controller`
→ « Analyze with SonarQube for IDE »). Résultat initial : 22 anomalies
dans 10 fichiers.

### Anomalie 1 : enveloppe `@ApiResponses` redondante (corrigée)

- **Règle** : `java:S1710` (« Remove the 'ApiResponses' wrapper from this
  annotation group »).
- **Fichier concerné** : `ContratController`, 4 occurrences (méthodes
  `findById`, `create`, `update` et `deleteById`), puis `PaiementController`.
  Les autres contrôleurs ont été annotés directement sans l'enveloppe.
- **Explication** : depuis Java 8, une annotation répétable comme
  `@ApiResponse` peut être placée plusieurs fois sur la même méthode sans
  conteneur. L'enveloppe `@ApiResponses({ ... })` alourdit le code sans rien
  apporter.
- **Correction** : suppression de l'enveloppe, puis empilement des
  annotations `@ApiResponse`.

Avant :

```text
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Contrat trouvé"),
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
})
```

Après :

```text
@ApiResponse(responseCode = "200", description = "Contrat trouvé")
@ApiResponse(responseCode = "404", description = "Contrat introuvable")
```

- **Vérification** : après relance de l'analyse, les anomalies `S1710` ont
  disparu et Swagger UI affiche les mêmes réponses documentées.

### Anomalie 2 : import inutilisé après la correction précédente (corrigée)

- **Règle** : `java:S1128` (« Unnecessary imports should be removed »).
- **Fichier concerné** : `PaiementController`, ligne 6 :
  `import io.swagger.v3.oas.annotations.responses.ApiResponses;`.
- **Explication** : après suppression de l'enveloppe `@ApiResponses`
  (anomalie 1), l'import n'était plus utilisé. Un import inutile alourdit le
  fichier et peut tromper le lecteur sur les dépendances réelles de la
  classe.
- **Correction** : suppression de la ligne d'import.
- **Vérification** : la nouvelle analyse n'affiche plus cette anomalie pour
  `PaiementController`.

### Anomalie 3 : entité persistante exposée (non corrigée, volontaire)

- **Règle** : `java:S4684` (« Replace this persistent entity with a simple
  POJO or DTO object »).
- **Fichiers concernés** : tous les contrôleurs (les méthodes reçoivent ou
  renvoient directement des entités JPA).
- **Explication** : l'exposition directe des entités couple l'API au schéma
  de la base, expose des champs internes et impose des annotations Jackson
  (`@JsonManagedReference`, `@JsonBackReference`, `@JsonIgnore`) pour éviter
  les boucles de sérialisation.
- **Correction prévue** : introduire des DTO et la validation dans le
  package `web.dto` (Chapitre 10). Ce choix est provisoire et assumé dans
  l'énoncé de l'Atelier 5.

## E. Questions de compréhension

**1. Quel composant reçoit toutes les requêtes, et comment retrouve-t-il la
méthode du contrôleur à appeler ?**
Le `DispatcherServlet`, point d'entrée unique de Spring MVC. Il interroge le
`HandlerMapping`, qui identifie le contrôleur et la méthode à partir du verbe
HTTP et de l'URL (grâce à `@RequestMapping`, `@GetMapping`, `@PostMapping`...).

**2. Pourquoi `ContratController` dépend-il de `IContratService` et non de
`ContratRepository` ni de `ContratServiceImpl` ?**
Pour respecter l'architecture en couches : le contrôleur ne parle qu'à la
couche voisine (le service), sans accéder aux données. Dépendre de
l'interface réduit le couplage : on peut changer l'implémentation sans
toucher au contrôleur. Le contrôleur reste mince, la logique métier est dans
le service.

**3. Pourquoi un POST renvoie-t-il 201 et un DELETE 204 ? Pourquoi une
ressource absente donne-t-elle 404 et non 500 ?**
Un POST crée une ressource : 201 Created. Un DELETE réussit mais n'a rien à
renvoyer : 204 No Content (pas de corps). Une ressource absente est une erreur
du client, pas du serveur : le service lève `ResourceNotFoundException`, que
le `GlobalExceptionHandler` traduit en 404. Sans ce gestionnaire, l'exception
n'est pas interceptée et Spring répond 500 (cas observé dans l'atelier).

**4. Pourquoi `PaiementController` n'expose-t-il que des GET ? Quelle réponse
reçoit un `POST /api/paiements` ?**
Le paiement est porté par le contrat (`cascade = ALL`) : on le crée, le
modifie et le supprime via le contrat. Le contrôleur n'a donc que
`findAll()` et `findById()`. Un `POST /api/paiements` reçoit 405 Method Not
Allowed, car la route existe mais pas pour ce verbe.

**5. Quels risques présente l'exposition directe des entités JPA ? Pourquoi
`Contrat.paiements` utilise-t-il `@JsonManagedReference` alors que
`Agence.vehicules` utilise `@JsonIgnore` ?**
Risques : couplage entre l'API et le schéma de la base, champs internes
visibles, boucles de sérialisation sur les associations bidirectionnelles,
erreurs liées aux proxys LAZY (`ByteBuddyInterceptor`), et l'API change
dès que l'entité change. Les DTO résolvent ces problèmes.
`Contrat.paiements` est une vraie composition : les paiements se créent dans
le JSON de leur contrat, donc la liste doit être sérialisée et la paire
`@JsonManagedReference` / `@JsonBackReference` permet de renseigner le contrat
de chaque paiement. Pour `Agence.vehicules`, le véhicule est créé seul et
désigne son agence par un identifiant (`{ "agence": { "idAgence": 1 } }`) :
la liste côté inverse est simplement ignorée avec `@JsonIgnore`, et
l'attribut propriétaire n'a aucune annotation.