package com.example.studymate.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.studymate.LoginActivity
import com.example.studymate.ProfileDeveloperActivity
import com.example.studymate.TentangAplikasiActivity
import com.example.studymate.R

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_profile,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        tampilkanProfil(view)

        // PROFIL DEVELOPER

        view.findViewById<Button>(
            R.id.btnProfilDeveloper
        ).setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    ProfileDeveloperActivity::class.java
                )
            )
        }

        // TENTANG APLIKASI - BARU

        view.findViewById<Button>(
            R.id.btnTentangAplikasi
        ).setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    TentangAplikasiActivity::class.java
                )
            )
        }

        // LOGOUT

        view.findViewById<Button>(
            R.id.btnLogoutProfil
        ).setOnClickListener {

            konfirmasiLogout()
        }
    }

    // TAMPILKAN PROFIL

    private fun tampilkanProfil(view: View) {

        val loginPref =
            requireContext().getSharedPreferences(
                "studymate_pref",
                Context.MODE_PRIVATE
            )

        val registerPref =
            requireContext().getSharedPreferences(
                "studymate_register_pref",
                Context.MODE_PRIVATE
            )

        val username =
            loginPref.getString(
                "username",
                ""
            ).orEmpty()

        val usernameRegister =
            registerPref.getString(
                "username",
                ""
            ).orEmpty()

        val isLogin =
            loginPref.getBoolean(
                "isLogin",
                false
            )

        val akunSesuai =
            isLogin &&
                    username.isNotBlank() &&
                    username == usernameRegister &&
                    registerPref.getBoolean(
                        "isRegistered",
                        false
                    )

        fun ambilData(key: String): String {

            if (!akunSesuai) {
                return "Belum tersedia"
            }

            return registerPref.getString(
                key,
                ""
            ).orEmpty().ifBlank {
                "Belum tersedia"
            }
        }

        val nama = ambilData("nama")
        val email = ambilData("email")
        val tanggalLahir = ambilData("tanggal_lahir")
        val jenisKelamin = ambilData("jenis_kelamin")

        view.findViewById<TextView>(
            R.id.tvNamaProfil
        ).text = if (
            nama == "Belum tersedia"
        ) {

            username.ifBlank { "Mahasiswa" }

        } else {

            nama
        }

        view.findViewById<TextView>(
            R.id.tvUsernameProfil
        ).text = if (username.isNotBlank()) {

            "@$username"

        } else {

            "Belum login"
        }

        view.findViewById<TextView>(
            R.id.tvNamaLengkapProfil
        ).text = nama

        view.findViewById<TextView>(
            R.id.tvEmailProfil
        ).text = email

        view.findViewById<TextView>(
            R.id.tvTanggalLahirProfil
        ).text = tanggalLahir

        view.findViewById<TextView>(
            R.id.tvJenisKelaminProfil
        ).text = jenisKelamin
    }

    // KONFIRMASI LOGOUT

    private fun konfirmasiLogout() {

        AlertDialog.Builder(requireContext())

            .setTitle("Logout")

            .setMessage(
                "Apakah Anda yakin ingin keluar dari StudyMate?"
            )

            .setNegativeButton(
                "Batal",
                null
            )

            .setPositiveButton("Keluar") { _, _ ->

                logout()
            }

            .show()
    }
    // PROSES LOGOUT
    private fun logout() {

        val sharedPref =
            requireContext().getSharedPreferences(
                "studymate_pref",
                Context.MODE_PRIVATE
            )

        sharedPref.edit()
            .putBoolean("isLogin", false)
            .remove("username")
            .apply()

        val intent = Intent(
            requireContext(),
            LoginActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)

        requireActivity().finish()
    }
}
