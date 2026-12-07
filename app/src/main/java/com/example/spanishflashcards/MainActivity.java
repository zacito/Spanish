package com.example.spanishflashcards;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        LinearLayout groupList = findViewById(R.id.group_list);

        float density = getResources().getDisplayMetrics().density;
        int basePad = Math.round(24 * density);
        ViewCompat.setOnApplyWindowInsetsListener(groupList, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(basePad + bars.left, basePad + bars.top,
                    basePad + bars.right, basePad + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        for (String groupName : CardData.GROUPS.keySet()) {
            String[][] cards = CardData.GROUPS.get(groupName);

            Button button = new Button(this);
            button.setText(groupName + " (" + cards.length + ")");
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, Math.round(12 * density));
            button.setLayoutParams(params);
            int vPad = Math.round(14 * density);
            button.setPadding(button.getPaddingLeft(), vPad,
                    button.getPaddingRight(), vPad);
            button.setOnClickListener(v -> {
                Intent intent = new Intent(this, FlashcardActivity.class);
                intent.putExtra("group", groupName);
                startActivity(intent);
            });

            groupList.addView(button);
        }
    }
}
