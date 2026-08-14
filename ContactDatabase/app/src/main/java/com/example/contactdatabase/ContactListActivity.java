package com.example.contactdatabase;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class ContactListActivity extends AppCompatActivity implements ContactAdapter.ContactActionListener {
    private final ArrayList<Contact> contactList = new ArrayList<>();
    private ContactAdapter adapter;
    private DatabaseHelper databaseHelper;
    private TextView emptyState;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_list);
        databaseHelper = new DatabaseHelper(this);
        findViewById(R.id.buttonBackToAdd).setOnClickListener(v -> finish());
        emptyState = findViewById(R.id.emptyState);
        RecyclerView recyclerView = findViewById(R.id.recyclerContacts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        adapter = new ContactAdapter(contactList, this);
        recyclerView.setAdapter(adapter);
    }

    @Override protected void onResume() { super.onResume(); loadContacts(); }

    private void loadContacts() {
        int oldSize = contactList.size();
        contactList.clear();
        if (oldSize > 0) adapter.notifyItemRangeRemoved(0, oldSize);
        contactList.addAll(databaseHelper.getAllContacts());
        if (!contactList.isEmpty()) adapter.notifyItemRangeInserted(0, contactList.size());
        emptyState.setVisibility(contactList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override public void onEdit(Contact contact) { startActivity(ContactAdapter.editIntent(this, contact)); }

    @Override public void onDelete(Contact contact) {
        new AlertDialog.Builder(this).setTitle(R.string.delete_title).setMessage(R.string.delete_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> { databaseHelper.deleteContact(contact.getId()); loadContacts(); })
                .show();
    }

    @Override protected void onDestroy() { databaseHelper.close(); super.onDestroy(); }
}
