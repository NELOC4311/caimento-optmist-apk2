package com.caimento.optimist;

public class TrimRecord {
    public long id;
    public String dateIso;
    public String place;
    public String placeKey;
    public double windKnots;
    public double trimCm;
    public String rating;
    public String notes;

    public TrimRecord(long id, String dateIso, String place, String placeKey,
                      double windKnots, double trimCm, String rating, String notes) {
        this.id = id;
        this.dateIso = dateIso;
        this.place = place;
        this.placeKey = placeKey;
        this.windKnots = windKnots;
        this.trimCm = trimCm;
        this.rating = rating;
        this.notes = notes;
    }

    public static String normalizeKey(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase().replaceAll("\\s+", " ");
        s = s.replaceAll("[áàâãä]", "a")
             .replaceAll("[éèêë]", "e")
             .replaceAll("[íìîï]", "i")
             .replaceAll("[óòôõö]", "o")
             .replaceAll("[úùûü]", "u")
             .replaceAll("ç", "c");
        return s;
    }

    public static String formatPlaceDisplay(String raw) {
        if (raw == null) return "";
        String clean = raw.trim().replaceAll("\\s+", " ");
        if (clean.isEmpty()) return "";
        return Character.toUpperCase(clean.charAt(0)) + clean.substring(1);
    }

    public static String formatDateBr(String iso) {
        if (iso == null || iso.length() < 10) return iso == null ? "" : iso;
        String[] parts = iso.split("-");
        if (parts.length == 3) {
            return parts[2] + "/" + parts[1] + "/" + parts[0];
        }
        return iso;
    }

    public static String windRangeLabel(double knots) {
        if (knots <= 0) return "Informe os nós para ver a faixa";
        if (knots <= 7) return formatNum(knots) + " nós • Vento Fraco";
        if (knots <= 13) return formatNum(knots) + " nós • Vento Médio";
        if (knots <= 18) return formatNum(knots) + " nós • Vento Forte";
        return formatNum(knots) + " nós • Vento Muito Forte";
    }

    public static String formatNum(double val) {
        if (val == Math.rint(val)) {
            return String.valueOf((long) val);
        }
        return String.valueOf(val);
    }
}
