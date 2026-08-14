package com.example.contactdatabase;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    public static final String EXTRA_CONTACT_ID = "contact_id";
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_DOB = "dob";
    public static final String EXTRA_EMAIL = "email";
    public static final String EXTRA_AVATAR = "avatar";
    private TextInputEditText editName, editDateOfBirth, editEmail;
    private MaterialButton buttonSave;
    private MaterialCardView[] avatarCards;
    private String selectedAvatarName = "avatar_1";
    private int editingContactId = -1;
    private DatabaseHelper databaseHelper;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);
        editName = findViewById(R.id.editName);
        editDateOfBirth = findViewById(R.id.editDateOfBirth);
        editEmail = findViewById(R.id.editEmail);
        buttonSave = findViewById(R.id.buttonSave);
        setupDatePicker();
        setupAvatars();
        loadEditData();
        buttonSave.setOnClickListener(v -> saveContact());
        findViewById(R.id.buttonViewContacts).setOnClickListener(v ->
                startActivity(new Intent(this, ContactListActivity.class)));
    }

    private void setupDatePicker() {
        editDateOfBirth.setShowSoftInputOnFocus(false);
        editDateOfBirth.setOnClickListener(v -> {
            InputMethodManager keyboard = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            keyboard.hideSoftInputFromWindow(editDateOfBirth.getWindowToken(), 0);
            Calendar selected = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
                selected.set(year, month, day);
                editDateOfBirth.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selected.getTime()));
                editDateOfBirth.setError(null);
            }, selected.get(Calendar.YEAR) - 18, selected.get(Calendar.MONTH), selected.get(Calendar.DAY_OF_MONTH));
            dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            dialog.show();
        });
    }

    private void setupAvatars() {
        int[] cardIds = {R.id.avatarCard1, R.id.avatarCard2, R.id.avatarCard3, R.id.avatarCard4, R.id.avatarCard5};
        int[] imageIds = {R.id.avatarImage1, R.id.avatarImage2, R.id.avatarImage3, R.id.avatarImage4, R.id.avatarImage5};
        avatarCards = new MaterialCardView[cardIds.length];
        for (int i = 0; i < cardIds.length; i++) {
            final int index = i;
            avatarCards[i] = findViewById(cardIds[i]);
            ImageView image = findViewById(imageIds[i]);
            image.setImageResource(AvatarUtils.drawableId(this, AvatarUtils.AVATAR_NAMES[i]));
            avatarCards[i].setOnClickListener(v -> selectAvatar(index));
        }
        selectAvatar(0);
    }

    private void selectAvatar(int selectedIndex) {
        selectedAvatarName = AvatarUtils.AVATAR_NAMES[selectedIndex];
        int selectedColor = getColor(R.color.secondary);
        int normalColor = getColor(R.color.avatar_border);
        for (int i = 0; i < avatarCards.length; i++) {
            avatarCards[i].setStrokeColor(i == selectedIndex ? selectedColor : normalColor);
            avatarCards[i].setStrokeWidth(getResources().getDimensionPixelSize(i == selectedIndex ? R.dimen.avatar_selected_stroke : R.dimen.avatar_stroke));
            avatarCards[i].setCardElevation(i == selectedIndex ? getResources().getDimension(R.dimen.avatar_selected_elevation) : 0f);
            avatarCards[i].setContentDescription(getString(i == selectedIndex ? R.string.avatar_selected_description : R.string.avatar_description, i + 1));
        }
    }

    private void loadEditData() {
        Intent intent = getIntent();
        editingContactId = intent.getIntExtra(EXTRA_CONTACT_ID, -1);
        if (editingContactId == -1) return;
        editName.setText(intent.getStringExtra(EXTRA_NAME));
        editDateOfBirth.setText(intent.getStringExtra(EXTRA_DOB));
        editEmail.setText(intent.getStringExtra(EXTRA_EMAIL));
        String avatar = intent.getStringExtra(EXTRA_AVATAR);
        for (int i = 0; i < AvatarUtils.AVATAR_NAMES.length; i++) if (AvatarUtils.AVATAR_NAMES[i].equals(avatar)) selectAvatar(i);
        setTitle(R.string.edit_contact);
        buttonSave.setText(R.string.update_contact);
    }

    private void saveContact() {
        String name = valueOf(editName);
        String dob = valueOf(editDateOfBirth);
        String email = valueOf(editEmail);
        if (name.isEmpty()) { editName.setError(getString(R.string.error_name)); editName.requestFocus(); return; }
        if (dob.isEmpty()) { editDateOfBirth.setError(getString(R.string.error_dob)); editDateOfBirth.requestFocus(); return; }
        if (email.isEmpty()) { editEmail.setError(getString(R.string.error_email_empty)); editEmail.requestFocus(); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { editEmail.setError(getString(R.string.error_email_invalid)); editEmail.requestFocus(); return; }
        if (selectedAvatarName == null) { Toast.makeText(this, R.string.error_avatar, Toast.LENGTH_SHORT).show(); return; }
        Contact contact = new Contact(editingContactId, name, dob, email, selectedAvatarName);
        boolean success = editingContactId == -1 ? databaseHelper.insertContact(contact) != -1 : databaseHelper.updateContact(contact) > 0;
        if (success) {
            Toast.makeText(this, editingContactId == -1 ? R.string.save_success : R.string.update_success, Toast.LENGTH_SHORT).show();
            if (editingContactId == -1) clearForm(); else finish();
        } else Toast.makeText(this, R.string.database_error, Toast.LENGTH_LONG).show();
    }

    private String valueOf(TextInputEditText editText) { return editText.getText() == null ? "" : editText.getText().toString().trim(); }
    private void clearForm() { editName.setText(""); editDateOfBirth.setText(""); editEmail.setText(""); selectAvatar(0); editName.requestFocus(); }

    @Override protected void onDestroy() { databaseHelper.close(); super.onDestroy(); }
}
