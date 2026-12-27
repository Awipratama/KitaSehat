package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class WargaActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_warga);
        if (getIntent().hasExtra("id_kegiatan")) judul("Pilih warga");
        klik(R.id.btnCari, this::load);
        klik(R.id.btnTambah, () -> startActivity(new Intent(this, TambahWargaActivity.class)));
    }

    @Override protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        String keg = getIntent().getStringExtra("id_kegiatan"), jenis = getIntent().getStringExtra("jenis");
        LinearLayout daftar = findViewById(R.id.daftar);
        list("warga?per_page=100&search=" + android.net.Uri.encode(val(edit(R.id.inCari))), daftar, w -> {
            if ("ibu_hamil".equals(jenis) && !"perempuan".equals(str(w, "kelamin"))) return;
            card(daftar, str(w, "nama"), "NIK " + str(w, "nik") + " \u00b7 lahir " + day(w, "tgl_lahir"), keg == null ? null :
                () -> startActivity(new Intent(this, PemeriksaanActivity.class).putExtra("jenis", jenis)
                        .putExtra("id_kegiatan", keg).putExtra("id_warga", str(w, "id_warga")).putExtra("nama", str(w, "nama"))));
        });
    }
}
