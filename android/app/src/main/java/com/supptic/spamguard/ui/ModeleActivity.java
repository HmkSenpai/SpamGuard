package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

import java.util.Locale;

public class ModeleActivity extends AppCompatActivity {

    private AnalyseViewModel viewModel;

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

        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);
        viewModel.getEtatInfosModele().observe(this, this::afficherEtat);
        // Ne recharge pas après une rotation d'écran.
        if (viewModel.getEtatInfosModele().getValue() == null) {
            viewModel.chargerInfosModele();
        }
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

        btnReessayer.setOnClickListener(v -> viewModel.chargerInfosModele());
    }

    private void configurerToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void afficherEtat(Resultat<InfosModele> resultat) {
        if (resultat == null) return;
        switch (resultat.etat) {
            case CHARGEMENT:
                afficherChargement();
                break;
            case SUCCES:
                if (resultat.donnees != null) {
                    remplirDetailsModele(resultat.donnees);
                }
                afficherContenu();
                break;
            case ERREUR:
                afficherErreur(resultat.message);
                break;
        }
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
        tvErreur.setText(message != null ? message : getString(R.string.erreur_connexion));
        layoutErreur.setVisibility(View.VISIBLE);
    }

    private void remplirDetailsModele(InfosModele infos) {
        tvAlgorithme.setText(infos.getAlgorithme() != null ? infos.getAlgorithme() : "-");
        tvDate.setText(getString(
                R.string.date_format,
                infos.getDateEntrainement() != null ? infos.getDateEntrainement() : "-"
        ));

        configurerTuile(
                tuileExactitude,
                getString(R.string.metrique_exactitude),
                infos.getExactitude(),
                getString(R.string.aide_exactitude)
        );
        configurerTuile(
                tuilePrecision,
                getString(R.string.metrique_precision),
                infos.getPrecisionSpam(),
                getString(R.string.aide_precision)
        );
        configurerTuile(
                tuileRappel,
                getString(R.string.metrique_rappel),
                infos.getRappelSpam(),
                getString(R.string.aide_rappel)
        );
        configurerTuile(
                tuileF1,
                getString(R.string.metrique_f1),
                infos.getF1Spam(),
                getString(R.string.aide_f1)
        );

        tvNbEntrainement.setText(getString(R.string.nb_entrainement_format, infos.getNbEntrainement()));
        tvNbTest.setText(getString(R.string.nb_test_format, infos.getNbTest()));
    }

    private void configurerTuile(View tuile, String libelle, double ratio, String aide) {
        if (tuile == null) {
            return;
        }
        TextView tvLibelle = tuile.findViewById(R.id.tvLibelle);
        TextView tvValeur = tuile.findViewById(R.id.tvValeur);
        TextView tvAide = tuile.findViewById(R.id.tvAide);
        LinearProgressIndicator barre = tuile.findViewById(R.id.barre);

        if (tvLibelle != null) {
            tvLibelle.setText(libelle);
        }
        if (tvValeur != null) {
            tvValeur.setText(formaterPourcentage(ratio));
        }
        if (tvAide != null) {
            tvAide.setText(aide);
        }
        if (barre != null) {
            barre.setProgressCompat((int) Math.round(ratio * 100), true);
        }
    }

    private String formaterPourcentage(double ratio) {
        return String.format(Locale.FRANCE, "%.1f %%", ratio * 100.0);
    }
}
