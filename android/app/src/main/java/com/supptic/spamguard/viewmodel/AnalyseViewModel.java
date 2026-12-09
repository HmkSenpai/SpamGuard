package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.supptic.spamguard.data.AnalyseRepository;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import java.util.List;

public class AnalyseViewModel extends ViewModel {
    private final AnalyseRepository repo = AnalyseRepository.getInstance();
    private final MutableLiveData<Resultat<ReponseAnalyse>> etatAnalyse = new MutableLiveData<>();
    private final MutableLiveData<Resultat<InfosModele>> etatInfosModele = new MutableLiveData<>();
    private final MutableLiveData<Resultat<EtatServeur>> etatServeur = new MutableLiveData<>();

    public LiveData<Resultat<ReponseAnalyse>> getEtatAnalyse() {
        return etatAnalyse;
    }

    public LiveData<Resultat<InfosModele>> getEtatInfosModele() {
        return etatInfosModele;
    }

    public LiveData<Resultat<EtatServeur>> getEtatServeur() {
        return etatServeur;
    }

    public void verifierServeur() {
        etatServeur.setValue(Resultat.chargement());
        repo.verifierServeur(etatServeur::setValue);
    }

    public LiveData<List<Analyse>> getHistorique() {
        return repo.getHistorique();
    }

    public void analyserTexte(String texte) {
        if (texte == null || texte.trim().isEmpty()) {
            etatAnalyse.setValue(Resultat.erreur("Veuillez saisir un message à analyser."));
            return;
        }
        etatAnalyse.setValue(Resultat.chargement());
        repo.analyser(texte.trim(), etatAnalyse::setValue);
    }

    public void chargerInfosModele() {
        etatInfosModele.setValue(Resultat.chargement());
        repo.infosModele(etatInfosModele::setValue);
    }

    public void effacerHistorique() {
        repo.viderHistorique();
    }
}