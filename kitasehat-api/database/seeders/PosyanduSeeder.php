<?php

namespace Database\Seeders;

use App\Models\Posyandu;
use Illuminate\Database\Seeder;

class PosyanduSeeder extends Seeder
{
    public function run(): void
    {
        Posyandu::firstOrCreate(
            ['nama' => 'Posyandu Br. Badung Lukluk'],
            ['desa' => 'Badung Lukluk', 'alamat' => null]
        );

        // Posyandu kedua untuk menguji pembatasan akses antar-posyandu
        Posyandu::firstOrCreate(
            ['nama' => 'Posyandu Br. Contoh'],
            ['desa' => 'Desa Contoh', 'alamat' => null]
        );
    }
}
