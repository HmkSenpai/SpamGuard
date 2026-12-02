package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.SpamRepository;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.Resultat;

import okhttp3.ResponseBody;

public class SpamViewModel extends ViewModel {
    private final SpamRepository repository;

    private final MediatorLiveData<Resultat<ReponseAnalyse>> resultatAnalyse = new MediatorLiveData<>();
    private final MediatorLiveData<Resultat<InfosModele>> resultatInfosModele = new MediatorLiveData<>();
    private final MediatorLiveData<Resultat<ResponseBody>> resultatSante = new MediatorLiveData<>();

    private LiveData<Resultat<ReponseAnalyse>> sourceAnalyse;
    private LiveData<Resultat<InfosModele>> sourceInfosModele;
    private LiveData<Resultat<ResponseBody>> sourceSante;

    public SpamViewModel() {
        this.repository = new SpamRepository();
    }

    public LiveData<Resultat<ReponseAnalyse>> getResultatAnalyse() {
        return resultatAnalyse;
    }

    public LiveData<Resultat<InfosModele>> getResultatInfosModele() {
        return resultatInfosModele;
    }

    public LiveData<Resultat<ResponseBody>> getResultatSante() {
        return resultatSante;
    }

    public void analyserMessage(String texte) {
        if (texte == null || texte.trim().isEmpty()) {
            resultatAnalyse.setValue(Resultat.erreur("Veuillez saisir un message à analyser."));
            return;
        }

        if (sourceAnalyse != null) {
            resultatAnalyse.removeSource(sourceAnalyse);
        }
        sourceAnalyse = repository.analyserMessage(texte.trim());
        resultatAnalyse.addSource(sourceAnalyse, resultatAnalyse::setValue);
    }

    public void chargerInfosModele() {
        if (sourceInfosModele != null) {
            resultatInfosModele.removeSource(sourceInfosModele);
        }
        sourceInfosModele = repository.getInfosModele();
        resultatInfosModele.addSource(sourceInfosModele, resultatInfosModele::setValue);
    }

    public void verifierSanteApi() {
        if (sourceSante != null) {
            resultatSante.removeSource(sourceSante);
        }
        sourceSante = repository.verifierSante();
        resultatSante.addSource(sourceSante, resultatSante::setValue);
    }
}