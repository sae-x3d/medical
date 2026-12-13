package medical.controller;

import framework.annotations.Controller;
import framework.annotations.RequireAuth;
import framework.annotations.UrlMapping;
import framework.dto.Session;
import framework.models.ModelAndView;
import java.util.List;
import medical.model.Patient;
import medical.service.PatientService;
import medical.transfert.PatientForm;
import medical.transfert.ResultatEnregistrement;

@Controller("patients")
public class PatientController {

    private final PatientService service = new PatientService();

    @RequireAuth
    @UrlMapping(value = "/", method = "GET")
    public ModelAndView accueil(Session session) {
        return vueListe(null, session, null);
    }

    @RequireAuth
    @UrlMapping(value = "/patients", method = "GET")
    public ModelAndView liste(String q, Session session) {
        return vueListe(q, session, null);
    }

    @RequireAuth
    @UrlMapping(value = "/patients/detail", method = "GET")
    public ModelAndView detail(String id, Session session) {
        Patient patient = service.trouver(id);

        if (patient == null) {
            return vueListe(null, session, "Patient introuvable.");
        }

        ModelAndView vue = new ModelAndView("patients/detail");
        vue.addAttribute("section", "patients");
        vue.addAttribute("patient", patient);
        ajouterContexte(vue, session);
        return vue;
    }

    @RequireAuth(role = "MEDECIN")
    @UrlMapping(value = "/patients/nouveau", method = "GET")
    public ModelAndView nouveau(Session session) {
        return vueFormulaire(new PatientForm(), null, List.of(), "Nouveau patient", session);
    }

    @RequireAuth(role = "MEDECIN")
    @UrlMapping(value = "/patients/modifier", method = "GET")
    public ModelAndView modifier(String id, Session session) {
        Patient patient = service.trouver(id);

        if (patient == null) {
            return vueListe(null, session, "Patient introuvable.");
        }

        return vueFormulaire(
                PatientForm.depuis(patient),
                patient.getIdPatient(),
                List.of(),
                "Modifier le patient",
                session);
    }

    @RequireAuth(role = "MEDECIN")
    @UrlMapping(value = "/patients/enregistrer", method = "POST")
    public ModelAndView enregistrer(String id, PatientForm form, Session session) {
        ResultatEnregistrement resultat = service.enregistrer(id, form);
        boolean creation = id == null || id.isBlank();

        if (!resultat.reussi()) {
            String titre = creation ? "Nouveau patient" : "Modifier le patient";
            return vueFormulaire(form, id, resultat.erreurs(), titre, session);
        }

        String message = creation
                ? "Patient cree : " + resultat.patient().getIdPatient()
                : "Patient modifie : " + resultat.patient().getIdPatient();

        return vueListe(null, session, message);
    }

    @RequireAuth(role = "MEDECIN")
    @UrlMapping(value = "/patients/supprimer", method = "POST")
    public ModelAndView supprimer(String id, Session session) {
        service.supprimer(id);
        return vueListe(null, session, "Patient supprime.");
    }

    private ModelAndView vueListe(String q, Session session, String message) {
        ModelAndView vue = new ModelAndView("patients/liste");
        vue.addAttribute("section", "patients");
        vue.addAttribute("patients", service.rechercher(q));
        vue.addAttribute("q", q == null ? "" : q);
        vue.addAttribute("message", message);
        ajouterContexte(vue, session);
        return vue;
    }

    private ModelAndView vueFormulaire(PatientForm form, String id, List<String> erreurs,
                                       String titre, Session session) {
        ModelAndView vue = new ModelAndView("patients/formulaire");
        vue.addAttribute("section", "patients");
        vue.addAttribute("form", form);
        vue.addAttribute("id", id == null ? "" : id);
        vue.addAttribute("erreurs", erreurs);
        vue.addAttribute("titre", titre);
        ajouterContexte(vue, session);
        return vue;
    }

    private void ajouterContexte(ModelAndView vue, Session session) {
        vue.addAttribute("utilisateur", session.get("user"));
        vue.addAttribute("role", session.get("role"));
    }
}
