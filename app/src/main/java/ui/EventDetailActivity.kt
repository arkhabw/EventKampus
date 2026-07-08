package com.example.eventkampus.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.CalendarContract
import android.util.Log
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.eventkampus.R
import com.example.eventkampus.data.EventRepository
import com.example.eventkampus.network.ApiClient
import com.example.eventkampus.network.RegisterEventRequest
import com.example.eventkampus.network.SimpleResponse
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import model.Event
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EventDetailActivity : AppCompatActivity() {

    private lateinit var nama: TextView
    private lateinit var tanggal: TextView
    private lateinit var lokasi: TextView
    private lateinit var deskripsi: TextView
    private lateinit var kategori: TextView
    private lateinit var penyelenggara: TextView
    private lateinit var img: ImageView
    private lateinit var btnDaftar: MaterialButton
    private lateinit var btnBack: ImageButton
    private lateinit var btnShare: ImageButton
    private lateinit var btnCalendar: ImageButton

    private var eventId: Int = -1
    private var event: Event? = null

    private val PREFS_NAME = "event_kampus_prefs"
    private val KEY_NAMA = "user_nama"
    private val KEY_NIM = "user_nim"
    private val KEY_JURUSAN = "user_jurusan"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_detail)

        eventId = intent.getIntExtra("EVENT_ID", -1)
        event = EventRepository.getEventById(eventId)

        initViews()
        populateViews()
        setupListeners()
        updateRegistrationButtonState()
    }

    private fun initViews() {
        nama = findViewById(R.id.detailNama)
        tanggal = findViewById(R.id.detailTanggal)
        lokasi = findViewById(R.id.detailLokasi)
        deskripsi = findViewById(R.id.detailDeskripsi)
        kategori = findViewById(R.id.detailKategori)
        penyelenggara = findViewById(R.id.detailPenyelenggara)
        img = findViewById(R.id.detailImage)
        btnDaftar = findViewById(R.id.btnDaftar)
        btnBack = findViewById(R.id.btnBack)
        btnShare = findViewById(R.id.btnShare)
        btnCalendar = findViewById(R.id.btnCalendar)
    }

    private fun populateViews() {
        event?.let {
            nama.text = it.namaEvent
            tanggal.text = it.tanggal
            lokasi.text = it.lokasi
            deskripsi.text = it.deskripsi
            kategori.text = it.kategori
            penyelenggara.text = "Penyelenggara: ${it.penyelenggara}"
            img.setImageResource(it.imageResId)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnShare.setOnClickListener {
            shareEvent()
        }

        btnCalendar.setOnClickListener {
            addToCalendar()
        }

        btnDaftar.setOnClickListener {
            handleRegistration()
        }
    }

    private fun updateRegistrationButtonState() {
        val isRegistered = EventRepository.isEventRegistered(this, eventId)
        if (isRegistered) {
            btnDaftar.text = "Batal Daftar"
            btnDaftar.setBackgroundColor(resources.getColor(R.color.gray_600, theme))
        } else {
            btnDaftar.text = "Daftar Event"
            btnDaftar.setBackgroundColor(resources.getColor(R.color.indigo_500, theme))
        }
    }

    private fun handleRegistration() {
        val isRegistered = EventRepository.isEventRegistered(this, eventId)
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val userId = prefs.getString("user_id", "mock_user_123") ?: "mock_user_123"

        if (isRegistered) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Batal Daftar Event")
                .setMessage("Apakah Anda yakin ingin membatalkan pendaftaran dari event ini?")
                .setPositiveButton("Ya") { _, _ ->
                    EventRepository.registerEvent(this, eventId, false)
                    updateRegistrationButtonState()
                    syncRegistrationWithServer(userId, eventId, false)
                    Toast.makeText(this, "Pendaftaran dibatalkan", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Tidak", null)
                .show()
        } else {
            val userNama = prefs.getString(KEY_NAMA, "") ?: ""
            val userNim = prefs.getString(KEY_NIM, "") ?: ""
            val userJurusan = prefs.getString(KEY_JURUSAN, "") ?: ""

            if (userNama.isEmpty() || userNim.isEmpty() || userJurusan.isEmpty()) {
                showQuickProfileDialog(userId)
            } else {
                showRegistrationConfirmationDialog(userId, userNama, userNim, userJurusan)
            }
        }
    }

    private fun showQuickProfileDialog(userId: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_quick_profile, null)
        val editNama = dialogView.findViewById<TextInputEditText>(R.id.dialogEditNama)
        val editNim = dialogView.findViewById<TextInputEditText>(R.id.dialogEditNim)
        val editJurusan = dialogView.findViewById<TextInputEditText>(R.id.dialogEditJurusan)

        MaterialAlertDialogBuilder(this)
            .setTitle("Lengkapi Profil Anda")
            .setMessage("Masukkan data diri Anda untuk mendaftar event ini.")
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton("Daftar") { dialog, _ ->
                val namaVal = editNama.text.toString().trim()
                val nimVal = editNim.text.toString().trim()
                val jurusanVal = editJurusan.text.toString().trim()

                if (namaVal.isEmpty() || nimVal.isEmpty() || jurusanVal.isEmpty()) {
                    Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
                } else {
                    val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    prefs.edit().apply {
                        putString(KEY_NAMA, namaVal)
                        putString(KEY_NIM, nimVal)
                        putString(KEY_JURUSAN, jurusanVal)
                        apply()
                    }
                    EventRepository.registerEvent(this, eventId, true)
                    updateRegistrationButtonState()
                    syncRegistrationWithServer(userId, eventId, true)
                    showSuccessDialog()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showRegistrationConfirmationDialog(userId: String, nama: String, nim: String, jurusan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Konfirmasi Pendaftaran")
            .setMessage("Apakah Anda yakin ingin mendaftar dengan data berikut?\n\nNama: $nama\nNIM: $nim\nJurusan: $jurusan")
            .setPositiveButton("Daftar Sekarang") { _, _ ->
                EventRepository.registerEvent(this, eventId, true)
                updateRegistrationButtonState()
                syncRegistrationWithServer(userId, eventId, true)
                showSuccessDialog()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun syncRegistrationWithServer(userId: String, eventId: Int, register: Boolean) {
        ApiClient.service.registerEvent(RegisterEventRequest(userId, eventId, register))
            .enqueue(object : Callback<SimpleResponse> {
                override fun onResponse(call: Call<SimpleResponse>, response: Response<SimpleResponse>) {
                    if (response.isSuccessful) {
                        Log.d("EventDetail", "Synced registration successfully with server: $register")
                    } else {
                        Log.e("EventDetail", "Failed to sync with server: ${response.message()}")
                    }
                }

                override fun onFailure(call: Call<SimpleResponse>, t: Throwable) {
                    Log.e("EventDetail", "Network error when syncing registration: ${t.message}")
                }
            })
    }

    private fun showSuccessDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Pendaftaran Berhasil!")
            .setMessage("Anda telah terdaftar pada event '${event?.namaEvent}'. Silakan cek tab 'Event Saya' untuk melihat status pendaftaran.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun shareEvent() {
        event?.let {
            val shareText = """
                *${it.namaEvent}* (${it.kategori})
                Penyelenggara: ${it.penyelenggara}
                Tanggal: ${it.tanggal}
                Lokasi: ${it.lokasi}
                
                Deskripsi:
                ${it.deskripsi}
                
                Yuk ikutan daftarkan diri kamu melalui aplikasi Event Kampus!
            """.trimIndent()

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(intent, "Bagikan Info Event"))
        }
    }

    private fun addToCalendar() {
        event?.let {
            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, it.namaEvent)
                putExtra(CalendarContract.Events.EVENT_LOCATION, it.lokasi)
                putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Tidak dapat membuka aplikasi Kalender", Toast.LENGTH_SHORT).show()
            }
        }
    }
}