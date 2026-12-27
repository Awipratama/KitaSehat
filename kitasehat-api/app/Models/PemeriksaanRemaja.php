<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class PemeriksaanRemaja extends Model
{
    protected $table = 'pemeriksaan_remaja';
    protected $primaryKey = 'id_pemeriksaan_remaja';

    protected $fillable = ['id_pemeriksaan', 'lingkar_lengan', 'lingkar_perut', 'gula_darah'];

    protected $hidden = ['created_at', 'updated_at'];

    protected $casts = [
        'lingkar_lengan' => 'float',
        'lingkar_perut'  => 'float',
    ];

    public function pemeriksaan(): BelongsTo
    {
        return $this->belongsTo(Pemeriksaan::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }
}
