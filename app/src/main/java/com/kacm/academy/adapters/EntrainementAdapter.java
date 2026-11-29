/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : EntrainementAdapter.java
 * Description  : Adaptateur personnalisé pour afficher les entraînements et matchs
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
import com.kacm.academy.models.Entrainement;

import java.util.List;

public class EntrainementAdapter extends ArrayAdapter<Entrainement> {

    public EntrainementAdapter(@NonNull Context context, @NonNull List<Entrainement> entrainements) {
        super(context, 0, entrainements);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_entrainement, parent, false);
        }

        Entrainement ent = getItem(position);

        TextView tvTitre = convertView.findViewById(R.id.tvTitre);
        TextView tvUrgence = convertView.findViewById(R.id.tvUrgence);
        TextView tvDateTime = convertView.findViewById(R.id.tvDateTime);
        TextView tvCategorie = convertView.findViewById(R.id.tvEntCategorie);

        if (ent != null) {
            tvTitre.setText(ent.getTitre());
            tvUrgence.setText(ent.isUrgent() ? "[URGENT]" : "");
            tvDateTime.setText(ent.getDate() + " à " + ent.getHeure());
            tvCategorie.setText(ent.getCategorie());
        }

        return convertView;
    }
}
