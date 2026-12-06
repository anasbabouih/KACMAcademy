/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : JoueursActivity.java
 * Description  : Activité gérant l'effectif avec filtre par catégorie (F3), recherche dynamique et modification
 * Responsable(s) :
 *   - WIAME AKOUBRI
 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.kacm.academy.adapters.JoueurAdapter;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.Permission;
import com.kacm.academy.utils.SessionManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JoueursActivity extends BaseActivity {

    private JoueurAdapter adapter;
    private final List<Joueur> joueurList = new ArrayList<>();
    private TextView tvEmpty;
    private String selectedFilter = "Toutes";
    private String searchQuery = "";
    private boolean canModifyPlayers = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_joueurs);

        if (!requirePermission(Permission.VIEW_PLAYERS)) {
            return;
        }

        canModifyPlayers = SessionManager.getInstance().hasPermission(Permission.EDIT_PLAYERS);

        applyEdgeToEdgePadding(R.id.mainJoueurs);
        setupToolbar(getString(R.string.title_joueurs), getString(R.string.subtitle_joueurs), true);

        Button btnAddJoueur = findViewById(R.id.btnAddJoueur);
        btnAddJoueur.setVisibility(canModifyPlayers ? View.VISIBLE : View.GONE);
        EditText etSearchJoueur = findViewById(R.id.etSearchJoueur);
        ListView listViewJoueurs = findViewById(R.id.listViewJoueurs);
        Spinner spinnerFilter = findViewById(R.id.spinnerFilter);
        tvEmpty = findViewById(R.id.tvEmpty);

        List<String> categories = Arrays.asList("Toutes", "Équipe A", "Juniors", "Cadets");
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

        etSearchJoueur.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString() : "";
                loadJoueurs();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnAddJoueur.setOnClickListener(v -> {
            if (canModifyPlayers) {
                Intent intent = new Intent(JoueursActivity.this, AjoutJoueurActivity.class);
                startActivity(intent);
            }
        });

        listViewJoueurs.setOnItemClickListener((parent, view, position, id) -> {
            Joueur joueur = joueurList.get(position);
            Intent detailIntent = new Intent(JoueursActivity.this, DetailJoueurActivity.class);
            detailIntent.putExtra(Constants.EXTRA_JOUEUR_ID, joueur.getId());
            startActivity(detailIntent);
        });

        if (canModifyPlayers) {
            listViewJoueurs.setOnItemLongClickListener((parent, view, position, id) -> {
                Joueur joueur = joueurList.get(position);
                if (!SessionManager.getInstance().canAccessCategory(joueur.getCategorie())) {
                    return false;
                }
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_title_player_action)
                        .setMessage(getString(R.string.dialog_msg_player_action, joueur.getFullName()))
                        .setPositiveButton(R.string.btn_edit, (dialog, which) -> {
                            Intent editIntent = new Intent(JoueursActivity.this, AjoutJoueurActivity.class);
                            editIntent.putExtra(Constants.EXTRA_JOUEUR_ID, joueur.getId());
                            startActivity(editIntent);
                        })
                        .setNegativeButton(R.string.btn_delete, (dialog, which) -> {
                            JoueurRepository.getInstance().removeJoueur(joueur.getId());
                            loadJoueurs();
                            Toast.makeText(this, R.string.msg_item_deleted, Toast.LENGTH_SHORT).show();
                        })
                        .setNeutralButton(R.string.btn_cancel, (dialog, which) -> dialog.dismiss())
                        .show();
                return true;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionManager.getInstance().isLoggedIn()) {
            loadJoueurs();
        }
    }

    private void loadJoueurs() {
        List<Joueur> fetched = JoueurRepository.getInstance().filterJoueurs(selectedFilter, searchQuery);
        joueurList.clear();
        for (Joueur joueur : fetched) {
            if (SessionManager.getInstance().canAccessCategory(joueur.getCategorie())) {
                joueurList.add(joueur);
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (tvEmpty != null) {
            tvEmpty.setVisibility(joueurList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
}
