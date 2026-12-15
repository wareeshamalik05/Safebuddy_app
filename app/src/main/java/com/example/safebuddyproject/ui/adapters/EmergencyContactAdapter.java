package com.example.safebuddyproject.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.safebuddyproject.R;
import com.example.safebuddyproject.data.model.EmergencyContact;

import java.util.List;

public class EmergencyContactAdapter extends ArrayAdapter<EmergencyContact> {

    public interface OnPopupMenuItemClickListener {
        void onEditClick(EmergencyContact contact);
        void onDeleteClick(EmergencyContact contact);
    }

    private final OnPopupMenuItemClickListener listener;

    public EmergencyContactAdapter(@NonNull Context context, @NonNull List<EmergencyContact> contacts, OnPopupMenuItemClickListener listener) {
        super(context, 0, contacts);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_emergency_contact, parent, false);
        }

        EmergencyContact contact = getItem(position);

        TextView tvName = convertView.findViewById(R.id.tvContactName);
        TextView tvRelation = convertView.findViewById(R.id.tvContactRelation);
        ImageView btnPopupMenu = convertView.findViewById(R.id.btnPopupMenu);

        if (contact != null) {
            tvName.setText(contact.getName());
            tvRelation.setText(contact.getRelationship() + " • " + contact.getPhoneNumber());

            // Popup Menu implementation for individual items
            btnPopupMenu.setOnClickListener(v -> {
                PopupMenu popupMenu = new PopupMenu(getContext(), v);
                popupMenu.getMenu().add(0, 1, 0, "Edit Contact");
                popupMenu.getMenu().add(0, 2, 1, "Delete Contact");
                popupMenu.setOnMenuItemClickListener(item -> {
                    if (item.getItemId() == 1) {
                        if (listener != null) listener.onEditClick(contact);
                        return true;
                    } else if (item.getItemId() == 2) {
                        if (listener != null) listener.onDeleteClick(contact);
                        return true;
                    }
                    return false;
                });
                popupMenu.show();
            });
        }

        return convertView;
    }
}
