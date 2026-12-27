<?php

namespace Database\Seeders;

use App\Models\Posyandu;
use App\Models\User;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;

class UserSeeder extends Seeder
{
    public function run(): void
    {
        $p1 = Posyandu::where('nama', 'Posyandu Br. Badung Lukluk')->firstOrFail();
        $p2 = Posyandu::where('nama', 'Posyandu Br. Tengah Lukluk')->firstOrFail();

        $akun = [
            ['nama' => 'Admin KitaSehat', 'email' => 'admin@kitasehat.test', 'peran' => 'admin', 'id_posyandu' => null],
            ['nama' => 'Petugas Puskesmas', 'email' => 'puskesmas@kitasehat.test', 'peran' => 'petugas_puskesmas', 'id_posyandu' => null],
            ['nama' => 'Ni Putu Sarah Putri', 'email' => 'kader1@kitasehat.test', 'peran' => 'kader', 'id_posyandu' => $p1->id_posyandu],
            ['nama' => 'Ni Kadek Suci Asih', 'email' => 'kader2@kitasehat.test', 'peran' => 'kader', 'id_posyandu' => $p2->id_posyandu],
        ];

        foreach ($akun as $a) {
            // KATA SANDI SEMENTARA UNTUK PENGEMBANGAN. Ganti sebelum dipakai di luar komputermu.
            User::updateOrCreate(
                ['email' => $a['email']],
                $a + ['password' => Hash::make('password'), 'aktif' => true]
            );
        }
    }
}
