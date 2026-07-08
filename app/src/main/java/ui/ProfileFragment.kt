package com.example.eventkampus.ui

import android.content.Context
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

class ProfileFragment : Fragment() {

    private lateinit var editNama: EditText
    private lateinit var editNim: EditText
    private lateinit var editJurusan: EditText
    private lateinit var btnSimpan: Button
    
    private lateinit var txtProfileName: TextView
    private lateinit var txtProfileNim: TextView

    private val PREFS_NAME = "event_kampus_prefs"
    private val KEY_NAMA = "user_nama"
    private val KEY_NIM = "user_nim"
    private val KEY_JURUSAN = "user_jurusan"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        editNama = view.findViewById(R.id.editNama)
        editNim = view.findViewById(R.id.editNim)
        editJurusan = view.findViewById(R.id.editJurusan)
        btnSimpan = view.findViewById(R.id.btnSimpan)
        
        txtProfileName = view.findViewById(R.id.txtProfileName)
        txtProfileNim = view.findViewById(R.id.txtProfileNim)

        loadProfileData()

        btnSimpan.setOnClickListener {
            saveProfileData()
        }

        return view
    }

    private fun loadProfileData() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val nama = prefs.getString(KEY_NAMA, "") ?: ""
        val nim = prefs.getString(KEY_NIM, "") ?: ""
        val jurusan = prefs.getString(KEY_JURUSAN, "") ?: ""

        editNama.setText(nama)
        editNim.setText(nim)
        editJurusan.setText(jurusan)

        txtProfileName.text = if (nama.isNotEmpty()) nama else "Nama Mahasiswa"
        txtProfileNim.text = if (nim.isNotEmpty()) "NIM: $nim" else "NIM: -"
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
        txtProfileNim.text = "NIM: $nim"

        Toast.makeText(requireContext(), "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
    }
}
