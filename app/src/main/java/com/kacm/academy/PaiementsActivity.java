/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : PaiementsActivity.java
 * Description  : Activité de suivi des cotisations et paiements (F9)
 * Responsable(s) :

 *   - ZAINEB NEFZAOUI

 */
package com.kacm.academy;

import android.os.Bundle;

public class PaiementsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paiements);

        applyEdgeToEdgePadding(R.id.mainPaiements);
        setupToolbar("KACM Academy - Paiements", "Cotisations & Finances", true);
    }
}
