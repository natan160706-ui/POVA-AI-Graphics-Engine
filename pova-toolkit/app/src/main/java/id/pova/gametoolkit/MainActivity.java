package id.pova.gametoolkit;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final int PICK_FILE = 10;
    private static final int SAVE_REPORT = 11;
    private LinearLayout root;
    private SharedPreferences prefs;
    private final int bg = Color.rgb(10, 17, 30);
    private final int panel = Color.rgb(23, 35, 54);
    private final int accent = Color.rgb(36, 190, 235);
    private final String[] checks = {
        "Game dapat dibuka tanpa crash",
        "Menu utama berjalan normal",
        "Kontrol sentuh merespons",
        "Audio dan efek suara normal",
        "Grafik tidak berkedip atau rusak",
        "Tidak ada panas atau lag berlebihan",
        "File mod / aset terbaca dengan benar"
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("pova_toolkit", MODE_PRIVATE);
        showHome();
    }

    private void base(String title, String subtitle) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 26, 22, 22);
        root.setBackgroundColor(bg);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
        TextView brand = text("POVA  /  GAMING STUDIO", 13, accent, true);
        root.addView(brand);
        TextView heading = text(title, 27, Color.WHITE, true);
        heading.setPadding(0, 12, 0, 4);
        root.addView(heading);
        TextView sub = text(subtitle, 14, Color.LTGRAY, false);
        root.addView(sub);
        space(18);
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private void space(int h) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, h));
    }

    private void card(String title, String desc, Runnable action) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16, 15, 16, 15);
        box.setBackgroundColor(panel);
        TextView a = text(title, 18, Color.WHITE, true);
        TextView b = text(desc, 13, Color.LTGRAY, false);
        b.setPadding(0, 7, 0, 0);
        box.addView(a); box.addView(b);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = 12;
        root.addView(box, lp);
        box.setOnClickListener(v -> action.run());
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        root.addView(b, new LinearLayout.LayoutParams(-1, -2));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void showHome() {
        base("Game Toolkit", "Toolkit Android ringan untuk gamer, modder, dan penguji game.");
        card("🎮  Game Tester", "Checklist pengujian game dan ekspor laporan bug.", this::showTester);
        card("📁  File & Mod Helper", "Pilih file ZIP, JSON, TXT, atau aset game melalui pemilih file Android.", this::pickFile);
        card("⚡  Performance Guide", "Panduan pengaturan aman untuk membantu game berjalan lebih stabil.", this::showGuide);
        card("📝  Mod Notes", "Simpan catatan mod, versi game, dan konfigurasi.", this::showNotes);
        TextView note = text("Versi 1.0 • Tidak membutuhkan root. Tidak mengubah file game secara otomatis.", 12, Color.GRAY, false);
        note.setPadding(2, 14, 2, 0);
        root.addView(note);
    }

    private void showTester() {
        base("Game Tester", "Tandai pemeriksaan yang sudah kamu lakukan. Hasilnya bisa diekspor menjadi laporan.");
        final android.widget.CheckBox[] boxes = new android.widget.CheckBox[checks.length];
        for (int i = 0; i < checks.length; i++) {
            boxes[i] = new android.widget.CheckBox(this);
            boxes[i].setText(checks[i]);
            boxes[i].setTextColor(Color.WHITE);
            boxes[i].setButtonTintList(android.content.res.ColorStateList.valueOf(accent));
            root.addView(boxes[i]);
        }
        EditText game = edit("Nama game dan versi");
        EditText device = edit("Tipe HP / Android");
        EditText issue = edit("Catatan bug (jika ada)");
        button("Ekspor laporan pengujian", () -> {
            StringBuilder report = new StringBuilder("POVA GAME TEST REPORT\n\nGame: ")
                .append(game.getText()).append("\nPerangkat: ").append(device.getText()).append("\n\nChecklist:\n");
            for (int i=0;i<checks.length;i++) report.append(boxes[i].isChecked() ? "[x] " : "[ ] ").append(checks[i]).append("\n");
            report.append("\nCatatan bug:\n").append(issue.getText()).append("\n");
            prefs.edit().putString("last_report", report.toString()).apply();
            Intent in = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            in.addCategory(Intent.CATEGORY_OPENABLE);
            in.setType("text/plain");
            in.putExtra(Intent.EXTRA_TITLE, "pova-game-test-report.txt");
            startActivityForResult(in, SAVE_REPORT);
        });
        button("Kembali", this::showHome);
    }

    private EditText edit(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint); e.setTextColor(Color.WHITE); e.setHintTextColor(Color.GRAY);
        e.setSingleLine(false);
        root.addView(e, new LinearLayout.LayoutParams(-1, -2));
        return e;
    }

    private void pickFile() {
        Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        in.addCategory(Intent.CATEGORY_OPENABLE);
        in.setType("*/*");
        startActivityForResult(in, PICK_FILE);
    }

    private void showGuide() {
        base("Performance Guide", "Pengaturan aman yang bisa dicoba tanpa root atau aplikasi tambahan.");
        card("1. Sebelum bermain", "Tutup aplikasi berat yang tidak digunakan dan sisakan ruang penyimpanan yang cukup.", () -> {});
        card("2. Pengaturan grafis", "Mulai dari preset medium. Turunkan shadow dan efek berat jika frame sering turun.", () -> {});
        card("3. Jaga suhu", "Hindari bermain sambil mengisi daya bila HP cepat panas. Lepas casing tebal jika perlu.", () -> {});
        card("4. Hindari klaim palsu", "Aplikasi ini tidak bisa menambahkan GPU, membuka FPS yang dikunci game, atau menjalankan DLSS sungguhan.", () -> {});
        button("Kembali", this::showHome);
    }

    private void showNotes() {
        base("Mod Notes", "Catatan tersimpan secara lokal di HP ini.");
        EditText note = edit("Contoh: Nama mod, versi game, sumber file, masalah, dan solusi...");
        note.setText(prefs.getString("notes", ""));
        button("Simpan catatan", () -> {
            prefs.edit().putString("notes", note.getText().toString()).apply();
            Toast.makeText(this, "Catatan tersimpan di perangkat.", Toast.LENGTH_SHORT).show();
        });
        button("Kembali", this::showHome);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (requestCode == SAVE_REPORT) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                String report = prefs.getString("last_report", "Laporan kosong");
                out.write(report.getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, "Laporan berhasil disimpan.", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Gagal menyimpan laporan: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == PICK_FILE) {
            String name = uri.getLastPathSegment();
            Toast.makeText(this, "File dipilih. Lokasi: " + name, Toast.LENGTH_LONG).show();
        }
    }
}
