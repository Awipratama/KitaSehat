package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class TindakLanjutActivity extends BaseActivity {
    @Override protected void onResume() { super.onResume(); load(); }
    private void load() {
        screen("Daftar tindak lanjut");
        text("Ketuk untuk menandai selesai.");
        list("tindak-lanjut?per_page=100", t -> {
            if (t == null) { text("Tidak ada tindak lanjut."); return; }
            JsonObject p = obj(t, "pemeriksaan");
            card(str(p == null ? null : obj(p, "warga"), "nama") + "\n" + str(t, "deskripsi") + "\n"
                    + day(t, "tanggal") + " \u00b7 " + str(t, "status"), () ->
                new android.app.AlertDialog.Builder(this).setMessage("Tandai selesai?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Selesai", (x, y) -> {
                        JsonObject o = new JsonObject();
                        o.addProperty("deskripsi", str(t, "deskripsi"));
                        o.addProperty("tanggal", day(t, "tanggal"));
                        o.addProperty("status", "selesai");
                        send(api().put("tindak-lanjut/" + str(t, "id_tindak_lanjut"), o), null, r -> load());
                    }).show());
        });
    }
}
