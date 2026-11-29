/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : DetailJoueurActivity.java
 * Description  : Fiche détaillée d'un joueur avec PopupMenu (Modifier / Supprimer) et stats dynamiques (F5)
 * Responsable(s) :

 *   - ISMAIL LAMRANI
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

import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Joueur;

public class DetailJoueurActivity extends BaseActivity {

    private String joueurId;
    private Joueur joueur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_joueur);

        applyEdgeToEdgePadding(R.id.mainDetailJoueur);
        setupToolbar("KACM Academy - Fiche Joueur", "Détails & Performances", true);

        TextView tvNomComplet = findViewById(R.id.tvJoueurNomComplet);
        TextView tvPosteCat = findViewById(R.id.tvJoueurPosteCat);
        TextView tvValMatchs = findViewById(R.id.tvValMatchs);
        TextView tvValButs = findViewById(R.id.tvValButs);
        TextView tvValMedical = findViewById(R.id.tvValMedical);
        Button btnActions = findViewById(R.id.btnBack); // or action button

        joueurId = getIntent().getStringExtra(Constants.EXTRA_JOUEUR_ID);
        loadJoueurData();

        btnActions.setText("Options & Actions (PopupMenu)");
        btnActions.setOnClickListener(this::showPlayerPopupMenu);
    }

    private void loadJoueurData() {
        if (joueurId != null) {
            joueur = JoueurRepository.getInstance().getJoueurById(joueurId);
            if (joueur != null) {
                TextView tvNomComplet = findViewById(R.id.tvJoueurNomComplet);
                TextView tvPosteCat = findViewById(R.id.tvJoueurPosteCat);
                TextView tvValMatchs = findViewById(R.id.tvValMatchs);
                TextView tvValButs = findViewById(R.id.tvValButs);
                TextView tvValMedical = findViewById(R.id.tvValMedical);

                tvNomComplet.setText(joueur.getFullName());
                tvPosteCat.setText(joueur.getPoste() + " • " + joueur.getAge() + " ans • " + joueur.getCategorie());
                tvValMatchs.setText(String.valueOf(joueur.getMatchJoues()));
                tvValButs.setText(String.valueOf(joueur.getButsMarques()));
                tvValMedical.setText(joueur.getStatusMedical());
            }
        }
    }

    private void showPlayerPopupMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenuInflater().inflate(R.menu.menu_popup, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_details) {
                Toast.makeText(this, "Joueur : " + (joueur != null ? joueur.getFullName() : ""), Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.popup_edit) {
                Intent editIntent = new Intent(DetailJoueurActivity.this, AjoutJoueurActivity.class);
                editIntent.putExtra(Constants.EXTRA_JOUEUR_ID, joueurId);
                startActivity(editIntent);
                return true;
            } else if (id == R.id.popup_delete) {
                new AlertDialog.Builder(this)
                        .setTitle("Confirmation de suppression")
                        .setMessage("Voulez-vous vraiment supprimer ce joueur ?")
                        .setPositiveButton("Supprimer", (dialog, which) -> {
                            JoueurRepository.getInstance().removeJoueur(joueurId);
                            Toast.makeText(this, R.string.msg_item_deleted, Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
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
        loadJoueurData();
    }
}
