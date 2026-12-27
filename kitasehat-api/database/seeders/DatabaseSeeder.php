<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $this->call([
            PosyanduSeeder::class,
            UserSeeder::class,
        ]);

        // Data contoh hanya untuk pengembangan lokal
        if (app()->environment('local')) {
            $this->call(ContohDataSeeder::class);
        }
    }
}
