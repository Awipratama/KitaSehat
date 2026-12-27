<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class PemeriksaanLansia extends Model
{
    protected $table = 'pemeriksaan_lansia';
    protected $primaryKey = 'id_pemeriksaan_lansia';

    protected $fillable = ['id_pemeriksaan', 'tekanan_sistolik', 'tekanan_diastolik', 'gula_darah'];

    protected $hidden = ['created_at', 'updated_at'];

    public function pemeriksaan(): BelongsTo
    {
        return $this->belongsTo(Pemeriksaan::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }
}
