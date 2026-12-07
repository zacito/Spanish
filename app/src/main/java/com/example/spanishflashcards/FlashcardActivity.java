package com.example.spanishflashcards;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class FlashcardActivity extends AppCompatActivity {

    private String[][] cards;
    private final List<Integer> order = new ArrayList<>();
    private int position = 0;
    private boolean showingFront = true;

    private TextView cardText;
    private TextView counterText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcard);

        View root = findViewById(R.id.flashcard_root);
        int basePad = Math.round(24 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(basePad + bars.left, basePad + bars.top,
                    basePad + bars.right, basePad + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        String groupName = getIntent().getStringExtra("group");
        CardStore store = new CardStore(this);
        CardStore.Group group = groupName == null ? null : store.find(groupName);
        if (group == null && !store.groups().isEmpty()) {
            group = store.groups().get(0);
        }
        if (group == null) {
            finish();
            return;
        }
        groupName = group.name;
        cards = group.cards.toArray(new String[0][]);
        setTitle(groupName);

        for (int i = 0; i < cards.length; i++) {
            order.add(i);
        }

        cardText = findViewById(R.id.card_text);
        counterText = findViewById(R.id.counter_text);

        cardText.setOnClickListener(v -> flip());
        findViewById(R.id.flip_button).setOnClickListener(v -> flip());

        Button prevButton = findViewById(R.id.prev_button);
        prevButton.setOnClickListener(v -> {
            if (order.isEmpty()) return;
            position = (position - 1 + order.size()) % order.size();
            showingFront = true;
            showCard();
        });

        Button nextButton = findViewById(R.id.next_button);
        nextButton.setOnClickListener(v -> {
            if (order.isEmpty()) return;
            position = (position + 1) % order.size();
            showingFront = true;
            showCard();
        });

        showCard();
    }

    private void flip() {
        if (order.isEmpty()) return;
        showingFront = !showingFront;
        showCard();
    }

    private void showCard() {
        if (order.isEmpty()) {
            cardText.setText("This list is empty. Add cards with the Edit button on the home screen.");
            counterText.setText("0 of 0");
            return;
        }
        int cardIndex = order.get(position);
        cardText.setText(showingFront ? cards[cardIndex][0] : cards[cardIndex][1]);
        counterText.setText((position + 1) + " of " + cards.length);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("position", position);
        outState.putBoolean("showingFront", showingFront);
        int[] savedOrder = new int[order.size()];
        for (int i = 0; i < order.size(); i++) {
            savedOrder[i] = order.get(i);
        }
        outState.putIntArray("order", savedOrder);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        position = savedInstanceState.getInt("position", 0);
        showingFront = savedInstanceState.getBoolean("showingFront", true);
        int[] savedOrder = savedInstanceState.getIntArray("order");
        if (savedOrder != null) {
            order.clear();
            for (int cardIndex : savedOrder) {
                order.add(cardIndex);
            }
        }
        showCard();
    }
}
