<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Concerns\ScopesToPosyandu;
use App\Http\Controllers\Controller;
use App\Models\Kegiatan;
use App\Models\Pemeriksaan;
use App\Models\Warga;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Arr;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\Rule;
use Illuminate\Validation\ValidationException;

class PemeriksaanController extends Controller
{
    use ScopesToPosyandu;

    private const KATEGORI = ['balita', 'remaja', 'ibu_hamil', 'lansia'];

    /** kategori => nama relasi tabel detail di model Pemeriksaan */
    private const RELASI_DETAIL = [
        'balita'    => 'balita',
        'remaja'    => 'remaja',
        'ibu_hamil' => 'ibuHamil',
        'lansia'    => 'lansia',
    ];

    /**
     * Rentang nilai wajar [min, max] untuk menolak angka asal (misalnya 0).
     * INI USULAN: sesuaikan dengan pedoman posyandu yang dipakai.
     */
    private const RENTANG = [
        'balita'    => ['bb' => [1, 30],   'tb' => [30, 130]],
        'remaja'    => ['bb' => [15, 120], 'tb' => [100, 200]],
        'ibu_hamil' => ['bb' => [25, 200], 'tb' => [120, 200]],
        'lansia'    => ['bb' => [20, 200], 'tb' => [100, 200]],
    ];

    public function index(Request $request): JsonResponse
    {
        $query = $this->scoped($request)
            ->with(['warga:id_warga,nama,nik', 'kegiatan:id_kegiatan,tanggal,jenis'])
            ->when($request->filled('id_kegiatan'), fn ($q) => $q->where('id_kegiatan', $request->query('id_kegiatan')))
            ->when($request->filled('id_warga'), fn ($q) => $q->where('id_warga', $request->query('id_warga')))
            ->when($request->filled('kategori'), fn ($q) => $q->where('kategori', $request->query('kategori')))
            ->orderByDesc('id_pemeriksaan');

        return response()->json($query->paginate($this->perPage($request)));
    }

    public function show(Request $request, $id): JsonResponse
    {
        $pemeriksaan = $this->scoped($request)->findOrFail($id);

        return response()->json(['data' => $this->muat($pemeriksaan)]);
    }

    /** Hanya kader. */
    public function store(Request $request): JsonResponse
    {
        $limit = $this->limitedPosyandu($request);

        $dasar = $request->validate([
            'id_kegiatan' => ['required', 'integer'],
            'id_warga'    => ['required', 'integer'],
            'kategori'    => ['required', Rule::in(self::KATEGORI)],
        ]);
        $kategori = $dasar['kategori'];

        $data = $request->validate($this->rulesFor($kategori));

        $kegiatan = Kegiatan::query()->where('id_posyandu', $limit)->find($dasar['id_kegiatan']);
        $warga = Warga::query()->where('id_posyandu', $limit)->find($dasar['id_warga']);

        if (! $kegiatan) {
            throw ValidationException::withMessages(['id_kegiatan' => 'Kegiatan tidak ditemukan.']);
        }
        if (! $warga) {
            throw ValidationException::withMessages(['id_warga' => 'Warga tidak ditemukan.']);
        }
        if ($kegiatan->jenis !== $kategori) {
            throw ValidationException::withMessages([
                'kategori' => "Kategori harus sama dengan jenis kegiatan ({$kegiatan->jenis}).",
            ]);
        }
        if ($kategori === 'ibu_hamil' && $warga->kelamin !== 'perempuan') {
            throw ValidationException::withMessages([
                'id_warga' => 'Pemeriksaan ibu hamil hanya untuk warga perempuan.',
            ]);
        }
        if (Pemeriksaan::where('id_kegiatan', $kegiatan->id_kegiatan)->where('id_warga', $warga->id_warga)->exists()) {
            throw ValidationException::withMessages([
                'id_warga' => 'Warga ini sudah diperiksa pada kegiatan tersebut.',
            ]);
        }

        $pemeriksaan = DB::transaction(function () use ($request, $dasar, $data, $kategori) {
            $p = Pemeriksaan::create([
                'id_kegiatan'  => $dasar['id_kegiatan'],
                'id_warga'     => $dasar['id_warga'],
                'id_users'     => $request->user()->id_users,
                'kategori'     => $kategori,
                'berat_badan'  => $data['berat_badan'],
                'tinggi_badan' => $data['tinggi_badan'],
                'catatan'      => $data['catatan'] ?? null,
            ]);

            $p->{self::RELASI_DETAIL[$kategori]}()->create($data['detail']);

            return $p;
        });

        return response()->json([
            'message' => 'Pemeriksaan disimpan.',
            'data'    => $this->muat($pemeriksaan),
        ], 201);
    }

    /** kader dan petugas_puskesmas. Warga, kegiatan, dan kategori tidak bisa diubah. */
    public function update(Request $request, $id): JsonResponse
    {
        $pemeriksaan = $this->scoped($request)->findOrFail($id);
        $data = $request->validate($this->rulesFor($pemeriksaan->kategori));

        DB::transaction(function () use ($pemeriksaan, $data) {
            $pemeriksaan->update(Arr::only($data, ['berat_badan', 'tinggi_badan', 'catatan']));
            $pemeriksaan->{self::RELASI_DETAIL[$pemeriksaan->kategori]}()
                ->updateOrCreate([], $data['detail']);
        });

        return response()->json([
            'message' => 'Pemeriksaan diperbarui.',
            'data'    => $this->muat($pemeriksaan->fresh()),
        ]);
    }

    /** Hanya petugas_puskesmas. Detail dan tindak lanjut ikut terhapus (cascade). */
    public function destroy(Request $request, $id): JsonResponse
    {
        $this->scoped($request)->findOrFail($id)->delete();

        return response()->json(['message' => 'Pemeriksaan dihapus.']);
    }

    private function scoped(Request $request)
    {
        $limit = $this->limitedPosyandu($request);

        return Pemeriksaan::query()->when($limit, fn ($q) => $q->whereHas(
            'kegiatan', fn ($k) => $k->where('id_posyandu', $limit)
        ));
    }

    /** Memuat relasi dan menamai tabel detail apa pun kategorinya menjadi "detail". */
    private function muat(Pemeriksaan $p): Pemeriksaan
    {
        $relasi = self::RELASI_DETAIL[$p->kategori];

        $p->load([
            'kegiatan:id_kegiatan,id_posyandu,tanggal,jenis',
            'warga:id_warga,nama,nik,tgl_lahir,kelamin',
            'petugas:id_users,nama',
            'tindakLanjut',
            $relasi,
        ]);

        $p->setRelation('detail', $p->getRelation($relasi));
        $p->unsetRelation($relasi);

        return $p;
    }

    private function rulesFor(string $kategori): array
    {
        [$bbMin, $bbMax] = self::RENTANG[$kategori]['bb'];
        [$tbMin, $tbMax] = self::RENTANG[$kategori]['tb'];

        $umum = [
            'berat_badan'  => ['required', 'numeric', 'decimal:0,2', "between:{$bbMin},{$bbMax}"],
            'tinggi_badan' => ['required', 'numeric', 'decimal:0,1', "between:{$tbMin},{$tbMax}"],
            'catatan'      => ['nullable', 'string', 'max:2000'],
            'detail'       => ['present', 'array'],
        ];

        $tekanan = [
            'detail.tekanan_sistolik'  => ['required', 'integer', 'between:60,260'],
            'detail.tekanan_diastolik' => ['required', 'integer', 'between:30,160', 'lt:detail.tekanan_sistolik'],
        ];
        $gulaDarah = ['nullable', 'integer', 'between:20,600'];

        $khusus = match ($kategori) {
            'balita' => [
                'detail.lingkar_kepala' => ['nullable', 'numeric', 'decimal:0,1', 'between:20,70'],
                'detail.lingkar_lengan' => ['nullable', 'numeric', 'decimal:0,1', 'between:5,30'],
            ],
            'remaja' => [
                'detail.lingkar_lengan' => ['required', 'numeric', 'decimal:0,1', 'between:10,50'],
                'detail.lingkar_perut'  => ['required', 'numeric', 'decimal:0,1', 'between:30,200'],
                'detail.gula_darah'     => $gulaDarah,
            ],
            'ibu_hamil' => $tekanan + [
                'detail.usia_kehamilan'      => ['required', 'integer', 'between:1,45'],
                'detail.lingkar_lengan_atas' => ['nullable', 'numeric', 'decimal:0,1', 'between:10,50'],
            ],
            'lansia' => $tekanan + [
                'detail.gula_darah' => $gulaDarah,
            ],
        };

        return $umum + $khusus;
    }
}
