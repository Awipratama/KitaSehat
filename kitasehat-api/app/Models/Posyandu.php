<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Posyandu extends Model
{
    protected $table = 'posyandu';
    protected $primaryKey = 'id_posyandu';

    protected $fillable = ['nama', 'desa', 'alamat'];

    public function users(): HasMany
    {
        return $this->hasMany(User::class, 'id_posyandu', 'id_posyandu');
    }

    public function warga(): HasMany
    {
        return $this->hasMany(Warga::class, 'id_posyandu', 'id_posyandu');
    }

    public function kegiatan(): HasMany
    {
        return $this->hasMany(Kegiatan::class, 'id_posyandu', 'id_posyandu');
    }
}
