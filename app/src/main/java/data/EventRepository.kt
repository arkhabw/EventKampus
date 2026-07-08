package com.example.eventkampus.data

import android.content.Context
import com.example.eventkampus.R
import model.Event

object EventRepository {

    private const val PREFS_NAME = "event_kampus_prefs"
    private const val KEY_REGISTERED_EVENTS = "registered_event_ids"

    private val eventList = listOf(
        Event(1, "Seminar Artificial Intelligence (AI)", "Informatika", "20 Mei 2026", "Aula Gedung A",
            "Seminar tentang kecerdasan buatan masa kini. Dapatkan pengetahuan mendalam mengenai Machine Learning, Deep Learning, Generative AI, dan bagaimana teknologi ini merevolusi berbagai sektor industri secara global.", R.drawable.img_seminar_banner, "Seminar"),

        Event(2, "Lomba Coding Nasional", "Himpunan TI", "25 Mei 2026", "Lab Komputer 3",
            "Kompetisi pemrograman skala nasional untuk mahasiswa. Uji kemampuan problem-solving, pemahaman struktur data, dan kecepatan merancang algoritma yang efisien dengan total hadiah belasan juta rupiah.", R.drawable.img_lomba_banner, "Lomba"),

        Event(3, "Workshop UI/UX Design", "Design Club", "30 Mei 2026", "Ruang Studio B",
            "Praktik langsung mendesain antarmuka aplikasi menarik menggunakan Figma. Pelajari prinsip dasar user-centered design, pembuatan wireframe, prototyping interaktif, hingga teknik usability testing bersama praktisi industri.", R.drawable.img_workshop_banner, "Workshop"),

        Event(4, "Seminar Cyber Security", "Informatika", "5 Juni 2026", "Aula Pascasarjana",
            "Membahas keamanan siber, pertahanan jaringan, dan ethical hacking. Pahami tren serangan siber terkini, teknik enkripsi modern, dan bagaimana melindungi data sensitif di infrastruktur cloud.", R.drawable.img_seminar_banner, "Seminar"),

        Event(5, "Lomba Mobile App Development", "Technopreneur Club", "12 Juni 2026", "Gedung D Lantai 2",
            "Tantangan membuat aplikasi mobile yang solutif dan inovatif untuk memecahkan masalah sosial di sekitar kita. Terbuka untuk tim dengan platform target Android atau iOS.", R.drawable.img_lomba_banner, "Lomba"),

        Event(6, "Hackathon Kampus 2026", "Pusat Inkubasi Bisnis", "18 Juni 2026", "Gedung Inkubator",
            "Ajang kolaborasi intensif selama 48 jam nonstop untuk merancang, mengode, dan mempresentasikan prototipe produk digital inovatif di depan para investor dan juri ahli.", R.drawable.img_lomba_banner, "Lomba"),

        Event(7, "Workshop Web Development (React)", "KSM Pemrograman", "25 Juni 2026", "Lab RPL",
            "Belajar membuat aplikasi web interaktif modern dari nol menggunakan React JS. Kuasai konsep state management, routing, integrasi API, serta tips and tricks melakukan deployment web app.", R.drawable.img_workshop_banner, "Workshop"),

        Event(8, "Seminar Blockchain & Web3", "Komunitas FinTech", "3 Juli 2026", "Ruang Seminar Utama",
            "Pengenalan teknologi rantai blok (blockchain), smart contracts, desentralisasi keuangan (DeFi), dan masa depan web terdesentralisasi (Web3). Cocok untuk pemula yang ingin terjun ke industri masa kini.", R.drawable.img_seminar_banner, "Seminar"),

        Event(9, "Lomba Desain Poster Kreatif", "UKM Kesenian", "10 Juli 2026", "Gedung Kesenian",
            "Kompetisi menuangkan ide kreatif dalam bentuk poster bertema kelestarian lingkungan hidup di era digital. Tunjukkan karya seni terbaik Anda dan menangkan sertifikat penghargaan beserta trofi.", R.drawable.img_lomba_banner, "Lomba")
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