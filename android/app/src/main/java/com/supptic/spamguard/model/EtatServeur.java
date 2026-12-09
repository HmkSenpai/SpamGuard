package com.supptic.spamguard.model;

/** Correspond à {"statut": "ok"} renvoyé par GET /api/sante. */
public class EtatServeur {

    private String statut;

    public String getStatut() {
        return statut;
    }
}
