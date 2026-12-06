/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : EntrainementAdapter.java
 * Description  : Adaptateur personnalisé avec ViewHolder pour afficher les entraînements et matchs
 * Responsable(s) :
 *   - ZAINEB NEFZAOUI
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

    private static class ViewHolder {
        final TextView tvTitre;
        final TextView tvUrgence;
        final TextView tvDateTime;
        final TextView tvCategorie;

        ViewHolder(View view) {
            tvTitre = view.findViewById(R.id.tvTitre);
            tvUrgence = view.findViewById(R.id.tvUrgence);
            tvDateTime = view.findViewById(R.id.tvDateTime);
            tvCategorie = view.findViewById(R.id.tvEntCategorie);
        }
    }

    public EntrainementAdapter(@NonNull Context context, @NonNull List<Entrainement> entrainements) {
        super(context, 0, entrainements);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_entrainement, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Entrainement ent = getItem(position);
        if (ent != null) {
            holder.tvTitre.setText(ent.getTitre());
            holder.tvUrgence.setText(ent.isUrgent() ? getContext().getString(R.string.badge_urgent) : "");
            holder.tvUrgence.setVisibility(ent.isUrgent() ? View.VISIBLE : View.GONE);
            holder.tvDateTime.setText(getContext().getString(
                    R.string.entrainement_datetime_format,
                    ent.getDate(),
                    ent.getHeure()
            ));
            holder.tvCategorie.setText(ent.getCategorie());
        }

        return convertView;
    }
}
