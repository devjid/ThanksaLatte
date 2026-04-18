package com.example.myapplication;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    EditText editName, editEmail, editPhone, editAddress;
    ImageView avatarImage;
    String selectedPhotoUri = null;

    private final ActivityResultLauncher<String> pickImage =
        registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                selectedPhotoUri = uri.toString();
                avatarImage.setImageURI(uri);
                avatarImage.clearColorFilter();
                avatarImage.setBackgroundColor(0x00000000);
                avatarImage.setPadding(0, 0, 0, 0);
                avatarImage.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        editName    = findViewById(R.id.editName);
        editEmail   = findViewById(R.id.editEmail);
        editPhone   = findViewById(R.id.editPhone);
        editAddress = findViewById(R.id.editAddress);
        avatarImage = findViewById(R.id.editAvatarImage);

        // Load existing photo if any
        String existing = SessionManager.getPhotoUri(this);
        if (existing != null) {
            try {
                avatarImage.setImageURI(Uri.parse(existing));
                avatarImage.clearColorFilter();
                avatarImage.setBackgroundColor(0x00000000);
                avatarImage.setPadding(0, 0, 0, 0);
                avatarImage.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            } catch (Exception ignored) {}
        }

        avatarImage.setOnClickListener(v -> pickImage.launch("image/*"));

        int userId = SessionManager.getUserId(this);
        Cursor c = AppDatabase.get(this).getReadableDatabase()
            .rawQuery("SELECT fullName, email, phone, address FROM users WHERE id=?",
                new String[]{String.valueOf(userId)});
        if (c.moveToFirst()) {
            editName.setText(c.getString(0));
            editEmail.setText(c.getString(1));
            if (c.getString(2) != null) editPhone.setText(c.getString(2));
            if (c.getString(3) != null) editAddress.setText(c.getString(3));
        }
        c.close();

        findViewById(R.id.editProfileBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.btnSaveProfile)).setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String name    = editName.getText().toString().trim();
        String email   = editEmail.getText().toString().trim();
        String phone   = editPhone.getText().toString().trim();
        String address = editAddress.getText().toString().trim();

        if (TextUtils.isEmpty(name)) { editName.setError("Name is required"); return; }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Valid email is required"); return;
        }

        int userId = SessionManager.getUserId(this);
        if (userId == -1) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        SQLiteDatabase db = AppDatabase.get(this).getWritableDatabase();
        Cursor c = db.rawQuery(
            "SELECT id FROM users WHERE email=? AND id!=?",
            new String[]{email, String.valueOf(userId)});
        boolean taken = c.moveToFirst();
        c.close();
        if (taken) { editEmail.setError("Email already in use"); return; }

        ContentValues cv = new ContentValues();
        cv.put("fullName", name);
        cv.put("email", email);
        cv.put("phone", phone);
        cv.put("address", address);
        db.update("users", cv, "id=?", new String[]{String.valueOf(userId)});

        if (selectedPhotoUri != null) {
            SessionManager.savePhotoUri(this, selectedPhotoUri);
        }

        SessionManager.updateFullName(this, name);
        Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
