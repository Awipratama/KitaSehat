<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;

class AuthController extends Controller
{
    public function login(Request $request): JsonResponse
    {
        $data = $request->validate([
            'email'    => ['required', 'email'],
            'password' => ['required', 'string'],
        ]);

        $user = User::where('email', $data['email'])->first();

        if (! $user || ! Hash::check($data['password'], $user->password)) {
            return response()->json(['message' => 'Email atau kata sandi salah.'], 401);
        }

        // Dicek setelah password benar, agar status akun tidak bocor ke orang lain.
        if (! $user->aktif) {
            return response()->json(['message' => 'Akun tidak aktif. Hubungi admin.'], 403);
        }

        $token = $user->createToken('android')->plainTextToken;

        return response()->json([
            'message' => 'Login berhasil.',
            'token'   => $token,
            'user'    => $this->payload($user),
        ]);
    }

    public function logout(Request $request): JsonResponse
    {
        $request->user()->currentAccessToken()->delete();

        return response()->json(['message' => 'Logout berhasil.']);
    }

    public function me(Request $request): JsonResponse
    {
        return response()->json(['data' => $this->payload($request->user())]);
    }

    private function payload(User $user): array
    {
        $user->loadMissing('posyandu:id_posyandu,nama,desa');

        return [
            'id_users'    => $user->id_users,
            'nama'        => $user->nama,
            'email'       => $user->email,
            'peran'       => $user->peran,
            'id_posyandu' => $user->id_posyandu,
            'posyandu'    => $user->posyandu,
        ];
    }
}
