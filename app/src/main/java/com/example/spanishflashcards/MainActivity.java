package com.example.spanishflashcards;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private CardStore store;
    private LinearLayout groupList;
    private float density;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        density = getResources().getDisplayMetrics().density;
        store = new CardStore(this);
        groupList = findViewById(R.id.group_list);

        int basePad = Math.round(24 * density);
        ViewCompat.setOnApplyWindowInsetsListener(groupList, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(basePad + bars.left, basePad + bars.top,
                    basePad + bars.right, basePad + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildList();
    }

    private LinearLayout.LayoutParams rowParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, Math.round(12 * density));
        return params;
    }

    private void styleTall(Button button) {
        int vPad = Math.round(14 * density);
        button.setPadding(button.getPaddingLeft(), vPad,
                button.getPaddingRight(), vPad);
    }

    private void buildList() {
        groupList.removeAllViews();

        if (store.groups().isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No lists yet. Create your first one below.");
            empty.setTextSize(16);
            empty.setLayoutParams(rowParams());
            groupList.addView(empty);
        }

        for (CardStore.Group group : store.groups()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(rowParams());

            Button open = new Button(this);
            open.setText(group.name + " (" + group.cards.size() + ")");
            open.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            styleTall(open);
            open.setOnClickListener(v -> {
                Intent intent = new Intent(this, FlashcardActivity.class);
                intent.putExtra("group", group.name);
                startActivity(intent);
            });

            Button edit = new Button(this);
            edit.setText("Edit");
            LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            editParams.setMarginStart(Math.round(8 * density));
            edit.setLayoutParams(editParams);
            styleTall(edit);
            edit.setOnClickListener(v -> {
                Intent intent = new Intent(this, GroupEditorActivity.class);
                intent.putExtra("group", group.name);
                startActivity(intent);
            });

            row.addView(open);
            row.addView(edit);
            groupList.addView(row);
        }

        Button newList = new Button(this);
        newList.setText("+ New list");
        newList.setLayoutParams(rowParams());
        styleTall(newList);
        newList.setOnClickListener(v -> newListDialog());
        groupList.addView(newList);

        Button reset = new Button(this);
        reset.setText("Reset lists to built-in");
        reset.setLayoutParams(rowParams());
        reset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Reset lists")
                    .setMessage("Replace all lists and cards with the original built-in set? Your changes will be lost.")
                    .setPositiveButton("Reset", (d, w) -> {
                        store.resetToBuiltIn();
                        buildList();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        groupList.addView(reset);
    }

    private void newListDialog() {
        EditText nameField = new EditText(this);
        nameField.setHint("List name");
        int pad = Math.round(20 * density);
        LinearLayout box = new LinearLayout(this);
        box.setPadding(pad, Math.round(8 * density), pad, 0);
        box.addView(nameField, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle("New list")
                .setView(box)
                .setPositiveButton("Create", (d, w) -> {
                    String name = nameField.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Name can't be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (store.find(name) != null) {
                        Toast.makeText(this, "A list with that name already exists", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    CardStore.Group g = store.addGroup(name);
                    Intent intent = new Intent(this, GroupEditorActivity.class);
                    intent.putExtra("group", g.name);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
