package medical.transfert;

import java.util.List;
import medical.model.Patient;

public record ResultatEnregistrement(List<String> erreurs, Patient patient) {

    public boolean reussi() {
        return erreurs == null || erreurs.isEmpty();
    }
}
