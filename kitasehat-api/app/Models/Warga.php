<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Warga extends Model
{
    protected $table = 'warga';
    protected $primaryKey = 'id_warga';

    protected $fillable = ['id_posyandu', 'nik', 'nama', 'tgl_lahir', 'kelamin', 'alamat'];

    protected $casts = ['tgl_lahir' => 'date:Y-m-d'];

    public function posyandu(): BelongsTo
    {
        return $this->belongsTo(Posyandu::class, 'id_posyandu', 'id_posyandu');
    }

    public function pemeriksaan(): HasMany
    {
        return $this->hasMany(Pemeriksaan::class, 'id_warga', 'id_warga');
    }
}
