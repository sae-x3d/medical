package medical.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import medical.config.Database;
import medical.model.Role;
import medical.model.Utilisateur;
import medical.util.Password;

/**
 * Acces manuel a la table utilisateur (JDBC + SQL).
 */
public class UtilisateurRepository {

    public Utilisateur trouverParLogin(String login) {
        String sql = "SELECT id, login, mot_de_passe, role, nom FROM utilisateur WHERE login = ?";

        try (Connection connexion = Database.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, login);

            try (ResultSet resultat = requete.executeQuery()) {
                return resultat.next() ? mapper(resultat) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Recherche de l'utilisateur impossible.", e);
        }
    }

    public void creerUtilisateursParDefaut() {
        if (compter() > 0) {
            return;
        }

        creer("medecin1", "medecin123", Role.MEDECIN, "Docteur Rakoto");
        creer("patient1", "patient123", Role.PATIENT, "Patient Rasoa");
    }

    private long compter() {
        try (Connection connexion = Database.getConnection();
             PreparedStatement requete = connexion.prepareStatement("SELECT COUNT(*) FROM utilisateur");
             ResultSet resultat = requete.executeQuery()) {
            resultat.next();
            return resultat.getLong(1);
        } catch (SQLException e) {
            throw new IllegalStateException("Comptage des utilisateurs impossible.", e);
        }
    }

    private void creer(String login, String motDePasse, Role role, String nom) {
        String sql = "INSERT INTO utilisateur (login, mot_de_passe, role, nom) VALUES (?, ?, ?, ?)";

        try (Connection connexion = Database.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, login);
            requete.setString(2, Password.hacher(motDePasse));
            requete.setString(3, role.name());
            requete.setString(4, nom);
            requete.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Creation de l'utilisateur " + login + " impossible.", e);
        }
    }

    private Utilisateur mapper(ResultSet resultat) throws SQLException {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(resultat.getLong("id"));
        utilisateur.setLogin(resultat.getString("login"));
        utilisateur.setMotDePasse(resultat.getString("mot_de_passe"));
        utilisateur.setRole(Role.valueOf(resultat.getString("role")));
        utilisateur.setNom(resultat.getString("nom"));
        return utilisateur;
    }
}
