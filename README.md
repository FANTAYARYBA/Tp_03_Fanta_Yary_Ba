# TP 03 — Application de Gestion de Contacts avec Formulaire

Application web JEE (Servlets) permettant de gérer une liste de contacts
en mémoire (CRUD simplifié), avec persistance en session HTTP.

## Structure du projet

```
tp03-contacts/
├── pom.xml
└── src/main/
    ├── java/sn/supdeco/tp03/
    │   ├── model/Contact.java          -> classe Contact (nom, prenom, telephone, email)
    │   ├── servlet/ContactServlet.java -> servlet unique (liste, ajouter, supprimer, rechercher)
    │   └── filter/EncodingFilter.java  -> force l'encodage UTF-8 sur toutes les requêtes
    └── webapp/
        ├── index.html                  -> redirige vers la liste des contacts
        └── WEB-INF/web.xml
```

## Fonctionnalités couvertes

| Consigne | Implémentation |
|---|---|
| 12. Classe `Contact` avec getters/setters | `Contact.java` |
| 13. `ContactServlet` avec paramètre `action` | `action=liste`, `action=ajouter`, `doPost()`, `action=supprimer&id=X` |
| 14. Stockage en session HTTP | Liste stockée dans `HttpSession` (attribut `contacts`) |
| 15. Encodage UTF-8 | `EncodingFilter` (filtre global) + `setCharacterEncoding("UTF-8")` dans la servlet |
| 16. Validation simple | Tous les champs vérifiés non vides dans `doPost()`, message d'erreur réaffiché sur le formulaire |
| 17. BONUS — recherche par nom | `action=rechercher&nom=...` (recherche insensible à la casse, sur nom et prénom) |

## Comment lancer le projet

### Prérequis
- JDK 11+
- Apache Maven
- Un serveur Tomcat 9+ (ou tout conteneur compatible Servlet 4.0)

### Étapes

**Option A — Sans installer Tomcat séparément (recommandé, le plus simple) :**

```bash
mvn org.apache.tomcat.maven:tomcat7-maven-plugin:2.2:run
```

⚠️ Le raccourci `mvn tomcat7:run` ne fonctionne pas sur certaines configurations
Maven (erreur `No plugin found for prefix 'tomcat7'`) : utilisez bien la commande
complète ci-dessus avec le nom du plugin en entier.

La première exécution télécharge Tomcat embarqué et les dépendances (1-3 minutes).
Attendez de voir dans la console une ligne du type :
```
INFO: Starting ProtocolHandler ["http-bio-8080"]
```
Puis ouvrez dans le navigateur :
```
http://localhost:8080/tp03-contacts/
```
(redirige automatiquement vers `contact?action=liste`)

Pour arrêter le serveur : `Ctrl + C` dans le terminal.

**Option B — Avec un Tomcat déjà installé :**

1. Compiler et générer le `.war` :
   ```bash
   mvn clean package
   ```
   Le fichier `target/tp03-contacts.war` est généré.

2. Déployer :
   - Copier `tp03-contacts.war` dans le dossier `webapps/` de Tomcat, **ou**
   - Déployer via l'interface d'administration Tomcat (Tomcat Manager).

3. Démarrer Tomcat puis ouvrir dans le navigateur :
   ```
   http://localhost:8080/tp03-contacts/
   ```

### URLs disponibles

- `GET /contact?action=liste` → affiche tous les contacts
- `GET /contact?action=ajouter` → affiche le formulaire d'ajout
- `POST /contact` → traite le formulaire et redirige vers la liste
- `GET /contact?action=supprimer&id=X` → supprime le contact n° X
- `GET /contact?action=rechercher&nom=...` → (BONUS) recherche par nom/prénom

## Test de l'encodage UTF-8

Ajoutez un contact avec un prénom accentué (ex : `Ibrahima`, `Aïssatou`) :
l'affichage dans la liste doit conserver les accents correctement grâce au
filtre `EncodingFilter` et à `response.setContentType("text/html;charset=UTF-8")`.

## Test de la validation

Essayez de soumettre le formulaire d'ajout avec un champ vide : un message
d'erreur s'affiche et le formulaire est réaffiché avec les valeurs déjà saisies.
