package com.example.safegaurd;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ContactsActivity extends AppCompatActivity {

    private static final String TAG = "ContactsActivity";
    private static final String PREFS_NAME = "contacts_prefs";
    private static final String KEY_CONTACTS = "contacts_list";

    RecyclerView recyclerContacts;
    Button btnAddContact;

    ArrayList<Contact> contactList = new ArrayList<>();
    ContactAdapter adapter;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);

        // Initialize Firebase Firestore Database
        db = FirebaseFirestore.getInstance();

        recyclerContacts = findViewById(R.id.recyclerContacts);
        btnAddContact = findViewById(R.id.btnAddContact);

        // Load local contacts for immediate UI availability
        loadLocalContacts();

        recyclerContacts.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ContactAdapter(contactList, (contact, position) -> deleteContact(contact));

        recyclerContacts.setAdapter(adapter);

        // Sync with Firebase Firestore Cloud Database
        syncWithFirebase();

        btnAddContact.setOnClickListener(v -> addContact());
    }

    private void syncWithFirebase() {
        db.collection("contacts")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        contactList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            String name = doc.getString("name");
                            String phone = doc.getString("phone");
                            if (name != null && phone != null) {
                                contactList.add(new Contact(name, phone));
                            }
                        }
                        saveLocalContacts();
                        adapter.notifyDataSetChanged();
                        Log.d(TAG, "Firebase Database connected and contacts synced successfully!");
                    } else {
                        // If Cloud Database is empty, upload initial local contacts
                        uploadAllToFirebase();
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Firebase connection error: ", e));
    }

    private String getDocId(Contact contact) {
        String docId = contact.getPhone().replaceAll("[^0-9]", "");
        if (docId.isEmpty()) {
            docId = contact.getName().toLowerCase().replaceAll("\\s+", "_");
        }
        return docId;
    }

    private void saveContactToFirebase(Contact contact) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", contact.getName());
        data.put("phone", contact.getPhone());

        db.collection("contacts")
                .document(getDocId(contact))
                .set(data)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Contact saved to Firebase: " + contact.getName()))
                .addOnFailureListener(e -> Log.e(TAG, "Failed saving contact to Firebase", e));
    }

    private void uploadAllToFirebase() {
        for (Contact contact : contactList) {
            saveContactToFirebase(contact);
        }
    }

    private void deleteContact(Contact contact) {
        saveLocalContacts();

        // Remove from Firebase Firestore Database
        db.collection("contacts")
                .document(getDocId(contact))
                .delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Contact deleted from Firebase: " + contact.getName()))
                .addOnFailureListener(e -> Log.e(TAG, "Failed deleting contact from Firebase", e));
    }

    private void saveLocalContacts() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        JSONArray array = new JSONArray();
        for (Contact contact : contactList) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("name", contact.getName());
                obj.put("phone", contact.getPhone());
                array.put(obj);
            } catch (JSONException e) {
                Log.e(TAG, "JSON serialization error", e);
            }
        }
        editor.putString(KEY_CONTACTS, array.toString());
        editor.apply();
    }

    private void loadLocalContacts() {
        contactList.clear();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String jsonString = prefs.getString(KEY_CONTACTS, null);
        if (jsonString != null) {
            try {
                JSONArray array = new JSONArray(jsonString);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String name = obj.getString("name");
                    String phone = obj.getString("phone");
                    contactList.add(new Contact(name, phone));
                }
            } catch (JSONException e) {
                Log.e(TAG, "JSON deserialization error", e);
            }
        } else {
            contactList.add(new Contact("Mother", "03001234567"));
            contactList.add(new Contact("Father", "03007654321"));
            saveLocalContacts();
        }
    }

    private void addContact() {

        EditText nameInput = new EditText(this);
        nameInput.setHint("Enter Name");

        EditText phoneInput = new EditText(this);
        phoneInput.setHint("Enter Phone Number");
        phoneInput.setInputType(3);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 10, 35, 10);

        layout.addView(nameInput);
        layout.addView(phoneInput);

        new AlertDialog.Builder(this)
                .setTitle("Add Emergency Contact")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = nameInput.getText().toString().trim();
                    String phone = phoneInput.getText().toString().trim();

                    if (name.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this,
                                "Enter all details",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Contact newContact = new Contact(name, phone);
                    contactList.add(newContact);
                    saveLocalContacts();
                    saveContactToFirebase(newContact);

                    adapter.notifyItemInserted(contactList.size() - 1);
                    Toast.makeText(this, "Contact saved to cloud database!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
