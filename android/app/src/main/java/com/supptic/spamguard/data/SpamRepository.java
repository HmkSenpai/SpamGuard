package com.supptic.spamguard.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.RequeteAnalyse;
import com.supptic.spamguard.model.Resultat;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpamRepository {
    private final ApiService apiService;

    public SpamRepository() {
        this.apiService = RetrofitClient.getApiService();
    }

    public LiveData<Resultat<ReponseAnalyse>> analyserMessage(String texte) {
        MutableLiveData<Resultat<ReponseAnalyse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resultat.chargement());

        RequeteAnalyse requete = new RequeteAnalyse(texte);
        apiService.analyserMessage(requete).enqueue(new Callback<ReponseAnalyse>() {
            @Override
            public void onResponse(Call<ReponseAnalyse> call, Response<ReponseAnalyse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(Resultat.succes(response.body()));
                } else {
                    liveData.setValue(Resultat.erreur("Erreur serveur : HTTP " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<ReponseAnalyse> call, Throwable t) {
                liveData.setValue(Resultat.erreur("Échec de connexion : " + t.getMessage()));
            }
        });

        return liveData;
    }

    public LiveData<Resultat<InfosModele>> getInfosModele() {
        MutableLiveData<Resultat<InfosModele>> liveData = new MutableLiveData<>();
        liveData.setValue(Resultat.chargement());

        apiService.getInfosModele().enqueue(new Callback<InfosModele>() {
            @Override
            public void onResponse(Call<InfosModele> call, Response<InfosModele> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(Resultat.succes(response.body()));
                } else {
                    liveData.setValue(Resultat.erreur("Erreur serveur : HTTP " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<InfosModele> call, Throwable t) {
                liveData.setValue(Resultat.erreur("Échec de connexion : " + t.getMessage()));
            }
        });

        return liveData;
    }

    public LiveData<Resultat<ResponseBody>> verifierSante() {
        MutableLiveData<Resultat<ResponseBody>> liveData = new MutableLiveData<>();
        liveData.setValue(Resultat.chargement());

        apiService.verifierSante().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(Resultat.succes(response.body()));
                } else {
                    liveData.setValue(Resultat.erreur("Erreur serveur : HTTP " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                liveData.setValue(Resultat.erreur("Échec de connexion : " + t.getMessage()));
            }
        });

        return liveData;
    }
}