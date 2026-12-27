package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class RiwayatActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_riwayat);
        android.view.ViewGroup chips = findViewById(R.id.chips);
        for (int n = 0; n < chips.getChildCount(); n++)
            chips.getChildAt(n).setOnClickListener(v -> load((String) v.getTag()));
        load("");
    }

    private void load(String kategori) {
        android.view.ViewGroup chips = findViewById(R.id.chips);
        for (int n = 0; n < chips.getChildCount(); n++) {
            android.view.View c = chips.getChildAt(n);
            c.setAlpha(kategori.equals(c.getTag()) ? 1f : 0.5f);
        }
        LinearLayout daftar = findViewById(R.id.daftar);
        list("pemeriksaan?per_page=100&kategori=" + kategori, daftar, p -> {
            String nama = str(obj(p, "warga"), "nama");
            card(daftar, nama, str(p, "kategori").replace('_', ' ') + " \u00b7 " + day(obj(p, "kegiatan"), "tanggal")
                    + "\nBB " + str(p, "berat_badan") + " kg \u00b7 TB " + str(p, "tinggi_badan") + " cm\nKetuk untuk tindak lanjut",
                () -> startActivity(new Intent(this, TambahTindakLanjutActivity.class)
                        .putExtra("id", str(p, "id_pemeriksaan")).putExtra("nama", nama)));
        });
    }
}
