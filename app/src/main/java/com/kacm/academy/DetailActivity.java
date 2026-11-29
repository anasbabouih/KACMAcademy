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
import android.widget.Button;
import android.widget.TextView;

import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.models.Constants;

public class DetailActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        applyEdgeToEdgePadding(R.id.mainDetail);
        setupToolbar("KACM Academy - Statistiques", "Rapport Global", true);

        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        TextView tvValTotalJoueurs = findViewById(R.id.tvValTotalJoueurs);
        TextView tvValTotalMatchs = findViewById(R.id.tvValTotalMatchs);
        Button btnBack = findViewById(R.id.btnBack);

        Intent intent = getIntent();
        String selectedItem = intent.getStringExtra(Constants.EXTRA_SELECTED_ITEM);
        if (selectedItem != null && !selectedItem.isEmpty()) {
            tvDetailTitle.setText(selectedItem);
        }

        int totalJoueurs = JoueurRepository.getInstance().getJoueurs().size();
        int totalEntrainements = EntrainementRepository.getInstance().getEntrainements().size();

        if (tvValTotalJoueurs != null) {
            tvValTotalJoueurs.setText(String.valueOf(totalJoueurs));
        }
        if (tvValTotalMatchs != null) {
            tvValTotalMatchs.setText(String.valueOf(totalEntrainements));
        }

        btnBack.setOnClickListener(v -> finish());
    }
}
