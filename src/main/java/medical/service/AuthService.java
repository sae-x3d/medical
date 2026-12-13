package medical.service;

import medical.model.Utilisateur;
import medical.repository.UtilisateurRepository;
import medical.util.Password;

public class AuthService {

    private final UtilisateurRepository depot = new UtilisateurRepository();

    public Utilisateur authentifier(String login, String motDePasse) {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            return null;
        }

        Utilisateur utilisateur = depot.trouverParLogin(login.trim());
        if (utilisateur == null) {
            return null;
        }

        return Password.verifier(motDePasse, utilisateur.getMotDePasse()) ? utilisateur : null;
    }
}
