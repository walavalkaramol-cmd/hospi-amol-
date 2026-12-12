package com.hospicare.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int INK = Color.rgb(27, 45, 59);
    private static final int MUTED = Color.rgb(112, 131, 143);
    private static final int TEAL = Color.rgb(8, 127, 140);
    private static final int PALE = Color.rgb(241, 247, 248);
    private static final String PREFS = "hospi_amo_data";

    private LinearLayout root;
    private LinearLayout content;
    private String currentPage = "Dashboard";
    private final List<String> patients = new ArrayList<>();
    private final List<String> appointments = new ArrayList<>();
    private final Map<String, List<String>> moduleRecords = new LinkedHashMap<>();
    private final String[] modules = {
            "OPD", "IPD", "Emergency", "Radiology CT/MRI", "Investigations",
            "Pharmacy", "Clinical", "Operation Theatre", "HR", "Billing"
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7, 94, 104));
        getWindow().setNavigationBarColor(Color.WHITE);
        loadData();
        render();
    }

    private void loadData() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Set<String> savedPatients = prefs.getStringSet("patients", null);
        Set<String> savedAppointments = prefs.getStringSet("appointments", null);
        patients.addAll(savedPatients == null || savedPatients.isEmpty() ? defaultPatients() : savedPatients);
        appointments.addAll(savedAppointments == null || savedAppointments.isEmpty()
                ? defaultAppointments() : savedAppointments);

        for (String module : modules) {
            Set<String> saved = prefs.getStringSet("module_" + module, null);
            moduleRecords.put(module, new ArrayList<>(saved == null || saved.isEmpty()
                    ? defaultModuleRecords(module) : saved));
        }
    }

    private ArrayList<String> defaultPatients() {
        return new ArrayList<>(Arrays.asList(
                "Maya Johnson|OPD|General checkup",
                "Noah Williams|IPD|Cardiology - Bed C-12",
                "Ava Patel|OPD|Pediatrics"));
    }

    private ArrayList<String> defaultAppointments() {
        return new ArrayList<>(Arrays.asList(
                "09:30 AM|Maya Johnson|Dr. Sarah Chen|OPD",
                "10:15 AM|Noah Williams|Dr. James Wilson|Cardiology",
                "11:00 AM|Ava Patel|Dr. Priya Shah|Pediatrics"));
    }

    private ArrayList<String> defaultModuleRecords(String module) {
        switch (module) {
            case "OPD":
                return new ArrayList<>(Arrays.asList("Maya Johnson|General medicine|Waiting"));
            case "IPD":
                return new ArrayList<>(Arrays.asList("Noah Williams|C-12|Stable"));
            case "Emergency":
                return new ArrayList<>(Arrays.asList("ED-101|Unassigned|Triage"));
            case "Radiology CT/MRI":
                return new ArrayList<>(Arrays.asList("Ava Patel|MRI Brain|Scheduled"));
            case "Investigations":
                return new ArrayList<>(Arrays.asList("Maya Johnson|CBC|Completed"));
            case "Pharmacy":
                return new ArrayList<>(Arrays.asList("Paracetamol|120 units|In stock"));
            case "Clinical":
                return new ArrayList<>(Arrays.asList("Noah Williams|Vitals reviewed|Stable"));
            case "Operation Theatre":
                return new ArrayList<>(Arrays.asList("OT-1|Noah Williams|11:30 AM"));
            case "HR":
                return new ArrayList<>(Arrays.asList("Dr. Sarah Chen|Doctor|On duty"));
            default:
                return new ArrayList<>(Arrays.asList("INV-1001|Maya Johnson|Pending"));
        }
    }

    private void saveData() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        editor.putStringSet("patients", new java.util.HashSet<>(patients));
        editor.putStringSet("appointments", new java.util.HashSet<>(appointments));
        for (Map.Entry<String, List<String>> entry : moduleRecords.entrySet()) {
            editor.putStringSet("module_" + entry.getKey(),
                    new java.util.HashSet<>(entry.getValue()));
        }
        editor.apply();
    }

    private void render() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(PALE);
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(20), dp(12), dp(20), dp(12));
        top.setBackgroundColor(Color.WHITE);
        top.addView(text("✚  hospi-amo", 20, TEAL, true), new LinearLayout.LayoutParams(0, dp(44), 1));
        TextView initials = text("HA", 14, TEAL, true);
        initials.setGravity(Gravity.CENTER);
        initials.setBackground(circle(Color.rgb(219, 241, 241)));
        top.addView(initials, new LinearLayout.LayoutParams(dp(42), dp(42)));
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(20), dp(18), dp(20));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        if ("Dashboard".equals(currentPage)) showDashboard();
        else if ("Modules".equals(currentPage)) showModules();
        else if ("Patients".equals(currentPage)) showPatients();
        else showAppointments();

        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(Color.WHITE);
        nav.setElevation(dp(8));
        String[] pages = {"Dashboard", "Modules", "Patients", "Appointments"};
        String[] icons = {"⌂", "▦", "♙", "▤"};
        for (int i = 0; i < pages.length; i++) {
            final String page = pages[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.addView(text(icons[i], 20, page.equals(currentPage) ? TEAL : MUTED, true));
            item.addView(text(page, 10, page.equals(currentPage) ? TEAL : MUTED, true));
            item.setPadding(0, dp(8), 0, dp(8));
            item.setOnClickListener(v -> {
                currentPage = page;
                render();
            });
            nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(nav);
    }

    private void showDashboard() {
        addText("Good morning, Dr. Amol", 23, INK, true, 0, 4);
        addText("Hospital operations at a glance", 14, MUTED, false, 0, 18);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(statCard("OPD visits", "42", "Today", TEAL),
                new LinearLayout.LayoutParams(0, dp(112), 1));
        row1.addView(space(), new LinearLayout.LayoutParams(dp(10), 1));
        row1.addView(statCard("IPD beds", "18", "6 occupied", Color.rgb(44, 153, 111)),
                new LinearLayout.LayoutParams(0, dp(112), 1));
        content.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setPadding(0, dp(10), 0, dp(20));
        row2.addView(statCard("Investigations", "27", "8 pending", Color.rgb(120, 91, 190)),
                new LinearLayout.LayoutParams(0, dp(112), 1));
        row2.addView(space(), new LinearLayout.LayoutParams(dp(10), 1));
        row2.addView(statCard("Staff on duty", "36", "All departments", Color.rgb(218, 144, 48)),
                new LinearLayout.LayoutParams(0, dp(112), 1));
        content.addView(row2);

        sectionHeading("Department worklists", "View all", v -> {
            currentPage = "Modules";
            render();
        });
        worklistCard("Emergency", "ED-101 · Triage");
        worklistCard("Radiology", "3 CT/MRI investigations pending");
        worklistCard("Operation Theatre", "OT-1 · 11:30 AM");
        worklistCard("Pharmacy", "2 medicines below minimum stock");

        sectionHeading("Today’s appointments", "See all", v -> {
            currentPage = "Appointments";
            render();
        });
        for (int i = 0; i < Math.min(3, appointments.size()); i++) appointmentCard(appointments.get(i));
    }

    private void showModules() {
        content.removeAllViews();
        pageHeader("HMIS modules", "Departments and hospital services");
        for (String module : modules) {
            LinearLayout card = card();
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.addView(text(moduleIcon(module), 22, TEAL, true));
            LinearLayout copy = new LinearLayout(this);
            copy.setOrientation(LinearLayout.VERTICAL);
            copy.setPadding(dp(12), 0, 0, 0);
            copy.addView(text(module, 15, INK, true));
            copy.addView(text(moduleRecords.get(module).size() + " records", 12, MUTED, false));
            card.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
            TextView open = text("Open", 12, TEAL, true);
            open.setPadding(dp(8), dp(8), dp(8), dp(8));
            card.addView(open);
            final String selected = module;
            card.setOnClickListener(v -> showModule(selected));
            addContentCard(card);
        }
    }

    private void showModule(String module) {
        content.removeAllViews();
        TextView back = text("←  All modules", 13, TEAL, true);
        back.setOnClickListener(v -> showModules());
        content.addView(back);
        pageHeader(module, "Create and review local " + module.toLowerCase() + " records");
        primaryButton("+  New " + module + " record", v -> showAddModuleRecordDialog(module));
        List<String> records = moduleRecords.get(module);
        addText(records.size() + " records", 14, MUTED, true, 0, 10);
        if (records.isEmpty()) emptyState("No records", "Add a record to get started.");
        for (String record : records) {
            String[] fields = record.split("\\|", -1);
            LinearLayout card = card();
            card.setOrientation(LinearLayout.VERTICAL);
            card.addView(text(fields.length > 0 ? fields[0] : "Record", 15, INK, true));
            card.addView(text(fields.length > 1 ? fields[1] : "Details", 12, MUTED, false));
            if (fields.length > 2) card.addView(text(fields[2], 12, TEAL, true));
            addContentCard(card);
        }
    }

    private void showAddModuleRecordDialog(String module) {
        LinearLayout form = form();
        EditText first = field("Patient, item, employee or unit");
        EditText second = field("Department, service or category");
        EditText third = field("Status or amount");
        form.addView(first);
        form.addView(second);
        form.addView(third);
        new AlertDialog.Builder(this).setTitle("New " + module + " record")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    if (first.getText().toString().trim().isEmpty()) {
                        Toast.makeText(this, "Enter a record name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    moduleRecords.get(module).add(
                            first.getText().toString().trim() + "|" +
                            valueOrDefault(second.getText().toString(), "General") + "|" +
                            valueOrDefault(third.getText().toString(), "Pending"));
                    saveData();
                    showModule(module);
                }).show();
    }

    private void showPatients() {
        pageHeader("Patients", "Unified patient directory");
        primaryButton("+  Add patient", v -> showAddPatientDialog());
        addText(patients.size() + " patients", 14, MUTED, true, 0, 10);
        for (String patient : patients) {
            String[] fields = patient.split("\\|", -1);
            LinearLayout card = card();
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.addView(text(initials(fields[0]), 14, TEAL, true),
                    new LinearLayout.LayoutParams(dp(42), dp(42)));
            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            details.setPadding(dp(12), 0, 0, 0);
            details.addView(text(fields[0], 15, INK, true));
            details.addView(text(fields.length > 1 ? fields[1] : "Patient", 12, MUTED, false));
            card.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(text(fields.length > 2 ? fields[2] : "Registered", 11, TEAL, true));
            addContentCard(card);
        }
    }

    private void showAppointments() {
        pageHeader("Appointments", "OPD and investigation schedule");
        primaryButton("+  New appointment", v -> showAddAppointmentDialog());
        addText(appointments.size() + " scheduled", 14, MUTED, true, 0, 10);
        for (String appointment : appointments) appointmentCard(appointment);
    }

    private void showAddPatientDialog() {
        LinearLayout form = form();
        EditText name = field("Patient full name");
        EditText department = field("Department or service");
        EditText status = field("Visit status");
        form.addView(name);
        form.addView(department);
        form.addView(status);
        new AlertDialog.Builder(this).setTitle("Add patient")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    if (name.getText().toString().trim().isEmpty()) {
                        Toast.makeText(this, "Enter the patient's name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    patients.add(name.getText().toString().trim() + "|" +
                            valueOrDefault(department.getText().toString(), "OPD") + "|" +
                            valueOrDefault(status.getText().toString(), "Registered"));
                    saveData();
                    render();
                }).show();
    }

    private void showAddAppointmentDialog() {
        LinearLayout form = form();
        EditText patient = field("Patient name");
        EditText clinician = field("Doctor or clinician");
        EditText time = field("Time");
        EditText service = field("Department or investigation");
        form.addView(patient);
        form.addView(clinician);
        form.addView(time);
        form.addView(service);
        new AlertDialog.Builder(this).setTitle("New appointment")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    if (patient.getText().toString().trim().isEmpty()) {
                        Toast.makeText(this, "Enter the patient's name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    appointments.add(valueOrDefault(time.getText().toString(), "Time TBD") + "|" +
                            patient.getText().toString().trim() + "|" +
                            valueOrDefault(clinician.getText().toString(), "Care team") + "|" +
                            valueOrDefault(service.getText().toString(), "OPD"));
                    saveData();
                    render();
                }).show();
    }

    private void worklistCard(String title, String detail) {
        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setOrientation(LinearLayout.VERTICAL);
        card.addView(text(title, 15, INK, true));
        card.addView(text(detail, 12, MUTED, false));
        addContentCard(card);
    }

    private void appointmentCard(String record) {
        String[] fields = record.split("\\|", -1);
        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_VERTICAL);
        TextView time = text(fields[0], 13, TEAL, true);
        time.setGravity(Gravity.CENTER);
        time.setBackground(round(Color.rgb(225, 243, 242), dp(10)));
        time.setPadding(dp(8), dp(8), dp(8), dp(8));
        card.addView(time);
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(12), 0, 0, 0);
        details.addView(text(fields.length > 1 ? fields[1] : "Patient", 15, INK, true));
        details.addView(text(fields.length > 2 ? fields[2] : "Care team", 12, MUTED, false));
        card.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(text(fields.length > 3 ? fields[3] : "Visit", 11, MUTED, false));
        addContentCard(card);
    }

    private void pageHeader(String title, String subtitle) {
        addText(title, 24, INK, true, 0, 4);
        addText(subtitle, 14, MUTED, false, 0, 18);
    }

    private void sectionHeading(String title, String action, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(text(title, 17, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView link = text(action, 13, TEAL, true);
        link.setOnClickListener(listener);
        row.addView(link);
        row.setPadding(0, dp(4), 0, dp(10));
        content.addView(row);
    }

    private View statCard(String title, String number, String caption, int accent) {
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(12), dp(10));
        card.addView(text(title, 12, MUTED, true));
        TextView value = text(number, 25, accent, true);
        value.setPadding(0, dp(5), 0, 0);
        card.addView(value);
        card.addView(text(caption, 11, MUTED, false));
        return card;
    }

    private View space() {
        return new View(this);
    }

    private void primaryButton(String label, View.OnClickListener action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackground(round(TEAL, dp(12)));
        button.setOnClickListener(action);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(50));
        params.bottomMargin = dp(18);
        content.addView(button, params);
    }

    private void emptyState(String title, String description) {
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(18), dp(28), dp(18), dp(28));
        card.addView(text(title, 16, INK, true));
        card.addView(text(description, 13, MUTED, false));
        addContentCard(card);
    }

    private LinearLayout form() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(22), dp(4), dp(22), 0);
        return layout;
    }

    private EditText field(String hint) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint(hint);
        input.setTextSize(15);
        input.setPadding(dp(2), dp(10), dp(2), dp(10));
        return input;
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(dp(14), dp(12), dp(14), dp(12));
        layout.setBackground(round(Color.WHITE, dp(16)));
        layout.setElevation(dp(2));
        return layout;
    }

    private void addContentCard(LinearLayout layout) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(10);
        content.addView(layout, params);
    }

    private TextView addText(String value, int size, int color, boolean bold, int top, int bottom) {
        TextView view = text(value, size, color, bold);
        view.setPadding(0, dp(top), 0, dp(bottom));
        content.addView(view);
        return view;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private GradientDrawable circle(int color) {
        return round(color, dp(50));
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private String moduleIcon(String module) {
        if (module.equals("OPD")) return "OP";
        if (module.equals("IPD")) return "IP";
        if (module.equals("Emergency")) return "ED";
        if (module.equals("Radiology CT/MRI")) return "RX";
        if (module.equals("Investigations")) return "LAB";
        if (module.equals("Pharmacy")) return "MED";
        if (module.equals("Clinical")) return "CL";
        if (module.equals("Operation Theatre")) return "OT";
        if (module.equals("HR")) return "HR";
        return "₹";
    }

    private String valueOrDefault(String value, String fallback) {
        String result = value.trim();
        return result.isEmpty() ? fallback : result;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
