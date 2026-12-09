package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.network.RetrofitClient;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ModeleActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private NestedScrollView contenu;
    private CircularProgressIndicator progress;
    private LinearLayout layoutErreur;
    private TextView tvErreur;
    private MaterialButton btnReessayer;

    private TextView tvAlgorithme;
    private TextView tvDate;
    private TextView tvNbEntrainement;
    private TextView tvNbTest;

    private View tuileExactitude;
    private View tuilePrecision;
    private View tuileRappel;
    private View tuileF1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modele);

        initialiserVues();
        configurerToolbar();
        chargerInfosModele();
    }

    private void initialiserVues() {
        toolbar = findViewById(R.id.toolbar);
        contenu = findViewById(R.id.contenu);
        progress = findViewById(R.id.progress);
        layoutErreur = findViewById(R.id.layoutErreur);
        tvErreur = findViewById(R.id.tvErreur);
        btnReessayer = findViewById(R.id.btnReessayer);

        tvAlgorithme = findViewById(R.id.tvAlgorithme);
        tvDate = findViewById(R.id.tvDate);
        tvNbEntrainement = findViewById(R.id.tvNbEntrainement);
        tvNbTest = findViewById(R.id.tvNbTest);

        tuileExactitude = findViewById(R.id.tuileExactitude);
        tuilePrecision = findViewById(R.id.tuilePrecision);
        tuileRappel = findViewById(R.id.tuileRappel);
        tuileF1 = findViewById(R.id.tuileF1);

        btnReessayer.setOnClickListener(v -> chargerInfosModele());
    }

    private void configurerToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void afficherChargement() {
        progress.setVisibility(View.VISIBLE);
        contenu.setVisibility(View.INVISIBLE);
        layoutErreur.setVisibility(View.GONE);
    }

    private void afficherContenu() {
        progress.setVisibility(View.GONE);
        layoutErreur.setVisibility(View.GONE);
        contenu.setVisibility(View.VISIBLE);
    }

    private void afficherErreur(String message) {
        progress.setVisibility(View.GONE);
        contenu.setVisibility(View.INVISIBLE);
        tvErreur.setText(message);
        layoutErreur.setVisibility(View.VISIBLE);
    }

    private void chargerInfosModele() {
        afficherChargement();

        RetrofitClient.getApiService().getInfosModele().enqueue(new Callback<InfosModele>() {
            @Override
            public void onResponse(Call<InfosModele> call, Response<InfosModele> response) {
                if (response.isSuccessful() && response.body() != null) {
                    InfosModele infos = response.body();
                    remplirDetailsModele(
                            infos.getAlgorithme(),
                            infos.getDateEntrainement(),
                            infos.getExactitude(),
                            infos.getPrecisionSpam(),
                            infos.getRappelSpam(),
                            infos.getF1Spam(),
                            infos.getNbEntrainement(),
                            infos.getNbTest()
                    );
                } else {
                    afficherErreur("Erreur serveur (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<InfosModele> call, Throwable t) {
                String message = (t != null && t.getMessage() != null)
                        ? t.getMessage()
                        : "Connexion impossible";
                afficherErreur("Erreur réseau : " + message);
            }
        });
    }

    private void remplirDetailsModele(
            String algorithme,
            String dateEntrainement,
            double exactitude,
            double precision,
            double rappel,
            double scoreF1,
            int nbEntrainement,
            int nbTest
    ) {
        tvAlgorithme.setText(algorithme != null ? algorithme : "-");
        tvDate.setText(getString(
                R.string.date_format,
                dateEntrainement != null ? dateEntrainement : "-"
        ));

        configurerTuile(
                tuileExactitude,
                getString(R.string.metrique_exactitude),
                formaterPourcentage(exactitude),
                getString(R.string.aide_exactitude)
        );
        configurerTuile(
                tuilePrecision,
                getString(R.string.metrique_precision),
                formaterPourcentage(precision),
                getString(R.string.aide_precision)
        );
        configurerTuile(
                tuileRappel,
                getString(R.string.metrique_rappel),
                formaterPourcentage(rappel),
                getString(R.string.aide_rappel)
        );
        configurerTuile(
                tuileF1,
                getString(R.string.metrique_f1),
                formaterPourcentage(scoreF1),
                getString(R.string.aide_f1)
        );

        tvNbEntrainement.setText(getString(R.string.nb_entrainement_format, nbEntrainement));
        tvNbTest.setText(getString(R.string.nb_test_format, nbTest));

        afficherContenu();
    }

    private void configurerTuile(View tuile, String libelle, String valeur, String aide) {
        if (tuile == null) {
            return;
        }
        TextView tvLibelle = tuile.findViewById(R.id.tvLibelle);
        TextView tvValeur = tuile.findViewById(R.id.tvValeur);
        TextView tvAide = tuile.findViewById(R.id.tvAide);

        if (tvLibelle != null) {
            tvLibelle.setText(libelle);
        }
        if (tvValeur != null) {
            tvValeur.setText(valeur);
        }
        if (tvAide != null) {
            tvAide.setText(aide);
        }
    }

    private String formaterPourcentage(double ratio) {
        return String.format(Locale.FRANCE, "%.1f %%", ratio * 100.0);
    }
}