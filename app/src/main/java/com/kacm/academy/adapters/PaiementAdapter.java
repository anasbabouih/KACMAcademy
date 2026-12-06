/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : PaiementAdapter.java
 * Description  : Adaptateur personnalisé avec ViewHolder et badges de statut colorés pour les cotisations
 * Responsable(s) :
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
import androidx.core.content.ContextCompat;

import com.kacm.academy.R;
import com.kacm.academy.models.Paiement;

import java.util.List;

public class PaiementAdapter extends ArrayAdapter<Paiement> {

    private static class ViewHolder {
        final TextView tvJoueur;
        final TextView tvDetails;
        final TextView tvStatut;

        ViewHolder(View view) {
            tvJoueur = view.findViewById(R.id.tvPaiementJoueur);
            tvDetails = view.findViewById(R.id.tvPaiementDetails);
            tvStatut = view.findViewById(R.id.tvPaiementStatut);
        }
    }

    public PaiementAdapter(@NonNull Context context, @NonNull List<Paiement> paiements) {
        super(context, 0, paiements);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_paiement, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Paiement paiement = getItem(position);
        if (paiement != null) {
            holder.tvJoueur.setText(paiement.getJoueurNom());
            holder.tvDetails.setText(getContext().getString(
                    R.string.paiement_subtitle_format,
                    paiement.getCategorie(),
                    paiement.getPeriode(),
                    paiement.getMontantMad()
            ));
            if (paiement.isPaye()) {
                holder.tvStatut.setText(R.string.paiement_status_paid);
                holder.tvStatut.setTextColor(ContextCompat.getColor(getContext(), R.color.success_green));
                holder.tvStatut.setBackgroundResource(R.drawable.bg_pill_green);
            } else {
                holder.tvStatut.setText(R.string.paiement_status_pending);
                holder.tvStatut.setTextColor(ContextCompat.getColor(getContext(), R.color.error_red));
                holder.tvStatut.setBackgroundResource(R.drawable.bg_pill_red);
            }
        }

        return convertView;
    }
}
