/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : PresencesActivity.java
 * Description  : Activité de suivi des présences et médical avec vérification de confidentialité Loi 09-08
 * Responsable(s) :

 *   - WIAME AKOUBRI

 */
package com.kacm.academy;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.Role;

import java.util.ArrayList;
import java.util.List;

public class PresencesActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_presences);

        applyEdgeToEdgePadding(R.id.mainPresences);
        setupToolbar(getString(R.string.title_presences), getString(R.string.subtitle_presences), true);

        TextView tvPrivacyNotice = findViewById(R.id.tvPrivacyNotice);
        LinearLayout cardPresences = findViewById(R.id.cardPresences);
        TextView tvPresentCounter = findViewById(R.id.tvPresentCounter);
        ListView listViewPresences = findViewById(R.id.listViewPresences);
        Button btnValidate = findViewById(R.id.btnValidate);

        // Simulation de rôle connecté (ou lecture depuis Intent si transmis)
        // Les joueurs ne peuvent pas voir les données de santé / présences globales des autres (Loi 09-08)
        boolean isJoueurRole = getIntent().hasExtra("IS_JOUEUR") && getIntent().getBooleanExtra("IS_JOUEUR", false);

        if (isJoueurRole) {
            tvPrivacyNotice.setVisibility(View.VISIBLE);
            cardPresences.setVisibility(View.GONE);
        } else {
            tvPrivacyNotice.setVisibility(View.GONE);
            cardPresences.setVisibility(View.VISIBLE);

            List<Joueur> joueurs = JoueurRepository.getInstance().getJoueurs();
            List<String> items = new ArrayList<>();
            for (Joueur j : joueurs) {
                items.add(j.getFullName() + " (" + j.getCategorie() + ") - Statut : " + j.getStatusMedical());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, items);
            listViewPresences.setAdapter(adapter);
            listViewPresences.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

            // Cocher par défaut les joueurs aptes
            for (int i = 0; i < joueurs.size(); i++) {
                if (joueurs.get(i).getStatusMedical().equalsIgnoreCase("Apte")) {
                    listViewPresences.setItemChecked(i, true);
                }
            }

            updateCounter(tvPresentCounter, listViewPresences, joueurs.size());

            listViewPresences.setOnItemClickListener((parent, view, position, id) -> {
                updateCounter(tvPresentCounter, listViewPresences, joueurs.size());
            });

            btnValidate.setOnClickListener(v -> {
                int count = listViewPresences.getCheckedItemCount();
                Toast.makeText(this, "Feuille validée : " + count + " joueurs présents.", Toast.LENGTH_LONG).show();
            });
        }
    }

    private void updateCounter(TextView tvCounter, ListView listView, int total) {
        int checked = listView.getCheckedItemCount();
        tvCounter.setText("Présents : " + checked + " / " + total);
    }
}
