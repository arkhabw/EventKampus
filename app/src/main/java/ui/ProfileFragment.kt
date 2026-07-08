package com.example.eventkampus.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.eventkampus.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions

class ProfileFragment : Fragment() {

    private lateinit var editNama: EditText
    private lateinit var editNim: EditText
    private lateinit var editJurusan: EditText
    private lateinit var btnSimpan: Button
    private lateinit var btnLogout: Button
    
    private lateinit var txtProfileName: TextView
    private lateinit var txtProfileNim: TextView

    private val PREFS_NAME = "event_kampus_prefs"
    private val KEY_NAMA = "user_nama"
    private val KEY_NIM = "user_nim"
    private val KEY_JURUSAN = "user_jurusan"
    private val KEY_EMAIL = "user_email"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        editNama = view.findViewById(R.id.editNama)
        editNim = view.findViewById(R.id.editNim)
        editJurusan = view.findViewById(R.id.editJurusan)
        btnSimpan = view.findViewById(R.id.btnSimpan)
        btnLogout = view.findViewById(R.id.btnLogout)
        
        txtProfileName = view.findViewById(R.id.txtProfileName)
        txtProfileNim = view.findViewById(R.id.txtProfileNim)

        loadProfileData()

        btnSimpan.setOnClickListener {
            saveProfileData()
        }

        btnLogout.setOnClickListener {
            performLogout()
        }

        return view
    }

    private fun loadProfileData() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val nama = prefs.getString(KEY_NAMA, "") ?: ""
        val nim = prefs.getString(KEY_NIM, "") ?: ""
        val jurusan = prefs.getString(KEY_JURUSAN, "") ?: ""
        val email = prefs.getString(KEY_EMAIL, "") ?: ""

        editNama.setText(nama)
        editNim.setText(nim)
        editJurusan.setText(jurusan)

        txtProfileName.text = if (nama.isNotEmpty()) nama else "Nama Mahasiswa"
        
        val nimDisplay = if (nim.isNotEmpty()) "NIM: $nim" else "NIM: -"
        val emailDisplay = if (email.isNotEmpty()) "\n$email" else ""
        txtProfileNim.text = "$nimDisplay$emailDisplay"
    }

    private fun saveProfileData() {
        val nama = editNama.text.toString().trim()
        val nim = editNim.text.toString().trim()
        val jurusan = editJurusan.text.toString().trim()

        if (nama.isEmpty()) {
            editNama.error = "Nama tidak boleh kosong"
            return
        }
        if (nim.isEmpty()) {
            editNim.error = "NIM tidak boleh kosong"
            return
        }
        if (jurusan.isEmpty()) {
            editJurusan.error = "Jurusan tidak boleh kosong"
            return
        }

        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_NAMA, nama)
            putString(KEY_NIM, nim)
            putString(KEY_JURUSAN, jurusan)
            apply()
        }

        txtProfileName.text = nama
        val email = prefs.getString(KEY_EMAIL, "") ?: ""
        val emailDisplay = if (email.isNotEmpty()) "\n$email" else ""
        txtProfileNim.text = "NIM: $nim$emailDisplay"

        Toast.makeText(requireContext(), "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
    }

    private fun performLogout() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        // Sign out Google Client if necessary
        val loginType = prefs.getString("login_type", "")
        if (loginType == "google") {
            val clientId = getString(R.string.google_client_id)
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(clientId)
                .requestEmail()
                .build()
            val googleSignInClient = GoogleSignIn.getClient(requireContext(), gso)
            googleSignInClient.signOut().addOnCompleteListener {
                clearSessionAndRedirect()
            }
        } else {
            clearSessionAndRedirect()
        }
    }

    private fun clearSessionAndRedirect() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()

        Toast.makeText(requireContext(), "Berhasil keluar akun!", Toast.LENGTH_SHORT).show()
        val intent = Intent(requireActivity(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        requireActivity().finish()
    }
}
