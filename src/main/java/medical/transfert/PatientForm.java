package medical.transfert;

import medical.model.Patient;

/**
 * Objet de transfert rempli automatiquement par le Binder du framework.
 * Il ne contient pas l'identifiant : celui-ci est toujours genere par le systeme.
 */
public class PatientForm {

    private String nom;
    private String prenom;
    private String dateNaissance;
    private String sexe;
    private String adresse;
    private String etatCivil;

    public static PatientForm depuis(Patient patient) {
        PatientForm form = new PatientForm();
        form.setNom(patient.getNom());
        form.setPrenom(patient.getPrenom());
        form.setDateNaissance(patient.getDateNaissance());
        form.setSexe(patient.getSexe());
        form.setAdresse(patient.getAdresse());
        form.setEtatCivil(patient.getEtatCivil());
        return form;
    }

    public Patient versPatient() {
        Patient patient = new Patient();
        patient.setNom(nettoyer(nom));
        patient.setPrenom(nettoyer(prenom));
        patient.setDateNaissance(nettoyer(dateNaissance));
        patient.setSexe(nettoyer(sexe));
        patient.setAdresse(nettoyer(adresse));
        patient.setEtatCivil(nettoyer(etatCivil));
        return patient;
    }

    private static String nettoyer(String valeur) {
        if (valeur == null) {
            return null;
        }
        String resultat = valeur.trim();
        return resultat.isEmpty() ? null : resultat;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(String dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getEtatCivil() {
        return etatCivil;
    }

    public void setEtatCivil(String etatCivil) {
        this.etatCivil = etatCivil;
    }
}
