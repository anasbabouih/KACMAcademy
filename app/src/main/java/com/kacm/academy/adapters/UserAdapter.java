/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : UserAdapter.java
 * Description  : Adaptateur personnalisé pour afficher la liste des comptes utilisateurs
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
import com.kacm.academy.models.User;

import java.util.List;

public class UserAdapter extends ArrayAdapter<User> {

    public UserAdapter(@NonNull Context context, @NonNull List<User> users) {
        super(context, 0, users);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_user, parent, false);
        }

        User user = getItem(position);

        TextView tvUsername = convertView.findViewById(R.id.tvUsername);
        TextView tvCategory = convertView.findViewById(R.id.tvUserCategory);
        TextView tvRoleBadge = convertView.findViewById(R.id.tvUserRoleBadge);

        if (user != null) {
            tvUsername.setText(user.getUsername());
            tvCategory.setText("Catégorie : " + user.getCategory());
            tvRoleBadge.setText(user.getRole().getDisplayName());
        }

        return convertView;
    }
}
