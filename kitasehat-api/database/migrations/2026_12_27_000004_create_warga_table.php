<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('warga', function (Blueprint $table) {
            $table->id('id_warga');
            $table->foreignId('id_posyandu')
                ->constrained('posyandu', 'id_posyandu')
                ->restrictOnDelete();
            // String(16): NIK 16 digit tidak muat di INT. Nullable karena balita
            // sering belum punya NIK; tetap unik jika terisi.
            $table->string('nik', 16)->nullable()->unique();
            $table->string('nama');
            $table->date('tgl_lahir');
            $table->enum('kelamin', ['laki_laki', 'perempuan']);
            $table->string('alamat')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('warga');
    }
};
