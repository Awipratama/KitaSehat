<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Concerns\ScopesToPosyandu;
use App\Http\Controllers\Controller;
use App\Models\Kegiatan;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Validation\Rule;

class KegiatanController extends Controller
{
    use ScopesToPosyandu;

    private const JENIS = ['balita', 'remaja', 'ibu_hamil', 'lansia'];

    public function index(Request $request): JsonResponse
    {
        $query = $this->scoped($request)
            ->withCount('pemeriksaan')
            ->when($request->filled('jenis'), fn ($q) => $q->where('jenis', $request->query('jenis')))
            ->when($request->filled('tanggal_dari'), fn ($q) => $q->whereDate('tanggal', '>=', $request->query('tanggal_dari')))
            ->when($request->filled('tanggal_sampai'), fn ($q) => $q->whereDate('tanggal', '<=', $request->query('tanggal_sampai')))
            ->orderBy('tanggal', $request->query('urut') === 'asc' ? 'asc' : 'desc')
            ->orderBy('id_kegiatan');

        return response()->json($query->paginate($this->perPage($request)));
    }

    /** Untuk kartu "Jadwal Posyandu" di Beranda: kegiatan terdekat mulai hari ini. */
    public function berikutnya(Request $request): JsonResponse
    {
        $kegiatan = $this->scoped($request)
            ->with('posyandu:id_posyandu,nama')
            ->whereDate('tanggal', '>=', today())
            ->when($request->filled('jenis'), fn ($q) => $q->where('jenis', $request->query('jenis')))
            ->orderBy('tanggal')
            ->orderBy('id_kegiatan')
            ->first();

        return response()->json(['data' => $kegiatan]);
    }

    public function show(Request $request, $id): JsonResponse
    {
        $kegiatan = $this->scoped($request)->withCount('pemeriksaan')->findOrFail($id);

        return response()->json(['data' => $kegiatan]);
    }

    /** Hanya kader: kegiatan masuk ke posyandu milik kader itu. */
    public function store(Request $request): JsonResponse
    {
        $limit = $this->limitedPosyandu($request);
        $data = $request->validate($this->rules());
        $data['id_posyandu'] = $limit;

        $kegiatan = Kegiatan::create($data);

        return response()->json(['message' => 'Kegiatan ditambahkan.', 'data' => $kegiatan], 201);
    }

    public function update(Request $request, $id): JsonResponse
    {
        $kegiatan = $this->scoped($request)->findOrFail($id);
        $data = $request->validate($this->rules());

        // Jenis tidak boleh diubah kalau sudah ada pemeriksaan, supaya kategori tetap konsisten.
        if ($data['jenis'] !== $kegiatan->jenis && $kegiatan->pemeriksaan()->exists()) {
            return response()->json([
                'message' => 'Jenis kegiatan tidak dapat diubah karena sudah ada data pemeriksaan.',
            ], 409);
        }

        $kegiatan->update($data);

        return response()->json(['message' => 'Kegiatan diperbarui.', 'data' => $kegiatan->fresh()]);
    }

    /** Hanya petugas_puskesmas. */
    public function destroy(Request $request, $id): JsonResponse
    {
        $kegiatan = $this->scoped($request)->findOrFail($id);

        if ($kegiatan->pemeriksaan()->exists()) {
            return response()->json([
                'message' => 'Kegiatan tidak dapat dihapus karena sudah memiliki data pemeriksaan.',
            ], 409);
        }

        $kegiatan->delete();

        return response()->json(['message' => 'Kegiatan dihapus.']);
    }

    private function scoped(Request $request)
    {
        $limit = $this->limitedPosyandu($request);

        return Kegiatan::query()
            ->when($limit, fn ($q) => $q->where('id_posyandu', $limit))
            ->when(! $limit && $request->filled('id_posyandu'),
                fn ($q) => $q->where('id_posyandu', $request->query('id_posyandu')));
    }

    private function rules(): array
    {
        return [
            'tanggal'    => ['required', 'date'],
            'jenis'      => ['required', Rule::in(self::JENIS)],
            'keterangan' => ['nullable', 'string', 'max:255'],
        ];
    }
}
