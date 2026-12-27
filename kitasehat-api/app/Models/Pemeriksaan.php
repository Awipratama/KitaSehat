<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\Relations\HasOne;

class Pemeriksaan extends Model
{
    protected $table = 'pemeriksaan';
    protected $primaryKey = 'id_pemeriksaan';

    protected $fillable = [
        'id_kegiatan', 'id_warga', 'id_users', 'kategori',
        'berat_badan', 'tinggi_badan', 'catatan',
    ];

    protected $casts = [
        'berat_badan'  => 'float',
        'tinggi_badan' => 'float',
    ];

    public function kegiatan(): BelongsTo
    {
        return $this->belongsTo(Kegiatan::class, 'id_kegiatan', 'id_kegiatan');
    }

    public function warga(): BelongsTo
    {
        return $this->belongsTo(Warga::class, 'id_warga', 'id_warga');
    }

    /** Petugas (user) yang mencatat pemeriksaan */
    public function petugas(): BelongsTo
    {
        return $this->belongsTo(User::class, 'id_users', 'id_users');
    }

    public function balita(): HasOne
    {
        return $this->hasOne(PemeriksaanBalita::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }

    public function remaja(): HasOne
    {
        return $this->hasOne(PemeriksaanRemaja::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }

    public function ibuHamil(): HasOne
    {
        return $this->hasOne(PemeriksaanIbuHamil::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }

    public function lansia(): HasOne
    {
        return $this->hasOne(PemeriksaanLansia::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }

    public function tindakLanjut(): HasMany
    {
        return $this->hasMany(TindakLanjut::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }
}
