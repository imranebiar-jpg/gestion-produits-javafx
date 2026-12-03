# Exercice 2 Java - Traitement de fichiers JSON & Dashboard JavaFX

Application Java permettant de lire des fichiers JSON contenant des produits depuis le dossier `input`, de les persister dans une base de données MySQL, de déplacer les fichiers traités vers `output` (ou `Error` en cas d'erreur), et d'afficher un tableau de bord avec JavaFX.

## Fonctionnalités

1. **Exception personnalisée non contrôlée** : `MalformedFileException` (`extends RuntimeException`).
2. **Lecture du dossier `input`** : recherche des fichiers `.json`.
3. **Parsing JSON** : lecture et conversion du contenu en `List<Produit>` avec Jackson, avec validation des champs.
4. **Persistance en base de données (MySQL / JDBC)** : insertion des produits dans la table `produits` (`produits_db`).
5. **Gestion des fichiers** : déplacement vers `output/` si le traitement réussit, sinon vers `Error/`.
6. **Dashboard JavaFX** : statistiques (nombre de produits, valeur du stock, compteurs de fichiers), `TableView` des produits et `PieChart` par catégorie.

## Prérequis

- Java 21+
- Maven
- MySQL (ex: via XAMPP sur `localhost:3306`, utilisateur `root`, mot de passe vide)

## Lancement

1. Démarrer **MySQL** dans XAMPP.
2. Exécuter le projet :
   ```bash
   mvn javafx:run
   ```
3. Cliquer sur **Traiter dossier input** dans le dashboard pour importer `input/produits.json`.

## Tests

```bash
mvn test
```
