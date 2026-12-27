package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class TambahWargaActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        screen("Tambah warga");
        EditText nama = input("Nama lengkap", 1), nik = input("NIK 16 digit (opsional)", 2),
                tgl = date("Tanggal lahir"), alamat = input("Alamat (opsional)", 1);
        RadioGroup g = new RadioGroup(this);
        RadioButton l = new RadioButton(this), p = new RadioButton(this);
        l.setText("Laki-laki"); l.setId(1); p.setText("Perempuan"); p.setId(2);
        g.addView(l); g.addView(p); box.addView(g);
        Button[] b = new Button[1];
        b[0] = button("Simpan", () -> {
            JsonObject o = new JsonObject();
            put(o, "nama", nama); put(o, "nik", nik); put(o, "tgl_lahir", tgl); put(o, "alamat", alamat);
            if (g.getCheckedRadioButtonId() > 0)
                o.addProperty("kelamin", g.getCheckedRadioButtonId() == 1 ? "laki_laki" : "perempuan");
            send(api().post("warga", o), b[0], r -> { toast("Warga disimpan"); finish(); });
        });
    }
}
