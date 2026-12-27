package com.kitasehat.app; // sesuaikan dengan package-mu

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class HomeActivity extends AppCompatActivity {

    private boolean offlineMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Status bar menyatu dengan header
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.pk_header_top));

        // Data user (nanti isi dari SessionManager / respons login)
        TextView txtUserName = findViewById(R.id.txtUserName);
        TextView txtUserRole = findViewById(R.id.txtUserRole);
        // txtUserName.setText(session.getName());
        // txtUserRole.setText("Petugas " + session.getPeran() + " " +
        // session.getNamaPosyandu());

        findViewById(R.id.btnNotification).setOnClickListener(v -> toast("Notifikasi"));
        findViewById(R.id.cardJadwal).setOnClickListener(v -> toast("Jadwal Posyandu"));
        findViewById(R.id.btnTindakLanjut).setOnClickListener(v -> toast("Daftar Tindak Lanjut"));
        findViewById(R.id.btnModeOffline).setOnClickListener(v -> toggleOffline());

        // Menu layanan
        findViewById(R.id.menuBalita).setOnClickListener(v -> toast("Pendataan Balita"));
        findViewById(R.id.menuRemaja).setOnClickListener(v -> toast("Pendataan Remaja"));
        findViewById(R.id.menuIbuHamil).setOnClickListener(v -> toast("Pendataan Ibu Hamil"));
        findViewById(R.id.menuLansia).setOnClickListener(v -> toast("Pendataan Lansia Desa"));
        findViewById(R.id.menuMakanan).setOnClickListener(v -> toast("Informasi Makanan Gratis"));
        findViewById(R.id.menuTambahPeserta).setOnClickListener(v -> toast("Tambah Data Peserta"));

        // Bottom nav
        findViewById(R.id.navBeranda).setOnClickListener(v -> {
            /* sudah di Beranda */ });
        findViewById(R.id.navData).setOnClickListener(v -> toast("Data"));
        findViewById(R.id.navLaporan).setOnClickListener(v -> toast("Laporan"));
        findViewById(R.id.navPengaturan).setOnClickListener(v -> toast("Pengaturan"));
        findViewById(R.id.btnSearch).setOnClickListener(v -> toast("Cari"));
    }

    private void toggleOffline() {
        offlineMode = !offlineMode;
        TextView label = findViewById(R.id.txtModeOffline);
        label.setText(offlineMode ? "Offline Aktif" : "Mode Offline");
        toast(offlineMode ? "Mode offline diaktifkan" : "Mode offline dimatikan");
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}