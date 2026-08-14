package com.example.contactdatabase;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {
    public interface ContactActionListener { void onEdit(Contact contact); void onDelete(Contact contact); }
    private final List<Contact> contacts;
    private final ContactActionListener listener;
    public ContactAdapter(List<Contact> contacts, ContactActionListener listener) { this.contacts = contacts; this.listener = listener; }

    @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.name.setText(contact.getName());
        holder.dob.setText(holder.itemView.getContext().getString(R.string.dob_value, contact.getDateOfBirth()));
        holder.email.setText(contact.getEmail());
        holder.avatar.setImageResource(AvatarUtils.drawableId(holder.itemView.getContext(), contact.getAvatarName()));
        holder.itemView.setOnClickListener(v -> listener.onEdit(contact));
        holder.delete.setOnClickListener(v -> listener.onDelete(contact));
    }

    @Override public int getItemCount() { return contacts.size(); }

    static Intent editIntent(Context context, Contact c) {
        return new Intent(context, MainActivity.class).putExtra(MainActivity.EXTRA_CONTACT_ID, c.getId())
                .putExtra(MainActivity.EXTRA_NAME, c.getName()).putExtra(MainActivity.EXTRA_DOB, c.getDateOfBirth())
                .putExtra(MainActivity.EXTRA_EMAIL, c.getEmail()).putExtra(MainActivity.EXTRA_AVATAR, c.getAvatarName());
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView avatar; final TextView name, dob, email; final ImageButton delete;
        ViewHolder(@NonNull View itemView) {
            super(itemView); avatar = itemView.findViewById(R.id.itemAvatar); name = itemView.findViewById(R.id.itemName);
            dob = itemView.findViewById(R.id.itemDob); email = itemView.findViewById(R.id.itemEmail); delete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
