package com.caimento.optimist;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private String selectedRating = "Bom";
    private String selectedDateIso;

    private Button tabRegister, tabFolders, tabSheet, btnExportCsv;
    private View viewRegister, viewFolders, viewSheet;

    private EditText inputDate, inputTrim, inputWind, inputPlace, inputNotes;
    private TextView windBadge, ratingLabel, statusBanner, lastRecordText;
    private Button btnRateGood, btnRateMedium, btnRateReview, btnSave;
    private LinearLayout chipsContainer, foldersContainer, sheetRowsContainer;
    private View lastRecordCard;
    private Spinner filterPlaceSpinner, filterRatingSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        initDefaultDate();
        setupListeners();
        selectRating("Bom");
        refreshAllViews();
    }

    private void bindViews() {
        tabRegister = findViewById(R.id.tabRegister);
        tabFolders = findViewById(R.id.tabFolders);
        tabSheet = findViewById(R.id.tabSheet);
        btnExportCsv = findViewById(R.id.btnExportCsv);

        viewRegister = findViewById(R.id.viewRegister);
        viewFolders = findViewById(R.id.viewFolders);
        viewSheet = findViewById(R.id.viewSheet);

        inputDate = findViewById(R.id.inputDate);
        inputTrim = findViewById(R.id.inputTrim);
        inputWind = findViewById(R.id.inputWind);
        inputPlace = findViewById(R.id.inputPlace);
        inputNotes = findViewById(R.id.inputNotes);

        windBadge = findViewById(R.id.windBadge);
        ratingLabel = findViewById(R.id.ratingLabel);
        statusBanner = findViewById(R.id.statusBanner);
        lastRecordCard = findViewById(R.id.lastRecordCard);
        lastRecordText = findViewById(R.id.lastRecordText);

        btnRateGood = findViewById(R.id.btnRateGood);
        btnRateMedium = findViewById(R.id.btnRateMedium);
        btnRateReview = findViewById(R.id.btnRateReview);
        btnSave = findViewById(R.id.btnSave);

        chipsContainer = findViewById(R.id.chipsContainer);
        foldersContainer = findViewById(R.id.foldersContainer);
        sheetRowsContainer = findViewById(R.id.sheetRowsContainer);
        filterPlaceSpinner = findViewById(R.id.filterPlaceSpinner);
        filterRatingSpinner = findViewById(R.id.filterRatingSpinner);
    }

    private void initDefaultDate() {
        selectedDateIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        inputDate.setText(TrimRecord.formatDateBr(selectedDateIso));
    }

    private void setupListeners() {
        tabRegister.setOnClickListener(v -> switchTab("register"));
        tabFolders.setOnClickListener(v -> switchTab("folders"));
        tabSheet.setOnClickListener(v -> switchTab("sheet"));

        inputDate.setOnClickListener(v -> showDatePicker());

        inputWind.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String raw = s.toString().trim();
                if (raw.isEmpty()) {
                    windBadge.setText("Informe os nós para ver a faixa");
                    return;
                }
                try {
                    double k = Double.parseDouble(raw.replace(",", "."));
                    windBadge.setText(TrimRecord.windRangeLabel(k));
                } catch (NumberFormatException e) {
                    windBadge.setText("Informe os nós para ver a faixa");
                }
            }
        });

        btnRateGood.setOnClickListener(v -> selectRating("Bom"));
        btnRateMedium.setOnClickListener(v -> selectRating("Médio"));
        btnRateReview.setOnClickListener(v -> selectRating("Revisar"));

        btnSave.setOnClickListener(v -> saveNewRecord());
        btnExportCsv.setOnClickListener(v -> shareCsv());

        filterPlaceSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                renderSheet();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        filterRatingSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                renderSheet();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        try {
            String[] p = selectedDateIso.split("-");
            if (p.length == 3) {
                cal.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
            }
        } catch (Exception ignored) {
        }

        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDateIso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            inputDate.setText(TrimRecord.formatDateBr(selectedDateIso));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void selectRating(String rating) {
        selectedRating = rating;
        ratingLabel.setText("Como ficou o caimento hoje? (Atual: " + rating + ")");

        resetRatingButton(btnRateGood, "Bom", "#DCFCE7", "#16A34A", "#E2E8F0", "#475569");
        resetRatingButton(btnRateMedium, "Médio", "#FEF3C7", "#D97706", "#E2E8F0", "#475569");
        resetRatingButton(btnRateReview, "Revisar", "#FEE2E2", "#DC2626", "#E2E8F0", "#475569");
    }

    private void resetRatingButton(Button btn, String val, String activeBg, String activeBorder,
                                   String idleBorder, String idleText) {
        boolean isSelected = val.equals(selectedRating);
        btn.setBackgroundColor(isSelected ? Color.parseColor(activeBg) : Color.WHITE);
        btn.setTextColor(isSelected ? Color.parseColor(activeBorder) : Color.parseColor(idleText));
        btn.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void saveNewRecord() {
        String trimStr = inputTrim.getText().toString().trim().replace(",", ".");
        String windStr = inputWind.getText().toString().trim().replace(",", ".");
        String rawPlace = inputPlace.getText().toString().trim();
        String notes = inputNotes.getText().toString().trim();

        double trimVal;
        try {
            trimVal = Double.parseDouble(trimStr);
            if (trimVal <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            showStatus("Preencha o caimento (ex: 177) antes de salvar.", true);
            Toast.makeText(this, "Informe o caimento em cm", Toast.LENGTH_SHORT).show();
            return;
        }

        double windVal;
        try {
            windVal = Double.parseDouble(windStr);
            if (windVal < 0) throw new NumberFormatException();
        } catch (Exception e) {
            showStatus("Preencha a intensidade do vento em nós (ex: 10).", true);
            Toast.makeText(this, "Informe o vento em nós", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rawPlace.isEmpty()) {
            showStatus("Informe o lugar ou raia (ex: Aratu ou Araçatuba).", true);
            Toast.makeText(this, "Informe o lugar", Toast.LENGTH_SHORT).show();
            return;
        }

        String displayPlace = TrimRecord.formatPlaceDisplay(rawPlace);
        String placeKey = TrimRecord.normalizeKey(rawPlace);

        TrimRecord record = new TrimRecord(
                System.currentTimeMillis(),
                selectedDateIso,
                displayPlace,
                placeKey,
                windVal,
                trimVal,
                selectedRating,
                notes
        );

        List<TrimRecord> list = TrimStorage.loadRecords(this);
        list.add(0, record);
        TrimStorage.saveRecords(this, list);

        inputNotes.setText("");
        refreshAllViews();

        String msg = "Salvo em \"" + displayPlace + "\" • " + TrimRecord.formatDateBr(selectedDateIso)
                + " • " + TrimRecord.formatNum(windVal) + " nós • "
                + TrimRecord.formatNum(trimVal) + " cm • " + selectedRating;
        showStatus(msg, false);
        Toast.makeText(this, "Salvo na pasta " + displayPlace + "!", Toast.LENGTH_SHORT).show();
    }

    private void showStatus(String msg, boolean isError) {
        statusBanner.setVisibility(View.VISIBLE);
        statusBanner.setText(msg);
        if (isError) {
            statusBanner.setBackgroundColor(Color.parseColor("#FEE2E2"));
            statusBanner.setTextColor(Color.parseColor("#991B1B"));
        } else {
            statusBanner.setBackgroundColor(Color.parseColor("#DCFCE7"));
            statusBanner.setTextColor(Color.parseColor("#166534"));
        }
    }

    private void switchTab(String tab) {
        viewRegister.setVisibility("register".equals(tab) ? View.VISIBLE : View.GONE);
        viewFolders.setVisibility("folders".equals(tab) ? View.VISIBLE : View.GONE);
        viewSheet.setVisibility("sheet".equals(tab) ? View.VISIBLE : View.GONE);

        styleTabButton(tabRegister, "register".equals(tab));
        styleTabButton(tabFolders, "folders".equals(tab));
        styleTabButton(tabSheet, "sheet".equals(tab));
    }

    private void styleTabButton(Button btn, boolean active) {
        btn.setBackgroundColor(active ? Color.WHITE : Color.parseColor("#E2E8F0"));
        btn.setTextColor(active ? Color.parseColor("#0F2942") : Color.parseColor("#64748B"));
        btn.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void refreshAllViews() {
        List<TrimRecord> records = TrimStorage.loadRecords(this);
        Map<String, List<TrimRecord>> groups = TrimStorage.groupByPlace(records);

        tabFolders.setText("📁 Pastas (" + groups.size() + ")");
        tabSheet.setText("📊 Planilha (" + records.size() + ")");

        renderPlaceChips(records);
        renderLastRecord(records);
        renderFolders(groups);
        renderFilterSpinners(records);
        renderSheet();
    }

    private void renderPlaceChips(List<TrimRecord> records) {
        chipsContainer.removeAllViews();
        Map<String, String> places = new LinkedHashMap<>();
        places.put("aratu", "Aratu");
        places.put("ycb / salvador", "YCB / Salvador");

        for (TrimRecord r : records) {
            if (r.placeKey != null && !r.placeKey.isEmpty() && r.place != null && !r.place.isEmpty()) {
                places.put(r.placeKey, r.place);
            }
        }

        for (String name : places.values()) {
            Button chip = new Button(this);
            chip.setText(name);
            chip.setAllCaps(false);
            chip.setTextSize(12f);
            chip.setBackgroundColor(Color.parseColor("#F8FAFC"));
            chip.setTextColor(Color.parseColor("#334155"));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, 12, 8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> inputPlace.setText(name));
            chipsContainer.addView(chip);
        }
    }

    private void renderLastRecord(List<TrimRecord> records) {
        if (records.isEmpty()) {
            lastRecordCard.setVisibility(View.GONE);
            return;
        }
        TrimRecord last = records.get(0);
        lastRecordCard.setVisibility(View.VISIBLE);
        lastRecordText.setText(
                last.place + " (" + TrimRecord.formatDateBr(last.dateIso) + ") — "
                        + "Vento: " + TrimRecord.formatNum(last.windKnots) + " nós | "
                        + "Caimento: " + TrimRecord.formatNum(last.trimCm) + " cm | "
                        + last.rating
        );
    }

    private void renderFolders(Map<String, List<TrimRecord>> groups) {
        foldersContainer.removeAllViews();
        if (groups.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Nenhuma pasta criada ainda.\nRegistre seu primeiro dia para criar a pasta do local automaticamente.");
            empty.setTextColor(Color.parseColor("#64748B"));
            empty.setPadding(24, 36, 24, 36);
            empty.setGravity(Gravity.CENTER);
            foldersContainer.addView(empty);
            return;
        }

        for (Map.Entry<String, List<TrimRecord>> entry : groups.entrySet()) {
            List<TrimRecord> items = entry.getValue();
            String placeName = items.get(0).place;
            double sumWind = 0;
            StringBuilder approved = new StringBuilder();
            int goodCount = 0;

            for (TrimRecord r : items) {
                sumWind += r.windKnots;
                if ("Bom".equals(r.rating) && goodCount < 4) {
                    if (approved.length() > 0) approved.append("\n");
                    approved.append("• Vento ").append(TrimRecord.formatNum(r.windKnots))
                            .append(" nós → ").append(TrimRecord.formatNum(r.trimCm))
                            .append(" cm (").append(TrimRecord.formatDateBr(r.dateIso)).append(")");
                    goodCount++;
                }
            }
            double avgWind = sumWind / items.size();

            LinearLayout folderBox = new LinearLayout(this);
            folderBox.setOrientation(LinearLayout.VERTICAL);
            folderBox.setBackgroundColor(Color.WHITE);
            folderBox.setPadding(28, 24, 28, 24);
            LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            boxLp.setMargins(0, 0, 0, 24);
            folderBox.setLayoutParams(boxLp);

            TextView title = new TextView(this);
            title.setText("📁 " + placeName + " (" + items.size() + " registro(s))");
            title.setTextSize(16f);
            title.setTypeface(null, Typeface.BOLD);
            title.setTextColor(Color.parseColor("#0F2942"));
            folderBox.addView(title);

            TextView meta = new TextView(this);
            meta.setText(String.format(Locale.US, "Vento médio: %.1f nós", avgWind));
            meta.setTextSize(12f);
            meta.setTextColor(Color.parseColor("#64748B"));
            meta.setPadding(0, 4, 0, 12);
            folderBox.addView(meta);

            TextView refBox = new TextView(this);
            String refText = approved.length() > 0
                    ? "⭐ Referências aprovadas:\n" + approved
                    : "Ainda sem caimento marcado como \"Bom\" neste local.";
            refBox.setText(refText);
            refBox.setTextSize(13f);
            refBox.setBackgroundColor(Color.parseColor("#F0FDF4"));
            refBox.setTextColor(Color.parseColor("#166534"));
            refBox.setPadding(18, 14, 18, 14);
            folderBox.addView(refBox);

            for (final TrimRecord r : items) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 14, 0, 14);
                row.setGravity(Gravity.CENTER_VERTICAL);

                TextView info = new TextView(this);
                String line = TrimRecord.formatDateBr(r.dateIso)
                        + " • " + TrimRecord.formatNum(r.windKnots) + " nós"
                        + " • " + TrimRecord.formatNum(r.trimCm) + " cm"
                        + " • [" + r.rating + "]";
                if (r.notes != null && !r.notes.isEmpty()) {
                    line += "\nObs: " + r.notes;
                }
                info.setText(line);
                info.setTextSize(13f);
                info.setTextColor(Color.parseColor("#1E293B"));
                LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                );
                info.setLayoutParams(infoLp);

                Button delBtn = new Button(this);
                delBtn.setText("✕");
                delBtn.setTextColor(Color.parseColor("#DC2626"));
                delBtn.setBackgroundColor(Color.TRANSPARENT);
                delBtn.setOnClickListener(v -> deleteRecordById(r.id));

                row.addView(info);
                row.addView(delBtn);
                folderBox.addView(row);
            }

            foldersContainer.addView(folderBox);
        }
    }

    private void renderFilterSpinners(List<TrimRecord> records) {
        List<String> placeLabels = new ArrayList<>();
        List<String> placeKeys = new ArrayList<>();
        placeLabels.add("Todos os lugares");
        placeKeys.add("");

        Map<String, String> unique = new LinkedHashMap<>();
        for (TrimRecord r : records) {
            if (r.placeKey != null && !r.placeKey.isEmpty() && r.place != null && !r.place.isEmpty()) {
                unique.put(r.placeKey, r.place);
            }
        }
        for (Map.Entry<String, String> e : unique.entrySet()) {
            placeKeys.add(e.getKey());
            placeLabels.add(e.getValue());
        }

        ArrayAdapter<String> placeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, placeLabels
        );
        placeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterPlaceSpinner.setAdapter(placeAdapter);
        filterPlaceSpinner.setTag(placeKeys);

        String[] ratings = new String[]{"Todas avaliações", "Bom", "Médio", "Revisar"};
        ArrayAdapter<String> ratingAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, ratings
        );
        ratingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterRatingSpinner.setAdapter(ratingAdapter);
    }

    private void renderSheet() {
        sheetRowsContainer.removeAllViews();
        List<TrimRecord> records = TrimStorage.loadRecords(this);

        @SuppressWarnings("unchecked")
        List<String> placeKeys = (List<String>) filterPlaceSpinner.getTag();
        int placePos = filterPlaceSpinner.getSelectedItemPosition();
        String selectedPlaceKey = (placeKeys != null && placePos >= 0 && placePos < placeKeys.size())
                ? placeKeys.get(placePos) : "";

        String selectedRatingFilter = filterRatingSpinner.getSelectedItem() != null
                ? filterRatingSpinner.getSelectedItem().toString() : "Todas avaliações";

        int shown = 0;
        for (final TrimRecord r : records) {
            if (!selectedPlaceKey.isEmpty() && !selectedPlaceKey.equals(r.placeKey)) continue;
            if (!"Todas avaliações".equals(selectedRatingFilter) && !selectedRatingFilter.equals(r.rating)) continue;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackgroundColor(Color.WHITE);
            row.setPadding(20, 16, 16, 16);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, 0, 12);
            row.setLayoutParams(lp);

            TextView tv = new TextView(this);
            tv.setText(
                    TrimRecord.formatDateBr(r.dateIso)
                            + " | " + r.place
                            + " | " + TrimRecord.formatNum(r.windKnots) + " nós"
                            + " | " + TrimRecord.formatNum(r.trimCm) + " cm"
                            + " | " + r.rating
            );
            tv.setTextSize(13f);
            tv.setTextColor(Color.parseColor("#0F172A"));
            LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            tv.setLayoutParams(tvLp);

            Button del = new Button(this);
            del.setText("✕");
            del.setTextColor(Color.parseColor("#DC2626"));
            del.setBackgroundColor(Color.TRANSPARENT);
            del.setOnClickListener(v -> deleteRecordById(r.id.id));

            row.addView(tv);
            row.addView(del);
            sheetRowsContainer.addView(row);
            shown++;
        }

        if (shown == 0) {
            TextView empty = new TextView(this);
            empty.setText("Nenhum registro encontrado para esse filtro.");
            empty.setTextColor(Color.parseColor("#64748B"));
            empty.setPadding(16, 24, 16, 24);
            empty.setGravity(Gravity.CENTER);
            sheetRowsContainer.addView(empty);
        }
    }

    private void deleteRecordById(long id) {
        List<TrimRecord> list = TrimStorage.loadRecords(this);
        List<TrimRecord> updated = new ArrayList<>();
        for (TrimRecord r : list) {
            if (r.id != id) {
                updated.add(r);
            }
        }
        TrimStorage.saveRecords(this, updated);
        refreshAllViews();
        Toast.makeText(this, "Registro apagado", Toast.LENGTH_SHORT).show();
    }

    private void shareCsv() {
        List<TrimRecord> records = TrimStorage.loadRecords(this);
        if (records.isEmpty()) {
            Toast.makeText(this, "Nada para exportar ainda", Toast.LENGTH_SHORT).show();
            return;
        }
        String csv = TrimStorage.buildCsvText(records);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Caimento Optimist");
        intent.putExtra(Intent.EXTRA_TEXT, csv);
        startActivity(Intent.createChooser(intent, "Exportar planilha CSV"));
    }
}
