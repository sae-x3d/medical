package medical.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import medical.model.Patient;
import medical.repository.PatientRepository;
import medical.transfert.PatientForm;
import medical.transfert.ResultatEnregistrement;

public class PatientService {

    private final PatientRepository depot = new PatientRepository();

    public List<Patient> rechercher(String terme) {
        return depot.rechercher(terme);
    }

    public Patient trouver(String idPatient) {
        if (idPatient == null || idPatient.isBlank()) {
            return null;
        }
        return depot.trouver(idPatient.trim());
    }

    public ResultatEnregistrement enregistrer(String idPatient, PatientForm form) {
        List<String> erreurs = valider(form);
        if (!erreurs.isEmpty()) {
            return new ResultatEnregistrement(erreurs, null);
        }

        Patient patient = form.versPatient();

        if (idPatient == null || idPatient.isBlank()) {
            depot.creer(patient);
        } else {
            patient.setIdPatient(idPatient.trim());
            depot.modifier(patient);
        }

        return new ResultatEnregistrement(List.of(), patient);
    }

    public void supprimer(String idPatient) {
        if (idPatient != null && !idPatient.isBlank()) {
            depot.supprimer(idPatient.trim());
        }
    }

    private List<String> valider(PatientForm form) {
        List<String> erreurs = new ArrayList<>();

        if (form.getNom() == null || form.getNom().isBlank()) {
            erreurs.add("Le nom est obligatoire.");
        }
        if (form.getPrenom() == null || form.getPrenom().isBlank()) {
            erreurs.add("Le prenom est obligatoire.");
        }
        if (form.getDateNaissance() != null && !form.getDateNaissance().isBlank()) {
            try {
                LocalDate.parse(form.getDateNaissance());
            } catch (DateTimeParseException e) {
                erreurs.add("La date de naissance est invalide.");
            }
        }
        if (form.getSexe() != null && !form.getSexe().isBlank()
                && !form.getSexe().equals("M") && !form.getSexe().equals("F")) {
            erreurs.add("Le sexe doit etre M ou F.");
        }

        return erreurs;
    }
}
