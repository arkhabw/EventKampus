package com.example.eventkampus.data

import android.content.Context
import com.example.eventkampus.R
import model.Event

object EventRepository {

    private const val PREFS_NAME = "event_kampus_prefs"
    private const val KEY_REGISTERED_EVENTS = "registered_event_ids"

    private val eventList = listOf(
        Event(1, "Seminar AI", "Informatika", "20 Mei 2026", "Aula A",
            "Seminar tentang AI terbaru di era modern. Dapatkan pengetahuan mendalam mengenai Machine Learning, Neural Networks, dan bagaimana AI merevolusi berbagai industri saat ini.", R.drawable.ic_event, "Seminar"),

        Event(2, "Lomba Coding", "Himpunan TI", "25 Mei 2026", "Lab 1",
            "Kompetisi coding tingkat kampus untuk menguji kemampuan pemecahan masalah (problem solving) dan algoritma. Terbuka untuk seluruh mahasiswa aktif dengan hadiah jutaan rupiah!", R.drawable.ic_event, "Lomba"),

        Event(3, "Workshop UI/UX", "Design Club", "30 Mei 2026", "Ruang B",
            "Belajar UI/UX dari dasar secara praktis. Pelajari metodologi design thinking, prototyping dengan Figma, hingga usability testing langsung bersama mentor berpengalaman.", R.drawable.ic_event, "Workshop"),

        Event(4, "Seminar Cyber Security", "Informatika", "5 Juni 2026", "Aula B",
            "Keamanan jaringan, deteksi ancaman, dan dasar-dasar ethical hacking. Pelajari cara mengamankan sistem data Anda dan pahami lanskap ancaman siber masa kini.", R.drawable.ic_event, "Seminar")
    )

    fun getEvents(): List<Event> {
        return eventList
    }

    fun getEventById(id: Int): Event? {
        return eventList.find { it.id == id }
    }

    fun isEventRegistered(context: Context, id: Int): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val registeredSet = prefs.getStringSet(KEY_REGISTERED_EVENTS, emptySet()) ?: emptySet()
        return registeredSet.contains(id.toString())
    }

    fun registerEvent(context: Context, id: Int, register: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val registeredSet = prefs.getStringSet(KEY_REGISTERED_EVENTS, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (register) {
            registeredSet.add(id.toString())
        } else {
            registeredSet.remove(id.toString())
        }
        prefs.edit().putStringSet(KEY_REGISTERED_EVENTS, registeredSet).apply()
    }

    fun getRegisteredEvents(context: Context): List<Event> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val registeredSet = prefs.getStringSet(KEY_REGISTERED_EVENTS, emptySet()) ?: emptySet()
        val registeredIds = registeredSet.mapNotNull { it.toIntOrNull() }
        return eventList.filter { registeredIds.contains(it.id) }
    }
}