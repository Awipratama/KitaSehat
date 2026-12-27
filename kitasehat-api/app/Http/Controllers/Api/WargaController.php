<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Concerns\ScopesToPosyandu;
use App\Http\Controllers\Controller;
use App\Models\Warga;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Validation\Rule;

class WargaController extends Controller
{
    use ScopesToPosyandu;

    public function index(Request $request): JsonResponse
    {
        $limit = $this->limitedPosyandu($request);

        $query = Warga::query()
            ->when($limit, fn ($q) => $q->where('id_posyandu', $limit))
            ->when(! $limit && $request->filled('id_posyandu'),
                fn ($q) => $q->where('id_posyandu', $request->query('id_posyandu')))
            ->when($request->filled('search'), function ($q) use ($request) {
                $s = $request->query('search');
                $q->where(fn ($w) => $w->where('nama', 'like', "%{$s}%")
                    ->orWhere('nik', 'like', "%{$s}%"));
            })
            ->orderBy('nama');

        return response()->json($query->paginate($this->perPage($request)));
    }

    public function show(Request $request, $id): JsonResponse
    {
        return response()->json(['data' => $this->scoped($request)->findOrFail($id)]);
    }

    /** Hanya kader: warga selalu masuk ke posyandu milik kader itu. */
    public function store(Request $request): JsonResponse
    {
        $limit = $this->limitedPosyandu($request);
        $data = $request->validate($this->rules());
        $data['id_posyandu'] = $limit;

        $warga = Warga::create($data);

        return response()->json(['message' => 'Data warga ditambahkan.', 'data' => $warga], 201);
    }

    public function update(Request $request, $id): JsonResponse
    {
        $warga = $this->scoped($request)->findOrFail($id);
        $data = $request->validate($this->rules($warga->id_warga));

        $warga->update($data); // id_posyandu tidak bisa diubah lewat endpoint ini

        return response()->json(['message' => 'Data warga diperbarui.', 'data' => $warga->fresh()]);
    }

    /** Hanya petugas_puskesmas. */
    public function destroy(Request $request, $id): JsonResponse
    {
        $warga = $this->scoped($request)->findOrFail($id);

        if ($warga->pemeriksaan()->exists()) {
            return response()->json([
                'message' => 'Warga tidak dapat dihapus karena sudah memiliki data pemeriksaan.',
            ], 409);
        }

        $warga->delete();

        return response()->json(['message' => 'Data warga dihapus.']);
    }

    private function scoped(Request $request)
    {
        $limit = $this->limitedPosyandu($request);

        return Warga::query()->when($limit, fn ($q) => $q->where('id_posyandu', $limit));
    }

    private function rules(?int $ignoreId = null): array
    {
        return [
            'nik'       => ['nullable', 'string', 'digits:16',
                            Rule::unique('warga', 'nik')->ignore($ignoreId, 'id_warga')],
            'nama'      => ['required', 'string', 'max:255'],
            'tgl_lahir' => ['required', 'date', 'before_or_equal:today'],
            'kelamin'   => ['required', Rule::in(['laki_laki', 'perempuan'])],
            'alamat'    => ['nullable', 'string', 'max:255'],
        ];
    }
}
