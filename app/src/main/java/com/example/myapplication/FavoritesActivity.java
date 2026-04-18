package com.example.myapplication;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class FavoritesActivity extends AppCompatActivity {

    LinearLayout favContainer;
    String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        userName = getIntent().getStringExtra("userName");
        favContainer = findViewById(R.id.favContainer);
        findViewById(R.id.favBack).setOnClickListener(v -> finish());
        renderFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderFavorites();
    }

    private void renderFavorites() {
        favContainer.removeAllViews();
        FavoritesManager.getFavorites(this, items -> {
            if (items.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No favorites yet.\nTap the heart on any item to save it!");
                empty.setTextSize(15);
                empty.setTextColor(0xFF8B5E3C);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(32, 80, 32, 0);
                favContainer.addView(empty);
                return;
            }

            LinearLayout row = null;
            for (int i = 0; i < items.size(); i++) {
                if (i % 2 == 0) {
                    row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    rp.bottomMargin = 16;
                    row.setLayoutParams(rp);
                    favContainer.addView(row);
                }
                row.addView(createFavCard(items.get(i)));
            }
            if (items.size() % 2 != 0 && row != null) {
                android.view.View spacer = new android.view.View(this);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
                row.addView(spacer);
            }
        });
    }

    private android.view.View createFavCard(FavoritesManager.FavoriteItem item) {
        LinearLayout card = new LinearLayout(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cp.setMarginEnd(16);
        card.setLayoutParams(cp);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.card_bg);
        card.setPadding(16, 16, 16, 16);
        card.setElevation(8f);

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("name", item.name);
            intent.putExtra("sub", item.sub);
            intent.putExtra("price", item.price);
            intent.putExtra("image", item.imageRes);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });

        // Image with heart overlay
        RelativeLayout imgContainer = new RelativeLayout(this);
        imgContainer.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 240));

        ImageView img = new ImageView(this);
        img.setLayoutParams(new RelativeLayout.LayoutParams(
            RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
        img.setImageResource(item.imageRes);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imgContainer.addView(img);

        // Heart button (filled since it's in favorites)
        ImageView heart = new ImageView(this);
        RelativeLayout.LayoutParams hp = new RelativeLayout.LayoutParams(52, 52);
        hp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        hp.addRule(RelativeLayout.ALIGN_PARENT_END);
        hp.setMargins(0, 8, 8, 0);
        heart.setLayoutParams(hp);
        heart.setImageResource(R.drawable.ic_heart_filled);
        heart.setBackgroundResource(R.drawable.heart_bg);
        heart.setPadding(10, 10, 10, 10);
        heart.setOnClickListener(v -> {
            FavoritesManager.toggleFavorite(this, item.name, item.sub, item.price, item.imageRes);
            renderFavorites();
        });
        imgContainer.addView(heart);
        card.addView(imgContainer);

        TextView tvName = new TextView(this);
        tvName.setText(item.name);
        tvName.setTextSize(14);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setTextColor(0xFFFFFFFF);
        tvName.setPadding(0, 12, 0, 0);
        card.addView(tvName);

        TextView tvSub = new TextView(this);
        tvSub.setText(item.sub);
        tvSub.setTextSize(11);
        tvSub.setTextColor(0xFFE0C9B0);
        card.addView(tvSub);

        TextView tvPrice = new TextView(this);
        tvPrice.setText("\u20B1" + item.price);
        tvPrice.setTextSize(14);
        tvPrice.setTypeface(null, Typeface.BOLD);
        tvPrice.setTextColor(0xFFFFFFFF);
        tvPrice.setPadding(0, 8, 0, 0);
        card.addView(tvPrice);

        return card;
    }
}
