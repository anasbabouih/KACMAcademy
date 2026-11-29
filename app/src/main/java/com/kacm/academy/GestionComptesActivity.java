/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : GestionComptesActivity.java
 * Description  : Activité d'administration permettant de lister et supprimer les comptes utilisateurs (Admin uniquement)
 * Responsable(s) :

 *   - WIAME AKOUBRI

 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.kacm.academy.adapters.UserAdapter;
import com.kacm.academy.data.UserRepository;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class GestionComptesActivity extends BaseActivity {

    private UserAdapter adapter;
    private final List<User> userList = new ArrayList<>();
    private TextView tvEmptyComptes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_comptes);

        // Access Control (Admin only)
        if (!SessionManager.getInstance().isAdmin()) {
            Toast.makeText(this, R.string.error_admin_only, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        applyEdgeToEdgePadding(R.id.mainGestionComptes);
        setupToolbar(getString(R.string.title_gestion_comptes), getString(R.string.subtitle_gestion_comptes), true);

        Button btnCreerCompte = findViewById(R.id.btnCreerCompte);
        ListView listViewComptes = findViewById(R.id.listViewComptes);
        tvEmptyComptes = findViewById(R.id.tvEmptyComptes);

        adapter = new UserAdapter(this, userList);
        listViewComptes.setAdapter(adapter);

        btnCreerCompte.setOnClickListener(v -> {
            Intent intent = new Intent(GestionComptesActivity.this, AjoutCompteActivity.class);
            startActivity(intent);
        });

        listViewComptes.setOnItemLongClickListener((parent, view, position, id) -> {
            User user = userList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_title_confirm)
                    .setMessage("Voulez-vous vraiment supprimer le compte \"" + user.getUsername() + "\" ?")
                    .setPositiveButton("Supprimer", (dialog, which) -> {
                        boolean success = UserRepository.getInstance().removeUser(user.getUsername());
                        if (success) {
                            loadUsers();
                            Toast.makeText(this, R.string.msg_compte_deleted, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, R.string.error_cannot_delete_admin, Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton(R.string.btn_cancel, (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionManager.getInstance().isAdmin()) {
            loadUsers();
        }
    }

    private void loadUsers() {
        List<User> fetched = UserRepository.getInstance().getAllUsers();
        userList.clear();
        userList.addAll(fetched);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (tvEmptyComptes != null) {
            if (userList.isEmpty()) {
                tvEmptyComptes.setVisibility(View.VISIBLE);
            } else {
                tvEmptyComptes.setVisibility(View.GONE);
            }
        }
    }
}
