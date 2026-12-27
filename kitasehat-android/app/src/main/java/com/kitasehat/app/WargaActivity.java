package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class WargaActivity extends BaseActivity {
    @Override protected void onResume() { super.onResume(); load(); }
    private String q = "";
    private void load() {
        String keg = getIntent().getStringExtra("id_kegiatan"), jenis = getIntent().getStringExtra("jenis");
        screen(keg == null ? "Data Warga" : "Pilih warga");
        EditText cari = input("Cari nama atau NIK", 1);
        cari.setText(q);
        button("Cari", () -> { q = val(cari); load(); });
        button("+ Tambah warga", () -> startActivity(new Intent(this, TambahWargaActivity.class)));
        list("warga?per_page=100&search=" + android.net.Uri.encode(q), w -> {
            if (w == null) { text("Warga tidak ditemukan."); return; }
            if ("ibu_hamil".equals(jenis) && !"perempuan".equals(str(w, "kelamin"))) return;
            card(str(w, "nama") + "\nNIK " + str(w, "nik") + " \u00b7 lahir " + day(w, "tgl_lahir"), keg == null ? null :
                () -> startActivity(new Intent(this, PemeriksaanActivity.class).putExtra("jenis", jenis)
                        .putExtra("id_kegiatan", keg).putExtra("id_warga", str(w, "id_warga")).putExtra("nama", str(w, "nama"))));
        });
    }
}
