package com.example.eventkampus.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.eventkampus.R
import com.example.eventkampus.data.EventRepository

class EventDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_detail)

        val id = intent.getIntExtra("EVENT_ID", -1)
        val event = EventRepository.getEventById(id)

        val nama = findViewById<TextView>(R.id.detailNama)
        val tanggal = findViewById<TextView>(R.id.detailTanggal)
        val lokasi = findViewById<TextView>(R.id.detailLokasi)
        val deskripsi = findViewById<TextView>(R.id.detailDeskripsi)
        val img = findViewById<ImageView>(R.id.detailImage)
        val btn = findViewById<Button>(R.id.btnDaftar)

        event?.let {
            nama.text = it.namaEvent
            tanggal.text = it.tanggal
            lokasi.text = it.lokasi
            deskripsi.text = it.deskripsi
            img.setImageResource(it.imageResId)
        }

        btn.setOnClickListener {
            Toast.makeText(this, "Berhasil daftar event!", Toast.LENGTH_SHORT).show()
        }
    }
}