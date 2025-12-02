package com.example.nutritionlogger.ui.mealplanner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.nutritionlogger.data.MealDatabase
import com.example.nutritionlogger.data.MealRepository
import com.example.nutritionlogger.data.MealViewModel
import com.example.nutritionlogger.data.MealViewModelFactory
import com.example.nutritionlogger.databinding.FragmentMealDetailBinding
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

class MealDetailFragment : Fragment() {

    private var _binding: FragmentMealDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MealViewModel by viewModels {
        MealViewModelFactory(
            MealRepository(MealDatabase.getDatabase(requireContext()).mealDao())
        )
    }

    private val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMealDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mealId = arguments?.getInt("mealId") ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            val meal = viewModel.getMealById(mealId) ?: return@launch

            binding.textDetailName.text = meal.name
            binding.textDetailDateType.text =
                "${meal.date.format(dateFormatter)} • ${meal.type}"

            binding.textDetailCalories.text = "Calories: ${meal.calories}"
            binding.textDetailProtein.text = "Protein: ${meal.protein} g"
            binding.textDetailCarbs.text = "Carbs: ${meal.carbs} g"
            binding.textDetailFats.text = "Fats: ${meal.fats} g"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
