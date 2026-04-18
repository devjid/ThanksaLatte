package com.example.myapplication;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class DetailActivity extends AppCompatActivity {

    int basePrice;
    int sizeAdj    = 10; // default Medium
    int milkAdj    = 10; // default Oat Milk
    int addonAdj   = 0;
    int pastryAdj  = 0; // ice cream + drizzle + fruit

    TextView detailPrice;
    RadioGroup sizeOptions, milkOptions;
    CheckBox addonEspresso, addonChocolate, addonWhipped, addonVanilla, addonCaramel, addonHazelnut;
    // Pastry checkboxes
    CheckBox iceCreamChoco, iceCreamVanilla, iceCreamMatcha, iceCreamStrawberry, iceCreamCaramel, iceCreamCookies;
    CheckBox drizzleChoco, drizzleCaramel, drizzleStrawberry, drizzleHoney;
    CheckBox fruitStrawberry, fruitBlueberry, fruitMango, fruitKiwi;
    String selectedSize = "Medium";
    String selectedMilk = "Oat Milk";
    String name;
    boolean isPastry;
    int imageRes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        name      = getIntent().getStringExtra("name");
        String sub = getIntent().getStringExtra("sub");
        basePrice  = getIntent().getIntExtra("price", 90);
        isPastry   = getIntent().getBooleanExtra("isPastry", false);
        imageRes   = getIntent().getIntExtra("image", R.drawable.coffee_bg);

        ((android.widget.ImageView) findViewById(R.id.detailImage)).setImageResource(imageRes);
        ((TextView) findViewById(R.id.detailName)).setText(name);
        ((TextView) findViewById(R.id.detailSub)).setText(sub);
        detailPrice = findViewById(R.id.detailPrice);

        findViewById(R.id.detailBack).setOnClickListener(v -> finish());

        LinearLayout coffeeSection = findViewById(R.id.coffeeCustomizeSection);
        LinearLayout pastrySection = findViewById(R.id.pastryCustomizeSection);
        LinearLayout sizeSection   = findViewById(R.id.sizeSection);
        coffeeSection.setVisibility(isPastry ? android.view.View.GONE : android.view.View.VISIBLE);
        pastrySection.setVisibility(isPastry ? android.view.View.VISIBLE : android.view.View.GONE);
        sizeSection.setVisibility(isPastry ? android.view.View.GONE : android.view.View.VISIBLE);

        sizeOptions = findViewById(R.id.sizeOptions);
        milkOptions = findViewById(R.id.milkOptions);

        // For pastries default size adj = 0 (no milk/size pricing)
        if (isPastry) { sizeAdj = 0; milkAdj = 0; }

        sizeOptions.setOnCheckedChangeListener((g, id) -> {
            if (id == R.id.sizeSmall)       { selectedSize = "Small";  sizeAdj = 0;  }
            else if (id == R.id.sizeMedium) { selectedSize = "Medium"; sizeAdj = isPastry ? 0 : 10; }
            else if (id == R.id.sizeLarge)  { selectedSize = "Large";  sizeAdj = isPastry ? 0 : 20; }
            refreshPrice();
        });

        milkOptions.setOnCheckedChangeListener((g, id) -> {
            if (id == R.id.milkNone)        { selectedMilk = "No Milk";     milkAdj = 0;  }
            else if (id == R.id.milkFresh)  { selectedMilk = "Fresh Milk";  milkAdj = 0;  }
            else if (id == R.id.milkOat)    { selectedMilk = "Oat Milk";    milkAdj = 10; }
            else if (id == R.id.milkAlmond) { selectedMilk = "Almond Milk"; milkAdj = 15; }
            refreshPrice();
        });

        // Coffee add-ons
        addonEspresso  = findViewById(R.id.addonEspresso);
        addonChocolate = findViewById(R.id.addonChocolate);
        addonWhipped   = findViewById(R.id.addonWhipped);
        addonVanilla   = findViewById(R.id.addonVanilla);
        addonCaramel   = findViewById(R.id.addonCaramel);
        addonHazelnut  = findViewById(R.id.addonHazelnut);

        CompoundButton.OnCheckedChangeListener addonListener = (btn, checked) -> refreshPrice();
        addonEspresso.setOnCheckedChangeListener(addonListener);
        addonChocolate.setOnCheckedChangeListener(addonListener);
        addonWhipped.setOnCheckedChangeListener(addonListener);
        addonVanilla.setOnCheckedChangeListener(addonListener);
        addonCaramel.setOnCheckedChangeListener(addonListener);
        addonHazelnut.setOnCheckedChangeListener(addonListener);

        // Pastry add-ons
        iceCreamChoco      = findViewById(R.id.iceCreamChoco);
        iceCreamVanilla    = findViewById(R.id.iceCreamVanilla);
        iceCreamMatcha     = findViewById(R.id.iceCreamMatcha);
        iceCreamStrawberry = findViewById(R.id.iceCreamStrawberry);
        iceCreamCaramel    = findViewById(R.id.iceCreamCaramel);
        iceCreamCookies    = findViewById(R.id.iceCreamCookies);
        drizzleChoco       = findViewById(R.id.drizzleChoco);
        drizzleCaramel     = findViewById(R.id.drizzleCaramel);
        drizzleStrawberry  = findViewById(R.id.drizzleStrawberry);
        drizzleHoney       = findViewById(R.id.drizzleHoney);
        fruitStrawberry    = findViewById(R.id.fruitStrawberry);
        fruitBlueberry     = findViewById(R.id.fruitBlueberry);
        fruitMango         = findViewById(R.id.fruitMango);
        fruitKiwi          = findViewById(R.id.fruitKiwi);

        CompoundButton.OnCheckedChangeListener pastryListener = (btn, checked) -> refreshPrice();
        iceCreamChoco.setOnCheckedChangeListener(pastryListener);
        iceCreamVanilla.setOnCheckedChangeListener(pastryListener);
        iceCreamMatcha.setOnCheckedChangeListener(pastryListener);
        iceCreamStrawberry.setOnCheckedChangeListener(pastryListener);
        iceCreamCaramel.setOnCheckedChangeListener(pastryListener);
        iceCreamCookies.setOnCheckedChangeListener(pastryListener);
        drizzleChoco.setOnCheckedChangeListener(pastryListener);
        drizzleCaramel.setOnCheckedChangeListener(pastryListener);
        drizzleStrawberry.setOnCheckedChangeListener(pastryListener);
        drizzleHoney.setOnCheckedChangeListener(pastryListener);
        fruitStrawberry.setOnCheckedChangeListener(pastryListener);
        fruitBlueberry.setOnCheckedChangeListener(pastryListener);
        fruitMango.setOnCheckedChangeListener(pastryListener);
        fruitKiwi.setOnCheckedChangeListener(pastryListener);

        refreshPrice();

        findViewById(R.id.addToCartBtn).setOnClickListener(v -> {
            String sizeLabel;
            if (isPastry) {
                List<String> extras = new ArrayList<>();
                if (iceCreamChoco.isChecked())      extras.add("Choco Ice");
                if (iceCreamVanilla.isChecked())    extras.add("Vanilla Ice");
                if (iceCreamMatcha.isChecked())     extras.add("Matcha Ice");
                if (iceCreamStrawberry.isChecked()) extras.add("Strawberry Ice");
                if (iceCreamCaramel.isChecked())    extras.add("Salted Caramel Ice");
                if (iceCreamCookies.isChecked())    extras.add("Cookies & Cream Ice");
                if (drizzleChoco.isChecked())       extras.add("Choco Drizzle");
                if (drizzleCaramel.isChecked())     extras.add("Caramel Drizzle");
                if (drizzleStrawberry.isChecked())  extras.add("Strawberry Drizzle");
                if (drizzleHoney.isChecked())       extras.add("Honey Drizzle");
                if (fruitStrawberry.isChecked())    extras.add("Strawberry");
                if (fruitBlueberry.isChecked())     extras.add("Blueberry");
                if (fruitMango.isChecked())         extras.add("Mango");
                if (fruitKiwi.isChecked())          extras.add("Kiwi");
                sizeLabel = extras.isEmpty() ? "No Add-ons" : String.join(", ", extras);
            } else {
                List<String> addons = new ArrayList<>();
                if (addonEspresso.isChecked())  addons.add("Extra Espresso");
                if (addonChocolate.isChecked()) addons.add("Chocolate Syrup");
                if (addonWhipped.isChecked())   addons.add("Whipped Cream");
                if (addonVanilla.isChecked())   addons.add("Vanilla Shot");
                if (addonCaramel.isChecked())   addons.add("Caramel Drizzle");
                if (addonHazelnut.isChecked())  addons.add("Hazelnut Shot");
                sizeLabel = selectedSize + " / " + selectedMilk;
                if (!addons.isEmpty()) sizeLabel += " + " + String.join(", ", addons);
            }
            CartManager.getInstance().addItem(this, name, sizeLabel, getTotalPrice(), imageRes);
            Toast.makeText(this, name + " added to cart!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void refreshPrice() {
        if (!isPastry) {
            addonAdj = 0;
            if (addonEspresso  != null && addonEspresso.isChecked())  addonAdj += 20;
            if (addonChocolate != null && addonChocolate.isChecked()) addonAdj += 15;
            if (addonWhipped   != null && addonWhipped.isChecked())   addonAdj += 15;
            if (addonVanilla   != null && addonVanilla.isChecked())   addonAdj += 15;
            if (addonCaramel   != null && addonCaramel.isChecked())   addonAdj += 15;
            if (addonHazelnut  != null && addonHazelnut.isChecked())  addonAdj += 15;
        } else {
            pastryAdj = 0;
            if (iceCreamChoco      != null && iceCreamChoco.isChecked())      pastryAdj += 25;
            if (iceCreamVanilla    != null && iceCreamVanilla.isChecked())    pastryAdj += 25;
            if (iceCreamMatcha     != null && iceCreamMatcha.isChecked())     pastryAdj += 30;
            if (iceCreamStrawberry != null && iceCreamStrawberry.isChecked()) pastryAdj += 25;
            if (iceCreamCaramel    != null && iceCreamCaramel.isChecked())    pastryAdj += 30;
            if (iceCreamCookies    != null && iceCreamCookies.isChecked())    pastryAdj += 30;
            if (drizzleChoco       != null && drizzleChoco.isChecked())       pastryAdj += 15;
            if (drizzleCaramel     != null && drizzleCaramel.isChecked())     pastryAdj += 15;
            if (drizzleStrawberry  != null && drizzleStrawberry.isChecked())  pastryAdj += 15;
            if (drizzleHoney       != null && drizzleHoney.isChecked())       pastryAdj += 15;
            if (fruitStrawberry    != null && fruitStrawberry.isChecked())    pastryAdj += 20;
            if (fruitBlueberry     != null && fruitBlueberry.isChecked())     pastryAdj += 20;
            if (fruitMango         != null && fruitMango.isChecked())         pastryAdj += 20;
            if (fruitKiwi          != null && fruitKiwi.isChecked())          pastryAdj += 20;
        }
        detailPrice.setText("\u20B1" + getTotalPrice());
    }

    private int getTotalPrice() {
        return isPastry
            ? basePrice + pastryAdj
            : basePrice + sizeAdj + milkAdj + addonAdj;
    }
}
