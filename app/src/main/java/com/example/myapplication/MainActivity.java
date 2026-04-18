package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText username, password;
    Button loginBtn;
    ImageView togglePassword;
    TextView goSignup;
    boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Auto-login
        if (SessionManager.isLoggedIn(this)) {
            goHome(SessionManager.getFullName(this));
            return;
        }

        setContentView(R.layout.activity_main);

        username       = findViewById(R.id.username);
        password       = findViewById(R.id.password);
        togglePassword = findViewById(R.id.toggle_password);
        loginBtn       = findViewById(R.id.login_button);
        goSignup       = findViewById(R.id.gosignup);

        togglePassword.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            password.setInputType(isPasswordVisible
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            password.setSelection(password.getText().length());
        });

        loginBtn.setOnClickListener(v -> login());
        goSignup.setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
    }

    private void login() {
        String mail = username.getText().toString().trim();
        String pass = password.getText().toString().trim();

        if (TextUtils.isEmpty(mail)) { username.setError("Email is required"); return; }
        if (!mail.toLowerCase().endsWith("@gmail.com")) {
            username.setError("Only Gmail addresses are accepted (@gmail.com)"); return;
        }
        if (TextUtils.isEmpty(pass)) { password.setError("Password is required"); return; }

        SQLiteDatabase db = AppDatabase.get(this).getReadableDatabase();
        Cursor c = db.rawQuery(
            "SELECT id, fullName FROM users WHERE email=? AND password=?",
            new String[]{mail, SignupActivity.sha256(pass)});

        if (c.moveToFirst()) {
            int userId   = c.getInt(0);
            String name  = c.getString(1);
            c.close();
            SessionManager.login(this, userId, name);
            Toast.makeText(this, "Welcome back, " + name + "!", Toast.LENGTH_SHORT).show();
            goHome(name);
        } else {
            c.close();
            Toast.makeText(this, "Invalid email or password.", Toast.LENGTH_SHORT).show();
        }
    }

    private void goHome(String name) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("userName", name);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
