<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('users', function (Blueprint $table) {
            $table->id('id_users');
            $table->string('nama');
            $table->string('email')->unique();
            $table->string('password');
            $table->enum('peran', ['admin', 'petugas_puskesmas', 'kader']);
            // Nullable: admin & petugas_puskesmas tidak terikat satu posyandu.
            // restrictOnDelete (bukan nullOnDelete): kalau posyandu dihapus, kader
            // tidak boleh diam-diam menjadi akun tanpa batas posyandu.
            $table->foreignId('id_posyandu')
                ->nullable()
                ->constrained('posyandu', 'id_posyandu')
                ->restrictOnDelete();
            $table->boolean('aktif')->default(true);
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('users');
    }
};
