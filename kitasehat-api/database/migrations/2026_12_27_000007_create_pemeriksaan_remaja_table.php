<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pemeriksaan_remaja', function (Blueprint $table) {
            $table->id('id_pemeriksaan_remaja');
            $table->foreignId('id_pemeriksaan')
                ->unique()
                ->constrained('pemeriksaan', 'id_pemeriksaan')
                ->cascadeOnDelete();
            $table->decimal('lingkar_lengan', 4, 1);
            $table->decimal('lingkar_perut', 4, 1);
            $table->unsignedSmallInteger('gula_darah')->nullable(); // mg/dL
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pemeriksaan_remaja');
    }
};
