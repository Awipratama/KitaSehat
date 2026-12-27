<?php

namespace Database\Seeders;

use App\Models\Kegiatan;
use App\Models\Posyandu;
use App\Models\Warga;
use Carbon\CarbonInterface;
use Illuminate\Database\Seeder;

class ContohDataSeeder extends Seeder
{
    public function run(): void
    {
        $p1 = Posyandu::where('nama', 'Posyandu Br. Badung Lukluk')->firstOrFail();
        $p2 = Posyandu::where('nama', 'Posyandu Br. Tengah Lukluk')->firstOrFail();

        $sabtu = now()->next(CarbonInterface::SATURDAY);

        Kegiatan::firstOrCreate(
            ['id_posyandu' => $p1->id_posyandu, 'tanggal' => $sabtu->toDateString(), 'jenis' => 'balita'],
            ['keterangan' => 'Posyandu Balita bulanan']
        );
        Kegiatan::firstOrCreate(
            ['id_posyandu' => $p1->id_posyandu, 'tanggal' => $sabtu->copy()->addWeeks(2)->toDateString(), 'jenis' => 'lansia'],
            ['keterangan' => 'Posyandu Lansia']
        );

        $warga = [
            // NIK di bawah ini fiktif
            ['id_posyandu' => $p1->id_posyandu, 'nik' => null, 'nama' => 'Ni Kadek Ayu Lestari', 'tgl_lahir' => now()->subMonths(18)->toDateString(), 'kelamin' => 'perempuan'],
            ['id_posyandu' => $p1->id_posyandu, 'nik' => '9999000000000002', 'nama' => 'Ni Made Sri Wahyuni', 'tgl_lahir' => '1995-04-12', 'kelamin' => 'perempuan'],
            ['id_posyandu' => $p1->id_posyandu, 'nik' => '9999000000000003', 'nama' => 'I Wayan Darta', 'tgl_lahir' => '1958-09-03', 'kelamin' => 'laki_laki'],
            ['id_posyandu' => $p2->id_posyandu, 'nik' => '9999000000000004', 'nama' => 'Made Abiezer Purnama', 'tgl_lahir' => '1990-01-01', 'kelamin' => 'laki_laki'],
        ];

        foreach ($warga as $w) {
            Warga::firstOrCreate(
                ['id_posyandu' => $w['id_posyandu'], 'nama' => $w['nama']],
                $w
            );
        }
    }
}
