package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OrderHistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        findViewById(R.id.orderHistoryBack).setOnClickListener(v -> finish());

        LinearLayout container = findViewById(R.id.orderHistoryContainer);

        OrderHistoryManager.getOrders(this, orders -> {
            if (orders.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No orders yet");
                empty.setTextSize(16);
                empty.setTextColor(0xFF8B5E3C);
                empty.setGravity(android.view.Gravity.CENTER);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 300);
                empty.setLayoutParams(p);
                container.addView(empty);
                return;
            }

            for (OrderHistoryManager.Order order : orders) {
                View row = LayoutInflater.from(this).inflate(R.layout.item_order, container, false);
                ((TextView) row.findViewById(R.id.orderIdText)).setText(order.orderId);
                ((TextView) row.findViewById(R.id.orderDateText)).setText(order.date);
                ((TextView) row.findViewById(R.id.orderTotalText)).setText("\u20B1" + order.total);
                StringBuilder sb = new StringBuilder();
                for (String s : order.itemSummaries) sb.append(s).append("\n");
                ((TextView) row.findViewById(R.id.orderItemsText)).setText(sb.toString().trim());

                // Status progress
                String status = order.getStatus();
                int[] stepIds = {R.id.statusPending, R.id.statusPreparing, R.id.statusReady, R.id.statusDelivered};
                String[] steps = {"Pending", "Preparing", "Ready", "Delivered"};
                int activeIndex = java.util.Arrays.asList(steps).indexOf(status);
                for (int i = 0; i < stepIds.length; i++) {
                    TextView step = row.findViewById(stepIds[i]);
                    if (i < activeIndex) {
                        // completed
                        step.setTextColor(0xFFD4A96A);
                        step.setBackgroundColor(0x226B3F1F);
                    } else if (i == activeIndex) {
                        // active
                        step.setTextColor(0xFFFFFFFF);
                        step.setBackgroundColor(0xFF6B3F1F);
                    } else {
                        // upcoming
                        step.setTextColor(0x88FFFFFF);
                        step.setBackgroundColor(0x00000000);
                    }
                }
                container.addView(row);
            }
        });
    }
}
