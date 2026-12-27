<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Concerns\ScopesToPosyandu;
use App\Http\Controllers\Controller;
use App\Models\Pemeriksaan;
use App\Models\TindakLanjut;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Validation\Rule;

class TindakLanjutController extends Controller
{
    use ScopesToPosyandu;

    private const STATUS = ['belum', 'proses', 'selesai'];

    public function index(Request $request): JsonResponse
    {
        $query = $this->scoped($request)
            ->with([
                'pemeriksaan:id_pemeriksaan,id_warga,id_kegiatan,kategori',
                'pemeriksaan.warga:id_warga,nama',
            ])
            ->when($request->filled('status'), fn ($q) => $q->where('status', $request->query('status')))
            ->orderBy('tanggal')
            ->orderBy('id_tindak_lanjut');

        return response()->json($query->paginate($this->perPage($request)));
    }

    /** POST /api/pemeriksaan/{id}/tindak-lanjut */
    public function store(Request $request, $id): JsonResponse
    {
        $limit = $this->limitedPosyandu($request);

        $pemeriksaan = Pemeriksaan::query()
            ->when($limit, fn ($q) => $q->whereHas('kegiatan', fn ($k) => $k->where('id_posyandu', $limit)))
            ->findOrFail($id);

        $data = $request->validate([
            'deskripsi' => ['required', 'string', 'max:1000'],
            'status'    => ['nullable', Rule::in(self::STATUS)],
            'tanggal'   => ['required', 'date'],
        ]);
        $data['status'] ??= 'belum';

        $tindakLanjut = $pemeriksaan->tindakLanjut()->create($data);

        return response()->json(['message' => 'Tindak lanjut ditambahkan.', 'data' => $tindakLanjut], 201);
    }

    public function update(Request $request, $id): JsonResponse
    {
        $tindakLanjut = $this->scoped($request)->findOrFail($id);

        $data = $request->validate([
            'deskripsi' => ['required', 'string', 'max:1000'],
            'status'    => ['required', Rule::in(self::STATUS)],
            'tanggal'   => ['required', 'date'],
        ]);

        $tindakLanjut->update($data);

        return response()->json(['message' => 'Tindak lanjut diperbarui.', 'data' => $tindakLanjut->fresh()]);
    }

    public function destroy(Request $request, $id): JsonResponse
    {
        $this->scoped($request)->findOrFail($id)->delete();

        return response()->json(['message' => 'Tindak lanjut dihapus.']);
    }

    private function scoped(Request $request)
    {
        $limit = $this->limitedPosyandu($request);

        return TindakLanjut::query()->when($limit, fn ($q) => $q->whereHas(
            'pemeriksaan.kegiatan', fn ($k) => $k->where('id_posyandu', $limit)
        ));
    }
}
