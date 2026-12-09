package com.supptic.spamguard.data;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.JsonParser;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.RequeteAnalyse;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpamRepository {
    private final ApiService apiService;

    public SpamRepository() {
        this.apiService = RetrofitClient.getApi();
    }

    public LiveData<Resultat<ReponseAnalyse>> analyserMessage(String texte) {
        MutableLiveData<Resultat<ReponseAnalyse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resultat.chargement());

        RequeteAnalyse requete = new RequeteAnalyse(texte);
        apiService.analyser(requete).enqueue(new Callback<ReponseAnalyse>() {
            @Override
            public void onResponse(@NonNull Call<ReponseAnalyse> call, @NonNull Response<ReponseAnalyse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(Resultat.succes(response.body()));
                } else {
                    liveData.setValue(Resultat.erreur(extraireMessageErreur(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ReponseAnalyse> call, @NonNull Throwable t) {
                liveData.setValue(Resultat.erreur(
                        "Serveur injoignable. Vérifiez que l'API (uvicorn) est démarrée."));
            }
        });

        return liveData;
    }

    public LiveData<Resultat<InfosModele>> getInfosModele() {
        MutableLiveData<Resultat<InfosModele>> liveData = new MutableLiveData<>();
        liveData.setValue(Resultat.chargement());

        apiService.infosModele().enqueue(new Callback<InfosModele>() {
            @Override
            public void onResponse(@NonNull Call<InfosModele> call, @NonNull Response<InfosModele> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(Resultat.succes(response.body()));
                } else {
                    liveData.setValue(Resultat.erreur(extraireMessageErreur(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<InfosModele> call, @NonNull Throwable t) {
                liveData.setValue(Resultat.erreur(
                        "Serveur injoignable. Vérifiez que l'API (uvicorn) est démarrée."));
            }
        });

        return liveData;
    }

    public LiveData<Resultat<ResponseBody>> verifierSante() {
        MutableLiveData<Resultat<ResponseBody>> liveData = new MutableLiveData<>();
        liveData.setValue(Resultat.chargement());

        apiService.verifierSante().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(Resultat.succes(response.body()));
                } else {
                    liveData.setValue(Resultat.erreur(extraireMessageErreur(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                liveData.setValue(Resultat.erreur(
                        "Serveur injoignable. Vérifiez que l'API (uvicorn) est démarrée."));
            }
        });

        return liveData;
    }

    private String extraireMessageErreur(Response<?> response) {
        try {
            String corps = response.errorBody() != null ? response.errorBody().string() : "";
            return JsonParser.parseString(corps).getAsJsonObject().get("message").getAsString();
        } catch (Exception e) {
            return "Erreur " + response.code();
        }
    }
}