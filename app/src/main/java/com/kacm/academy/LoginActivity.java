/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : LoginActivity.java
 * Description  : Interface d'authentification connectée au UserRepository et SessionManager
 * Responsable(s) :
 *   - ANAS BABOUIH
 */
package com.kacm.academy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.kacm.academy.data.UserRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.SessionManager;

public class LoginActivity extends BaseActivity {

    private EditText etUsername;
    private EditText etPassword;
    private TextView tvErrorMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        applyEdgeToEdgePadding(R.id.main_login);

        // Clear any previous session upon reaching login
        SessionManager.getInstance().clear();

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);

        btnLogin.setOnClickListener(v -> handleLogin());
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_GO) {
                handleLogin();
                return true;
            }
            return false;
        });
    }

    private void handleLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        tvErrorMessage.setVisibility(View.GONE);

        if (username.isEmpty() || password.isEmpty()) {
            tvErrorMessage.setText(R.string.error_empty_fields);
            tvErrorMessage.setVisibility(View.VISIBLE);
            return;
        }

        User user = UserRepository.getInstance().authenticate(username, password);

        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);

            Toast.makeText(this, getString(R.string.success_login, user.getRole().getDisplayName()), Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, AccueilActivity.class);
            intent.putExtra(Constants.EXTRA_USER_NAME, user.getUsername());
            intent.putExtra(Constants.EXTRA_USER_ROLE, user.getRole().getDisplayName());
            intent.putExtra(Constants.EXTRA_USER_CATEGORY, user.getCategory());
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            tvErrorMessage.setText(R.string.error_invalid_credentials);
            tvErrorMessage.setVisibility(View.VISIBLE);
        }
    }
}
