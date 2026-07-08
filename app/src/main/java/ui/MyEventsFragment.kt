package com.example.eventkampus.ui

import android.content.Intent
import android.os.Bundle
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

class MyEventsFragment : Fragment() {

    private lateinit var rvMyEvents: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: EventAdapter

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
        val registeredEvents = EventRepository.getRegisteredEvents(requireContext())
        adapter.updateData(registeredEvents)

        if (registeredEvents.isEmpty()) {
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
