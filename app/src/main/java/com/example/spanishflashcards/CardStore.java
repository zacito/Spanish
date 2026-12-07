package com.example.spanishflashcards;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Editable lists and cards, stored on the phone in SharedPreferences as JSON.
 * First run seeds from the built-in CardData lists; after that the user's
 * version is the source of truth. Reset restores the built-ins.
 */
public class CardStore {

    private static final String PREFS = "card_store";
    private static final String KEY = "groups_json";

    public static class Group {
        public String name;
        public final List<String[]> cards = new ArrayList<>();

        Group(String name) {
            this.name = name;
        }
    }

    private final SharedPreferences prefs;
    private final List<Group> groups = new ArrayList<>();

    public CardStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        load();
    }

    public List<Group> groups() {
        return groups;
    }

    public Group find(String name) {
        for (Group g : groups) {
            if (g.name.equals(name)) return g;
        }
        return null;
    }

    private void load() {
        groups.clear();
        String json = prefs.getString(KEY, null);
        if (json == null) {
            seed();
            save();
            return;
        }
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Group g = new Group(o.getString("name"));
                JSONArray cs = o.getJSONArray("cards");
                for (int j = 0; j < cs.length(); j++) {
                    JSONArray pair = cs.getJSONArray(j);
                    g.cards.add(new String[]{pair.getString(0), pair.getString(1)});
                }
                groups.add(g);
            }
        } catch (Exception e) {
            groups.clear();
            seed();
        }
    }

    private void seed() {
        for (Map.Entry<String, String[][]> e : CardData.GROUPS.entrySet()) {
            Group g = new Group(e.getKey());
            for (String[] pair : e.getValue()) {
                g.cards.add(new String[]{pair[0], pair[1]});
            }
            groups.add(g);
        }
    }

    public void save() {
        try {
            JSONArray arr = new JSONArray();
            for (Group g : groups) {
                JSONObject o = new JSONObject();
                o.put("name", g.name);
                JSONArray cs = new JSONArray();
                for (String[] pair : g.cards) {
                    JSONArray p = new JSONArray();
                    p.put(pair[0]);
                    p.put(pair[1]);
                    cs.put(p);
                }
                o.put("cards", cs);
                arr.put(o);
            }
            prefs.edit().putString(KEY, arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public Group addGroup(String name) {
        Group g = new Group(name);
        groups.add(g);
        save();
        return g;
    }

    public void removeGroup(Group g) {
        groups.remove(g);
        save();
    }

    public void resetToBuiltIn() {
        groups.clear();
        seed();
        save();
    }
}
