package medical.util;

public final class Html {

    private Html() {
    }

    public static String escape(Object valeur) {
        if (valeur == null) {
            return "";
        }
        String texte = String.valueOf(valeur);
        StringBuilder resultat = new StringBuilder(texte.length() + 16);
        for (int i = 0; i < texte.length(); i++) {
            char caractere = texte.charAt(i);
            switch (caractere) {
                case '&' -> resultat.append("&amp;");
                case '<' -> resultat.append("&lt;");
                case '>' -> resultat.append("&gt;");
                case '"' -> resultat.append("&quot;");
                case '\'' -> resultat.append("&#39;");
                default -> resultat.append(caractere);
            }
        }
        return resultat.toString();
    }

    public static String initiales(String prenom, String nom) {
        String resultat = (premiereLettre(prenom) + premiereLettre(nom)).trim();
        return resultat.isEmpty() ? "?" : resultat;
    }

    private static String premiereLettre(String valeur) {
        if (valeur == null) {
            return "";
        }
        String texte = valeur.trim();
        if (texte.isEmpty()) {
            return "";
        }
        return texte.substring(0, 1).toUpperCase();
    }
}
