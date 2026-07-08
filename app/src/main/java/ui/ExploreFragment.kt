package com.example.eventkampus.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.eventkampus.R
import com.example.eventkampus.adapter.EventAdapter
import com.google.android.material.chip.ChipGroup
import com.example.eventkampus.data.EventRepository
import model.Event

class ExploreFragment : Fragment() {

    private lateinit var rvEvents: RecyclerView
    private lateinit var editSearch: EditText
    private lateinit var chipGroupCategory: ChipGroup
    private lateinit var txtEmptyState: TextView
    
    private lateinit var adapter: EventAdapter
    private var allEvents: List<Event> = emptyList()
    private var currentFilterCategory: String = "Semua"
    private var currentSearchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_explore, container, false)

        rvEvents = view.findViewById(R.id.rvEvents)
        editSearch = view.findViewById(R.id.editSearch)
        chipGroupCategory = view.findViewById(R.id.chipGroupCategory)
        txtEmptyState = view.findViewById(R.id.txtEmptyState)

        allEvents = EventRepository.getEvents()

        setupRecyclerView()
        setupSearch()
        setupFilters()

        return view
    }

    private fun setupRecyclerView() {
        adapter = EventAdapter(requireContext(), allEvents) { event ->
            val intent = Intent(requireContext(), EventDetailActivity::class.java).apply {
                putExtra("EVENT_ID", event.id)
            }
            startActivity(intent)
        }
        rvEvents.layoutManager = LinearLayoutManager(requireContext())
        rvEvents.adapter = adapter
    }

    private fun setupSearch() {
        editSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString() ?: ""
                filterEvents()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFilters() {
        chipGroupCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            currentFilterCategory = when (checkedId) {
                R.id.chipSeminar -> "Seminar"
                R.id.chipLomba -> "Lomba"
                R.id.chipWorkshop -> "Workshop"
                else -> "Semua"
            }
            filterEvents()
        }
    }

    private fun filterEvents() {
        val filtered = allEvents.filter { event ->
            val matchesCategory = (currentFilterCategory == "Semua" || event.kategori.equals(currentFilterCategory, ignoreCase = true))
            val matchesSearch = (event.namaEvent.contains(currentSearchQuery, ignoreCase = true) ||
                    event.penyelenggara.contains(currentSearchQuery, ignoreCase = true))
            matchesCategory && matchesSearch
        }

        adapter.updateData(filtered)

        if (filtered.isEmpty()) {
            txtEmptyState.visibility = View.VISIBLE
        } else {
            txtEmptyState.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        filterEvents()
    }
}
