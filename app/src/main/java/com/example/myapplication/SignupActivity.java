package com.example.myapplication;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.security.MessageDigest;

public class SignupActivity extends AppCompatActivity {

    EditText fullName, email, password, confirmPassword;
    Button signupBtn;
    TextView backToLogin;
    ImageView togglePass, toggleConfirm;
    boolean passVisible = false, confirmVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        fullName        = findViewById(R.id.signupFullName);
        email           = findViewById(R.id.signupEmail);
        password        = findViewById(R.id.signupPassword);
        confirmPassword = findViewById(R.id.signupConfirmPassword);
        signupBtn       = findViewById(R.id.signupBtn);
        backToLogin     = findViewById(R.id.backToLogin);
        togglePass      = findViewById(R.id.toggleSignupPassword);
        toggleConfirm   = findViewById(R.id.toggleConfirmPassword);

        togglePass.setOnClickListener(v -> {
            passVisible = !passVisible;
            password.setInputType(passVisible
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            password.setSelection(password.getText().length());
        });

        toggleConfirm.setOnClickListener(v -> {
            confirmVisible = !confirmVisible;
            confirmPassword.setInputType(confirmVisible
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            confirmPassword.setSelection(confirmPassword.getText().length());
        });

        signupBtn.setOnClickListener(v -> register());
        backToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private void register() {
        String name    = fullName.getText().toString().trim();
        String mail    = email.getText().toString().trim();
        String pass    = password.getText().toString().trim();
        String confirm = confirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) { fullName.setError("Full name is required"); return; }
        if (TextUtils.isEmpty(mail) || !mail.toLowerCase().endsWith("@gmail.com")) {
            email.setError("Only Gmail addresses are accepted (@gmail.com)"); return;
        }
        if (pass.length() < 8) { password.setError("Password must be at least 8 characters"); return; }
        if (!pass.equals(confirm)) { confirmPassword.setError("Passwords do not match"); return; }

        SQLiteDatabase db = AppDatabase.get(this).getWritableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM users WHERE email=?", new String[]{mail});
        boolean exists = c.moveToFirst();
        c.close();
        if (exists) { email.setError("Email already registered"); return; }

        ContentValues cv = new ContentValues();
        cv.put("fullName", name);
        cv.put("email", mail);
        cv.put("password", sha256(pass));
        db.insert("users", null, cv);

        Toast.makeText(this, "Account created! Please sign in.", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return input; }
    }
}
