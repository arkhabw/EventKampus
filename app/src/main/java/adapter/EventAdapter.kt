package com.example.eventkampus.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.eventkampus.R
import model.Event

class EventAdapter(
    private val context: Context,
    private var eventList: List<Event>,
    private val onItemClick: (Event) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    fun updateData(newList: List<Event>) {
        eventList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = eventList[position]
        holder.bind(event)
    }

    override fun getItemCount(): Int = eventList.size

    inner class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imgEvent = itemView.findViewById<ImageView>(R.id.imgEvent)
        private val txtKategori = itemView.findViewById<TextView>(R.id.txtKategori)
        private val txtNama = itemView.findViewById<TextView>(R.id.txtNama)
        private val txtTanggal = itemView.findViewById<TextView>(R.id.txtTanggal)
        private val txtLokasi = itemView.findViewById<TextView>(R.id.txtLokasi)

        fun bind(event: Event) {
            imgEvent.setImageResource(event.imageResId)
            txtKategori.text = event.kategori
            txtNama.text = event.namaEvent
            txtTanggal.text = event.tanggal
            txtLokasi.text = event.lokasi

            itemView.setOnClickListener {
                onItemClick(event)
            }
        }
    }
}