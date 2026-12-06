/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : DetailActivity.java
 * Description  : Activité des statistiques globales calculées dynamiquement depuis les repositories
 * Responsable(s) :
 *   - ZAINEB NEFZAOUI
 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.data.PaiementRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Entrainement;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.Permission;
import com.kacm.academy.utils.SessionManager;

import java.util.List;

public class DetailActivity extends BaseActivity {

    private TextView tvValTotalJoueurs;
    private TextView tvValEquipeA;
    private TextView tvValJuniors;
    private TextView tvValCadets;
    private TextView tvValAptes;
    private TextView tvValTotalButs;
    private TextView tvValTotalMatchs;
    private TextView tvValCotisationsEncaissees;
    private TextView tvValCotisationsAttente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (!requirePermission(Permission.VIEW_GLOBAL_STATS)) {
            return;
        }

        applyEdgeToEdgePadding(R.id.mainDetail);
        setupToolbar(getString(R.string.title_stats), getString(R.string.subtitle_stats), true);

        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvValTotalJoueurs = findViewById(R.id.tvValTotalJoueurs);
        tvValEquipeA = findViewById(R.id.tvValEquipeA);
        tvValJuniors = findViewById(R.id.tvValJuniors);
        tvValCadets = findViewById(R.id.tvValCadets);
        tvValAptes = findViewById(R.id.tvValAptes);
        tvValTotalButs = findViewById(R.id.tvValTotalButs);
        tvValTotalMatchs = findViewById(R.id.tvValTotalMatchs);
        tvValCotisationsEncaissees = findViewById(R.id.tvValCotisationsEncaissees);
        tvValCotisationsAttente = findViewById(R.id.tvValCotisationsAttente);
        boolean canViewFinancialStats = SessionManager.getInstance()
                .hasPermission(Permission.VIEW_FINANCIAL_STATS);
        int financialVisibility = canViewFinancialStats ? View.VISIBLE : View.GONE;
        findViewById(R.id.rowCotisationsEncaissees).setVisibility(financialVisibility);
        findViewById(R.id.dividerCotisations).setVisibility(financialVisibility);
        findViewById(R.id.rowCotisationsAttente).setVisibility(financialVisibility);
        Button btnBack = findViewById(R.id.btnBack);

        Intent intent = getIntent();
        String selectedItem = intent.getStringExtra(Constants.EXTRA_SELECTED_ITEM);
        if (selectedItem != null && !selectedItem.isEmpty()) {
            tvDetailTitle.setText(selectedItem);
        }

        refreshStats();

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (SessionManager.getInstance().isLoggedIn()) {
            refreshStats();
        }
    }

    private void refreshStats() {
        List<Joueur> joueurs = JoueurRepository.getInstance().getJoueurs();
        List<Entrainement> entrainements = EntrainementRepository.getInstance().getEntrainements();

        int equipeA = 0;
        int juniors = 0;
        int cadets = 0;
        int aptes = 0;
        int totalButs = 0;

        for (Joueur j : joueurs) {
            if ("Équipe A".equalsIgnoreCase(j.getCategorie())) equipeA++;
            else if ("Juniors".equalsIgnoreCase(j.getCategorie())) juniors++;
            else if ("Cadets".equalsIgnoreCase(j.getCategorie())) cadets++;

            if ("Apte".equalsIgnoreCase(j.getStatusMedical())) aptes++;
            totalButs += j.getButsMarques();
        }
        int blesses = joueurs.size() - aptes;

        int urgents = 0;
        for (Entrainement e : entrainements) {
            if (e.isUrgent()) urgents++;
        }

        tvValTotalJoueurs.setText(String.valueOf(joueurs.size()));
        tvValEquipeA.setText(String.valueOf(equipeA));
        tvValJuniors.setText(String.valueOf(juniors));
        tvValCadets.setText(String.valueOf(cadets));
        tvValAptes.setText(getString(R.string.stat_aptes_format, aptes, blesses));
        tvValTotalButs.setText(String.valueOf(totalButs));
        tvValTotalMatchs.setText(getString(R.string.stat_entrainements_format, entrainements.size(), urgents));
        if (SessionManager.getInstance().hasPermission(Permission.VIEW_FINANCIAL_STATS)) {
            int encaisse = PaiementRepository.getInstance().getTotalEncaisseMad();
            int attente = PaiementRepository.getInstance().getTotalEnAttenteMad();
            tvValCotisationsEncaissees.setText(getString(R.string.stat_mad_format, encaisse));
            tvValCotisationsAttente.setText(getString(R.string.stat_mad_format, attente));
        }
    }
}
