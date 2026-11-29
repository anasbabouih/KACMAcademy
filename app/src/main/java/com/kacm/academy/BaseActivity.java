/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : BaseActivity.java
 * Description  : Activité de base gérant l'affichage Edge-to-Edge, la Toolbar et la déconnexion sécurisée
 * Responsable(s) :

 *   - WIAME AKOUBRI

 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kacm.academy.utils.SessionManager;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
    }

    protected void setupToolbar(String title, String subtitle, boolean showBack) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                if (title != null) getSupportActionBar().setTitle(title);
                if (subtitle != null) getSupportActionBar().setSubtitle(subtitle);
                getSupportActionBar().setDisplayHomeAsUpEnabled(showBack);
            }
        }
    }

    protected void applyEdgeToEdgePadding(int viewId) {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(viewId), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    protected void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_confirm)
                .setMessage(R.string.dialog_msg_logout)
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> {
                    SessionManager.getInstance().clear();
                    Intent intent = new Intent(BaseActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
