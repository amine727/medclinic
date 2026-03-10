# MedClinic

Application JavaFX + Hibernate pour la gestion d'une clinique (patients, médecins, rendez-vous, factures).

Prérequis
- Java 17 installé
- Maven installé
- MySQL (ou MariaDB) : une base `medclinic` doit être disponible (XAMPP OK)

Configuration
- Le fichier de configuration Hibernate : `src/main/resources/hibernate.cfg.xml`.
- Par défaut il pointe vers : `jdbc:mysql://localhost:3306/medclinic` avec utilisateur `root` et mot de passe vide. Adapte si nécessaire.

Commandes utiles
- Compiler le projet :

```bash
mvn -DskipTests package
```

- Lancer l'application en développement (plugin JavaFX) :

```bash
mvn javafx:run
```

- Construire un JAR ombré (uber-jar) contenant les dépendances (utile pour tests rapides) :

```bash
mvn -DskipTests package
# puis
java -jar target/MediClinic-1.0-SNAPSHOT-shaded.jar
```

Notes
- Si vous avez une installation JavaFX séparée, vous pouvez lancer depuis l'IDE en ajoutant les VM options :

```
--module-path "C:\path\to\javafx-sdk-21\lib" --add-modules javafx.controls,javafx.fxml
```

- Hibernate est configuré avec `hibernate.hbm2ddl.auto = update`, il créera/adaptera les tables automatiquement pour l'environnement de développement.

Prochaines améliorations possibles
- Validation plus poussée des champs et messages utilisateur.
- Implémentation des vues / contrôleurs pour `Médecins` et `Rendez-vous`.
- Tests unitaires et d'intégration.


