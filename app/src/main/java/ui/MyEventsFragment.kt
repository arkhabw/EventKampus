package com.example.eventkampus.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.eventkampus.R
import com.example.eventkampus.adapter.EventAdapter
import com.example.eventkampus.data.EventRepository
import com.example.eventkampus.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyEventsFragment : Fragment() {

    private lateinit var rvMyEvents: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: EventAdapter

    private val PREFS_NAME = "event_kampus_prefs"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_my_events, container, false)

        rvMyEvents = view.findViewById(R.id.rvMyEvents)
        layoutEmpty = view.findViewById(R.id.layoutEmpty)

        setupRecyclerView()

        return view
    }

    private fun setupRecyclerView() {
        adapter = EventAdapter(requireContext(), emptyList()) { event ->
            val intent = Intent(requireContext(), EventDetailActivity::class.java).apply {
                putExtra("EVENT_ID", event.id)
            }
            startActivity(intent)
        }
        rvMyEvents.layoutManager = LinearLayoutManager(requireContext())
        rvMyEvents.adapter = adapter
    }

    private fun loadRegisteredEvents() {
        // Tampilkan data lokal secara instan (Offline-first)
        val registeredEvents = EventRepository.getRegisteredEvents(requireContext())
        updateUi(registeredEvents)

        // Sinkronisasi data dari server
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val userId = prefs.getString("user_id", "") ?: ""

        if (userId.isNotEmpty()) {
            ApiClient.service.getRegisteredEvents(userId)
                .enqueue(object : Callback<List<Int>> {
                    override fun onResponse(call: Call<List<Int>>, response: Response<List<Int>>) {
                        if (response.isSuccessful && response.body() != null) {
                            val serverRegisteredIds = response.body()!!
                            
                            // Perbarui cache lokal dengan data server
                            val registeredSet = serverRegisteredIds.map { it.toString() }.toSet()
                            prefs.edit().putStringSet("registered_event_ids", registeredSet).apply()

                            // Muat ulang data terupdate dari cache lokal
                            val updatedEvents = EventRepository.getRegisteredEvents(requireContext())
                            updateUi(updatedEvents)
                            Log.d("MyEventsFragment", "Synced events history from server successfully")
                        }
                    }

                    override fun onFailure(call: Call<List<Int>>, t: Throwable) {
                        Log.e("MyEventsFragment", "Failed to fetch registrations from server: ${t.message}")
                    }
                })
        }
    }

    private fun updateUi(events: List<model.Event>) {
        adapter.updateData(events)

        if (events.isEmpty()) {
            layoutEmpty.visibility = View.VISIBLE
            rvMyEvents.visibility = View.GONE
        } else {
            layoutEmpty.visibility = View.GONE
            rvMyEvents.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        loadRegisteredEvents()
    }
}
