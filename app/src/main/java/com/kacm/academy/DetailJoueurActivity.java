/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : DetailJoueurActivity.java
 * Description  : Fiche détaillée d'un joueur avec PopupMenu (Détails / Modifier / Supprimer) et stats dynamiques (F5)
 * Responsable(s) :
 *   - WIAME AKOUBRI
 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.Permission;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.SessionManager;

import java.util.Locale;

public class DetailJoueurActivity extends BaseActivity {

    private String joueurId;
    private Joueur joueur;
    private boolean canModify = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_joueur);

        if (!requireSession()) {
            return;
        }

        canModify = SessionManager.getInstance().hasPermission(Permission.EDIT_PLAYERS);
        if (!SessionManager.getInstance().hasPermission(Permission.VIEW_PLAYERS)
                && !SessionManager.getInstance().hasPermission(Permission.VIEW_OWN_PLAYER_PROFILE)) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        applyEdgeToEdgePadding(R.id.mainDetailJoueur);
        setupToolbar(getString(R.string.title_detail_joueur), getString(R.string.subtitle_detail_joueur), true);

        Button btnActions = findViewById(R.id.btnBack);
        joueurId = getIntent().getStringExtra(Constants.EXTRA_JOUEUR_ID);
        loadJoueurData();

        if (joueur == null) {
            finish();
            return;
        }

        btnActions.setText(R.string.btn_player_actions);
        btnActions.setOnClickListener(this::showPlayerPopupMenu);
    }

    private void loadJoueurData() {
        if (joueurId == null) return;
        joueur = JoueurRepository.getInstance().getJoueurById(joueurId);
        if (joueur == null) return;
        if (!SessionManager.getInstance().hasPermission(Permission.VIEW_PLAYERS)) {
            User currentUser = SessionManager.getInstance().getCurrentUser();
            if (currentUser == null || !joueurId.equals(currentUser.getJoueurId())) {
                Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }
        if (!SessionManager.getInstance().canAccessCategory(joueur.getCategorie())) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvInitials = findViewById(R.id.tvJoueurInitials);
        TextView tvNomComplet = findViewById(R.id.tvJoueurNomComplet);
        TextView tvPosteCat = findViewById(R.id.tvJoueurPosteCat);
        TextView tvValMatchs = findViewById(R.id.tvValMatchs);
        TextView tvValButs = findViewById(R.id.tvValButs);
        TextView tvValPiedFort = findViewById(R.id.tvValPiedFort);
        TextView tvValMedical = findViewById(R.id.tvValMedical);

        if (tvInitials != null) {
            StringBuilder initials = new StringBuilder(2);
            if (joueur.getPrenom() != null && !joueur.getPrenom().trim().isEmpty()) {
                initials.append(joueur.getPrenom().trim().charAt(0));
            }
            if (joueur.getNom() != null && !joueur.getNom().trim().isEmpty()) {
                initials.append(joueur.getNom().trim().charAt(0));
            }
            tvInitials.setText(initials.length() > 0 ? initials.toString().toUpperCase(Locale.ROOT) : "J");
        }

        tvNomComplet.setText(joueur.getFullName());
        tvPosteCat.setText(getString(
                R.string.detail_joueur_subtitle_format,
                joueur.getPoste(),
                joueur.getAge(),
                joueur.getCategorie()
        ));
        tvValMatchs.setText(String.valueOf(joueur.getMatchJoues()));
        tvValButs.setText(String.valueOf(joueur.getButsMarques()));
        tvValPiedFort.setText(joueur.getPiedFort());
        tvValMedical.setText(joueur.getStatusMedical());

        int medColor;
        int medBg;
        if ("Apte".equalsIgnoreCase(joueur.getStatusMedical())) {
            medColor = R.color.success_green;
            medBg = R.drawable.bg_pill_green;
        } else if ("En rééducation".equalsIgnoreCase(joueur.getStatusMedical())) {
            medColor = R.color.warning_amber;
            medBg = R.drawable.bg_pill_amber;
        } else {
            medColor = R.color.error_red;
            medBg = R.drawable.bg_pill_red;
        }
        tvValMedical.setTextColor(ContextCompat.getColor(this, medColor));
        tvValMedical.setBackgroundResource(medBg);
        int hPad = (int) (10 * getResources().getDisplayMetrics().density);
        int vPad = (int) (4 * getResources().getDisplayMetrics().density);
        tvValMedical.setPadding(hPad, vPad, hPad, vPad);
    }

    private void showPlayerPopupMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenuInflater().inflate(R.menu.menu_popup, popupMenu.getMenu());
        if (!canModify) {
            popupMenu.getMenu().findItem(R.id.popup_edit).setVisible(false);
            popupMenu.getMenu().findItem(R.id.popup_delete).setVisible(false);
        }
        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_details) {
                if (joueur != null) {
                    new AlertDialog.Builder(this)
                            .setTitle(joueur.getFullName())
                            .setMessage(getString(
                                    R.string.dialog_player_summary_format,
                                    joueur.getFullName(),
                                    joueur.getPoste(),
                                    joueur.getAge(),
                                    joueur.getCategorie(),
                                    joueur.getPiedFort(),
                                    joueur.getMatchJoues(),
                                    joueur.getButsMarques(),
                                    joueur.getStatusMedical()
                            ))
                            .setPositiveButton(R.string.btn_ok, (d, w) -> d.dismiss())
                            .show();
                }
                return true;
            } else if (id == R.id.popup_edit && canModify) {
                Intent editIntent = new Intent(DetailJoueurActivity.this, AjoutJoueurActivity.class);
                editIntent.putExtra(Constants.EXTRA_JOUEUR_ID, joueurId);
                startActivity(editIntent);
                return true;
            } else if (id == R.id.popup_delete && canModify) {
                String name = joueur != null ? joueur.getFullName() : "";
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_title_confirm)
                        .setMessage(getString(R.string.dialog_msg_delete_joueur, name))
                        .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                            JoueurRepository.getInstance().removeJoueur(joueurId);
                            Toast.makeText(this, R.string.msg_item_deleted, Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton(R.string.btn_cancel, (dialog, which) -> dialog.dismiss())
                        .show();
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionManager.getInstance().isLoggedIn()) {
            loadJoueurData();
        }
    }
}
