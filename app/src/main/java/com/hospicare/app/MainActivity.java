package com.hospicare.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int INK = Color.rgb(25, 48, 56);
    private static final int MUTED = Color.rgb(117, 137, 141);
    private static final int TEAL = Color.rgb(19, 125, 112);
    private static final int PALE = Color.rgb(245, 248, 246);
    private static final int MINT = Color.rgb(226, 242, 235);
    private static final String PREFS = "carepoint_data";

    private LinearLayout root;
    private LinearLayout content;
    private String currentPage = "Dashboard";
    private final List<String> patients = new ArrayList<>();
    private final List<String> appointments = new ArrayList<>();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(20, 61, 59));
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
    }

    private ArrayList<String> defaultPatients() {
        return new ArrayList<>(Arrays.asList(
                "Maya Johnson|General checkup|Today, 9:30 AM",
                "Noah Williams|Cardiology|Today, 10:15 AM",
                "Ava Patel|Pediatrics|Today, 11:00 AM"));
    }

    private ArrayList<String> defaultAppointments() {
        return new ArrayList<>(Arrays.asList(
                "09:30 AM|Maya Johnson|Dr. Sarah Chen|General checkup",
                "10:15 AM|Noah Williams|Dr. James Wilson|Cardiology",
                "11:00 AM|Ava Patel|Dr. Priya Shah|Pediatrics"));
    }

    private void saveData() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putStringSet("patients", new java.util.HashSet<>(patients))
                .putStringSet("appointments", new java.util.HashSet<>(appointments))
                .apply();
    }

    private void render() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(PALE);
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(20), dp(12), dp(20), dp(12));
        top.setBackgroundColor(PALE);
        TextView mark = text("✚", 17, Color.WHITE, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(TEAL, dp(13)));
        top.addView(mark, new LinearLayout.LayoutParams(dp(38), dp(38)));
        TextView brand = text("carepoint", 19, INK, true);
        brand.setPadding(dp(10), 0, 0, 0);
        top.addView(brand, new LinearLayout.LayoutParams(0, dp(44), 1));
        TextView notification = text("•••", 15, INK, true);
        notification.setGravity(Gravity.CENTER);
        notification.setBackground(circle(Color.WHITE));
        top.addView(notification, new LinearLayout.LayoutParams(dp(42), dp(42)));
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(12), dp(18), dp(20));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        if ("Dashboard".equals(currentPage)) showDashboard();
        else if ("Patients".equals(currentPage)) showPatients();
        else if ("Appointments".equals(currentPage)) showAppointments();
        else showRecords();

        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(Color.WHITE);
        nav.setElevation(dp(10));
        nav.setPadding(dp(8), dp(7), dp(8), dp(7));
        String[] pages = {"Dashboard", "Patients", "Appointments", "Records"};
        String[] icons = {"⌂", "♙", "▦", "▤"};
        for (int i = 0; i < pages.length; i++) {
            final String page = pages[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            boolean selected = page.equals(currentPage);
            TextView icon = text(icons[i], 18, selected ? TEAL : MUTED, true);
            TextView label = text(page, 10, selected ? TEAL : MUTED, true);
            item.addView(icon);
            item.addView(label);
            item.setPadding(0, dp(7), 0, dp(7));
            if (selected) item.setBackground(round(MINT, dp(14)));
            item.setOnClickListener(v -> {
                currentPage = page;
                render();
            });
            nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(nav);
    }

    private void showDashboard() {
        dashboardHero();
        addText("Today at a glance", 18, INK, true, 0, 12);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.addView(statCard("Patients", String.valueOf(patients.size()), "In your care", TEAL),
                new LinearLayout.LayoutParams(0, dp(118), 1));
        View gap = new View(this);
        stats.addView(gap, new LinearLayout.LayoutParams(dp(12), 1));
        stats.addView(statCard("Appointments", String.valueOf(appointments.size()), "Scheduled today", Color.rgb(107, 103, 176)),
                new LinearLayout.LayoutParams(0, dp(118), 1));
        addContentCard(stats);

        LinearLayout secondStats = new LinearLayout(this);
        secondStats.setOrientation(LinearLayout.HORIZONTAL);
        secondStats.setPadding(0, 0, 0, dp(22));
        secondStats.addView(statCard("Available beds", "18", "6 currently occupied", Color.rgb(44, 144, 105)),
                new LinearLayout.LayoutParams(0, dp(118), 1));
        View gap2 = new View(this);
        secondStats.addView(gap2, new LinearLayout.LayoutParams(dp(12), 1));
        secondStats.addView(statCard("Care team", "12", "Across 4 units", Color.rgb(211, 142, 59)),
                new LinearLayout.LayoutParams(0, dp(118), 1));
        addContentCard(secondStats);

        sectionHeading("Upcoming visits", "View schedule", v -> {
            currentPage = "Appointments";
            render();
        });
        for (int i = 0; i < Math.min(3, appointments.size()); i++) appointmentCard(appointments.get(i));

        sectionHeading("Recently seen", "All patients", v -> {
            currentPage = "Patients";
            render();
        });
        for (int i = 0; i < Math.min(3, patients.size()); i++) patientCard(patients.get(i));
    }

    private void dashboardHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(20), dp(20), dp(20), dp(18));
        hero.setBackground(round(Color.rgb(24, 66, 62), dp(22)));

        addTo(hero, text("YOUR HOSPITAL AT A GLANCE", 10,
                Color.rgb(183, 221, 207), true));

        TextView title = text("Good morning,\nDr. Amol", 25, Color.WHITE, true);
        title.setPadding(0, dp(10), 0, dp(5));
        addTo(hero, title);
        addTo(hero, text("Your team is ready for today’s care.", 13,
                Color.rgb(215, 233, 225), false));

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(0, dp(18), 0, 0);
        Button action = new Button(this);
        action.setText("＋  New appointment");
        action.setTextColor(Color.rgb(23, 67, 61));
        action.setAllCaps(false);
        action.setTextSize(13);
        action.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        action.setMinHeight(dp(42));
        action.setPadding(dp(12), 0, dp(12), 0);
        action.setBackground(round(Color.rgb(221, 244, 231), dp(12)));
        action.setOnClickListener(v -> showAddAppointmentDialog());
        actions.addView(action, new LinearLayout.LayoutParams(-2, dp(42)));
        TextView availability = text("●  All units open", 11, Color.WHITE, true);
        availability.setPadding(dp(12), 0, 0, 0);
        actions.addView(availability);
        addTo(hero, actions);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(22);
        content.addView(hero, params);
    }

    private void showPatients() {
        pageHeader("Patients", "Your patient directory");
        primaryButton("+   Register patient", v -> showAddPatientDialog());
        addText(patients.size() + " patients", 14, MUTED, true, 0, 10);
        for (String patient : patients) patientCard(patient);
        if (patients.isEmpty()) emptyState("No patients yet", "Add a patient to get started.");
    }

    private void showAppointments() {
        pageHeader("Appointments", "Manage your daily schedule");
        primaryButton("+   Book appointment", v -> showAddAppointmentDialog());
        addText(appointments.size() + " scheduled today", 14, MUTED, true, 0, 10);
        for (String appointment : appointments) appointmentCard(appointment);
        if (appointments.isEmpty()) emptyState("No appointments", "New bookings will appear here.");
    }

    private void showRecords() {
        pageHeader("Hospital overview", "A quick view of your operations");
        addText("Departments & capacity", 17, INK, true, 0, 10);
        infoCard("▦", "Inpatient beds", "18 available · 6 occupied");
        infoCard("✚", "Departments", "Emergency, Cardiology, Pediatrics, General");
        infoCard("♙", "Care team on duty", "12 clinicians and care staff");
        addText("CarePoint stores this demo data on this device only.", 13, MUTED, false, 0, 18);
    }

    private void pageHeader(String title, String subtitle) {
        addText(title, 24, INK, true, 0, 4);
        addText(subtitle, 14, MUTED, false, 0, 18);
    }

    private void sectionHeading(String title, String action, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = text(title, 17, INK, true);
        row.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        TextView link = text(action, 13, TEAL, true);
        link.setOnClickListener(listener);
        row.addView(link);
        row.setPadding(0, dp(2), 0, dp(11));
        content.addView(row);
    }

    private View statCard(String title, String number, String caption, int accent) {
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(13), dp(12), dp(11));
        addTo(card, text(title, 11, MUTED, true));
        TextView value = text(number, 26, INK, true);
        value.setPadding(0, dp(4), 0, 0);
        card.addView(value);
        addTo(card, text(caption, 10, MUTED, false));
        View accentBar = new View(this);
        accentBar.setBackground(round(accent, dp(3)));
        LinearLayout.LayoutParams accentParams = new LinearLayout.LayoutParams(dp(30), dp(4));
        accentParams.topMargin = dp(9);
        card.addView(accentBar, accentParams);
        return card;
    }

    private void patientCard(String record) {
        String[] fields = record.split("\\|", -1);
        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_VERTICAL);
        TextView avatar = text(initials(fields[0]), 14, TEAL, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(circle(Color.rgb(225, 243, 242)));
        card.addView(avatar, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(12), 0, 0, 0);
        addTo(details, text(fields[0], 15, INK, true));
        addTo(details, text(fields.length > 1 ? fields[1] : "Patient", 12, MUTED, false));
        card.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(text(fields.length > 2 ? fields[2] : "New", 11, TEAL, true));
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
        addTo(details, text(fields.length > 1 ? fields[1] : "Patient", 15, INK, true));
        addTo(details, text(fields.length > 2 ? fields[2] : "Care team", 12, MUTED, false));
        card.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(text(fields.length > 3 ? fields[3] : "Visit", 11, MUTED, false));
        addContentCard(card);
    }

    private void infoCard(String icon, String title, String detail) {
        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_VERTICAL);
        addTo(card, text(icon, 22, TEAL, true));
        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setPadding(dp(12), 0, 0, 0);
        addTo(copy, text(title, 15, INK, true));
        addTo(copy, text(detail, 12, MUTED, false));
        card.addView(copy);
        addContentCard(card);
    }

    private void emptyState(String title, String description) {
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(18), dp(28), dp(18), dp(28));
        addTo(card, text(title, 16, INK, true));
        addTo(card, text(description, 13, MUTED, false));
        addContentCard(card);
    }

    private void showAddPatientDialog() {
        LinearLayout form = form();
        EditText name = field("Patient full name");
        EditText department = field("Department or visit reason");
        EditText time = field("Visit date and time");
        form.addView(name);
        form.addView(department);
        form.addView(time);
        new AlertDialog.Builder(this).setTitle("Add patient")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    if (name.getText().toString().trim().isEmpty()) {
                        Toast.makeText(this, "Enter the patient’s name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String visit = time.getText().toString().trim();
                    patients.add(name.getText().toString().trim() + "|"
                            + valueOrDefault(department.getText().toString(), "General") + "|"
                            + valueOrDefault(visit, "New patient"));
                    saveData();
                    render();
                }).show();
    }

    private void showAddAppointmentDialog() {
        LinearLayout form = form();
        EditText patient = field("Patient name");
        EditText clinician = field("Doctor or clinician");
        EditText time = field("Time (e.g. 2:30 PM)");
        EditText reason = field("Department or visit reason");
        form.addView(patient);
        form.addView(clinician);
        form.addView(time);
        form.addView(reason);
        new AlertDialog.Builder(this).setTitle("New appointment")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    if (patient.getText().toString().trim().isEmpty()) {
                        Toast.makeText(this, "Enter the patient’s name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    appointments.add(valueOrDefault(time.getText().toString(), "Time TBD") + "|"
                            + patient.getText().toString().trim() + "|"
                            + valueOrDefault(clinician.getText().toString(), "Care team") + "|"
                            + valueOrDefault(reason.getText().toString(), "General visit"));
                    saveData();
                    render();
                }).show();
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

    private void primaryButton(String label, View.OnClickListener action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackground(round(Color.rgb(24, 66, 62), dp(14)));
        button.setOnClickListener(action);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(50));
        params.bottomMargin = dp(18);
        content.addView(button, params);
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(dp(14), dp(12), dp(14), dp(12));
        layout.setBackground(round(Color.WHITE, dp(18)));
        layout.setElevation(dp(1));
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

    private void addTo(LinearLayout parent, View child) {
        parent.addView(child);
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private GradientDrawable circle(int color) {
        GradientDrawable shape = round(color, dp(50));
        return shape;
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private String valueOrDefault(String value, String fallback) {
        String result = value.trim();
        return result.isEmpty() ? fallback : result;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
