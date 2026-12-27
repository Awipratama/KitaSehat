<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class PemeriksaanBalita extends Model
{
    protected $table = 'pemeriksaan_balita';
    protected $primaryKey = 'id_pemeriksaan_balita';

    protected $fillable = ['id_pemeriksaan', 'lingkar_kepala', 'lingkar_lengan'];

    protected $hidden = ['created_at', 'updated_at'];

    protected $casts = [
        'lingkar_kepala' => 'float',
        'lingkar_lengan' => 'float',
    ];

    public function pemeriksaan(): BelongsTo
    {
        return $this->belongsTo(Pemeriksaan::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }
}
