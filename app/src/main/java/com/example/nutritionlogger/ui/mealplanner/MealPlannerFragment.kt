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

class MealPlannerFragment : Fragment() {

    private var _binding: FragmentMealPlannerBinding? = null
    private val binding get() = _binding!!

    private lateinit var mealsAdapter: MealListAdapter
    private lateinit var dateAdapter: DateAdapter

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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
