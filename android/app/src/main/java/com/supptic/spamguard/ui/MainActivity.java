package com.supptic.spamguard.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.viewmodel.SpamViewModel;

import java.util.Locale;

import okhttp3.ResponseBody;

public class MainActivity extends AppCompatActivity {

    private SpamViewModel viewModel;

    private MaterialToolbar toolbar;
    private EditText etMessage;
    private Button btnAnalyser;
    private Button btnInfosModele;
    private Button btnVerifierSante;
    private ProgressBar progressBar;
    private TextView tvEtatApi;
    private TextView tvResultatAnalyse;
    private TextView tvInfosModele;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initialiserVues();
        viewModel = new ViewModelProvider(this).get(SpamViewModel.class);
        configurerObservateurs();
        configurerActions();
    }

    private void initialiserVues() {
        toolbar = findViewById(R.id.toolbar);
        etMessage = findViewById(R.id.etMessage);
        btnAnalyser = findViewById(R.id.btnAnalyser);
        btnInfosModele = findViewById(R.id.btnInfosModele);
        btnVerifierSante = findViewById(R.id.btnVerifierSante);
        progressBar = findViewById(R.id.progressBar);
        tvEtatApi = findViewById(R.id.tvEtatApi);
        tvResultatAnalyse = findViewById(R.id.tvResultatAnalyse);
        tvInfosModele = findViewById(R.id.tvInfosModele);
    }

    private void configurerActions() {
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_historique) {
                startActivity(new Intent(this, HistoriqueActivity.class));
                return true;
            } else if (id == R.id.action_modele) {
                startActivity(new Intent(this, ModeleActivity.class));
                return true;
            }
            return false;
        });

        btnAnalyser.setOnClickListener(v -> {
            String texte = etMessage.getText().toString();
            viewModel.analyserMessage(texte);
        });

        btnInfosModele.setOnClickListener(v -> viewModel.chargerInfosModele());

        btnVerifierSante.setOnClickListener(v -> viewModel.verifierSanteApi());
    }

    private void configurerObservateurs() {
        viewModel.getResultatAnalyse().observe(this, resultat -> {
            if (resultat == null) return;

            if (resultat.getStatut() == Resultat.Statut.CHARGEMENT) {
                progressBar.setVisibility(View.VISIBLE);
                tvResultatAnalyse.setText("Analyse en cours...");
            } else if (resultat.getStatut() == Resultat.Statut.SUCCES) {
                progressBar.setVisibility(View.GONE);
                ReponseAnalyse rep = resultat.getDonnees();
                if (rep != null) {
                    String verdict = rep.isSpam() ? "SPAM détecté" : "Message légitime (HAM)";
                    double pourcentage = rep.getProbabiliteSpam() * 100.0;
                    String resume = String.format(
                            Locale.getDefault(),
                            "Résultat : %s\nLabel : %s\nProbabilité spam : %.2f %%",
                            verdict,
                            rep.getLabel(),
                            pourcentage
                    );
                    tvResultatAnalyse.setText(resume);
                }
            } else if (resultat.getStatut() == Resultat.Statut.ERREUR) {
                progressBar.setVisibility(View.GONE);
                tvResultatAnalyse.setText("Erreur : " + resultat.getMessageErreur());
            }
        });

        viewModel.getResultatInfosModele().observe(this, resultat -> {
            if (resultat == null) return;

            if (resultat.getStatut() == Resultat.Statut.CHARGEMENT) {
                progressBar.setVisibility(View.VISIBLE);
                tvInfosModele.setText("Chargement des informations du modèle...");
            } else if (resultat.getStatut() == Resultat.Statut.SUCCES) {
                progressBar.setVisibility(View.GONE);
                InfosModele info = resultat.getDonnees();
                if (info != null) {
                    String details = String.format(
                            Locale.getDefault(),
                            "Modèle : %s\nExactitude : %.2f %%\nPrécision spam : %.2f %%\nRappel spam : %.2f %%\nF1-score spam : %.2f %%\nTrain / Test : %d / %d\nDate : %s",
                            info.getAlgorithme(),
                            info.getExactitude() * 100.0,
                            info.getPrecisionSpam() * 100.0,
                            info.getRappelSpam() * 100.0,
                            info.getF1Spam() * 100.0,
                            info.getNbEntrainement(),
                            info.getNbTest(),
                            info.getDateEntrainement()
                    );
                    tvInfosModele.setText(details);
                }
            } else if (resultat.getStatut() == Resultat.Statut.ERREUR) {
                progressBar.setVisibility(View.GONE);
                tvInfosModele.setText("Erreur modèle : " + resultat.getMessageErreur());
            }
        });

        viewModel.getResultatSante().observe(this, resultat -> {
            if (resultat == null) return;

            if (resultat.getStatut() == Resultat.Statut.CHARGEMENT) {
                tvEtatApi.setText("API : vérification...");
            } else if (resultat.getStatut() == Resultat.Statut.SUCCES) {
                tvEtatApi.setText("API : en ligne");
            } else if (resultat.getStatut() == Resultat.Statut.ERREUR) {
                tvEtatApi.setText("API : hors ligne");
            }
        });
    }
}