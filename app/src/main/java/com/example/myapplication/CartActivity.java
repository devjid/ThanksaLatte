package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class CartActivity extends AppCompatActivity {

    LinearLayout cartItemsContainer;
    TextView cartTotal, btnCheckout;
    String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        userName = getIntent().getStringExtra("userName");
        cartItemsContainer = findViewById(R.id.cartItemsContainer);
        cartTotal = findViewById(R.id.cartTotal);
        btnCheckout = findViewById(R.id.btnCheckout);

        findViewById(R.id.cartBack).setOnClickListener(v -> finish());

        btnCheckout.setOnClickListener(v -> {
            if (CartManager.getInstance().getItems(this).isEmpty()) {
                android.widget.Toast.makeText(this, "Your cart is empty!", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            // Check if phone and address are filled
            android.database.Cursor c = AppDatabase.get(this).getReadableDatabase()
                .rawQuery("SELECT phone, address FROM users WHERE id=?",
                    new String[]{String.valueOf(SessionManager.getUserId(this))});
            boolean missingInfo = false;
            if (c.moveToFirst()) {
                String phone   = c.getString(0);
                String address = c.getString(1);
                missingInfo = (phone == null || phone.trim().isEmpty())
                           || (address == null || address.trim().isEmpty());
            }
            c.close();

            if (missingInfo) {
                // Show styled dialog prompting them to fill profile
                LinearLayout layout = new LinearLayout(this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setBackgroundColor(0xFF7B4F2E);
                layout.setPadding(48, 48, 48, 48);

                TextView title = new TextView(this);
                title.setText("Complete Your Profile");
                title.setTextSize(18);
                title.setTextColor(0xFFFFFFFF);
                title.setTypeface(null, android.graphics.Typeface.BOLD);
                title.setPadding(0, 0, 0, 12);
                layout.addView(title);

                TextView msg = new TextView(this);
                msg.setText("Please provide your contact number and delivery address before placing an order.");
                msg.setTextSize(13);
                msg.setTextColor(0xFFFFFFFF);
                msg.setPadding(0, 0, 0, 32);
                layout.addView(msg);

                LinearLayout btnRow = new LinearLayout(this);
                btnRow.setOrientation(LinearLayout.HORIZONTAL);
                btnRow.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                TextView btnCancel = new TextView(this);
                btnCancel.setText("Cancel");
                btnCancel.setGravity(android.view.Gravity.CENTER);
                btnCancel.setTextColor(0xFFFFFFFF);
                btnCancel.setTextSize(14);
                btnCancel.setTypeface(null, android.graphics.Typeface.BOLD);
                btnCancel.setBackgroundColor(0xFF5A3520);
                LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                cancelParams.setMarginEnd(8);
                btnCancel.setLayoutParams(cancelParams);
                btnCancel.setPadding(0, 28, 0, 28);

                TextView btnGo = new TextView(this);
                btnGo.setText("Edit Profile");
                btnGo.setGravity(android.view.Gravity.CENTER);
                btnGo.setTextColor(0xFFFFFFFF);
                btnGo.setTextSize(14);
                btnGo.setTypeface(null, android.graphics.Typeface.BOLD);
                btnGo.setBackgroundColor(0xFF5A3520);
                btnGo.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                btnGo.setPadding(0, 28, 0, 28);

                btnRow.addView(btnCancel);
                btnRow.addView(btnGo);
                layout.addView(btnRow);

                android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                    .setView(layout).create();
                if (dialog.getWindow() != null)
                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

                btnCancel.setOnClickListener(d -> dialog.dismiss());
                btnGo.setOnClickListener(d -> {
                    dialog.dismiss();
                    startActivity(new android.content.Intent(this, EditProfileActivity.class));
                });
                dialog.show();
                return;
            }

            showOrderConfirmation();
        });

        renderCart();
    }

    private void showOrderConfirmation() {
        List<CartManager.CartItem> items = CartManager.getInstance().getItems(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xFF7B4F2E);
        layout.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("Order Summary");
        title.setTextSize(20);
        title.setTextColor(0xFFFFFFFF);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, 0, 0, 24);
        layout.addView(title);

        for (CartManager.CartItem item : items) {
            TextView row = new TextView(this);
            row.setText("• " + item.name + " x" + item.quantity
                + "  ₱" + (item.price * item.quantity)
                + "\n  " + item.size);
            row.setTextSize(14);
            row.setTextColor(0xFFFFFFFF);
            row.setPadding(0, 0, 0, 12);
            layout.addView(row);
        }

        android.view.View divider = new android.view.View(this);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 1);
        dp.setMargins(0, 12, 0, 12);
        divider.setLayoutParams(dp);
        divider.setBackgroundColor(0x55FFFFFF);
        layout.addView(divider);

        TextView total = new TextView(this);
        total.setText("Total:  ₱" + CartManager.getInstance().getTotal(this));
        total.setTextSize(16);
        total.setTextColor(0xFFFFFFFF);
        total.setTypeface(null, android.graphics.Typeface.BOLD);
        total.setPadding(0, 0, 0, 32);
        layout.addView(total);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView btnEdit = new TextView(this);
        btnEdit.setText("Edit Cart");
        btnEdit.setGravity(android.view.Gravity.CENTER);
        btnEdit.setTextColor(0xFFFFFFFF);
        btnEdit.setTextSize(14);
        btnEdit.setTypeface(null, android.graphics.Typeface.BOLD);
        btnEdit.setBackgroundColor(0xFF5A3520);
        LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        editParams.setMarginEnd(8);
        btnEdit.setLayoutParams(editParams);
        btnEdit.setPadding(0, 28, 0, 28);

        TextView btnConfirm = new TextView(this);
        btnConfirm.setText("Confirm Order");
        btnConfirm.setGravity(android.view.Gravity.CENTER);
        btnConfirm.setTextColor(0xFFFFFFFF);
        btnConfirm.setTextSize(14);
        btnConfirm.setTypeface(null, android.graphics.Typeface.BOLD);
        btnConfirm.setBackgroundColor(0xFF5A3520);
        btnConfirm.setLayoutParams(new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        btnConfirm.setPadding(0, 28, 0, 28);

        btnRow.addView(btnEdit);
        btnRow.addView(btnConfirm);
        layout.addView(btnRow);

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
            .setView(layout)
            .create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnEdit.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            OrderHistoryManager.saveOrder(this,
                CartManager.getInstance().getItems(this),
                CartManager.getInstance().getTotal(this));
            CartManager.getInstance().clear(this);
            Intent intent = new Intent(this, OrderSuccessActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
            finish();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void renderCart() {
        cartItemsContainer.removeAllViews();
        List<CartManager.CartItem> items = CartManager.getInstance().getItems(this);

        if (items.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Your cart is empty");
            empty.setTextSize(16);
            empty.setTextColor(0xFF8B5E3C);
            empty.setGravity(android.view.Gravity.CENTER);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 200);
            empty.setLayoutParams(p);
            cartItemsContainer.addView(empty);
        } else {
            for (int i = 0; i < items.size(); i++) {
                addCartRow(items.get(i), i);
            }
        }

        cartTotal.setText("\u20B1" + CartManager.getInstance().getTotal(this));
    }

    private void addCartRow(CartManager.CartItem item, int index) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_cart, cartItemsContainer, false);

        ((TextView) row.findViewById(R.id.cartItemName)).setText(item.name);
        ((TextView) row.findViewById(R.id.cartItemSize)).setText(item.size);
        ((TextView) row.findViewById(R.id.cartItemPrice)).setText("\u20B1" + item.price + " each");
        ((TextView) row.findViewById(R.id.cartItemQty)).setText(String.valueOf(item.quantity));
        ((android.widget.ImageView) row.findViewById(R.id.cartItemImage)).setImageResource(item.imageRes);

        row.findViewById(R.id.cartItemPlus).setOnClickListener(v -> {
            CartManager.getInstance().incrementItem(this, index);
            renderCart();
        });
        row.findViewById(R.id.cartItemMinus).setOnClickListener(v -> {
            List<CartManager.CartItem> current = CartManager.getInstance().getItems(this);
            if (index < current.size() && current.get(index).quantity == 1) {
                LinearLayout layout = new LinearLayout(this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setBackgroundColor(0xFF7B4F2E);
                layout.setPadding(48, 48, 48, 48);

                TextView title = new TextView(this);
                title.setText("Remove Item?");
                title.setTextSize(18);
                title.setTextColor(0xFFFFFFFF);
                title.setTypeface(null, android.graphics.Typeface.BOLD);
                title.setPadding(0, 0, 0, 16);
                layout.addView(title);

                TextView msg = new TextView(this);
                msg.setText("Are you sure you want to remove this item from your cart?");
                msg.setTextSize(13);
                msg.setTextColor(0xFFFFFFFF);
                msg.setPadding(0, 0, 0, 32);
                layout.addView(msg);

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
                LinearLayout.LayoutParams noParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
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
                btnYes.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                btnYes.setPadding(0, 28, 0, 28);

                btnRow.addView(btnNo);
                btnRow.addView(btnYes);
                layout.addView(btnRow);

                android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                    .setView(layout).create();
                if (dialog.getWindow() != null)
                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

                btnNo.setOnClickListener(d -> dialog.dismiss());
                btnYes.setOnClickListener(d -> {
                    CartManager.getInstance().decrementItem(this, index);
                    renderCart();
                    dialog.dismiss();
                });
                dialog.show();
            } else {
                CartManager.getInstance().decrementItem(this, index);
                renderCart();
            }
        });

        cartItemsContainer.addView(row);
    }
}
