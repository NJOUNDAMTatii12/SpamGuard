package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.network.RetrofitClient;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class MainActivity extends AppCompatActivity {
    private AnalyseViewModel viewModel;
    private TextInputLayout tilMessage;
    private MaterialButton btnAnalyser;
    private LinearProgressIndicator progress;
    private MaterialCardView cardResultat;
    private Chip chipServeur;
    private TextView tvTempsReponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tilMessage = findViewById(R.id.tilMessage);
        btnAnalyser = findViewById(R.id.btnAnalyser);
        progress = findViewById(R.id.progress);
        cardResultat = findViewById(R.id.cardResultat);
        chipServeur = findViewById(R.id.chipServeur);
        tvTempsReponse = findViewById(R.id.tvTempsReponse);
        RetrofitClient.initialize(getApplicationContext());

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_historique) {
                startActivity(new Intent(this, HistoriqueActivity.class));
                return true;
            } else if (id == R.id.action_modele) {
                startActivity(new Intent(this, ModeleActivity.class));
                return true;
            } else if (id == R.id.action_api) {
                afficherChoixApi();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnColler).setOnClickListener(v -> collerDepuisPressePapiers());
        findViewById(R.id.chipArnaque).setOnClickListener(v ->
                tilMessage.getEditText().setText(R.string.texte_exemple_arnaque));
        findViewById(R.id.chipNormal).setOnClickListener(v ->
                tilMessage.getEditText().setText(R.string.texte_exemple_normal));

        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);
        viewModel.getEtatServeur().observe(this, resultat -> {
            switch (resultat.etat) {
                case CHARGEMENT:
                    chipServeur.setText(R.string.serveur_verification);
                    chipServeur.setChipBackgroundColor(ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.on_primary_20)));
                    break;
                case SUCCES:
                    boolean enLigne = resultat.donnees != null
                            && "ok".equals(resultat.donnees.getStatut());
                    chipServeur.setText(enLigne
                            ? R.string.serveur_en_ligne : R.string.serveur_hors_ligne);
                    chipServeur.setChipBackgroundColor(ColorStateList.valueOf(
                            ContextCompat.getColor(this, enLigne ? R.color.safe : R.color.danger)));
                    break;
                case ERREUR:
                    chipServeur.setText(R.string.serveur_hors_ligne);
                    chipServeur.setChipBackgroundColor(ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.danger)));
                    break;
            }
        });

        viewModel.getAnalyse().observe(this, resultat -> {
            switch (resultat.etat) {
                case CHARGEMENT:
                    progress.setVisibility(View.VISIBLE);
                    btnAnalyser.setEnabled(false);
                    tvTempsReponse.setVisibility(View.GONE);
                    break;
                case SUCCES:
                    progress.setVisibility(View.GONE);
                    btnAnalyser.setEnabled(true);
                    afficherResultat(resultat.donnees);
                    tvTempsReponse.setText(
                            getString(R.string.temps_reponse, resultat.dureeMs));
                    tvTempsReponse.setVisibility(View.VISIBLE);
                    break;
                case ERREUR:
                    progress.setVisibility(View.GONE);
                    btnAnalyser.setEnabled(true);
                    Snackbar.make(findViewById(R.id.racine), resultat.message,
                                    Snackbar.LENGTH_LONG)
                            .setAction(R.string.reessayer, v -> lancerAnalyse())
                            .show();
                    break;
            }
        });

        btnAnalyser.setOnClickListener(v -> lancerAnalyse());
        chipServeur.setOnClickListener(v -> viewModel.verifierServeur());
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.verifierServeur();
    }

    private void lancerAnalyse() {
        String texte = tilMessage.getEditText().getText().toString().trim();
        if (texte.isEmpty()) {
           tilMessage.setError(getString(R.string.erreur_vide));
            return;
        }
        tilMessage.setError(null);
        cacherClavier();
        viewModel.analyser(texte);
    }

    private void afficherChoixApi() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.choisir_api)
                .setItems(new CharSequence[]{
                        getString(R.string.api_serveur),
                        getString(R.string.api_pc_local)
                }, (dialog, choix) -> {
                    if (choix == 0) {
                        RetrofitClient.useServer(getApplicationContext());
                        viewModel.verifierServeur();
                        Snackbar.make(findViewById(R.id.racine), R.string.api_serveur_selectionne,
                                Snackbar.LENGTH_SHORT).show();
                    } else {
                        afficherSaisieUrlLocale();
                    }
                })
                .show();
    }

    private void afficherSaisieUrlLocale() {
        EditText champUrl = new EditText(this);
        champUrl.setSingleLine(true);
        champUrl.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        champUrl.setHint(R.string.api_url_locale_exemple);
        champUrl.setText(RetrofitClient.getLocalBaseUrl(this));

        int marge = (int) (16 * getResources().getDisplayMetrics().density + 0.5f);
        champUrl.setPadding(marge, marge / 2, marge, marge / 2);
        AlertDialog dialogue = new AlertDialog.Builder(this)
                .setTitle(R.string.api_pc_local)
                .setMessage(R.string.api_url_locale_aide)
                .setView(champUrl)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.api_utiliser_url, null)
                .create();
        dialogue.setOnShowListener(ignored -> dialogue.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    try {
                        RetrofitClient.useLocal(getApplicationContext(),
                                champUrl.getText().toString());
                        dialogue.dismiss();
                        viewModel.verifierServeur();
                        Snackbar.make(findViewById(R.id.racine), R.string.api_pc_local_selectionne,
                                Snackbar.LENGTH_SHORT).show();
                    } catch (IllegalArgumentException e) {
                        champUrl.setError(e.getMessage());
                    }
                }));
        dialogue.show();
    }

    private void afficherResultat(ReponseAnalyse r) {
        boolean spam = r.isSpam();
        int couleur = ContextCompat.getColor(this, spam ? R.color.danger : R.color.safe);
        int fond = ContextCompat.getColor(this, spam ? R.color.danger_container : R.color.safe_container);

        cardResultat.setCardBackgroundColor(fond);
        cardResultat.setStrokeColor(couleur);

        ImageView ivVerdict = findViewById(R.id.ivVerdict);
        ivVerdict.setImageResource(spam ? R.drawable.ic_dangerous : R.drawable.ic_check_circle);
        ivVerdict.setBackgroundTintList(ColorStateList.valueOf(couleur));
        ImageViewCompat.setImageTintList(ivVerdict,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.on_primary)));

        TextView tvVerdict = findViewById(R.id.tvVerdict);
        tvVerdict.setText(spam ? R.string.verdict_spam : R.string.verdict_fiable);
        tvVerdict.setTextColor(couleur);
        ((TextView) findViewById(R.id.tvConfiance))
                .setText(getString(R.string.confiance_format, r.getConfiance()));
        ((TextView) findViewById(R.id.tvConseil))
                .setText(spam ? R.string.conseil_spam : R.string.conseil_fiable);

        LinearProgressIndicator barre = findViewById(R.id.barreConfiance);
        barre.setIndicatorColor(couleur);
        barre.setProgressCompat(0, false);
        barre.setProgressCompat(r.getConfiance(), true);

        cardResultat.setVisibility(View.VISIBLE);
        cardResultat.setAlpha(0f);
        cardResultat.setTranslationY(48f);
        cardResultat.animate().alpha(1f).translationY(0f).setDuration(350).start();

        NestedScrollView scroll = findViewById(R.id.scroll);
        scroll.post(() -> scroll.smoothScrollTo(0, tvTempsReponse.getBottom()));
    }

    private void collerDepuisPressePapiers() {
        ClipboardManager cm = getSystemService(ClipboardManager.class);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            tilMessage.getEditText().setText(item.coerceToText(this));
        } else {
            Snackbar.make(findViewById(R.id.racine), R.string.presse_papiers_vide,
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    private void cacherClavier() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}