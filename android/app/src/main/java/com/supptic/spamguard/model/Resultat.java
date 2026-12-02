package com.supptic.spamguard.model;

public class Resultat<T> {
    public enum Statut {
        CHARGEMENT,
        SUCCES,
        ERREUR
    }

    private final Statut statut;
    private final T donnees;
    private final String messageErreur;

    private Resultat(Statut statut, T donnees, String messageErreur) {
        this.statut = statut;
        this.donnees = donnees;
        this.messageErreur = messageErreur;
    }

    public static <T> Resultat<T> chargement() {
        return new Resultat<>(Statut.CHARGEMENT, null, null);
    }

    public static <T> Resultat<T> succes(T donnees) {
        return new Resultat<>(Statut.SUCCES, donnees, null);
    }

    public static <T> Resultat<T> erreur(String messageErreur) {
        return new Resultat<>(Statut.ERREUR, null, messageErreur);
    }

    public Statut getStatut() {
        return statut;
    }

    public T getDonnees() {
        return donnees;
    }

    public String getMessageErreur() {
        return messageErreur;
    }
}