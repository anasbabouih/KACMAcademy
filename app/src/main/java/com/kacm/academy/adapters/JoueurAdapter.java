/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : JoueurAdapter.java
 * Description  : Adaptateur personnalisé avec ViewHolder et avatar initiales pour afficher la liste des joueurs
 * Responsable(s) :
 *   - WIAME AKOUBRI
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
import java.util.Locale;

public class JoueurAdapter extends ArrayAdapter<Joueur> {

    private static class ViewHolder {
        final TextView tvAvatar;
        final TextView tvNom;
        final TextView tvDetails;
        final TextView tvCategorie;

        ViewHolder(View view) {
            tvAvatar = view.findViewById(R.id.tvJoueurAvatar);
            tvNom = view.findViewById(R.id.tvJoueurNom);
            tvDetails = view.findViewById(R.id.tvJoueurDetails);
            tvCategorie = view.findViewById(R.id.tvJoueurCategorie);
        }
    }

    public JoueurAdapter(@NonNull Context context, @NonNull List<Joueur> joueurs) {
        super(context, 0, joueurs);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_joueur, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Joueur joueur = getItem(position);
        if (joueur != null) {
            holder.tvAvatar.setText(extractInitials(joueur.getPrenom(), joueur.getNom()));
            holder.tvNom.setText(joueur.getFullName());
            holder.tvDetails.setText(getContext().getString(
                    R.string.joueur_details_format,
                    joueur.getPoste(),
                    joueur.getAge(),
                    joueur.getButsMarques()
            ));
            holder.tvCategorie.setText(joueur.getCategorie());
        }

        return convertView;
    }

    private static String extractInitials(String prenom, String nom) {
        StringBuilder sb = new StringBuilder(2);
        if (prenom != null && !prenom.trim().isEmpty()) {
            sb.append(prenom.trim().charAt(0));
        }
        if (nom != null && !nom.trim().isEmpty()) {
            sb.append(nom.trim().charAt(0));
        }
        return sb.length() > 0 ? sb.toString().toUpperCase(Locale.ROOT) : "J";
    }
}
