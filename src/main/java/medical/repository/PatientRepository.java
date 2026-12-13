package medical.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import medical.config.Database;
import medical.model.Patient;

/**
 * Acces manuel a la table patient (JDBC + SQL).
 * L'identifiant id_patient est genere par la base via la table compteur.
 */
public class PatientRepository {

    private static final String COLONNES =
            "id_patient, nom, prenom, date_naissance, sexe, adresse, etat_civil, cree_le";

    public List<Patient> rechercher(String terme) {
        boolean filtre = terme != null && !terme.isBlank();
        String sql = "SELECT " + COLONNES + " FROM patient";
        if (filtre) {
            sql += " WHERE nom LIKE ? OR prenom LIKE ? OR id_patient LIKE ?";
        }
        sql += " ORDER BY id_patient";

        try (Connection connexion = Database.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            if (filtre) {
                String motif = "%" + terme.trim() + "%";
                requete.setString(1, motif);
                requete.setString(2, motif);
                requete.setString(3, motif);
            }

            List<Patient> patients = new ArrayList<>();
            try (ResultSet resultat = requete.executeQuery()) {
                while (resultat.next()) {
                    patients.add(mapper(resultat));
                }
            }
            return patients;
        } catch (SQLException e) {
            throw new IllegalStateException("Recherche des patients impossible.", e);
        }
    }

    public Patient trouver(String idPatient) {
        String sql = "SELECT " + COLONNES + " FROM patient WHERE id_patient = ?";

        try (Connection connexion = Database.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, idPatient);

            try (ResultSet resultat = requete.executeQuery()) {
                return resultat.next() ? mapper(resultat) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Recherche du patient impossible.", e);
        }
    }

    public Patient creer(Patient patient) {
        try (Connection connexion = Database.getConnection()) {
            connexion.setAutoCommit(false);

            try {
                long numero = prochainNumero(connexion);
                patient.setIdPatient(String.format("PAT%04d", numero));
                patient.setCreeLe(LocalDate.now().toString());

                String sql = "INSERT INTO patient (" + COLONNES + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement requete = connexion.prepareStatement(sql)) {
                    requete.setString(1, patient.getIdPatient());
                    requete.setString(2, patient.getNom());
                    requete.setString(3, patient.getPrenom());
                    requete.setString(4, patient.getDateNaissance());
                    requete.setString(5, patient.getSexe());
                    requete.setString(6, patient.getAdresse());
                    requete.setString(7, patient.getEtatCivil());
                    requete.setString(8, patient.getCreeLe());
                    requete.executeUpdate();
                }

                connexion.commit();
                return patient;
            } catch (SQLException e) {
                connexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Creation du patient impossible.", e);
        }
    }

    public void modifier(Patient patient) {
        String sql = "UPDATE patient SET nom = ?, prenom = ?, date_naissance = ?, sexe = ?, "
                + "adresse = ?, etat_civil = ? WHERE id_patient = ?";

        try (Connection connexion = Database.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, patient.getNom());
            requete.setString(2, patient.getPrenom());
            requete.setString(3, patient.getDateNaissance());
            requete.setString(4, patient.getSexe());
            requete.setString(5, patient.getAdresse());
            requete.setString(6, patient.getEtatCivil());
            requete.setString(7, patient.getIdPatient());
            requete.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Modification du patient impossible.", e);
        }
    }

    public void supprimer(String idPatient) {
        try (Connection connexion = Database.getConnection();
             PreparedStatement requete = connexion.prepareStatement(
                     "DELETE FROM patient WHERE id_patient = ?")) {
            requete.setString(1, idPatient);
            requete.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Suppression du patient impossible.", e);
        }
    }

    private long prochainNumero(Connection connexion) throws SQLException {
        try (PreparedStatement miseAJour = connexion.prepareStatement(
                "UPDATE compteur SET valeur = valeur + 1 WHERE nom = 'patient'")) {
            miseAJour.executeUpdate();
        }

        try (PreparedStatement selection = connexion.prepareStatement(
                "SELECT valeur FROM compteur WHERE nom = 'patient'");
             ResultSet resultat = selection.executeQuery()) {
            resultat.next();
            return resultat.getLong(1);
        }
    }

    private Patient mapper(ResultSet resultat) throws SQLException {
        Patient patient = new Patient();
        patient.setIdPatient(resultat.getString("id_patient"));
        patient.setNom(resultat.getString("nom"));
        patient.setPrenom(resultat.getString("prenom"));
        patient.setDateNaissance(resultat.getString("date_naissance"));
        patient.setSexe(resultat.getString("sexe"));
        patient.setAdresse(resultat.getString("adresse"));
        patient.setEtatCivil(resultat.getString("etat_civil"));
        patient.setCreeLe(resultat.getString("cree_le"));
        return patient;
    }
}
