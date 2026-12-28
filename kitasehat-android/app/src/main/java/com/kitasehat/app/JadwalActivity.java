package com.kitasehat.app;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

public class JadwalActivity extends BaseActivity {
    private static final Locale ID = new Locale("id", "ID");
    private static final String[] NAMA = {"Bayi", "Ibu Hamil", "Remaja", "Lansia"};
    private static final String[] WARNA = {"#EF8A80", "#5B9BEF", "#9575CD", "#E8A055"};
    private static final int[][] JADWAL = {{2026, 11, 7, 0}, {2026, 11, 8, 2}, {2026, 11, 14, 1}, {2026, 11, 15, 3}};

    private final Calendar bulan = new GregorianCalendar(2026, Calendar.NOVEMBER, 1);
    private View terpilih;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_jadwal);
        klik(R.id.btnKembali, this::finish);
        klik(R.id.btnPrev, () -> geser(-1));
        klik(R.id.btnNext, () -> geser(1));
        tampilkan();
    }

    private void geser(int n) {
        bulan.add(Calendar.MONTH, n);
        tampilkan();
    }

    private int cari(Calendar c) {
        for (int[] j : JADWAL)
            if (j[0] == c.get(Calendar.YEAR) && j[1] == c.get(Calendar.MONTH) + 1 && j[2] == c.get(Calendar.DAY_OF_MONTH)) return j[3];
        return -1;
    }

    private void tampilkan() {
        ((TextView) findViewById(R.id.txtBulan)).setText(new SimpleDateFormat("MMMM yyyy", ID).format(bulan.getTime()));
        ((TextView) findViewById(R.id.txtInfo)).setText("Pilih tanggal pada kalender untuk melihat jadwal dan informasi kegiatan.");
        LinearLayout kalender = findViewById(R.id.kalender);
        kalender.removeAllViews();
        terpilih = null;

        Calendar c = (Calendar) bulan.clone();
        c.add(Calendar.DAY_OF_MONTH, 1 - c.get(Calendar.DAY_OF_WEEK)); // mundur ke hari Minggu
        int[] jumlah = new int[4];
        LinearLayout baris = null;
        for (int i = 0; i < 42; i++) {
            if (i % 7 == 0) {
                baris = new LinearLayout(this);
                kalender.addView(baris);
            }
            View sel = getLayoutInflater().inflate(R.layout.item_hari, baris, false);
            TextView tgl = sel.findViewById(R.id.txtTgl);
            View dot = sel.findViewById(R.id.dot);
            tgl.setText(String.valueOf(c.get(Calendar.DAY_OF_MONTH)));
            boolean bulanIni = c.get(Calendar.MONTH) == bulan.get(Calendar.MONTH);
            int jenis = bulanIni ? cari(c) : -1;
            if (!bulanIni) tgl.setAlpha(0.4f);
            if (jenis < 0) dot.setVisibility(View.INVISIBLE);
            else {
                jumlah[jenis]++;
                dot.getBackground().mutate().setTint(Color.parseColor(WARNA[jenis]));
            }
            if (bulanIni) {
                String hari = new SimpleDateFormat("EEEE, d MMMM yyyy", ID).format(c.getTime());
                sel.setOnClickListener(v -> pilih(v, hari, jenis));
            }
            baris.addView(sel);
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        int[] chip = {R.id.sumBayi, R.id.sumBumil, R.id.sumRemaja, R.id.sumLansia};
        for (int i = 0; i < 4; i++)
            ((TextView) findViewById(chip[i])).setText("Posyandu " + NAMA[i] + "\n" + jumlah[i] + "x");
    }

    private void pilih(View v, String hari, int jenis) {
        if (terpilih != null) terpilih.setBackground(null);
        terpilih = v;
        v.setBackgroundResource(R.drawable.bg_jadwal_chip);
        v.getBackground().mutate().setTint(Color.parseColor("#F8D7DC"));
        ((TextView) findViewById(R.id.txtInfo)).setText(hari + "\n"
                + (jenis < 0 ? "Tidak ada jadwal posyandu." : "Posyandu " + NAMA[jenis]));
    }
}
