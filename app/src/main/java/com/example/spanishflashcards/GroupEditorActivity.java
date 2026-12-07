package com.example.spanishflashcards;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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

public class GroupEditorActivity extends AppCompatActivity {

    private CardStore store;
    private CardStore.Group group;
    private LinearLayout cardList;
    private float density;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_editor);

        View root = findViewById(R.id.editor_root);
        int basePad = Math.round(24 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(basePad + bars.left, basePad + bars.top,
                    basePad + bars.right, basePad + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        density = getResources().getDisplayMetrics().density;
        store = new CardStore(this);

        String groupName = getIntent().getStringExtra("group");
        group = groupName == null ? null : store.find(groupName);
        if (group == null) {
            finish();
            return;
        }
        setTitle("Edit list");

        EditText nameField = findViewById(R.id.list_name);
        nameField.setText(group.name);

        findViewById(R.id.rename_button).setOnClickListener(v -> {
            String newName = nameField.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(this, "Name can't be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            CardStore.Group clash = store.find(newName);
            if (clash != null && clash != group) {
                Toast.makeText(this, "Another list already has that name", Toast.LENGTH_SHORT).show();
                return;
            }
            group.name = newName;
            store.save();
            Toast.makeText(this, "Renamed", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.add_card_button).setOnClickListener(v -> cardDialog(-1));

        findViewById(R.id.delete_list_button).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete list")
                    .setMessage("Delete \"" + group.name + "\" and its " + group.cards.size() + " cards?")
                    .setPositiveButton("Delete", (d, w) -> {
                        store.removeGroup(group);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        cardList = findViewById(R.id.card_list);
        buildCardRows();
    }

    private void buildCardRows() {
        cardList.removeAllViews();
        if (group.cards.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No cards yet. Add the first one above.");
            empty.setTextSize(16);
            empty.setPadding(0, Math.round(16 * density), 0, 0);
            cardList.addView(empty);
            return;
        }
        for (int i = 0; i < group.cards.size(); i++) {
            final int index = i;
            String[] pair = group.cards.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.setMargins(0, 0, 0, Math.round(8 * density));
            row.setLayoutParams(rowParams);

            TextView label = new TextView(this);
            label.setText(pair[0] + " — " + pair[1]);
            label.setTextSize(16);
            label.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            Button edit = new Button(this);
            edit.setText("Edit");
            edit.setTextSize(13);
            edit.setOnClickListener(v -> cardDialog(index));

            Button del = new Button(this);
            del.setText("Delete");
            del.setTextSize(13);
            LinearLayout.LayoutParams delParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            delParams.setMarginStart(Math.round(8 * density));
            del.setLayoutParams(delParams);
            del.setOnClickListener(v -> {
                group.cards.remove(index);
                store.save();
                buildCardRows();
            });

            row.addView(label);
            row.addView(edit);
            row.addView(del);
            cardList.addView(row);
        }
    }

    private void cardDialog(final int index) {
        boolean editing = index >= 0;

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * density);
        box.setPadding(pad, Math.round(8 * density), pad, 0);

        EditText front = new EditText(this);
        front.setHint("Spanish");
        EditText back = new EditText(this);
        back.setHint("English");
        if (editing) {
            front.setText(group.cards.get(index)[0]);
            back.setText(group.cards.get(index)[1]);
        }
        box.addView(front);
        box.addView(back);

        new AlertDialog.Builder(this)
                .setTitle(editing ? "Edit card" : "Add card")
                .setView(box)
                .setPositiveButton(editing ? "Save" : "Add", (d, w) -> {
                    String f = front.getText().toString().trim();
                    String b = back.getText().toString().trim();
                    if (f.isEmpty() || b.isEmpty()) {
                        Toast.makeText(this, "Both sides need text", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (editing) {
                        group.cards.set(index, new String[]{f, b});
                    } else {
                        group.cards.add(new String[]{f, b});
                    }
                    store.save();
                    buildCardRows();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
