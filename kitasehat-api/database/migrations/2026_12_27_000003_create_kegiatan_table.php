<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('kegiatan', function (Blueprint $table) {
            $table->id('id_kegiatan');
            $table->foreignId('id_posyandu')
                ->constrained('posyandu', 'id_posyandu')
                ->restrictOnDelete();
            $table->date('tanggal');
            $table->enum('jenis', ['balita', 'remaja', 'ibu_hamil', 'lansia']);
            $table->string('keterangan')->nullable();
            $table->timestamps();

            $table->index(['id_posyandu', 'tanggal']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('kegiatan');
    }
};
