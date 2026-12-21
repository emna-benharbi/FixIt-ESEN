

package tn.esen.fixit.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ValidationException extends RuntimeException {

    private final String champ;
    private final Map<String, String> erreurs;

    // Pour les services qui signalent une seule erreur
    public ValidationException(String champ, String message) {
        super(message);
        this.champ = champ;
        this.erreurs = Collections.singletonMap(champ, message);
    }

    // Pour les services qui signalent plusieurs erreurs
    public ValidationException(Map<String, String> erreurs) {
        super("Erreur de validation.");
        this.erreurs = Collections.unmodifiableMap(
                new LinkedHashMap<>(erreurs)
        );

        this.champ = erreurs.size() == 1
                ? erreurs.keySet().iterator().next()
                : null;
    }

    public String getChamp() {
        return champ;
    }

    public Map<String, String> getErreurs() {
        return erreurs;
    }
}
