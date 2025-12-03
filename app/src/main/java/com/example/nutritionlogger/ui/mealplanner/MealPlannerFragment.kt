package com.example.nutritionlogger.ui.mealplanner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.example.nutritionlogger.R
import com.example.nutritionlogger.data.MealDatabase
import com.example.nutritionlogger.data.MealRepository
import com.example.nutritionlogger.data.MealViewModel
import com.example.nutritionlogger.data.MealViewModelFactory
import com.example.nutritionlogger.databinding.FragmentMealPlannerBinding
import java.time.LocalDate   // 👈 IMPORTANT
import com.example.nutritionlogger.data.MealNote
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import android.app.AlertDialog
import android.widget.EditText
import android.text.InputType
import android.util.Log
import java.time.format.DateTimeFormatter
import android.widget.Toast

class MealPlannerFragment : Fragment() {

    private var _binding: FragmentMealPlannerBinding? = null
    private val binding get() = _binding!!

    private lateinit var mealsAdapter: MealListAdapter
    private lateinit var dateAdapter: DateAdapter

    // Notes functionality
    private val db = FirebaseFirestore.getInstance()
    private val currentUser = Firebase.auth.currentUser
    private var selectedDateString = ""
    private var mealNotes = mutableListOf<MealNote>()

    private val viewModel: MealViewModel by viewModels {
        MealViewModelFactory(
            MealRepository(MealDatabase.getDatabase(requireContext()).mealDao())
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMealPlannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun generateDays(): List<LocalDate> {
        val today = LocalDate.now()
        return (0..13).map { today.minusDays(it.toLong()) }.reversed()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Init meals adapter (PASS onMealClicked)
        mealsAdapter = MealListAdapter { meal ->
            val bundle = Bundle().apply {
                putInt("mealId", meal.id)
            }
            findNavController().navigate(R.id.mealDetailFragment, bundle)
        }

        binding.recyclerViewMeals.layoutManager =
            LinearLayoutManager(requireContext())
        binding.recyclerViewMeals.adapter = mealsAdapter


        // ---------- 2) Setup week strip at top ----------
        val today = LocalDate.now()
        val weekDays: List<LocalDate> = (0..6).map { today.plusDays(it.toLong()) }

        dateAdapter = DateAdapter(weekDays) { selectedDate ->
            viewModel.setSelectedDate(selectedDate)
            // Also load notes for the selected date
            selectedDateString = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
            loadNotesForDate(selectedDateString)
            updateNotesButton()
        }
        binding.recyclerViewDates.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = dateAdapter
        }

        // Make sure ViewModel starts on today
        viewModel.setSelectedDate(today)

        // ---------- 3) Observe meals for SELECTED date ----------
        viewModel.mealsForSelectedDate.observe(viewLifecycleOwner) { meals ->
            // update list
            mealsAdapter.submit(meals)

            // update summary totals
            val totalCalories = meals.sumOf { it.calories }
            val totalProtein = meals.sumOf { it.protein }
            val totalCarbs   = meals.sumOf { it.carbs }
            val totalFats    = meals.sumOf { it.fats }

            binding.textSummaryCalories.text = "Calories: $totalCalories"
            binding.textSummaryProtein.text  = "Protein: ${totalProtein} g"
            binding.textSummaryCarbs.text    = "Carbs: ${totalCarbs} g"
            binding.textSummaryFats.text     = "Fats: ${totalFats} g"
        }

        // ---------- 4) Add Meal FAB ----------
        binding.fabAddMeal.setOnClickListener {
            findNavController().navigate(R.id.addMealFragment)
        }

        // ---------- 5) Notes functionality ----------
        binding.btnAddNote.setOnClickListener {
            if (mealNotes.isEmpty()) {
                showAddNoteDialog()
            } else {
                showNotesListDialog()
            }
        }

        // Initialize with today's date and load notes
        selectedDateString = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        loadNotesForDate(selectedDateString)
    }

    private fun loadNotesForDate(dateString: String) {
        currentUser?.let { user ->
            db.collection("meal_notes")
                .whereEqualTo("uid", user.uid)
                .whereEqualTo("date", dateString)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("MealNotes", "Error loading notes: ${error.message}")
                        return@addSnapshotListener
                    }

                    mealNotes.clear()
                    snapshot?.documents?.forEach { document ->
                        val note = MealNote(
                            id = document.id,
                            text = document.getString("text") ?: "",
                            uid = document.getString("uid") ?: "",
                            date = document.getString("date") ?: "",
                            timestamp = document.getLong("timestamp") ?: 0L,
                            lastUpdated = document.getLong("lastUpdated") ?: 0L
                        )
                        mealNotes.add(note)
                    }
                    updateNotesButton()
                }
        }
    }

    private fun updateNotesButton() {
        val notesCount = mealNotes.size
        binding.btnAddNote.text = if (notesCount == 0) {
            "Add Note for $selectedDateString"
        } else {
            "View Notes ($notesCount) for $selectedDateString"
        }
    }

    private fun showAddNoteDialog() {
        val input = EditText(requireContext()).apply {
            hint = "Enter meal planning note..."
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 3
            maxLines = 5
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Add Meal Note")
            .setMessage("Add a note for $selectedDateString")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val noteText = input.text.toString().trim()
                if (noteText.isNotEmpty()) {
                    saveNote(noteText)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showNotesListDialog() {
        val noteTexts = mealNotes.map { "${it.text}\n" }.joinToString("\n")

        AlertDialog.Builder(requireContext())
            .setTitle("Meal Notes for $selectedDateString")
            .setMessage(noteTexts.ifEmpty { "No notes yet" })
            .setPositiveButton("Add New Note") { _, _ ->
                showAddNoteDialog()
            }
            .setNeutralButton("Close", null)
            .show()
    }

    private fun saveNote(noteText: String) {
        currentUser?.let { user ->
            val noteData = hashMapOf(
                "text" to noteText,
                "uid" to user.uid,
                "date" to selectedDateString,
                "timestamp" to System.currentTimeMillis(),
                "lastUpdated" to System.currentTimeMillis()
            )

            db.collection("meal_notes")
                .add(noteData)
                .addOnSuccessListener {
                    Toast.makeText(context, "Note saved successfully!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Failed to save note: ${e.message}", Toast.LENGTH_SHORT).show()
                    Log.e("MealNotes", "Error saving note: ${e.message}")
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}