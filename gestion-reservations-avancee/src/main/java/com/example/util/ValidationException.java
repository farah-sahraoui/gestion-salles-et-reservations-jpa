package com.example.util;

import java.util.Map;
import java.util.HashMap;

public class ValidationException extends Exception {

    private Map<String, String> erreurs;
    private String codeErreur;

    public ValidationException() {
        super("Erreur de validation");
        this.erreurs = new HashMap<>();
    }

    public ValidationException(String message) {
        super(message);
        this.erreurs = new HashMap<>();
    }

    public ValidationException(String message, Map<String, String> erreurs) {
        super(message);
        this.erreurs = erreurs != null ? erreurs : new HashMap<>();
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.erreurs = new HashMap<>();
    }

    public ValidationException(String message, Map<String, String> erreurs, String codeErreur) {
        super(message);
        this.erreurs = erreurs != null ? erreurs : new HashMap<>();
        this.codeErreur = codeErreur;
    }

    public Map<String, String> getErreurs() {
        return erreurs;
    }

    public void setErreurs(Map<String, String> erreurs) {
        this.erreurs = erreurs;
    }

    public void addErreur(String champ, String message) {
        if (this.erreurs == null) {
            this.erreurs = new HashMap<>();
        }
        this.erreurs.put(champ, message);
    }

    public String getCodeErreur() {
        return codeErreur;
    }

    public void setCodeErreur(String codeErreur) {
        this.codeErreur = codeErreur;
    }

    public boolean hasErreurs() {
        return erreurs != null && !erreurs.isEmpty();
    }

    public int nombreErreurs() {
        return erreurs != null ? erreurs.size() : 0;
    }

    public void afficherErreurs() {
        System.out.println(" " + getMessage());
        if (codeErreur != null && !codeErreur.isEmpty()) {
            System.out.println("   Code: " + codeErreur);
        }
        if (hasErreurs()) {
            System.out.println("   Détails:");
            for (Map.Entry<String, String> entry : erreurs.entrySet()) {
                System.out.println("   • " + entry.getKey() + " : " + entry.getValue());
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ValidationException: ").append(getMessage());
        if (codeErreur != null) {
            sb.append(" [Code: ").append(codeErreur).append("]");
        }
        if (hasErreurs()) {
            sb.append("\nErreurs détails:");
            for (Map.Entry<String, String> entry : erreurs.entrySet()) {
                sb.append("\n  - ").append(entry.getKey()).append(": ").append(entry.getValue());
            }
        }
        return sb.toString();
    }
}