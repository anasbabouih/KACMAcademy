/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : AccueilActivity.java
 * Description  : Tableau de bord principal orienté rôle avec bouton d'administration des comptes (Admin uniquement)
 * Responsable(s) :
 *   - ANAS BABOUIH

package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Role;
import com.kacm.academy.utils.SessionManager;

public class AccueilActivity extends BaseActivity {

    private static final String TAG = "KACM_Accueil";
    private Role userRole = Role.ADMINISTRATOR;

    private TextView tvStatsSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() appelé");
        setContentView(R.layout.activity_accueil);

        applyEdgeToEdgePadding(R.id.mainAccueil);
        setupToolbar(getString(R.string.accueil_title), getString(R.string.accueil_subtitle), false);

        TextView tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        TextView tvRoleBadge = findViewById(R.id.tvRoleBadge);
        TextView tvRoleDescription = findViewById(R.id.tvRoleDescription);
        tvStatsSummary = findViewById(R.id.tvStatsSummary);

        Button btnGestionComptes = findViewById(R.id.btnGestionComptes);
        Button btnNavJoueurs = findViewById(R.id.btnNavJoueurs);
        Button btnNavEntrainements = findViewById(R.id.btnNavEntrainements);
        Button btnNavPresences = findViewById(R.id.btnNavPresences);
        Button btnNavPaiements = findViewById(R.id.btnNavPaiements);
        Button btnNavStats = findViewById(R.id.btnNavStats);
        Button btnLogout = findViewById(R.id.btnLogout);

        Intent intent = getIntent();
        String username = intent.getStringExtra(Constants.EXTRA_USER_NAME);
        String roleStr = intent.getStringExtra(Constants.EXTRA_USER_ROLE);
        String category = intent.getStringExtra(Constants.EXTRA_USER_CATEGORY);

        if (username == null) username = "Administrateur";
        if (roleStr == null) roleStr = Role.ADMINISTRATOR.getDisplayName();
        if (category == null) category = Role.ADMINISTRATOR.getDefaultCategory();

        userRole = parseRole(roleStr);

        tvWelcomeUser.setText(getString(R.string.accueil_welcome, username));
        tvRoleBadge.setText(getString(R.string.accueil_role_badge, userRole.getDisplayName(), category));
        tvRoleDescription.setText(getString(R.string.accueil_role_desc));

        updateLiveStats();

        // Gestion de l'affichage du bouton Gestion des Comptes (Admin uniquement)
        if (SessionManager.getInstance().isAdmin()) {
            btnGestionComptes.setVisibility(View.VISIBLE);
            btnGestionComptes.setOnClickListener(v -> startActivity(new Intent(AccueilActivity.this, GestionComptesActivity.class)));
        } else {
            btnGestionComptes.setVisibility(View.GONE);
        }

        configureRolePermissions(userRole, btnNavJoueurs, btnNavEntrainements, btnNavPresences, btnNavPaiements, btnNavStats);

        btnNavJoueurs.setOnClickListener(v -> startActivity(new Intent(AccueilActivity.this, JoueursActivity.class)));
        btnNavEntrainements.setOnClickListener(v -> startActivity(new Intent(AccueilActivity.this, EntrainementsActivity.class)));
        btnNavPresences.setOnClickListener(v -> startActivity(new Intent(AccueilActivity.this, PresencesActivity.class)));
        btnNavPaiements.setOnClickListener(v -> startActivity(new Intent(AccueilActivity.this, PaiementsActivity.class)));
        btnNavStats.setOnClickListener(v -> {
            Intent statIntent = new Intent(AccueilActivity.this, DetailActivity.class);
            statIntent.putExtra(Constants.EXTRA_SELECTED_ITEM, "Statistiques Globales KACM");
            startActivity(statIntent);
        });

        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private Role parseRole(String roleStr) {
        for (Role r : Role.values()) {
            if (r.getDisplayName().equalsIgnoreCase(roleStr)) {
                return r;
            }
        }
        return Role.ADMINISTRATOR;
    }

    private void updateLiveStats() {
        int totalJoueurs = JoueurRepository.getInstance().getJoueurs().size();
        int totalEntrainements = EntrainementRepository.getInstance().getEntrainements().size();
        tvStatsSummary.setText("• Effectif total : " + totalJoueurs + " joueurs actifs\n• Prochaines séances / matchs : " + totalEntrainements + " programmés\n• Académie Kawkab de Marrakech (2026-2027)");
    }

    private void configureRolePermissions(Role role, Button btnJoueurs, Button btnEntrainements, Button btnPresences, Button btnPaiements, Button btnStats) {
        switch (role) {
            case ENTRAINEUR:
                btnPaiements.setVisibility(View.GONE);
                break;
            case STAFF_MEDICAL:
                btnJoueurs.setVisibility(View.GONE);
                btnEntrainements.setVisibility(View.GONE);
                btnPaiements.setVisibility(View.GONE);
                break;
            case JOUEUR:
                btnJoueurs.setVisibility(View.GONE);
                btnPaiements.setVisibility(View.GONE);
                btnStats.setVisibility(View.GONE);
                break;
            case PROSPECTEUR:
                btnEntrainements.setVisibility(View.GONE);
                btnPresences.setVisibility(View.GONE);
                btnPaiements.setVisibility(View.GONE);
                break;
            case ADMINISTRATOR:
            default:
                break;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() appelé");
        updateLiveStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() appelé");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() appelé");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() appelé");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() appelé");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            updateLiveStats();
            Toast.makeText(this, "Tableau de bord actualisé", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        } else if (id == R.id.action_settings) {
            Toast.makeText(this, "Paramètres - Rôle actif : " + userRole.getDisplayName(), Toast.LENGTH_LONG).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_about)
                .setMessage(R.string.dialog_msg_about_club)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
