package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class TambahKegiatanActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_tambah_kegiatan);
        tanggal(R.id.inTanggal);
        findViewById(R.id.btnSimpan).setOnClickListener(v -> {
            JsonObject o = new JsonObject();
            o.addProperty("jenis", getIntent().getStringExtra("jenis"));
            put(o, "tanggal", edit(R.id.inTanggal));
            put(o, "keterangan", edit(R.id.inKeterangan));
            send(api().post("kegiatan", o), v, r -> finish());
        });
    }
}
