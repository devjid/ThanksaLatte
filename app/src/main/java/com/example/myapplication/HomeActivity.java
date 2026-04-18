package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    TextView tabCoffee, tabPastries, greetingName;
    LinearLayout productGrid;
    EditText searchBar;
    String userName;

    private final String[] coffeeNames  = {"Cappuccino", "Latte", "Americano", "Mocha", "Macchiato", "Hazelnut Coffee", "Irish Coffee"};
    private final int[]    coffeePrices = {90, 90, 80, 80, 80, 85, 95};
    private final int[]    coffeeImages = {
        R.drawable.cappuccino,
        R.drawable.latte,
        R.drawable.americano,
        R.drawable.mocha,
        R.drawable.macchiato,
        R.drawable.hazelnut_coffee,
        R.drawable.irish_coffee
    };

    private final String[] pastryNames  = {"Croissant", "Cinnamon Roll", "Brownies", "Macaron", "Cheesecake", "Tart"};
    private final int[]    pastryPrices = {50, 50, 25, 20, 60, 45};
    private final int[]    pastryImages = {
        R.drawable.croissant,
        R.drawable.cinnamon_roll,
        R.drawable.brownies,
        R.drawable.macaron,
        R.drawable.cheesecake,
        R.drawable.tart
    };

    private boolean showingCoffee = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        greetingName = findViewById(R.id.greetingName);
        tabCoffee    = findViewById(R.id.tabCoffee);
        tabPastries  = findViewById(R.id.tabPastries);
        productGrid  = findViewById(R.id.productGrid);
        searchBar    = findViewById(R.id.searchBar);

        userName = getIntent().getStringExtra("userName");
        if (userName != null && !userName.isEmpty()) {
            greetingName.setText("Hi, " + userName);
        }

        tabCoffee.setOnClickListener(v -> {
            showingCoffee = true;
            updateTabs();
            filterAndRender(searchBar.getText().toString());
        });

        tabPastries.setOnClickListener(v -> {
            showingCoffee = false;
            updateTabs();
            filterAndRender(searchBar.getText().toString());
        });

        // Search filter
        searchBar.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAndRender(s.toString());
            }
            public void afterTextChanged(Editable s) {}
        });
        // Bottom nav — highlight home as active
        android.widget.ImageView navHomeIcon = findViewById(R.id.navHome);
        navHomeIcon.setColorFilter(getResources().getColor(R.color.coffee_light));

        findViewById(R.id.navHome).setOnClickListener(v ->
            Toast.makeText(this, "You're on Home", Toast.LENGTH_SHORT).show()
        );
        findViewById(R.id.navFav).setOnClickListener(v -> {
            Intent intent = new Intent(this, FavoritesActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });
        findViewById(R.id.navCart).setOnClickListener(v -> {
            Intent intent = new Intent(this, CartActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });
        findViewById(R.id.navProfile).setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });

        filterAndRender("");
        updateTabs();
    }

    private void filterAndRender(String query) {
        String[] names  = showingCoffee ? coffeeNames  : pastryNames;
        int[]    prices = showingCoffee ? coffeePrices : pastryPrices;
        int[]    images = showingCoffee ? coffeeImages : pastryImages;

        // When searching, combine both tabs
        if (!query.isEmpty()) {
            String[] allNames  = new String[coffeeNames.length + pastryNames.length];
            int[]    allPrices = new int[coffeePrices.length + pastryPrices.length];
            int[]    allImages = new int[coffeeImages.length + pastryImages.length];
            System.arraycopy(coffeeNames,  0, allNames,  0, coffeeNames.length);
            System.arraycopy(pastryNames,  0, allNames,  coffeeNames.length, pastryNames.length);
            System.arraycopy(coffeePrices, 0, allPrices, 0, coffeePrices.length);
            System.arraycopy(pastryPrices, 0, allPrices, coffeePrices.length, pastryPrices.length);
            System.arraycopy(coffeeImages, 0, allImages, 0, coffeeImages.length);
            System.arraycopy(pastryImages, 0, allImages, coffeeImages.length, pastryImages.length);
            names  = allNames;
            prices = allPrices;
            images = allImages;
        }
        productGrid.removeAllViews();
        productGrid.setOrientation(LinearLayout.VERTICAL);

        boolean anyAdded = false;
        LinearLayout row = null;

        int col = 0;
        for (int i = 0; i < names.length; i++) {
            if (!query.isEmpty() && !names[i].toLowerCase().contains(query.toLowerCase())) continue;

            if (col % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 0, 0, 0);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rowParams.bottomMargin = 16;
                row.setLayoutParams(rowParams);
                row.setWeightSum(2f);
                productGrid.addView(row);
            }
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (col % 2 == 0) cardParams.setMarginEnd(8);
            else cardParams.setMarginStart(8);
            android.view.View card = createCard(names[i], prices[i], images[i]);
            card.setLayoutParams(cardParams);
            row.addView(card);
            col++;
            anyAdded = true;
        }

        if (anyAdded && col % 2 != 0 && row != null) {
            android.view.View spacer = new android.view.View(this);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, 1, 1f);
            sp.setMarginStart(8);
            spacer.setLayoutParams(sp);
            row.addView(spacer);
        }
        if (!anyAdded) {
            TextView empty = new TextView(this);
            empty.setText("No results found");
            empty.setTextColor(0xFF8B5E3C);
            empty.setTextSize(14);
            empty.setPadding(16, 24, 16, 0);
            productGrid.addView(empty);
        }
    }

    private void updateTabs() {
        if (showingCoffee) {
            tabCoffee.setBackgroundResource(R.drawable.tab_selected_bg);
            tabCoffee.setTextColor(getResources().getColor(android.R.color.white));
            tabPastries.setBackgroundResource(R.drawable.tab_unselected_bg);
            tabPastries.setTextColor(getResources().getColor(R.color.coffee_brown));
        } else {
            tabPastries.setBackgroundResource(R.drawable.tab_selected_bg);
            tabPastries.setTextColor(getResources().getColor(android.R.color.white));
            tabCoffee.setBackgroundResource(R.drawable.tab_unselected_bg);
            tabCoffee.setTextColor(getResources().getColor(R.color.coffee_brown));
        }
    }

    private android.view.View createCard(String name, int price, int imageRes) {
        LinearLayout card = new LinearLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(0, 0, 0, 0);
        card.setLayoutParams(params);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.card_bg);
        card.setPadding(16, 16, 16, 16);
        card.setElevation(0f);

        // Card tap is intentionally disabled — use + to add/customize

        // Image with heart overlay
        android.widget.RelativeLayout imgContainer = new android.widget.RelativeLayout(this);
        imgContainer.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 240));

        android.widget.ImageView img = new android.widget.ImageView(this);
        img.setLayoutParams(new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.MATCH_PARENT,
            android.widget.RelativeLayout.LayoutParams.MATCH_PARENT));
        img.setImageResource(imageRes);
        img.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        imgContainer.addView(img);

        android.widget.ImageView heart = new android.widget.ImageView(this);
        android.widget.RelativeLayout.LayoutParams hp =
            new android.widget.RelativeLayout.LayoutParams(52, 52);
        hp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_TOP);
        hp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_END);
        hp.setMargins(0, 8, 8, 0);
        heart.setLayoutParams(hp);
        heart.setBackgroundResource(R.drawable.heart_bg);
        heart.setPadding(10, 10, 10, 10);
        boolean[] isFav = {FavoritesManager.isFavorite(this, name)};
        heart.setImageResource(isFav[0] ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        heart.setOnClickListener(v -> {
            FavoritesManager.toggleFavorite(this, name, "", price, imageRes);
            isFav[0] = FavoritesManager.isFavorite(this, name);
            heart.setImageResource(isFav[0] ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            Toast.makeText(this,
                isFav[0] ? name + " added to favorites!" : name + " removed from favorites",
                Toast.LENGTH_SHORT).show();
        });
        imgContainer.addView(heart);
        card.addView(imgContainer);

        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextSize(14);
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        tvName.setTextColor(0xFFFFFFFF);
        tvName.setPadding(0, 12, 0, 0);
        card.addView(tvName);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = 12;
        row.setLayoutParams(rowParams);

        TextView tvPrice = new TextView(this);
        tvPrice.setText("\u20B1" + price);
        tvPrice.setTextSize(14);
        tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
        tvPrice.setTextColor(0xFFFFFFFF);
        LinearLayout.LayoutParams priceParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvPrice.setLayoutParams(priceParams);
        row.addView(tvPrice);

        TextView addBtn = new TextView(this);
        addBtn.setText("+");
        addBtn.setTextColor(0xFFFFFFFF);
        addBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        addBtn.setGravity(android.view.Gravity.CENTER);
        addBtn.setBackgroundResource(R.drawable.add_btn_bg);
        addBtn.setLayoutParams(new LinearLayout.LayoutParams(56, 56));
        addBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("name", name);
            intent.putExtra("sub", "");
            intent.putExtra("price", price);
            intent.putExtra("image", imageRes);
            intent.putExtra("userName", userName);
            intent.putExtra("isPastry", !showingCoffee);
            startActivity(intent);
        });
        row.addView(addBtn);

        card.addView(row);
        return card;
    }
}
