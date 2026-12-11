package com.bomoko.mdk.tweak;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import java.util.ArrayList;
import java.util.List;

public class TweakStore {
    private static final String PREFS = "mdk_tweaks", KEY = "list";

    public static List<Tweak> load(Context c) {
        List<Tweak> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(c.getSharedPreferences(PREFS, 0).getString(KEY, "[]"));
            for (int i = 0; i < a.length(); i++) out.add(Tweak.fromJson(a.getJSONObject(i)));
        } catch (Exception ignored) {}
        return out;
    }

    public static void add(Context c, Tweak t) {
        try {
            List<Tweak> l = load(c);
            l.add(t);
            JSONArray a = new JSONArray();
            for (Tweak x : l) a.put(x.toJson());
            c.getSharedPreferences(PREFS, 0).edit().putString(KEY, a.toString()).apply();
        } catch (Exception ignored) {}
    }
}
