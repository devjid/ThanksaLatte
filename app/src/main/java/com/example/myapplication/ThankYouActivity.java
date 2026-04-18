package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class ThankYouActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thank_you);

        String userName = getIntent().getStringExtra("userName");

        // Hide back arrow — redirect to home instead
        findViewById(R.id.backArrowThankYou).setVisibility(android.view.View.GONE);
    }
}
