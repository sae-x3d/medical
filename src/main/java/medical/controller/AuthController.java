package medical.controller;

import framework.annotations.Controller;
import framework.annotations.UrlMapping;
import framework.dto.Session;
import framework.models.ModelAndView;
import medical.model.Utilisateur;
import medical.service.AuthService;
import medical.service.PatientService;

@Controller("auth")
public class AuthController {

    private final AuthService authService = new AuthService();
    private final PatientService patientService = new PatientService();

    @UrlMapping(value = "/login", method = "GET")
    public ModelAndView formulaireConnexion() {
        return new ModelAndView("login");
    }

    @UrlMapping(value = "/login", method = "POST")
    public ModelAndView connexion(Session session, String login, String password) {
        Utilisateur utilisateur = authService.authentifier(login, password);

        if (utilisateur == null) {
            ModelAndView vue = new ModelAndView("login");
            vue.addAttribute("erreur", "Identifiant ou mot de passe incorrect.");
            vue.addAttribute("login", login);
            return vue;
        }

        session.set("user", utilisateur.getLogin());
        session.set("role", utilisateur.getRole().name());

        ModelAndView vue = new ModelAndView("patients/liste");
        vue.addAttribute("section", "patients");
        vue.addAttribute("patients", patientService.rechercher(null));
        vue.addAttribute("q", "");
        vue.addAttribute("utilisateur", session.get("user"));
        vue.addAttribute("role", session.get("role"));
        return vue;
    }

    @UrlMapping(value = "/logout", method = "GET")
    public ModelAndView deconnexion(Session session) {
        session.clear();
        return new ModelAndView("login");
    }
}
