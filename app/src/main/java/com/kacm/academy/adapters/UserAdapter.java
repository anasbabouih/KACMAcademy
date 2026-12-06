/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : UserAdapter.java
 * Description  : Adaptateur personnalisé avec ViewHolder et avatar initiales pour les comptes utilisateurs
 * Responsable(s) :
 *   - ANAS BABOUIH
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
import java.util.Locale;

public class UserAdapter extends ArrayAdapter<User> {

    private static class ViewHolder {
        final TextView tvAvatar;
        final TextView tvUsername;
        final TextView tvCategory;
        final TextView tvRoleBadge;

        ViewHolder(View view) {
            tvAvatar = view.findViewById(R.id.tvUserAvatar);
            tvUsername = view.findViewById(R.id.tvUsername);
            tvCategory = view.findViewById(R.id.tvUserCategory);
            tvRoleBadge = view.findViewById(R.id.tvUserRoleBadge);
        }
    }

    public UserAdapter(@NonNull Context context, @NonNull List<User> users) {
        super(context, 0, users);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_user, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        User user = getItem(position);
        if (user != null) {
            String username = user.getUsername() != null ? user.getUsername() : "";
            String initial = !username.isEmpty()
                    ? String.valueOf(username.charAt(0)).toUpperCase(Locale.ROOT)
                    : "U";
            holder.tvAvatar.setText(initial);
            holder.tvUsername.setText(username);
            holder.tvCategory.setText(getContext().getString(R.string.user_category_format, user.getCategory()));
            holder.tvRoleBadge.setText(user.getRole().getDisplayName());
        }

        return convertView;
    }
}
