package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class KegiatanActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_kegiatan);
        String jenis = getIntent().getStringExtra("jenis");
        judul("Kegiatan " + jenis.replace('_', ' '));
        klik(R.id.btnBaru, () -> startActivity(new Intent(this, TambahKegiatanActivity.class).putExtra("jenis", jenis)));
    }

    @Override protected void onResume() {
        super.onResume();
        String jenis = getIntent().getStringExtra("jenis");
        LinearLayout daftar = findViewById(R.id.daftar);
        list("kegiatan?per_page=100&jenis=" + jenis, daftar, k ->
            card(daftar, day(k, "tanggal"), str(k, "keterangan") + "\nDiperiksa: " + str(k, "pemeriksaan_count"),
                () -> startActivity(new Intent(this, WargaActivity.class)
                        .putExtra("jenis", jenis).putExtra("id_kegiatan", str(k, "id_kegiatan")))));
    }
}
