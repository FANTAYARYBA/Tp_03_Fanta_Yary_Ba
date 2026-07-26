package sn.supdeco.tp03.servlet;

import sn.supdeco.tp03.model.Contact;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet unique gerant toute l'application de contacts (CRUD simplifie en memoire).
 * Actions supportees via le parametre 'action' :
 *  - liste      : affiche tous les contacts
 *  - ajouter    : affiche le formulaire d'ajout
 *  - supprimer  : supprime un contact (via id)
 *  - rechercher : (BONUS) recherche un contact par nom
 *  - doPost()   : traite la soumission du formulaire d'ajout
 */
@WebServlet("/contact")
public class ContactServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String SESSION_CONTACTS = "contacts";
    private static final String SESSION_ID_COUNTER = "idCounter";

    // ------------------------------------------------------------------
    // GET : dispatch selon l'action
    // ------------------------------------------------------------------
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Gestion de l'encodage UTF-8 (prenoms avec accents : Ibrahima, Aissatou...)
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");
        if (action == null) {
            action = "liste";
        }

        switch (action) {
            case "ajouter":
                afficherFormulaire(request, response, null);
                break;
            case "supprimer":
                supprimerContact(request, response);
                break;
            case "rechercher":
                rechercherContacts(request, response);
                break;
            case "liste":
            default:
                afficherListe(request, response, getContacts(request.getSession()), null);
                break;
        }
    }

    // ------------------------------------------------------------------
    // POST : traite le formulaire d'ajout
    // ------------------------------------------------------------------
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // IMPORTANT : setCharacterEncoding AVANT de lire les parametres
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String nom = request.getParameter("nom");
        String prenom = request.getParameter("prenom");
        String telephone = request.getParameter("telephone");
        String email = request.getParameter("email");

        // Validation simple : tous les champs sont obligatoires
        if (estVide(nom) || estVide(prenom) || estVide(telephone) || estVide(email)) {
            afficherFormulaire(request, response, "Tous les champs sont obligatoires.");
            return;
        }

        HttpSession session = request.getSession();
        List<Contact> contacts = getContacts(session);

        int nouvelId = prochainId(session);
        Contact contact = new Contact(nouvelId, nom.trim(), prenom.trim(), telephone.trim(), email.trim());
        contacts.add(contact);
        session.setAttribute(SESSION_CONTACTS, contacts);

        // Redirige vers la liste (pattern Post/Redirect/Get)
        response.sendRedirect(request.getContextPath() + "/contact?action=liste");
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private void supprimerContact(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        List<Contact> contacts = getContacts(session);

        String idParam = request.getParameter("id");
        String message = null;
        try {
            int id = Integer.parseInt(idParam);
            boolean supprime = contacts.removeIf(c -> c.getId() == id);
            if (!supprime) {
                message = "Contact introuvable (id=" + id + ").";
            }
        } catch (NumberFormatException e) {
            message = "Identifiant invalide.";
        }
        session.setAttribute(SESSION_CONTACTS, contacts);
        response.sendRedirect(request.getContextPath() + "/contact?action=liste");
    }

    private void rechercherContacts(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String nom = request.getParameter("nom");
        List<Contact> contacts = getContacts(request.getSession());

        if (estVide(nom)) {
            afficherListe(request, response, contacts, null);
            return;
        }

        String recherche = nom.trim().toLowerCase();
        List<Contact> resultats = new ArrayList<>();
        for (Contact c : contacts) {
            if ((c.getNom() != null && c.getNom().toLowerCase().contains(recherche))
                    || (c.getPrenom() != null && c.getPrenom().toLowerCase().contains(recherche))) {
                resultats.add(c);
            }
        }
        afficherListe(request, response, resultats, nom);
    }

    // ------------------------------------------------------------------
    // Utilitaires session
    // ------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private List<Contact> getContacts(HttpSession session) {
        List<Contact> contacts = (List<Contact>) session.getAttribute(SESSION_CONTACTS);
        if (contacts == null) {
            contacts = new ArrayList<>();
            session.setAttribute(SESSION_CONTACTS, contacts);
        }
        return contacts;
    }

    private int prochainId(HttpSession session) {
        Integer compteur = (Integer) session.getAttribute(SESSION_ID_COUNTER);
        if (compteur == null) {
            compteur = 0;
        }
        compteur = compteur + 1;
        session.setAttribute(SESSION_ID_COUNTER, compteur);
        return compteur;
    }

    private boolean estVide(String valeur) {
        return valeur == null || valeur.trim().isEmpty();
    }

    // ------------------------------------------------------------------
    // Vues HTML (generees directement pour rester dans une seule servlet)
    // ------------------------------------------------------------------

    private String entete(String titre) {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"fr\">\n" +
                "<head>\n" +
                "  <meta charset=\"UTF-8\">\n" +
                "  <title>" + titre + "</title>\n" +
                "  <style>\n" +
                "    body { font-family: Arial, sans-serif; background:#f4f6f8; margin:0; padding:30px; }\n" +
                "    .conteneur { max-width: 800px; margin:auto; background:#fff; padding:25px 30px; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.1);}\n" +
                "    h1 { color:#1e6b3c; }\n" +
                "    table { width:100%; border-collapse: collapse; margin-top:15px; }\n" +
                "    th, td { padding:10px; border-bottom:1px solid #ddd; text-align:left; }\n" +
                "    th { background:#1e6b3c; color:#fff; }\n" +
                "    tr:hover { background:#f1f1f1; }\n" +
                "    a.bouton, button { display:inline-block; background:#1e6b3c; color:#fff; padding:8px 14px; border:none; border-radius:5px; text-decoration:none; cursor:pointer; font-size:14px; }\n" +
                "    a.bouton.supprimer { background:#c0392b; }\n" +
                "    a.bouton.supprimer:hover { background:#922b21; }\n" +
                "    a.bouton:hover { background:#155a30; }\n" +
                "    form.formulaire label { display:block; margin-top:12px; font-weight:bold; }\n" +
                "    form.formulaire input { width:100%; padding:8px; box-sizing:border-box; margin-top:4px; border:1px solid #ccc; border-radius:4px; }\n" +
                "    .erreur { background:#fdecea; color:#c0392b; padding:10px; border-radius:5px; margin-top:10px; }\n" +
                "    .barre { display:flex; justify-content: space-between; align-items:center; margin-bottom: 10px; }\n" +
                "    .recherche { margin-top: 15px; display:flex; gap:8px; }\n" +
                "    .recherche input { flex:1; padding:8px; border:1px solid #ccc; border-radius:4px; }\n" +
                "  </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "<div class=\"conteneur\">\n";
    }

    private String pied() {
        return "</div>\n</body>\n</html>";
    }

    private void afficherListe(HttpServletRequest request, HttpServletResponse response,
                                List<Contact> contacts, String rechercheEnCours) throws IOException {
        PrintWriter out = response.getWriter();
        String ctx = request.getContextPath();

        StringBuilder html = new StringBuilder();
        html.append(entete("Liste des contacts"));
        html.append("<div class=\"barre\"><h1>Liste des contacts</h1>")
                .append("<a class=\"bouton\" href=\"").append(ctx).append("/contact?action=ajouter\">+ Ajouter</a></div>");

        // Formulaire de recherche (BONUS)
        html.append("<form class=\"recherche\" method=\"get\" action=\"").append(ctx).append("/contact\">")
                .append("<input type=\"hidden\" name=\"action\" value=\"rechercher\">")
                .append("<input type=\"text\" name=\"nom\" placeholder=\"Rechercher par nom ou prenom...\" value=\"")
                .append(rechercheEnCours != null ? echapper(rechercheEnCours) : "").append("\">")
                .append("<button type=\"submit\">Rechercher</button>");
        if (rechercheEnCours != null) {
            html.append(" <a class=\"bouton\" style=\"background:#888;\" href=\"").append(ctx)
                    .append("/contact?action=liste\">Reinitialiser</a>");
        }
        html.append("</form>");

        if (contacts.isEmpty()) {
            html.append("<p>Aucun contact ")
                    .append(rechercheEnCours != null ? "ne correspond a la recherche." : "enregistre pour le moment.")
                    .append("</p>");
        } else {
            html.append("<table><tr><th>#</th><th>Nom</th><th>Prenom</th><th>Telephone</th><th>Email</th><th>Action</th></tr>");
            for (Contact c : contacts) {
                html.append("<tr>")
                        .append("<td>").append(c.getId()).append("</td>")
                        .append("<td>").append(echapper(c.getNom())).append("</td>")
                        .append("<td>").append(echapper(c.getPrenom())).append("</td>")
                        .append("<td>").append(echapper(c.getTelephone())).append("</td>")
                        .append("<td>").append(echapper(c.getEmail())).append("</td>")
                        .append("<td><a class=\"bouton supprimer\" href=\"").append(ctx)
                        .append("/contact?action=supprimer&id=").append(c.getId())
                        .append("\" onclick=\"return confirm('Supprimer ce contact ?');\">Supprimer</a></td>")
                        .append("</tr>");
            }
            html.append("</table>");
        }

        html.append(pied());
        out.print(html);
        out.flush();
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response, String erreur)
            throws IOException {
        PrintWriter out = response.getWriter();
        String ctx = request.getContextPath();

        StringBuilder html = new StringBuilder();
        html.append(entete("Ajouter un contact"));
        html.append("<h1>Ajouter un contact</h1>");

        if (erreur != null) {
            html.append("<div class=\"erreur\">").append(echapper(erreur)).append("</div>");
        }

        html.append("<form class=\"formulaire\" method=\"post\" action=\"").append(ctx).append("/contact\">")
                .append("<label for=\"nom\">Nom *</label>")
                .append("<input type=\"text\" id=\"nom\" name=\"nom\" value=\"")
                .append(request.getParameter("nom") != null ? echapper(request.getParameter("nom")) : "")
                .append("\">")
                .append("<label for=\"prenom\">Prenom *</label>")
                .append("<input type=\"text\" id=\"prenom\" name=\"prenom\" value=\"")
                .append(request.getParameter("prenom") != null ? echapper(request.getParameter("prenom")) : "")
                .append("\">")
                .append("<label for=\"telephone\">Telephone *</label>")
                .append("<input type=\"text\" id=\"telephone\" name=\"telephone\" value=\"")
                .append(request.getParameter("telephone") != null ? echapper(request.getParameter("telephone")) : "")
                .append("\">")
                .append("<label for=\"email\">Email *</label>")
                .append("<input type=\"email\" id=\"email\" name=\"email\" value=\"")
                .append(request.getParameter("email") != null ? echapper(request.getParameter("email")) : "")
                .append("\">")
                .append("<div style=\"margin-top:18px;\">")
                .append("<button type=\"submit\">Enregistrer</button> ")
                .append("<a class=\"bouton\" style=\"background:#888;\" href=\"").append(ctx)
                .append("/contact?action=liste\">Annuler</a>")
                .append("</div>")
                .append("</form>");

        html.append(pied());
        out.print(html);
        out.flush();
    }

    /** Echappement basique pour eviter les injections HTML dans les champs affiches. */
    private String echapper(String valeur) {
        if (valeur == null) return "";
        return valeur.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
