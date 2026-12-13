package medical.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import medical.repository.UtilisateurRepository;

/**
 * Initialise la base PostgreSQL au demarrage de l'application,
 * puis cree les comptes de demonstration si necessaire.
 */
public class DatabaseInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        var contexte = sce.getServletContext();
        Database.initialiser(
                contexte.getInitParameter("db.url"),
                contexte.getInitParameter("db.user"),
                contexte.getInitParameter("db.password"));
        new UtilisateurRepository().creerUtilisateursParDefaut();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}
