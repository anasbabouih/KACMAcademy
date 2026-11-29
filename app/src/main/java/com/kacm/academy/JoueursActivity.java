/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : JoueursActivity.java
 * Description  : Activité gérant l'effectif avec filtre par catégorie (F3), recherche et modification
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.kacm.academy.adapters.JoueurAdapter;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Joueur;

import java.util.ArrayList;
import java.util.List;

public class JoueursActivity extends BaseActivity {

    private JoueurAdapter adapter;
    private final List<Joueur> joueurList = new ArrayList<>();
    private TextView tvEmpty;
    private String selectedFilter = "Toutes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_joueurs);

        applyEdgeToEdgePadding(R.id.mainJoueurs);
        setupToolbar(getString(R.string.title_joueurs), getString(R.string.subtitle_joueurs), true);

        Button btnAddJoueur = findViewById(R.id.btnAddJoueur);
        ListView listViewJoueurs = findViewById(R.id.listViewJoueurs);
        Spinner spinnerFilter = findViewById(R.id.spinnerFilter);
        tvEmpty = findViewById(R.id.tvEmpty);

        List<String> categories = new ArrayList<>();
        categories.add("Toutes");
        categories.add("Équipe A");
        categories.add("Juniors");
        categories.add("Cadets");
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        adapter = new JoueurAdapter(this, joueurList);
        listViewJoueurs.setAdapter(adapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFilter = categories.get(position);
                loadJoueurs();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAddJoueur.setOnClickListener(v -> {
            Intent intent = new Intent(JoueursActivity.this, AjoutJoueurActivity.class);
            startActivity(intent);
        });

        listViewJoueurs.setOnItemClickListener((parent, view, position, id) -> {
            Joueur joueur = joueurList.get(position);
            Intent detailIntent = new Intent(JoueursActivity.this, DetailJoueurActivity.class);
            detailIntent.putExtra(Constants.EXTRA_JOUEUR_ID, joueur.getId());
            startActivity(detailIntent);
        });

        listViewJoueurs.setOnItemLongClickListener((parent, view, position, id) -> {
            Joueur joueur = joueurList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer ou Modifier")
                    .setMessage("Que souhaitez-vous faire pour " + joueur.getFullName() + " ?")
                    .setPositiveButton("Modifier", (dialog, which) -> {
                        Intent editIntent = new Intent(JoueursActivity.this, AjoutJoueurActivity.class);
                        editIntent.putExtra(Constants.EXTRA_JOUEUR_ID, joueur.getId());
                        startActivity(editIntent);
                    })
                    .setNegativeButton("Supprimer", (dialog, which) -> {
                        JoueurRepository.getInstance().removeJoueur(joueur.getId());
                        loadJoueurs();
                        Toast.makeText(this, "Joueur supprimé avec succès", Toast.LENGTH_SHORT).show();
                    })
                    .setNeutralButton("Annuler", (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadJoueurs();
    }

    private void loadJoueurs() {
        List<Joueur> fetched = JoueurRepository.getInstance().getJoueursByCategorie(selectedFilter);
        joueurList.clear();
        joueurList.addAll(fetched);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (tvEmpty != null) {
            if (joueurList.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.GONE);
            }
        }
    }
}
