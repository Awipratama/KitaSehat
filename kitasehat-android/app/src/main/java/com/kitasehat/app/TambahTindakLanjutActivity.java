package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class TambahTindakLanjutActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_tambah_tindak_lanjut);
        judul("Tindak lanjut: " + getIntent().getStringExtra("nama"));
        tanggal(R.id.inTanggal);
        findViewById(R.id.btnSimpan).setOnClickListener(v -> {
            JsonObject o = new JsonObject();
            put(o, "deskripsi", edit(R.id.inDeskripsi));
            put(o, "tanggal", edit(R.id.inTanggal));
            send(api().post("pemeriksaan/" + getIntent().getStringExtra("id") + "/tindak-lanjut", o), v,
                    r -> { toast("Tersimpan"); finish(); });
        });
    }
}
