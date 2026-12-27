<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Foundation\Auth\User as Authenticatable;
use Laravel\Sanctum\HasApiTokens;

class User extends Authenticatable
{
    use HasApiTokens;

    protected $table = 'users';
    protected $primaryKey = 'id_users';

    protected $fillable = ['nama', 'email', 'password', 'peran', 'id_posyandu', 'aktif'];

    protected $hidden = ['password'];

    protected $casts = [
        'password' => 'hashed',
        'aktif'    => 'boolean',
    ];

    public function posyandu(): BelongsTo
    {
        return $this->belongsTo(Posyandu::class, 'id_posyandu', 'id_posyandu');
    }

    public function pemeriksaan(): HasMany
    {
        return $this->hasMany(Pemeriksaan::class, 'id_users', 'id_users');
    }
}
