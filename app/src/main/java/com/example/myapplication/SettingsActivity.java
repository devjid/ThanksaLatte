package com.example.myapplication;

import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.settingsBack).setOnClickListener(v -> finish());

        Switch notifSwitch = findViewById(R.id.switchNotifications);

        notifSwitch.setOnCheckedChangeListener((btn, checked) ->
            Toast.makeText(this,
                checked ? "Notifications enabled" : "Notifications disabled",
                Toast.LENGTH_SHORT).show()
        );
    }
}
