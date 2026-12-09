# Contrôle continu : réservations d'un refuge de montagne

Écrire le jeu de tests d'un système de réservation déjà codé, en appliquant les notions du cours. Durée : 3 h.

## Mise en route

Prérequis : Java 21. Le premier lancement télécharge Maven et les dépendances.

1. Choisir le numéro du groupe, noté `<GROUPE>` dans la suite (un nombre : `7`, `12`...).
2. Renommer le package `fr.esgi.refuge.grXX` en `fr.esgi.refuge.gr<GROUPE>`, dans `src/main` **et** `src/test` (refactoring de l'IDE recommandé).
3. Lancer les tests :

```bash
./mvnw test        # Windows : mvnw.cmd test
```

Le seul test fourni, `PackageDuGroupeTest`, vérifie le nom du package. Rouge avant le renommage, vert après. **Ne pas le modifier.**

## Les règles du refuge

Un refuge gardé, ouvert l'été, de **30 places** par nuit. Les randonneurs demandent des nuitées ; le gardien attribue les places, par tirage au sort quand elles manquent.

### Réservation

Une réservation : l'email du responsable, la liste des randonneurs (âge, adhérent d'un club alpin ou non), la date d'arrivée, le nombre de nuits.

Une réservation est refusée car incomplète si :

- sans email ;
- sans randonneur, ou avec plus de 30 randonneurs ;
- avec 0 nuit, ou plus de 3 nuits ;
- si l'une des nuits tombe hors saison.

Un âge négatif est refusé à la création du randonneur.

### Saison

Le refuge est accessible pour les nuits du **15 juin au 14 septembre inclus** : départ au plus tard le 15 septembre au matin.

Exemples : arrivée le 14 juin refusée, le 15 juin acceptée ; arrivée le 14 septembre pour 1 nuit acceptée, pour 2 nuits refusée.

### Prix

Montants en centimes, par randonneur et par nuit :

| Randonneur | Nuitée |
| --- | --- |
| adulte (12 ans ou plus) | 2 500 |
| enfant (moins de 12 ans) | 1 250 |
| adhérent d'un club alpin | 30 % de remise, cumulable avec le tarif enfant |

Le prix d'une réservation est la somme des nuitées de chaque randonneur, multipliée par le nombre de nuits.

### Demande et attribution

1. Une demande enregistrée a le statut `DEMANDEE`.
2. Le gardien lance l'attribution. Les demandes sont traitées **dans l'ordre du tirage au sort** :
   - si chacune de ses nuits a assez de places libres, la demande est confirmée (`CONFIRMEE`) ;
   - sinon, elle passe en liste d'attente (`EN_ATTENTE`), à la suite des réservations déjà en attente.

Un groupe trop grand n'empêche pas de confirmer un groupe plus petit tiré après lui.

### Annulation

Annuler une réservation **confirmée** rembourse selon le nombre de jours entre aujourd'hui et la date d'arrivée :

| Jours avant l'arrivée | Remboursement |
| --- | --- |
| 7 ou plus | 100 % |
| de 2 à 6 | 50 %, arrondi au centime inférieur |
| moins de 2 | rien |

Annuler une réservation demandée ou en attente ne rembourse rien. Annuler une réservation déjà annulée est refusé (`IllegalStateException`).

### Désistement

Après l'annulation d'une réservation confirmée, la liste d'attente est parcourue **dans l'ordre**. Chaque réservation qui tient désormais dans les places libres, sur toutes ses nuits, est confirmée, et son responsable est prévenu.

## Le code

Package `fr.esgi.refuge.gr<GROUPE>` :

| Classe | Rôle |
| --- | --- |
| `domaine.Randonneur` | âge et adhésion d'un randonneur |
| `domaine.Tarif` | prix d'une nuitée pour un randonneur |
| `domaine.Saison` | dit si une nuit est dans la saison |
| `domaine.Reservation`, `domaine.Statut` | une réservation : validation, nuits occupées, prix, statut, rang en liste d'attente |
| `domaine.Planning` | places libres nuit par nuit, d'après les réservations confirmées |
| `domaine.PolitiqueAnnulation` | montant remboursé selon le délai |
| `domaine.ReservationRepository` | interface : enregistrement et lecture des réservations |
| `domaine.Tirage` | interface : ordonne les demandes avant l'attribution |
| `domaine.Notifier` | interface : prévient le responsable d'une confirmation depuis la liste d'attente |
| `application.RefugeService` | les cas d'usage : demander, attribuer, annuler. Reçoit un repository, un tirage, un notifier et une horloge (`java.time.Clock`) |
| `infrastructure.TirageAleatoire` | tirage au sort : mélange les demandes avec un `Random` |
| `infrastructure.FichierReservationRepository`, `infrastructure.ConsoleNotifier` | fichier texte, affichage console. **Hors sujet** : non notés (test de `FichierReservationRepository` en bonus) |

## Exercices

Tous les tests vont dans `src/test`. Traiter les exercices dans l'ordre. Les repères de temps sont indicatifs : un exercice qui déborde largement est à laisser pour passer au suivant.

| Repère | Étape |
| --- | --- |
| 0:00 à 0:20 | mise en route, lecture des règles et du code |
| 0:20 à 1:00 | exercice 1 |
| 1:00 à 1:30 | exercice 2 |
| 1:30 à 2:00 | exercice 3 |
| 2:00 à 2:30 | exercice 4 |
| 2:30 à 2:50 | exercices 5 et 6 |
| 2:50 à 3:00 | rendu |

### 1. Un harnais pour trouver les 3 défauts

Le code contient **3 bugs** : il ne respecte pas les règles décrites plus haut.

Construire un harnais de tests qui vérifie ces règles, cas limites compris. Pour chaque défaut :

1. écrire le test qui le révèle et le voir rouge ;
2. corriger le code ;
3. voir le test vert, et garder le test.

Règles à couvrir :

- prix : adulte, enfant, adhérent, cumul enfant et adhérent, total sur plusieurs nuits ;
- saison ;
- attribution : demande confirmée, demande en attente, petit groupe confirmé après un grand qui ne tient pas ;
- annulation : les trois paliers de remboursement ;
- désistement.

Cas limites : tester chaque frontière **des deux côtés** (exemple : 11 ans et 12 ans), au moins quatre frontières. Les règles en contiennent bien plus.

Indices :

- les 3 défauts sont dans trois classes différentes ;
- deux sont des erreurs de frontière : un seuil du bon côté, l'autre non ;
- le troisième n'apparaît qu'en enchaînant plusieurs cas d'usage de `RefugeService`, avec des groupes de tailles différentes.

**Terminé quand** : les 3 bugs sont corrigés, chacun vérifié par au moins un test ; chaque règle ci-dessus a au moins un test.

### 2. Choisir ses cas

Compléter le harnais :

- les cas d'erreur, au moins cinq : création d'une réservation incomplète ou d'un randonneur d'âge négatif (`IllegalArgumentException`), annulation d'une réservation déjà annulée (`IllegalStateException`). Vérifier le type d'exception, pas seulement qu'une exception est levée ;
- au moins un test de propriété : une règle vraie pour toute entrée, vérifiée sur beaucoup de cas, avec un message d'échec qui donne le cas fautif. Chercher une contrainte que le refuge garantit quelles que soient les demandes, ou une relation entre deux calculs (prix, remboursement, attribution).

**Terminé quand** : cinq cas d'erreur, type vérifié, et une propriété dont l'échec désigne le cas fautif.

### 3. Maîtriser le hasard et le temps

`RefugeService` reçoit son tirage et son horloge : les tests choisissent lesquels lui donner.

- L'attribution, avec un résultat exact, sans dépendre du tirage au sort : le statut attendu de **chaque** demande, dans un cas où les places manquent (c'est là que l'ordre du tirage décide).
- L'annulation, avec un résultat exact, quel que soit le jour où les tests sont lancés : un délai connu, à chaque palier de remboursement.

**Terminé quand** : les tests d'attribution et d'annulation donnent le même verdict à chaque exécution, quel que soit le jour.

### 4. Les test doubles

Tester `RefugeService` sans fichier ni console, avec des doubles écrits à la main : demande, attribution, annulation, désistement et notification. Choisir le double adapté à chaque besoin et le nommer selon sa catégorie (`XxxDummy`, `XxxStub`, `XxxSpy`, `XxxMock`, `XxxFake`) : le nom doit correspondre à ce que fait la classe.

Comportements à vérifier :

- après un désistement, le bon responsable est prévenu, une seule fois ;
- après l'annulation d'une réservation qui n'était pas confirmée, personne n'est prévenu.

**Terminé quand** : aucun test de `RefugeService` n'utilise `FichierReservationRepository` ni `ConsoleNotifier`, et chaque double porte le nom de sa catégorie.

### 5. Les données de test

Rendre lisibles les états initiaux des tests : helpers, assertions maison, builders, personas, scénarios. Une valeur visible dans un test est une valeur qui compte.

Exemples de cibles : une réservation valide par défaut dont un test ne change que ce qui l'intéresse ; des randonneurs types (une famille, un groupe de club, un randonneur seul) ; un scénario à plusieurs groupes pour l'attribution.

**Terminé quand** : plus de liste de `new Randonneur(...)` ni de date recopiée d'un test à l'autre.

### 6. Une règle d'architecture

Écrire **une ou deux** règles ArchUnit, au choix, qui gardent une décision de structure du code. Chaque règle donne sa raison (`because`).

Partir de l'organisation en packages (`domaine`, `application`, `infrastructure`) : quelle décision un développeur pressé pourrait-il casser sans s'en rendre compte ? Une règle qui ne vise qu'une classe nommée, ou qui ne protège rien, ne suffit pas.

**Terminé quand** : la règle passe au vert et son `because` dit quelle décision elle protège.

### Tout au long

Des tests :

- lisibles : un comportement par test, un nom qui décrit ce comportement ;
- rapides, indépendants les uns des autres, répétables : même verdict à chaque exécution, quel que soit l'ordre, le jour ou la machine ;
- qui portent leur verdict : une assertion, pas un affichage à lire.

Contraintes :

- Pas de Mockito ni d'autre framework de mocking.
- Pas de nouvelle dépendance : le `pom.xml` ne fait pas partie du rendu, seules JUnit 5, AssertJ et ArchUnit sont disponibles.
- `./mvnw test` vert à la fin, `PackageDuGroupeTest` compris.

## Rendu

Une archive **zip** (aucun autre format accepté), nommée `refuge26-gr-<GROUPE>.zip`, contenant **uniquement** :

- le répertoire `src/` ;
- un fichier `participants-gr-<GROUPE>.txt` : le nom des membres du groupe, un nom par ligne.

Exemple pour le groupe 7 :

```bash
zip -r refuge26-gr-7.zip src participants-gr-7.txt
```

```powershell
Compress-Archive -Path src, participants-gr-7.txt -DestinationPath refuge26-gr-7.zip
```

## Critères d'évaluation

La note porte sur les tests : les 3 défauts révélés et corrigés, la couverture des règles, la mise en œuvre de chaque exercice, la qualité des tests (lisibles, rapides, indépendants, répétables, avec un verdict). Le respect des consignes de rendu (nom de l'archive, contenu, package) fait partie de la note.
