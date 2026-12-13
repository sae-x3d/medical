package medical.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Point d'acces unique a la base PostgreSQL.
 * Connexion manuelle via JDBC, aucune couche ORM.
 */
public final class Database {

    private static final String URL_PAR_DEFAUT = "jdbc:postgresql://localhost:5432/medical";

    private static String url;
    private static String utilisateur;
    private static String motDePasse;

    private Database() {
    }

    public static synchronized void initialiser(String urlConfiguree,
                                                String utilisateurConfigure,
                                                String motDePasseConfigure) {
        if (url != null) {
            return;
        }

        chargerPilote();
        url = valueOr(urlConfiguree, URL_PAR_DEFAUT);
        utilisateur = valueOr(utilisateurConfigure, "postgres");
        motDePasse = motDePasseConfigure != null ? motDePasseConfigure : "";
        creerSchema();
    }

    public static Connection getConnection() throws SQLException {
        if (url == null) {
            throw new IllegalStateException("La base de donnees n'est pas initialisee.");
        }
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

    private static String valueOr(String valeur, String defaut) {
        return valeur != null && !valeur.isBlank() ? valeur.trim() : defaut;
    }

    private static void chargerPilote() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote PostgreSQL introuvable.", e);
        }
    }

    private static void creerSchema() {
        String[] scripts = {
            """
            CREATE TABLE IF NOT EXISTS utilisateur (
                id BIGSERIAL PRIMARY KEY,
                login TEXT NOT NULL UNIQUE,
                mot_de_passe TEXT NOT NULL,
                role TEXT NOT NULL CHECK (role IN ('MEDECIN', 'PATIENT')),
                nom TEXT
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS patient (
                id_patient TEXT PRIMARY KEY,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                date_naissance TEXT,
                sexe TEXT CHECK (sexe IN ('M', 'F')),
                adresse TEXT,
                etat_civil TEXT,
                cree_le TEXT NOT NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS compteur (
                nom TEXT PRIMARY KEY,
                valeur INTEGER NOT NULL
            )
            """
        };

        try (Connection connexion = getConnection();
             Statement instruction = connexion.createStatement()) {
            for (String script : scripts) {
                instruction.executeUpdate(script);
            }
            instruction.executeUpdate(
                    "INSERT INTO compteur (nom, valeur) VALUES ('patient', 0) "
                    + "ON CONFLICT (nom) DO NOTHING");
        } catch (SQLException e) {
            throw new IllegalStateException("Creation du schema impossible.", e);
        }
    }
}
