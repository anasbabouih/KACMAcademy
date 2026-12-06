/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : BaseActivity.java
 * Description  : Activité de base gérant l'affichage Edge-to-Edge immersif, la Toolbar, le contrôle d'accès et la déconnexion
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.kacm.academy.models.Permission;
import com.kacm.academy.models.Role;
import com.kacm.academy.utils.SessionManager;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
        }
    }

    protected boolean requireSession() {
        if (!SessionManager.getInstance().isLoggedIn()) {
            Toast.makeText(this, R.string.error_session_expired, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return false;
        }
        return true;
    }

    protected boolean requireRole(Role... allowedRoles) {
        if (!requireSession()) {
            return false;
        }
        if (!SessionManager.getInstance().hasPermission(allowedRoles)) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }
        return true;
    }

    protected boolean requirePermission(Permission permission) {
        if (!requireSession()) {
            return false;
        }
        if (!SessionManager.getInstance().hasPermission(permission)) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }
        return true;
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
        View target = findViewById(viewId);
        if (target == null) return;

        View appBar = findViewById(R.id.appBar);
        if (appBar != null) {
            final int baseAppBarTop = appBar.getPaddingTop();
            final int baseAppBarLeft = appBar.getPaddingLeft();
            final int baseAppBarRight = appBar.getPaddingRight();
            final int baseTargetBottom = target.getPaddingBottom();

            ViewCompat.setOnApplyWindowInsetsListener(target, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                appBar.setPadding(
                        baseAppBarLeft + systemBars.left,
                        baseAppBarTop + systemBars.top,
                        baseAppBarRight + systemBars.right,
                        appBar.getPaddingBottom()
                );
                v.setPadding(0, 0, 0, baseTargetBottom + systemBars.bottom);
                return insets;
            });
        } else {
            ViewCompat.setOnApplyWindowInsetsListener(target, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }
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
