/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : JoueurAdapter.java
 * Description  : Adaptateur personnalisé pour afficher la liste des joueurs
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.kacm.academy.R;
import com.kacm.academy.models.Joueur;

import java.util.List;

public class JoueurAdapter extends ArrayAdapter<Joueur> {

    public JoueurAdapter(@NonNull Context context, @NonNull List<Joueur> joueurs) {
        super(context, 0, joueurs);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_joueur, parent, false);
        }

        Joueur joueur = getItem(position);

        TextView tvNom = convertView.findViewById(R.id.tvJoueurNom);
        TextView tvDetails = convertView.findViewById(R.id.tvJoueurDetails);
        TextView tvCategorie = convertView.findViewById(R.id.tvJoueurCategorie);

        if (joueur != null) {
            tvNom.setText(joueur.getFullName());
            tvDetails.setText("Poste : " + joueur.getPoste() + " • Âge : " + joueur.getAge() + " ans • Buts : " + joueur.getButsMarques());
            tvCategorie.setText(joueur.getCategorie());
        }

        return convertView;
    }
}
