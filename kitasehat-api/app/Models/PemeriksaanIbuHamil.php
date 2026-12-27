<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class PemeriksaanIbuHamil extends Model
{
    protected $table = 'pemeriksaan_ibu_hamil';
    protected $primaryKey = 'id_pemeriksaan_bumil';

    protected $fillable = [
        'id_pemeriksaan', 'usia_kehamilan', 'tekanan_sistolik',
        'tekanan_diastolik', 'lingkar_lengan_atas',
    ];

    protected $hidden = ['created_at', 'updated_at'];

    protected $casts = ['lingkar_lengan_atas' => 'float'];

    public function pemeriksaan(): BelongsTo
    {
        return $this->belongsTo(Pemeriksaan::class, 'id_pemeriksaan', 'id_pemeriksaan');
    }
}
