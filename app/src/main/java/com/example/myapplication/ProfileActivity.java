package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView profileName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profileName = findViewById(R.id.profileName);
        findViewById(R.id.backArrowProfile).setOnClickListener(v -> finish());

        String userName = getIntent().getStringExtra("userName");

        // Highlight profile icon as active
        ((android.widget.ImageView) findViewById(R.id.navProfileBtn))
            .setColorFilter(getResources().getColor(R.color.coffee_light));

        findViewById(R.id.navHomeProfile).setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("userName", userName);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.navFavProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, FavoritesActivity.class).putExtra("userName", userName));
        });
        findViewById(R.id.navCartProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, CartActivity.class).putExtra("userName", userName));
        });

        ((LinearLayout) findViewById(R.id.menuYourProfile)).setOnClickListener(v ->
            startActivity(new Intent(this, EditProfileActivity.class)));
        ((LinearLayout) findViewById(R.id.menuMyOrders)).setOnClickListener(v ->
            startActivity(new Intent(this, OrderHistoryActivity.class)));
        ((LinearLayout) findViewById(R.id.menuSetting)).setOnClickListener(v ->
            startActivity(new Intent(this, SettingsActivity.class)));
        ((LinearLayout) findViewById(R.id.menuPrivacy)).setOnClickListener(v -> showPrivacyPolicy());
        ((LinearLayout) findViewById(R.id.menuInvite)).setOnClickListener(v -> inviteFriend());
        ((LinearLayout) findViewById(R.id.menuLogout)).setOnClickListener(v -> showLogoutDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        int userId = SessionManager.getUserId(this);
        if (userId == -1) return;

        // Load profile photo
        ImageView avatar = findViewById(R.id.profileAvatar);
        String photoUri = SessionManager.getPhotoUri(this);
        if (photoUri != null && avatar != null) {
            try {
                avatar.setImageURI(android.net.Uri.parse(photoUri));
                avatar.clearColorFilter();
                avatar.setBackgroundColor(0x00000000);
                avatar.setPadding(0, 0, 0, 0);
            } catch (Exception ignored) {
                avatar.setColorFilter(0xFFFFFFFF, android.graphics.PorterDuff.Mode.SRC_IN);
            }
        } else if (avatar != null) {
            avatar.setColorFilter(0xFFFFFFFF, android.graphics.PorterDuff.Mode.SRC_IN);
        }

        Cursor c = AppDatabase.get(this).getReadableDatabase()
            .rawQuery("SELECT fullName, phone, address FROM users WHERE id=?",
                new String[]{String.valueOf(userId)});
        if (c.moveToFirst()) {
            String name    = c.getString(0);
            String phone   = c.getString(1);
            String address = c.getString(2);
            if (name    != null) profileName.setText(name);
            TextView profilePhone   = findViewById(R.id.profilePhone);
            TextView profileAddress = findViewById(R.id.profileAddress);
            profilePhone.setText(phone != null && !phone.isEmpty() ? "📞 " + phone : "No contact number");
            profileAddress.setText(address != null && !address.isEmpty() ? "🏠 " + address : "No address");
        }
        c.close();
    }

    private void showPrivacyPolicy() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("Privacy Policy")
            .setMessage("Thanks a Latte collects your name and email for account management only. " +
                "Your data is stored locally on your device and is never shared with third parties.")
            .setPositiveButton("OK", (d, w) -> d.dismiss()).show();
    }

    private void inviteFriend() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Try Thanks a Latte!");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Hey! Check out Thanks a Latte — a great coffee ordering app!");
        startActivity(Intent.createChooser(shareIntent, "Invite a Friend"));
    }

    private void showLogoutDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xFF7B4F2E);
        layout.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("Logout");
        title.setTextSize(20);
        title.setTextColor(0xFFFFFFFF);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, 0, 0, 16);
        layout.addView(title);

        TextView message = new TextView(this);
        message.setText("Are you sure you want to logout?");
        message.setTextSize(14);
        message.setTextColor(0xFFFFFFFF);
        message.setPadding(0, 0, 0, 32);
        layout.addView(message);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView btnNo = new TextView(this);
        btnNo.setText("No");
        btnNo.setGravity(android.view.Gravity.CENTER);
        btnNo.setTextColor(0xFFFFFFFF);
        btnNo.setTextSize(14);
        btnNo.setTypeface(null, android.graphics.Typeface.BOLD);
        btnNo.setBackgroundColor(0xFF5A3520);
        LinearLayout.LayoutParams noParams = new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        noParams.setMarginEnd(8);
        btnNo.setLayoutParams(noParams);
        btnNo.setPadding(0, 28, 0, 28);

        TextView btnYes = new TextView(this);
        btnYes.setText("Yes");
        btnYes.setGravity(android.view.Gravity.CENTER);
        btnYes.setTextColor(0xFFFFFFFF);
        btnYes.setTextSize(14);
        btnYes.setTypeface(null, android.graphics.Typeface.BOLD);
        btnYes.setBackgroundColor(0xFF5A3520);
        btnYes.setLayoutParams(new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        btnYes.setPadding(0, 28, 0, 28);

        btnRow.addView(btnNo);
        btnRow.addView(btnYes);
        layout.addView(btnRow);

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
            .setView(layout)
            .create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnNo.setOnClickListener(v -> dialog.dismiss());
        btnYes.setOnClickListener(v -> {
            SessionManager.logout(this);
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            dialog.dismiss();
        });

        dialog.show();
    }
}
