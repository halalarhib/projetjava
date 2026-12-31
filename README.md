# larbi moul tilifonate

Plateforme de gestion de boutiques de réparation : Java 17, Swing, MySQL (XAMPP).

## Lancer le projet

1. **XAMPP** : installez-le depuis apachefriends.org, ouvrez *XAMPP Control Panel*, cliquez sur **Start** à côté de **MySQL**.
2. **Eclipse** : *File > Import > Maven > Existing Maven Projects*, choisissez ce dossier, puis *Finish*.
   Si le projet est déjà ouvert : clic droit > *Refresh*, puis *Maven > Update Project*.
   Le premier import télécharge les bibliothèques (Internet nécessaire).
3. Ouvrez `src/main/java/ma/larbi/reparation/Application.java`, clic droit > *Run As > Java Application*.

La base `larbi_reparation` est créée toute seule au premier lancement, avec des données de démonstration.
Elle se consulte dans phpMyAdmin (démarrez aussi Apache dans XAMPP) : http://localhost/phpmyadmin

Pour repartir de zéro : supprimez la base `larbi_reparation` dans phpMyAdmin et relancez l'application.
Port, utilisateur ou mot de passe MySQL différents : modifiez `src/main/resources/bdd.properties`.

## Comptes de démonstration

Mot de passe pour tous : `Demo2026!` (à changer avant toute utilisation réelle)

| Login | Rôle |
|---|---|
| `nadia@larbimoultilifonate.ma` | Propriétaire |
| `youssef.benali` | Réparateur, avec des réparations |
| `salma.idrissi` | Réparateur, avec des réparations |
| `karim.tazi` | Réparateur, première connexion et caisse vide |
| `omar.fassi` | Réparateur, compte désactivé |

Suivi client, sans compte : code `REP-2026-0042`.

## Qui travaille où

Tout est dans `src/main/java/ma/larbi/reparation`.

| Membre | Module | Paquet |
|---|---|---|
| Hala Larhib | Authentification, suivi public | `authentification` |
| Hakim Hafraoui | Boutiques | `boutique` |
| Hind Bousshid | Caisses et prêts | `caisse` |
| Hamza El Mouslim | Réparations | `reparations` |
| Mohammed El Fen | Réparateurs | `reparateur` |
| Commun | Classes du diagramme | `modele` |
| Commun | Base de données, contrôles de saisie | `commun` |
| Commun | Composants Swing, fenêtre, menu | `ui` |
| Commun | Tableau de bord du propriétaire | `tableaudebord` |

Dans chaque module, les classes `...Service` contiennent les règles et le SQL, les classes `...Page` les écrans.

## Du diagramme de classes au code

| Méthode du diagramme | Où elle se trouve |
|---|---|
| `Proprietaire.creerBoutique` | `BoutiqueService.creer` |
| `Proprietaire.recruterReparateur`, `modifierReparateur`, `desactiverReparateur` | `ReparateurService.recruter`, `modifier`, `changerActif` |
| (ajout) mot de passe oublié d'un réparateur | `ReparateurService.reinitialiserMotDePasse` |
| `Proprietaire.consulterCaisses` | `CaisseService.listerPourProprietaire` |
| `Proprietaire.suivreActivite` | `TableauDeBordService.suivreActivite` |
| `Reparateur.creerReparation`, `changerEtatAppareil`, `annulerReparation`, `livrerReparation` | `ReparationService` |
| `Reparateur.emprunter`, `Pret.rembourser` | `PretService` |
| `Utilisateur.seDeconnecter` | `Fenetre.seDeconnecter` |
| Les autres | Même nom, dans `modele` |

Ajouts par rapport au diagramme : ville de la boutique et modèle de l'appareil (présents dans la maquette Figma),
nom du prêteur, libellé d'un mouvement, historique des clôtures.

## Règles de gestion retenues

- Après la création d'une boutique, l'application propose de recruter tout de suite un réparateur dans cette boutique.
- Le propriétaire peut réinitialiser le mot de passe d'un réparateur actif. Le réparateur en choisit un nouveau à sa prochaine connexion.
- L'avance est encaissée à la création de la réparation, le reste à la livraison.
- L'annulation rend l'avance au client. Si la caisse est trop vide, il faut d'abord emprunter.
- Le **pourcentage** est la part du **réparateur**. Part du propriétaire = recettes × (100 − pourcentage) / 100.
- Les prêts et l'argent ajouté ou retiré à la main ne comptent pas dans les recettes.
- La clôture exige un écart de 0 avec l'argent compté et aucun prêt en cours. La part du propriétaire sort alors de la caisse.

## Tests

Clic droit sur `ScenarioTest` > *Run As > JUnit Test*, MySQL démarré. Les tests utilisent une base séparée,
`larbi_reparation_test`, qu'ils effacent et recréent : vos données ne sont pas touchées.
