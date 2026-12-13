package medical.controller;

import framework.annotations.Controller;
import framework.annotations.RequireAuth;
import framework.annotations.UrlMapping;
import framework.annotations.WebApi;
import java.util.List;
import java.util.Map;
import medical.model.Patient;
import medical.service.PatientService;

/**
 * API JSON minimale, prete pour le Sprint 2 (QR code / service PHP).
 */
@Controller("api")
public class PatientApiController {

    private final PatientService service = new PatientService();

    @RequireAuth
    @WebApi
    @UrlMapping(value = "/api/patients", method = "GET")
    public Map<String, Object> tous(String q) {
        List<Patient> patients = service.rechercher(q);
        return Map.of("total", patients.size(), "patients", patients);
    }

    @RequireAuth
    @WebApi
    @UrlMapping(value = "/api/patient", method = "GET")
    public Map<String, Object> un(String id) {
        Patient patient = service.trouver(id);
        if (patient == null) {
            return Map.of("erreur", "Patient introuvable");
        }
        return Map.of("patient", patient);
    }
}
