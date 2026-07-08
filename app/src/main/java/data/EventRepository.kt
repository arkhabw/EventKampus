package com.example.eventkampus.data

import com.example.eventkampus.R
import model.Event

object EventRepository {

    private val eventList = listOf(
        Event(1, "Seminar AI", "Informatika", "20 Mei 2026", "Aula A",
            "Seminar tentang AI terbaru", R.drawable.ic_event, "Seminar"),

        Event(2, "Lomba Coding", "Himpunan TI", "25 Mei 2026", "Lab 1",
            "Kompetisi coding tingkat kampus", R.drawable.ic_event, "Lomba"),

        Event(3, "Workshop UI/UX", "Design Club", "30 Mei 2026", "Ruang B",
            "Belajar UI/UX dari dasar", R.drawable.ic_event, "Workshop"),

        Event(4, "Seminar Cyber Security", "Informatika", "5 Juni 2026", "Aula B",
            "Keamanan jaringan dan hacking", R.drawable.ic_event, "Seminar")
    )

    fun getEvents(): List<Event> {
        return eventList
    }

    fun getEventById(id: Int): Event? {
        return eventList.find { it.id == id }
    }
}