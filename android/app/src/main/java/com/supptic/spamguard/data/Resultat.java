package com.supptic.spamguard.data;

public class Resultat<T> {
    public enum Etat { CHARGEMENT, SUCCES, ERREUR }

    public final Etat etat;
    public final T donnees;
    public final String message;
    public final long dureeMs;

    private Resultat(Etat etat, T donnees, String message, long dureeMs) {
        this.etat = etat;
        this.donnees = donnees;
        this.message = message;
        this.dureeMs = dureeMs;
    }

    public static <T> Resultat<T> chargement() {
        return new Resultat<>(Etat.CHARGEMENT, null, null, 0);
    }

    public static <T> Resultat<T> succes(T donnees) {
        return new Resultat<>(Etat.SUCCES, donnees, null, 0);
    }

    public static <T> Resultat<T> succes(T donnees, long dureeMs) {
        return new Resultat<>(Etat.SUCCES, donnees, null, dureeMs);
    }

    public static <T> Resultat<T> erreur(String msg) {
        return new Resultat<>(Etat.ERREUR, null, msg, 0);
    }

    public static <T> Resultat<T> erreur(String msg, long dureeMs) {
        return new Resultat<>(Etat.ERREUR, null, msg, dureeMs);
    }
}
