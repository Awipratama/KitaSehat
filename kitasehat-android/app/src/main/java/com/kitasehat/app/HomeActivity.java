package com.kitasehat.app;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;
import androidx.core.content.ContextCompat;
public class HomeActivity extends BaseActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Status bar menyatu dengan header
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.pk_header_top));

        for (int id : new int[]{R.id.btnNotification, R.id.btnModeOffline, R.id.menuMakanan})
            findViewById(id).setVisibility(android.view.View.INVISIBLE);
        on(R.id.cardJadwal, TindakLanjutActivity.class, null);
        findViewById(R.id.cardJadwal).setOnClickListener(null);
        on(R.id.btnTindakLanjut, TindakLanjutActivity.class, null);
        on(R.id.menuBalita, KegiatanActivity.class, "balita");
        on(R.id.menuRemaja, KegiatanActivity.class, "remaja");
        on(R.id.menuIbuHamil, KegiatanActivity.class, "ibu_hamil");
        on(R.id.menuLansia, KegiatanActivity.class, "lansia");
        on(R.id.menuTambahPeserta, TambahWargaActivity.class, null);
        on(R.id.navData, RiwayatActivity.class, null);
        on(R.id.navLaporan, TindakLanjutActivity.class, null);
        on(R.id.btnSearch, WargaActivity.class, null);
        findViewById(R.id.navPengaturan).setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
                .setMessage("Keluar dari akun?").setNegativeButton("Batal", null)
                .setPositiveButton("Keluar", (d, w) -> send(api().post("logout", new JsonObject()), null, r -> logout())).show());
    }

    private void on(int id, Class<?> c, String jenis) {
        findViewById(id).setOnClickListener(v -> startActivity(new Intent(this, c).putExtra("jenis", jenis)));
    }

    @Override protected void onResume() {
        super.onResume();
        send(api().get("me"), null, r -> {
            JsonObject u = obj(r, "data"), p = obj(u, "posyandu");
            ((TextView) findViewById(R.id.txtUserName)).setText(str(u, "nama"));
            ((TextView) findViewById(R.id.txtUserRole)).setText(str(u, "peran").replace('_', ' ') + (p == null ? "" : " \u00b7 " + str(p, "nama")));
        });
        send(api().get("kegiatan/berikutnya"), null, r -> {
            JsonObject k = obj(r, "data");
            ((TextView) findViewById(R.id.txtJadwalTanggal)).setText(k == null ? "Belum ada jadwal" : day(k, "tanggal"));
            ((TextView) findViewById(R.id.txtJadwalJenis)).setText(k == null ? "" : "Posyandu " + str(k, "jenis").replace('_', ' '));
        });
    }
}
