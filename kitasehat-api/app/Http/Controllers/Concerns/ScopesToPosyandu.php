<?php

namespace App\Http\Controllers\Concerns;

use Illuminate\Http\Request;

trait ScopesToPosyandu
{
    /**
     * id_posyandu yang membatasi akses user.
     * - kader: wajib terikat satu posyandu, hanya boleh mengakses posyandu itu.
     * - petugas_puskesmas / admin: null (tidak dibatasi).
     */
    protected function limitedPosyandu(Request $request): ?int
    {
        $user = $request->user();

        if ($user->peran !== 'kader') {
            return null;
        }

        if (! $user->id_posyandu) {
            abort(403, 'Akun kader belum terhubung ke posyandu. Hubungi admin.');
        }

        return (int) $user->id_posyandu;
    }

    protected function perPage(Request $request): int
    {
        return max(1, min((int) $request->query('per_page', 20), 100));
    }
}
