/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : KacmApplication.java
 * Description  : Classe Application initialisant les repositories et la session persistée
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy;

import android.app.Application;

import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.data.MatchSquadRepository;
import com.kacm.academy.data.PaiementRepository;
import com.kacm.academy.data.PresenceRepository;
import com.kacm.academy.data.UserRepository;
import com.kacm.academy.utils.SessionManager;

public class KacmApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        UserRepository.getInstance().init(this);
        JoueurRepository.getInstance().init(this);
        EntrainementRepository.getInstance().init(this);
        MatchSquadRepository.getInstance().init(this);
        PaiementRepository.getInstance().init(this);
        PresenceRepository.getInstance().init(this);
        SessionManager.getInstance().init(this);
    }
}
