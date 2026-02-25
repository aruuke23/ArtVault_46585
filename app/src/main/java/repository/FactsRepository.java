package com.example.artvault.repository;

import android.content.Context;

import com.example.artvault.model.FactItem;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FactsRepository {

    public static List<FactItem> loadFacts(Context context) {
        List<FactItem> facts = new ArrayList<>();
        try {
            InputStream is = context.getAssets().open("facts.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String json = new String(buffer, StandardCharsets.UTF_8);
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                facts.add(new FactItem(
                        obj.getInt("id"),
                        obj.getString("emoji"),
                        obj.getString("tag"),
                        obj.getString("title"),
                        obj.getString("fact"),
                        obj.optString("imageUrl", "")  // imageUrl может отсутствовать
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return facts;
    }
}