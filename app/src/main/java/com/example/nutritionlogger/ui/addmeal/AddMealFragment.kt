package com.example.nutritionlogger.ui.addmeal

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.example.nutritionlogger.data.*
import com.example.nutritionlogger.data.api.FoodApiClient
import com.example.nutritionlogger.data.api.FoodDetailsResponse
import com.example.nutritionlogger.data.api.FoodItem
import com.example.nutritionlogger.databinding.FragmentAddMealBinding
import kotlinx.coroutines.*
import java.time.LocalDate
import kotlin.math.roundToInt
import android.util.Log


class AddMealFragment : Fragment() {

    private var _binding: FragmentAddMealBinding? = null
    private val binding get() = _binding!!

    private lateinit var searchAdapter: FoodSearchAdapter
    private lateinit var selectedAdapter: SelectedFoodsAdapter

    private val selectedFoods = mutableListOf<MealFoodItem>()

    private val viewModel: MealViewModel by viewModels {
        MealViewModelFactory(
            MealRepository(MealDatabase.getDatabase(requireContext()).mealDao())
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddMealBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        // --- Meal Type Spinner ---
        val mealTypeAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            MealType.entries.map { it.name }
        )
        mealTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMealType.adapter = mealTypeAdapter

        // --- Food Search Results ---
        searchAdapter = FoodSearchAdapter { food ->
            showGramInputDialog(food)
        }

        binding.recyclerSearchResults.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerSearchResults.adapter = searchAdapter

        // --- Selected Foods List ---
        selectedAdapter = SelectedFoodsAdapter(
            items = selectedFoods,
            onDeleteClicked = { position ->
                selectedFoods.removeAt(position)
                selectedAdapter.notifyItemRemoved(position)
            }
        )

        binding.recyclerSelectedFoods.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerSelectedFoods.adapter = selectedAdapter

        // --- Search Bar ---
        binding.inputSearchFood.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) {
                if (!text.isNullOrEmpty()) searchFoods(text.toString())
            }
        })

        // --- Save Meal Button ---
        binding.buttonSaveMeal.setOnClickListener {
            showSaveMealDialog()
        }

    }

    private fun searchFoods(query: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Call the API
                val response = FoodApiClient.api.searchFoods(query)

                // Debug log
                Log.d("SearchAPI", "Response: $response")

                // Some APIs return "foods", others return "searchResults"
                val foods = response.foods ?: emptyList()

                // Update RecyclerView on main thread
                withContext(Dispatchers.Main) {
                    searchAdapter.submitList(foods)
                }

            } catch (e: Exception) {
                Log.e("SearchAPI", "Error searching foods: ${e.localizedMessage}")
                e.printStackTrace()

        }
        }
    }



    private fun showGramInputDialog(food: FoodItem) {
        val input = EditText(requireContext()).apply {
            hint = "Amount in grams"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        AlertDialog.Builder(requireContext())
            .setTitle(food.description)
            .setMessage("Enter grams eaten:")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val grams = input.text.toString().toDoubleOrNull()
                if (grams != null && grams > 0) {
                    fetchFoodDetails(food, grams)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun fetchFoodDetails(food: FoodItem, grams: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val details = FoodApiClient.api.getFoodDetails(food.fdcId)

                Log.d("NUTRIENTS", details.foodNutrients?.joinToString("\n") {
                    it.nutrient?.name ?: "null"
                } ?: "NO NUTRIENTS")



                val item = MealFoodItem(
                    name = food.description,
                    grams = grams,
                    calories = calculate(details, arrayOf("Energy", "Energy (Atwater General Factors)"), grams),
                    protein = calculate(details, arrayOf("Protein"), grams),
                    carbs = calculate(details, arrayOf("Carbohydrate, by difference", "Carbohydrates"), grams),
                    fats = calculate(details, arrayOf("Total lipid (fat)", "Total Fat"), grams)
                )

                selectedFoods.add(item)

                withContext(Dispatchers.Main) {
                    selectedAdapter.notifyItemInserted(selectedFoods.size - 1)
                }

            } catch (e: Exception) {
                e.printStackTrace()


            }
        }
    }


    private fun showSaveMealDialog() {
        if (selectedFoods.isEmpty()) {
            android.widget.Toast.makeText(
                requireContext(),
                "Add some foods to the meal first",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }

        val input = EditText(requireContext()).apply {
            hint = "Meal name (e.g. Chicken Bowl)"
            inputType = InputType.TYPE_CLASS_TEXT
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Save Meal")
            .setMessage("Enter a name for this meal")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val mealName = input.text.toString().ifBlank { "Custom Meal" }
                saveEntireMeal(mealName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }



    private fun calculate(
        details: FoodDetailsResponse,
        names: Array<String>,
        grams: Double
    ): Int {

        val nutrient = details.foodNutrients
            ?.firstOrNull { fn ->
                val n = fn.nutrient?.name ?: return@firstOrNull false
                names.any { possible -> n.contains(possible, ignoreCase = true) }
            }

        val per100g = nutrient?.amount ?: 0.0

        val scaled = per100g * (grams / 100.0)
        return scaled.toInt()
    }


    private fun saveEntireMeal(mealName: String) {
        if (selectedFoods.isEmpty()) return

        val totalCalories = selectedFoods.sumOf { it.calories }
        val totalProtein = selectedFoods.sumOf { it.protein }
        val totalCarbs = selectedFoods.sumOf { it.carbs }
        val totalFats = selectedFoods.sumOf { it.fats }

        val mealType = MealType.valueOf(binding.spinnerMealType.selectedItem.toString())

        val meal = MealEntity(
            name = mealName,         // 👈 now uses the name from dialog
            calories = totalCalories,
            protein = totalProtein,
            carbs = totalCarbs,
            fats = totalFats,
            type = mealType,
            date = LocalDate.now()
        )

        viewModel.addMeal(meal)
        findNavController().popBackStack()   // goes back to Meals tab
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
