/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : AccueilActivity.java
 * Description  : Tableau de bord principal orienté rôle avec contrôle de session sécurisé
 * Responsable(s) :
 *   - ANAS BABOUIH
 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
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
import com.kacm.academy.models.Permission;
import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.SessionManager;

public class AccueilActivity extends BaseActivity {

    private User currentUser;
    private Role userRole;
    private TextView tvStatsSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        if (!requireSession()) {
            return;
        }

        currentUser = SessionManager.getInstance().getCurrentUser();
        userRole = currentUser.getRole();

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

        String category = currentUser.getCategory() != null
                ? currentUser.getCategory()
                : userRole.getDefaultCategory();

        tvWelcomeUser.setText(getString(R.string.accueil_welcome, currentUser.getUsername()));
        tvRoleBadge.setText(getString(R.string.accueil_role_badge, userRole.getDisplayName(), category));
        tvRoleDescription.setText(getString(R.string.accueil_role_desc));

        updateLiveStats();

        if (SessionManager.getInstance().isAdmin()) {
            btnGestionComptes.setVisibility(View.VISIBLE);
            btnGestionComptes.setOnClickListener(v ->
                    startActivity(new Intent(AccueilActivity.this, GestionComptesActivity.class)));
        } else {
            btnGestionComptes.setVisibility(View.GONE);
        }

        configureRolePermissions(userRole, btnNavJoueurs, btnNavEntrainements, btnNavPresences, btnNavPaiements, btnNavStats);

        btnNavJoueurs.setOnClickListener(v -> {
            if (userRole == Role.JOUEUR) {
                String joueurId = currentUser.getJoueurId();
                if (joueurId == null) {
                    Toast.makeText(this, R.string.error_player_profile_unlinked, Toast.LENGTH_SHORT).show();
                } else {
                    Intent profileIntent = new Intent(AccueilActivity.this, DetailJoueurActivity.class);
                    profileIntent.putExtra(Constants.EXTRA_JOUEUR_ID, joueurId);
                    startActivity(profileIntent);
                }
            } else {
                startActivity(new Intent(AccueilActivity.this, JoueursActivity.class));
            }
        });
        btnNavEntrainements.setOnClickListener(v -> startActivity(new Intent(AccueilActivity.this, EntrainementsActivity.class)));
        btnNavPresences.setOnClickListener(v -> startActivity(new Intent(AccueilActivity.this, PresencesActivity.class)));
        btnNavPaiements.setOnClickListener(v -> startActivity(new Intent(AccueilActivity.this, PaiementsActivity.class)));
        btnNavStats.setOnClickListener(v -> {
            Intent statIntent = new Intent(AccueilActivity.this, DetailActivity.class);
            statIntent.putExtra(Constants.EXTRA_SELECTED_ITEM, getString(R.string.header_stats_official));
            startActivity(statIntent);
        });

        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void updateLiveStats() {
        if (tvStatsSummary == null) return;
        int totalJoueurs = JoueurRepository.getInstance().getJoueurs().size();
        int totalEntrainements = EntrainementRepository.getInstance().getEntrainements().size();
        tvStatsSummary.setText(getString(R.string.accueil_stats_summary, totalJoueurs, totalEntrainements));
    }

    private void configureRolePermissions(Role role, Button btnJoueurs, Button btnEntrainements, Button btnPresences, Button btnPaiements, Button btnStats) {
        switch (role) {
            case ENTRAINEUR:
                btnPaiements.setVisibility(View.GONE);
                break;
            case STAFF_MEDICAL:
                btnJoueurs.setVisibility(View.VISIBLE);
                btnEntrainements.setVisibility(View.GONE);
                btnPaiements.setVisibility(View.GONE);
                break;
            case JOUEUR:
                btnJoueurs.setVisibility(SessionManager.getInstance()
                        .hasPermission(Permission.VIEW_OWN_PLAYER_PROFILE) ? View.VISIBLE : View.GONE);
                btnJoueurs.setText(R.string.btn_my_player_profile);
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
        if (SessionManager.getInstance().isLoggedIn()) {
            updateLiveStats();
        }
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
            Toast.makeText(this, R.string.toast_dashboard_refreshed, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        } else if (id == R.id.action_settings) {
            String cat = currentUser != null ? currentUser.getCategory() : "";
            String roleName = userRole != null ? userRole.getDisplayName() : "";
            Toast.makeText(this, getString(R.string.toast_settings_info, roleName, cat), Toast.LENGTH_LONG).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_about)
                .setMessage(R.string.dialog_msg_about_club)
                .setPositiveButton(R.string.btn_ok, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
