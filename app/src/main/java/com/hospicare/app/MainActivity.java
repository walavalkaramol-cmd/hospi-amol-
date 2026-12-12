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
import android.text.InputType;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int NAVY = Color.rgb(8, 54, 100);
    private static final int BLUE = Color.rgb(8, 105, 154);
    private static final int INK = Color.rgb(13, 39, 78);
    private static final int MUTED = Color.rgb(91, 116, 145);
    private static final int TEAL = Color.rgb(0, 130, 148);
    private static final int PALE = Color.rgb(239, 247, 253);
    private static final int PALE_BLUE = Color.rgb(229, 243, 253);
    private static final int BORDER_BLUE = Color.rgb(197, 225, 246);
    private static final String PREFS = "hospi_amo_data";

    private LinearLayout root;
    private LinearLayout content;
    private String currentPage = "Dashboard";
    private String selectedBedType = "IPD";
    private String selectedTariffCategory = "Cash";
    private final List<String> patients = new ArrayList<>();
    private final List<String> appointments = new ArrayList<>();
    private final Map<String, List<String>> moduleRecords = new LinkedHashMap<>();
    private final Map<String, List<String>> beds = new LinkedHashMap<>();
    private final String[] modules = {
            "OPD", "IPD", "Emergency", "Radiology CT/MRI", "Investigations",
            "Pharmacy", "Clinical", "Operation Theatre", "HR", "Billing",
            "Payments", "Tariff Management", "Letterhead"
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(Color.WHITE);
        loadData();
        render();
    }

    private void showLogin() {
        root.setBackgroundColor(PALE);
        ScrollView scroll = new ScrollView(this);
        LinearLayout loginContent = new LinearLayout(this);
        loginContent.setOrientation(LinearLayout.VERTICAL);
        loginContent.setPadding(0, 0, 0, dp(24));
        scroll.addView(loginContent);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(dp(24), dp(36), dp(24), dp(28));
        header.setBackground(gradient(new int[]{NAVY, BLUE}, dp(24)));
        TextView logo = text("✚", 48, Color.WHITE, true);
        logo.setGravity(Gravity.CENTER);
        header.addView(logo);
        TextView brand = text("hospi-amo", 30, Color.WHITE, true);
        brand.setGravity(Gravity.CENTER);
        header.addView(brand);
        TextView subtitle = text("Hospital Management System", 15, Color.WHITE, false);
        subtitle.setGravity(Gravity.CENTER);
        header.addView(subtitle);
        TextView tagline = text("Smart Hospital. Better Care.", 14, Color.rgb(177, 229, 245), true);
        tagline.setGravity(Gravity.CENTER);
        tagline.setPadding(0, dp(10), 0, 0);
        header.addView(tagline);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(-1, -2);
        headerParams.setMargins(dp(18), dp(28), dp(18), dp(18));
        loginContent.addView(header, headerParams);

        LinearLayout formCard = card();
        formCard.setOrientation(LinearLayout.VERTICAL);
        formCard.setPadding(dp(20), dp(20), dp(20), dp(18));
        formCard.addView(text("Welcome back", 21, INK, true));
        formCard.addView(text("Sign in to your hospital workspace", 13, MUTED, false));
        EditText username = field("Login ID");
        username.setInputType(InputType.TYPE_CLASS_TEXT);
        username.setText("admin");
        EditText password = field("Password");
        password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        formCard.addView(username);
        formCard.addView(password);
        Button login = new Button(this);
        login.setText("Login");
        login.setTextColor(Color.WHITE);
        login.setAllCaps(false);
        login.setTextSize(16);
        login.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        login.setBackground(gradient(new int[]{BLUE, TEAL}, dp(12)));
        login.setOnClickListener(v -> {
            if ("admin".equals(username.getText().toString().trim())
                    && "demo123".equals(password.getText().toString())) {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putBoolean("logged_in", true).apply();
                render();
            } else {
                Toast.makeText(this, "Use the demo Login ID and password shown below.",
                        Toast.LENGTH_LONG).show();
            }
        });
        LinearLayout.LayoutParams loginParams = new LinearLayout.LayoutParams(-1, dp(50));
        loginParams.topMargin = dp(12);
        formCard.addView(login, loginParams);
        TextView demo = text("Demo login  ·  ID: admin  ·  Password: demo123", 12, MUTED, true);
        demo.setGravity(Gravity.CENTER);
        demo.setPadding(0, dp(14), 0, 0);
        formCard.addView(demo);
        TextView notice = text("Demo only — not for real patient data or secure access.", 11, MUTED, false);
        notice.setGravity(Gravity.CENTER);
        notice.setPadding(dp(24), dp(16), dp(24), 0);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.setMargins(dp(18), 0, dp(18), 0);
        loginContent.addView(formCard, cardParams);
        loginContent.addView(notice);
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
        for (String type : new String[]{"IPD", "Emergency"}) {
            Set<String> savedBeds = prefs.getStringSet("beds_" + type, null);
            beds.put(type, new ArrayList<>(savedBeds == null || savedBeds.isEmpty()
                    ? defaultBeds(type) : savedBeds));
        }
    }

    private ArrayList<String> defaultBeds(String type) {
        if ("IPD".equals(type)) {
            return new ArrayList<>(Arrays.asList(
                    "IPD-101|Noah Williams|General Ward",
                    "IPD-102||General Ward",
                    "IPD-103||General Ward",
                    "IPD-104||General Ward",
                    "ICU-01||ICU",
                    "ICU-02||ICU"));
        }
        return new ArrayList<>(Arrays.asList(
                "ER-01||Emergency",
                "ER-02||Emergency",
                "ER-03|ED-101|Emergency"));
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
            case "Payments":
            case "Tariff Management":
            case "Letterhead":
                return new ArrayList<>();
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
        for (Map.Entry<String, List<String>> entry : beds.entrySet()) {
            editor.putStringSet("beds_" + entry.getKey(),
                    new java.util.HashSet<>(entry.getValue()));
        }
        editor.apply();
    }

    private void render() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(PALE);
        setContentView(root);

        if (!getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean("logged_in", false)) {
            showLogin();
            return;
        }

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(20), dp(12), dp(20), dp(12));
        top.setBackground(gradient(new int[]{NAVY, BLUE}, dp(0)));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        brand.addView(text("✚  hospi-amo", 20, Color.WHITE, true));
        brand.addView(text("Hospital Management System", 10,
                Color.rgb(203, 229, 244), false));
        top.addView(brand, new LinearLayout.LayoutParams(0, dp(44), 1));
        TextView initials = text("AD", 14, Color.WHITE, true);
        initials.setGravity(Gravity.CENTER);
        initials.setBackground(circle(Color.rgb(0, 130, 148)));
        initials.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Sign out")
                .setMessage("Sign out of the local demo account?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Sign out", (dialog, which) -> {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                            .putBoolean("logged_in", false).apply();
                    render();
                }).show());
        top.addView(initials, new LinearLayout.LayoutParams(dp(42), dp(42)));
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(20), dp(18), dp(20));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        if ("Dashboard".equals(currentPage)) showDashboard();
        else if ("Beds".equals(currentPage)) showBeds();
        else if ("Modules".equals(currentPage)) showModules();
        else if ("Patients".equals(currentPage)) showPatients();
        else showAppointments();

        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(NAVY);
        nav.setElevation(dp(8));
        String[] pages = {"Dashboard", "Beds", "Modules", "Patients", "Appointments"};
        String[] icons = {"⌂", "▣", "▦", "♙", "▤"};
        for (int i = 0; i < pages.length; i++) {
            final String page = pages[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            int itemColor = page.equals(currentPage) ? Color.WHITE : Color.rgb(185, 207, 228);
            item.addView(text(icons[i], 20, itemColor, true));
            item.addView(text(page, 9, itemColor, true));
            item.setPadding(0, dp(8), 0, dp(8));
            if (page.equals(currentPage)) item.setBackground(round(Color.rgb(0, 101, 140), dp(14)));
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

        LinearLayout hospital = new LinearLayout(this);
        hospital.setOrientation(LinearLayout.VERTICAL);
        hospital.setPadding(dp(18), dp(16), dp(18), dp(16));
        hospital.setBackground(gradient(new int[]{NAVY, BLUE}, dp(18)));
        hospital.addView(text("SELECT HOSPITAL", 11, Color.rgb(177, 229, 245), true));
        hospital.addView(text("hospi-amo Medical Center", 19, Color.WHITE, true));
        hospital.addView(text("Multi-department care  ·  Open 24/7", 12, Color.WHITE, false));
        LinearLayout.LayoutParams hospitalParams = new LinearLayout.LayoutParams(-1, -2);
        hospitalParams.bottomMargin = dp(16);
        content.addView(hospital, hospitalParams);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(statCard("OPD visits", "42", "Today", TEAL),
                new LinearLayout.LayoutParams(0, dp(112), 1));
        row1.addView(space(), new LinearLayout.LayoutParams(dp(10), 1));
        row1.addView(statCard("IPD beds", String.valueOf(beds.get("IPD").size()),
                countOccupied("IPD") + " occupied · " + countAvailable("IPD") + " available",
                Color.rgb(44, 153, 111)),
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

        sectionHeading("Quick access", "All modules", v -> {
            currentPage = "Modules";
            render();
        });
        LinearLayout quickRow1 = new LinearLayout(this);
        quickRow1.addView(quickAccessCard("Patient registration", "＋", () -> {
            currentPage = "Patients";
            render();
        }), new LinearLayout.LayoutParams(0, dp(96), 1));
        quickRow1.addView(space(), new LinearLayout.LayoutParams(dp(10), 1));
        quickRow1.addView(quickAccessCard("Bed management", "▣", () -> {
            selectedBedType = "IPD";
            currentPage = "Beds";
            render();
        }), new LinearLayout.LayoutParams(0, dp(96), 1));
        content.addView(quickRow1);

        LinearLayout quickRow2 = new LinearLayout(this);
        quickRow2.setPadding(0, dp(10), 0, dp(18));
        quickRow2.addView(quickAccessCard("Payments & refunds", "₹", () -> openModule("Payments")),
                new LinearLayout.LayoutParams(0, dp(96), 1));
        quickRow2.addView(space(), new LinearLayout.LayoutParams(dp(10), 1));
        quickRow2.addView(quickAccessCard("Letterhead & letters", "✉",
                () -> openModule("Letterhead")),
                new LinearLayout.LayoutParams(0, dp(96), 1));
        content.addView(quickRow2);

        LinearLayout quickRow3 = new LinearLayout(this);
        quickRow3.setPadding(0, dp(10), 0, dp(18));
        quickRow3.addView(quickAccessCard("Tariff management", "₹", () -> openModule("Tariff Management")),
                new LinearLayout.LayoutParams(0, dp(96), 1));
        quickRow3.addView(space(), new LinearLayout.LayoutParams(dp(10), 1));
        quickRow3.addView(quickAccessCard("Billing", "▤", () -> openModule("Billing")),
                new LinearLayout.LayoutParams(0, dp(96), 1));
        content.addView(quickRow3);

        sectionHeading("Department worklists", "View all", v -> {
            currentPage = "Modules";
            render();
        });
        worklistCard("Emergency beds", countOccupied("Emergency") + " occupied · "
                + countAvailable("Emergency") + " available", () -> {
            selectedBedType = "Emergency";
            currentPage = "Beds";
            render();
        });
        worklistCard("Radiology", "3 CT/MRI investigations pending");
        worklistCard("Operation Theatre", "OT-1 · 11:30 AM");
        worklistCard("Pharmacy", "2 medicines below minimum stock");

        sectionHeading("Today’s appointments", "See all", v -> {
            currentPage = "Appointments";
            render();
        });
        for (int i = 0; i < Math.min(3, appointments.size()); i++) appointmentCard(appointments.get(i));
    }

    private View quickAccessCard(String title, String icon, Runnable action) {
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.addView(text(icon, 22, TEAL, true));
        TextView label = text(title, 12, INK, true);
        label.setGravity(Gravity.CENTER);
        card.addView(label);
        card.setOnClickListener(v -> action.run());
        return card;
    }

    private void openModule(String module) {
        currentPage = "Modules";
        render();
        showModule(module);
    }

    private void showBeds() {
        content.removeAllViews();
        pageHeader("Bed management", "Track IPD and Emergency bed availability");

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setBackground(round(PALE_BLUE, dp(14)));
        tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
        addBedTab(tabs, "IPD");
        addBedTab(tabs, "Emergency");
        LinearLayout.LayoutParams tabsParams = new LinearLayout.LayoutParams(-1, dp(48));
        tabsParams.bottomMargin = dp(14);
        content.addView(tabs, tabsParams);

        int total = beds.get(selectedBedType).size();
        int occupied = countOccupied(selectedBedType);
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.addView(statCard("Total beds", String.valueOf(total), selectedBedType, TEAL),
                new LinearLayout.LayoutParams(0, dp(108), 1));
        stats.addView(space(), new LinearLayout.LayoutParams(dp(8), 1));
        stats.addView(statCard("Available", String.valueOf(total - occupied),
                "Ready for patient", Color.rgb(44, 153, 111)),
                new LinearLayout.LayoutParams(0, dp(108), 1));
        stats.addView(space(), new LinearLayout.LayoutParams(dp(8), 1));
        stats.addView(statCard("Occupied", String.valueOf(occupied),
                "Currently assigned", Color.rgb(218, 144, 48)),
                new LinearLayout.LayoutParams(0, dp(108), 1));
        LinearLayout.LayoutParams statsParams = new LinearLayout.LayoutParams(-1, -2);
        statsParams.bottomMargin = dp(16);
        content.addView(stats, statsParams);

        primaryButton("+  Add " + selectedBedType + " bed", v -> showAddBedDialog());
        sectionHeading(selectedBedType + " beds", "Refresh", v -> render());
        List<String> list = beds.get(selectedBedType);
        Collections.sort(list, (left, right) -> bedId(left).compareToIgnoreCase(bedId(right)));
        for (int i = 0; i < list.size(); i++) bedCard(selectedBedType, i, list.get(i));
        if (list.isEmpty()) emptyState("No beds added", "Add a bed to start assigning patients.");
    }

    private void addBedTab(LinearLayout tabs, String type) {
        TextView tab = text(type, 14, selectedBedType.equals(type) ? Color.WHITE : MUTED, true);
        tab.setGravity(Gravity.CENTER);
        tab.setBackground(round(selectedBedType.equals(type) ? NAVY
                : Color.TRANSPARENT, dp(11)));
        tab.setOnClickListener(v -> {
            selectedBedType = type;
            render();
        });
        tabs.addView(tab, new LinearLayout.LayoutParams(0, -1, 1));
    }

    private void bedCard(String type, int index, String record) {
        String[] parts = record.split("\\|", -1);
        String id = parts.length > 0 ? parts[0] : "Bed";
        String patient = parts.length > 1 ? parts[1] : "";
        String ward = parts.length > 2 ? parts[2] : type;
        boolean occupied = !patient.trim().isEmpty();

        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text("▣", 22, TEAL, true);
        heading.addView(icon);
        LinearLayout description = new LinearLayout(this);
        description.setOrientation(LinearLayout.VERTICAL);
        description.setPadding(dp(12), 0, 0, 0);
        description.addView(text(id, 16, INK, true));
        description.addView(text(ward, 12, MUTED, false));
        heading.addView(description, new LinearLayout.LayoutParams(0, -2, 1));
        TextView status = text(occupied ? "OCCUPIED" : "AVAILABLE", 10,
                occupied ? Color.rgb(186, 92, 48) : Color.rgb(36, 140, 101), true);
        status.setPadding(dp(8), dp(6), dp(8), dp(6));
        status.setBackground(round(occupied ? Color.rgb(255, 239, 226)
                : Color.rgb(224, 245, 235), dp(10)));
        heading.addView(status);
        card.addView(heading);

        TextView patientInfo = text(occupied ? "Patient  ·  " + patient : "Ready for patient admission",
                13, occupied ? INK : MUTED, occupied);
        patientInfo.setPadding(0, dp(12), 0, dp(8));
        card.addView(patientInfo);

        TextView action = text(occupied ? "Discharge patient" : "Assign patient",
                13, TEAL, true);
        action.setGravity(Gravity.CENTER);
        action.setPadding(dp(10), dp(10), dp(10), dp(10));
        action.setBackground(round(PALE_BLUE, dp(10)));
        action.setOnClickListener(v -> {
            if (occupied) dischargePatient(type, index, id, ward);
            else showAssignBedDialog(type, index, id, ward);
        });
        card.addView(action);
        addContentCard(card);
    }

    private void showAddBedDialog() {
        LinearLayout form = form();
        EditText id = field("Bed number (e.g. IPD-105 or ER-04)");
        EditText ward = field("Ward or unit name");
        form.addView(id);
        form.addView(ward);
        new AlertDialog.Builder(this).setTitle("Add " + selectedBedType + " bed")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add bed", (dialog, which) -> {
                    String bedId = id.getText().toString().trim();
                    if (bedId.isEmpty() || bedId.contains("|")) {
                        Toast.makeText(this, "Enter a bed number without the | character",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    for (String existing : beds.get(selectedBedType)) {
                        if (bedId(existing).equalsIgnoreCase(bedId)) {
                            Toast.makeText(this, "That bed number already exists", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    String wardName = valueOrDefault(ward.getText().toString(), selectedBedType);
                    if (wardName.contains("|")) {
                        Toast.makeText(this, "Ward name cannot contain the | character",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    beds.get(selectedBedType).add(bedId + "||" + wardName);
                    saveData();
                    render();
                }).show();
    }

    private void showAssignBedDialog(String type, int index, String id, String ward) {
        EditText patient = field("Patient name or patient ID");
        new AlertDialog.Builder(this).setTitle("Assign " + id)
                .setMessage("Enter the admitted patient's name or hospital ID.")
                .setView(patient)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Assign bed", (dialog, which) -> {
                    String name = patient.getText().toString().trim();
                    if (name.isEmpty() || name.contains("|")) {
                        Toast.makeText(this, "Enter a patient name or ID without the | character",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    for (Map.Entry<String, List<String>> entry : beds.entrySet()) {
                        for (String existing : entry.getValue()) {
                            String[] parts = existing.split("\\|", -1);
                            if (parts.length > 1 && parts[0].equals(id)) continue;
                            if (parts.length > 1 && parts[1].equalsIgnoreCase(name)) {
                                Toast.makeText(this, "This patient is already assigned to a bed.",
                                        Toast.LENGTH_LONG).show();
                                return;
                            }
                        }
                    }
                    beds.get(type).set(index, id + "|" + name + "|" + ward);
                    updatePatientBedRecord(name, type, id);
                    saveData();
                    render();
                }).show();
    }

    private void updatePatientBedRecord(String name, String type, String id) {
        String details = type + " · Bed " + id;
        for (int i = 0; i < patients.size(); i++) {
            String[] fields = patients.get(i).split("\\|", -1);
            if (fields[0].equalsIgnoreCase(name)) {
                patients.set(i, fields[0] + "|" + type + "|" + details);
                return;
            }
        }
        patients.add(name + "|" + type + "|" + details);
    }

    private void dischargePatient(String type, int index, String id, String ward) {
        new AlertDialog.Builder(this).setTitle("Discharge patient")
                .setMessage("Mark " + id + " as available?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Discharge", (dialog, which) -> {
                    String record = beds.get(type).get(index);
                    String[] fields = record.split("\\|", -1);
                    if (fields.length > 1) {
                        String patient = fields[1];
                        for (int i = 0; i < patients.size(); i++) {
                            String[] patientFields = patients.get(i).split("\\|", -1);
                            if (patientFields[0].equalsIgnoreCase(patient)
                                    && patientFields.length > 2
                                    && (patientFields[2].contains("Bed " + id)
                                    || patientFields[1].equals(type))) {
                                patients.set(i, patientFields[0] + "|" + type + "|Discharged");
                            }
                        }
                    }
                    beds.get(type).set(index, id + "||" + ward);
                    saveData();
                    render();
                }).show();
    }

    private int countOccupied(String type) {
        int occupied = 0;
        for (String bed : beds.get(type)) {
            String[] parts = bed.split("\\|", -1);
            if (parts.length > 1 && !parts[1].trim().isEmpty()) occupied++;
        }
        return occupied;
    }

    private int countAvailable(String type) {
        return beds.get(type).size() - countOccupied(type);
    }

    private String bedId(String record) {
        String[] parts = record.split("\\|", -1);
        return parts.length == 0 ? record : parts[0];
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
        if ("Payments".equals(module)) {
            showPayments();
            return;
        }
        if ("Letterhead".equals(module)) {
            showLetterhead();
            return;
        }
        if ("Tariff Management".equals(module)) {
            showTariffs();
            return;
        }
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

    private void showPayments() {
        content.removeAllViews();
        TextView back = text("←  All modules", 13, TEAL, true);
        back.setOnClickListener(v -> showModules());
        content.addView(back);
        pageHeader("Payments", "Patient deposits, refunds, and transaction history");

        BigDecimal deposits = paymentTotal("Deposit", null);
        BigDecimal refunds = paymentTotal("Refund", null);
        BigDecimal net = deposits.subtract(refunds);
        LinearLayout summary = new LinearLayout(this);
        summary.setOrientation(LinearLayout.VERTICAL);
        summary.addView(statCard("Deposits received", money(deposits), "Recorded locally",
                Color.rgb(36, 140, 101)), new LinearLayout.LayoutParams(-1, dp(108)));
        View gap = space();
        LinearLayout.LayoutParams gapParams = new LinearLayout.LayoutParams(-1, dp(8));
        summary.addView(gap, gapParams);
        LinearLayout totals = new LinearLayout(this);
        totals.addView(statCard("Refunds", money(refunds), "Recorded locally",
                Color.rgb(186, 92, 48)), new LinearLayout.LayoutParams(0, dp(108), 1));
        totals.addView(space(), new LinearLayout.LayoutParams(dp(10), 1));
        totals.addView(statCard("Net balance", money(net), "Deposits less refunds",
                BLUE), new LinearLayout.LayoutParams(0, dp(108), 1));
        summary.addView(totals);
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(-1, -2);
        summaryParams.bottomMargin = dp(16);
        content.addView(summary, summaryParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.addView(actionButton("+  Record deposit", () -> showPaymentDialog("Deposit")),
                new LinearLayout.LayoutParams(0, dp(50), 1));
        actions.addView(space(), new LinearLayout.LayoutParams(dp(10), 1));
        actions.addView(actionButton("↩  Process refund", () -> showPaymentDialog("Refund")),
                new LinearLayout.LayoutParams(0, dp(50), 1));
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-1, -2);
        actionParams.bottomMargin = dp(16);
        content.addView(actions, actionParams);

        LinearLayout notice = card();
        notice.setBackground(round(Color.rgb(255, 247, 225), dp(12)));
        notice.addView(text("Demo ledger only. No money is transferred and no payment provider is connected.",
                12, Color.rgb(120, 83, 24), false));
        addContentCard(notice);

        sectionHeading("Transaction history", String.valueOf(moduleRecords.get("Payments").size()),
                v -> showPayments());
        List<String> transactions = new ArrayList<>(moduleRecords.get("Payments"));
        Collections.sort(transactions, (left, right) -> {
            String[] leftFields = left.split("\\|", -1);
            String[] rightFields = right.split("\\|", -1);
            String leftDate = leftFields.length > 5 ? leftFields[5] : "";
            String rightDate = rightFields.length > 5 ? rightFields[5] : "";
            return rightDate.compareTo(leftDate);
        });
        if (transactions.isEmpty()) {
            emptyState("No transactions yet", "Record a patient deposit or refund to begin.");
        }
        for (String transaction : transactions) paymentCard(transaction);
    }

    private void showTariffs() {
        content.removeAllViews();
        TextView back = text("←  All modules", 13, TEAL, true);
        back.setOnClickListener(v -> showModules());
        content.addView(back);
        String categoryLabel = tariffCategoryLabel(selectedTariffCategory);
        LinearLayout hero = card();
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackground(gradient(new int[]{NAVY, BLUE}, dp(18)));
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        hero.addView(text("TARIFF CONTROL CENTER", 11, Color.rgb(122, 232, 224), true));
        TextView heroTitle = text(categoryLabel + " rates", 23, Color.WHITE, true);
        heroTitle.setPadding(0, dp(7), 0, dp(4));
        hero.addView(heroTitle);
        hero.addView(text("Manage approved service rates for this payer category.", 13,
                Color.rgb(225, 241, 252), false));
        addContentCard(hero);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setBackground(round(PALE_BLUE, dp(14)));
        tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
        addTariffTab(tabs, "Cash");
        addTariffTab(tabs, "Insurance");
        addTariffTab(tabs, "CGHS");
        LinearLayout.LayoutParams tabParams = new LinearLayout.LayoutParams(-1, dp(48));
        tabParams.bottomMargin = dp(14);
        content.addView(tabs, tabParams);

        if ("CGHS".equals(selectedTariffCategory)) {
            LinearLayout notice = card();
            notice.setBackground(round(Color.rgb(255, 247, 225), dp(12)));
            notice.addView(text("Enter rates from your current approved CGHS government schedule. Rates may vary by city, hospital category, and notification; sample rates are not preloaded.",
                    12, Color.rgb(120, 83, 24), false));
            addContentCard(notice);
        }

        List<String> tariffs = tariffRecords(selectedTariffCategory);
        primaryButton("+  Add " + categoryLabel + " tariff",
                v -> showTariffDialog(selectedTariffCategory, null));
        sectionHeading(categoryLabel + " service rates", String.valueOf(tariffs.size()),
                v -> showTariffs());
        if (tariffs.isEmpty()) {
            emptyState("No " + categoryLabel.toLowerCase(Locale.ROOT) + " rates yet",
                    "Add a service and its approved rate to start this tariff list.");
        }
        for (String record : tariffs) tariffCard(record);
    }

    private void addTariffTab(LinearLayout tabs, String category) {
        String tabLabel = "CGHS".equals(category) ? "CGHS Govt." : category;
        boolean selected = selectedTariffCategory.equals(category);
        TextView tab = text(tabLabel, 13, selected ? Color.WHITE : NAVY, true);
        tab.setGravity(Gravity.CENTER);
        tab.setBackground(selected
                ? gradient(new int[]{TEAL, BLUE}, dp(11))
                : round(Color.TRANSPARENT, dp(11)));
        tab.setElevation(selected ? dp(2) : 0);
        tab.setOnClickListener(v -> {
            selectedTariffCategory = category;
            showTariffs();
        });
        tabs.addView(tab, new LinearLayout.LayoutParams(0, -1, 1));
    }

    private String tariffCategoryLabel(String category) {
        if ("CGHS".equals(category)) return "CGHS government";
        return category;
    }

    private List<String> tariffRecords(String category) {
        List<String> records = new ArrayList<>();
        for (String record : moduleRecords.get("Tariff Management")) {
            String[] fields = record.split("\\|", -1);
            if (fields.length >= 5 && category.equals(fields[0])) records.add(record);
        }
        Collections.sort(records, (left, right) -> left.split("\\|", -1)[1]
                .compareToIgnoreCase(right.split("\\|", -1)[1]));
        return records;
    }

    private void tariffCard(String record) {
        String[] fields = record.split("\\|", -1);
        if (fields.length < 5) return;
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(text(fields[1], 15, INK, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        heading.addView(text(money(new BigDecimal(fields[2])), 16, BLUE, true));
        card.addView(heading);
        card.addView(text(fields[4].isEmpty() ? "No notes" : fields[4], 12, MUTED, false));
        card.addView(text("Effective " + fields[3] + "  ·  Tap to update", 11, TEAL, true));
        card.setOnClickListener(v -> showTariffDialog(fields[0], fields));
        addContentCard(card);
    }

    private void showTariffDialog(String category, String[] existing) {
        LinearLayout form = form();
        EditText service = field("Service / procedure name");
        EditText amount = field("Approved rate (₹)");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText notes = field("Notes (optional)");
        if (existing != null && existing.length >= 5) {
            service.setText(existing[1]);
            amount.setText(existing[2]);
            notes.setText(existing[4]);
        }
        form.addView(service);
        form.addView(amount);
        form.addView(notes);
        String categoryLabel = tariffCategoryLabel(category);
        new AlertDialog.Builder(this).setTitle(existing == null
                        ? "Add " + categoryLabel + " tariff" : "Update " + categoryLabel + " tariff")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(existing == null ? "Add rate" : "Update rate", (dialog, which) -> {
                    String serviceName = safeField(service.getText().toString(), "");
                    if (serviceName.isEmpty()) {
                        Toast.makeText(this, "Enter a service or procedure name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    BigDecimal rate;
                    try {
                        rate = new BigDecimal(amount.getText().toString().trim())
                                .setScale(2, RoundingMode.HALF_UP);
                    } catch (NumberFormatException exception) {
                        Toast.makeText(this, "Enter a valid tariff amount", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (rate.signum() <= 0) {
                        Toast.makeText(this, "Tariff must be greater than zero", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    List<String> records = moduleRecords.get("Tariff Management");
                    if (existing != null && existing.length >= 5) {
                        records.remove(existing[0] + "|" + existing[1] + "|" + existing[2]
                                + "|" + existing[3] + "|" + existing[4]);
                    }
                    for (int i = records.size() - 1; i >= 0; i--) {
                        String[] fields = records.get(i).split("\\|", -1);
                        if (fields.length >= 2 && fields[0].equals(category)
                                && fields[1].equalsIgnoreCase(serviceName)) {
                            records.remove(i);
                        }
                    }
                    String effectiveDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            .format(new Date());
                    records.add(category + "|" + serviceName + "|" + rate.toPlainString() + "|"
                            + effectiveDate + "|" + safeField(notes.getText().toString(), ""));
                    saveData();
                    showTariffs();
                }).show();
    }

    private Button actionButton(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackground(gradient(new int[]{BLUE, TEAL}, dp(12)));
        button.setOnClickListener(v -> action.run());
        return button;
    }

    private void showPaymentDialog(String type) {
        LinearLayout form = form();
        EditText patient = field("Patient name or patient ID");
        EditText amount = field("Amount (e.g. 1500.00)");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText method = field("Payment method (Cash / UPI / Card)");
        EditText reference = field("Receipt or reason");
        form.addView(patient);
        form.addView(amount);
        form.addView(method);
        form.addView(reference);
        new AlertDialog.Builder(this).setTitle(type + " payment")
                .setView(form)
                .setMessage("This creates a local demo ledger entry only.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save " + type.toLowerCase(Locale.ROOT), (dialog, which) -> {
                    String patientName = patient.getText().toString().trim();
                    String amountText = amount.getText().toString().trim();
                    if (patientName.isEmpty() || patientName.contains("|")) {
                        Toast.makeText(this, "Enter a patient name or ID without the | character",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    BigDecimal value;
                    try {
                        value = new BigDecimal(amountText).setScale(2, RoundingMode.HALF_UP);
                    } catch (NumberFormatException exception) {
                        Toast.makeText(this, "Enter a valid payment amount", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (value.signum() <= 0) {
                        Toast.makeText(this, "Amount must be greater than zero", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if ("Refund".equals(type)) {
                        BigDecimal available = paymentTotal("Deposit", patientName)
                                .subtract(paymentTotal("Refund", patientName));
                        if (value.compareTo(available) > 0) {
                            Toast.makeText(this, "Refund exceeds this patient's available deposit of "
                                    + money(available), Toast.LENGTH_LONG).show();
                            return;
                        }
                    }
                    String paymentMethod = safeField(method.getText().toString(), "Unspecified");
                    String note = safeField(reference.getText().toString(),
                            "No " + ("Deposit".equals(type) ? "receipt" : "reason") + " entered");
                    String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
                            .format(new Date());
                    moduleRecords.get("Payments").add(type + "|" + patientName + "|"
                            + value.toPlainString() + "|" + paymentMethod + "|" + note + "|" + date);
                    saveData();
                    showPayments();
                }).show();
    }

    private void paymentCard(String record) {
        String[] fields = record.split("\\|", -1);
        if (fields.length < 6) return;
        boolean refund = "Refund".equals(fields[0]);
        LinearLayout card = card();
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView type = text(refund ? "REFUND" : "DEPOSIT", 11,
                refund ? Color.rgb(186, 92, 48) : Color.rgb(36, 140, 101), true);
        type.setPadding(dp(8), dp(6), dp(8), dp(6));
        type.setBackground(round(refund ? Color.rgb(255, 239, 226)
                : Color.rgb(224, 245, 235), dp(10)));
        heading.addView(type);
        TextView amount = text((refund ? "− " : "+ ") + money(new BigDecimal(fields[2])),
                16, refund ? Color.rgb(186, 92, 48) : Color.rgb(36, 140, 101), true);
        amount.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        heading.addView(amount, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(heading);
        card.addView(text(fields[1], 15, INK, true));
        card.addView(text(fields[3] + "  ·  " + fields[4], 12, MUTED, false));
        card.addView(text(fields[5], 11, MUTED, false));
        addContentCard(card);
    }

    private BigDecimal paymentTotal(String type, String patient) {
        BigDecimal total = BigDecimal.ZERO;
        for (String record : moduleRecords.get("Payments")) {
            String[] fields = record.split("\\|", -1);
            if (fields.length < 3 || !type.equals(fields[0])
                    || (patient != null && !patient.equalsIgnoreCase(fields[1]))) continue;
            try {
                total = total.add(new BigDecimal(fields[2]));
            } catch (NumberFormatException ignored) {
                // Skip malformed legacy demo records so valid transactions remain usable.
            }
        }
        return total;
    }

    private String money(BigDecimal value) {
        return "₹" + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String safeField(String value, String fallback) {
        String result = value.trim().replace("|", "/").replace("\n", " ");
        return result.isEmpty() ? fallback : result;
    }

    private String safeLetterBody(String value) {
        return value.trim().replace("|", "/");
    }

    private void showLetterhead() {
        content.removeAllViews();
        TextView back = text("←  All modules", 13, TEAL, true);
        back.setOnClickListener(v -> showModules());
        content.addView(back);
        pageHeader("Letterhead", "Compose and save hospital correspondence");
        primaryButton("+  Compose letter", v -> showComposeLetterDialog());
        LinearLayout sample = letterPaper();
        sample.addView(text("To make this a formal hospital letter, add a recipient, subject, and message.",
                13, MUTED, false));
        addContentCard(sample);
        sectionHeading("Saved letters", String.valueOf(moduleRecords.get("Letterhead").size()),
                v -> showLetterhead());
        List<String> letters = new ArrayList<>(moduleRecords.get("Letterhead"));
        Collections.sort(letters, (left, right) -> {
            String[] leftFields = left.split("\\|", -1);
            String[] rightFields = right.split("\\|", -1);
            String leftDate = leftFields.length > 4 ? leftFields[4] : "";
            String rightDate = rightFields.length > 4 ? rightFields[4] : "";
            return rightDate.compareTo(leftDate);
        });
        if (letters.isEmpty()) {
            emptyState("No saved letters", "Composed letters will appear here.");
        }
        for (String record : letters) {
            String[] fields = record.split("\\|", -1);
            if (fields.length < 5) continue;
            LinearLayout card = card();
            card.setOrientation(LinearLayout.VERTICAL);
            card.addView(text(fields[0], 15, INK, true));
            card.addView(text("To: " + fields[1], 12, MUTED, false));
            card.addView(text(fields[4] + "  ·  Tap to preview", 11, TEAL, true));
            card.setOnClickListener(v -> showLetterPreview(fields));
            addContentCard(card);
        }
    }

    private LinearLayout letterPaper() {
        LinearLayout paper = new LinearLayout(this);
        paper.setOrientation(LinearLayout.VERTICAL);
        paper.setPadding(dp(18), dp(18), dp(18), dp(18));
        GradientDrawable background = round(Color.WHITE, dp(12));
        background.setStroke(dp(2), TEAL);
        paper.setBackground(background);
        paper.addView(text("✚  HOSPI-AMO", 20, NAVY, true));
        paper.addView(text("HOSPITAL MANAGEMENT SYSTEM", 10, TEAL, true));
        View rule = new View(this);
        rule.setBackgroundColor(TEAL);
        LinearLayout.LayoutParams ruleParams = new LinearLayout.LayoutParams(-1, dp(2));
        ruleParams.topMargin = dp(10);
        ruleParams.bottomMargin = dp(12);
        paper.addView(rule, ruleParams);
        return paper;
    }

    private void showComposeLetterDialog() {
        LinearLayout form = form();
        EditText title = field("Letter title");
        EditText recipient = field("Recipient name / department");
        EditText subject = field("Subject");
        EditText body = new EditText(this);
        body.setHint("Write the letter message");
        body.setTextSize(15);
        body.setGravity(Gravity.TOP | Gravity.START);
        body.setMinLines(5);
        body.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        body.setPadding(dp(2), dp(10), dp(2), dp(10));
        form.addView(title);
        form.addView(recipient);
        form.addView(subject);
        form.addView(body);
        new AlertDialog.Builder(this).setTitle("Compose hospital letter")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save letter", (dialog, which) -> {
                    String letterTitle = safeField(title.getText().toString(), "");
                    String to = safeField(recipient.getText().toString(), "");
                    String letterSubject = safeField(subject.getText().toString(), "");
                    String message = safeLetterBody(body.getText().toString());
                    if (letterTitle.isEmpty() || to.isEmpty() || letterSubject.isEmpty()
                            || message.isEmpty()) {
                        Toast.makeText(this, "Complete all letter fields before saving.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
                            .format(new Date());
                    moduleRecords.get("Letterhead").add(letterTitle + "|" + to + "|"
                            + letterSubject + "|" + message + "|" + date);
                    saveData();
                    showLetterhead();
                }).show();
    }

    private void showLetterPreview(String[] fields) {
        LinearLayout preview = letterPaper();
        preview.addView(text("Date: " + fields[4], 12, MUTED, false));
        preview.addView(text("To: " + fields[1], 14, INK, true));
        preview.addView(text("Subject: " + fields[2], 14, INK, true));
        TextView body = text(fields[3], 14, INK, false);
        body.setPadding(0, dp(16), 0, dp(20));
        preview.addView(body);
        preview.addView(text("Regards,\nHospi-amo Hospital", 13, NAVY, true));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(preview);
        new AlertDialog.Builder(this).setTitle(fields[0])
                .setView(scroll)
                .setPositiveButton("Close", null)
                .show();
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
        worklistCard(title, detail, null);
    }

    private void worklistCard(String title, String detail, Runnable action) {
        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setOrientation(LinearLayout.VERTICAL);
        card.addView(text(title, 15, INK, true));
        card.addView(text(detail, 12, MUTED, false));
        if (action != null) card.setOnClickListener(v -> action.run());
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
        GradientDrawable background = round(PALE_BLUE, dp(16));
        background.setStroke(dp(1), BORDER_BLUE);
        card.setBackground(background);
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
        button.setBackground(gradient(new int[]{BLUE, TEAL}, dp(12)));
        button.setOnClickListener(action);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(50));
        params.bottomMargin = dp(18);
        content.addView(button, params);
    }

    private void emptyState(String title, String description) {
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        GradientDrawable background = round(PALE_BLUE, dp(16));
        background.setStroke(dp(1), BORDER_BLUE);
        card.setBackground(background);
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
        GradientDrawable background = round(Color.WHITE, dp(16));
        background.setStroke(dp(1), BORDER_BLUE);
        layout.setBackground(background);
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

    private GradientDrawable gradient(int[] colors, int radius) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, colors);
        drawable.setCornerRadius(radius);
        return drawable;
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
        if (module.equals("Payments")) return "₹";
        if (module.equals("Tariff Management")) return "₹";
        if (module.equals("Letterhead")) return "✉";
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
