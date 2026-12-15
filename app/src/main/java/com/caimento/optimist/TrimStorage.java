package com.caimento.optimist;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TrimStorage {
    private static final String PREFS_NAME = "caimento_optimist_prefs";
    private static final String KEY_RECORDS = "trim_records_json";

    public static List<TrimRecord> loadRecords(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_RECORDS, "[]");
        List<TrimRecord> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                long id = obj.optLong("id", System.currentTimeMillis() + i);
                String dateIso = obj.optString("dateIso", "");
                String place = obj.optString("place", "");
                String placeKey = obj.optString("placeKey", TrimRecord.normalizeKey(place));
                double wind = obj.optDouble("windKnots", 0);
                double trim = obj.optDouble("trimCm", 0);
                String rating = obj.optString("rating", "Bom");
                String notes = obj.optString("notes", "");
                list.add(new TrimRecord(id, dateIso, place, placeKey, wind, trim, rating, notes));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public static void saveRecords(Context context, List<TrimRecord> list) {
        JSONArray arr = new JSONArray();
        for (TrimRecord r : list) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", r.id);
                obj.put("dateIso", r.dateIso);
                obj.put("place", r.place);
                obj.put("placeKey", r.placeKey);
                obj.put("windKnots", r.windKnots);
                obj.put("trimCm", r.trimCm);
                obj.put("rating", r.rating);
                obj.put("notes", r.notes == null ? "" : r.notes);
                arr.put(obj);
            } catch (JSONException ignored) {
            }
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_RECORDS, arr.toString()).apply();
    }

    public static Map<String, List<TrimRecord>> groupByPlace(List<TrimRecord> records) {
        Map<String, List<TrimRecord>> grouped = new LinkedHashMap<>();
        for (TrimRecord r : records) {
            String key = (r.placeKey == null || r.placeKey.isEmpty())
                    ? TrimRecord.normalizeKey(r.place)
                    : r.placeKey;
            if (!grouped.containsKey(key)) {
                grouped.put(key, new ArrayList<>());
            }
            grouped.get(key).add(r);
        }
        return grouped;
    }

    public static String buildCsvText(List<TrimRecord> records) {
        StringBuilder sb = new StringBuilder();
        sb.append("Data;Lugar;Vento_Nos;Caimento_cm;Avaliacao;Observacao\n");
        for (TrimRecord r : records) {
            sb.append(TrimRecord.formatDateBr(r.dateIso)).append(";")
              .append(escapeCsv(r.place)).append(";")
              .append(TrimRecord.formatNum(r.windKnots)).append(";")
              .append(TrimRecord.formatNum(r.trimCm)).append(";")
              .append(escapeCsv(r.rating)).append(";")
              .append(escapeCsv(r.notes)).append("\n");
        }
        return sb.toString();
    }

    private static String escapeCsv(String text) {
        if (text == null) return "";
        String escaped = text.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
