package com.example.nutritionlogger.ui.mealplanner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nutritionlogger.R
import com.example.nutritionlogger.data.MealEntity
import java.time.format.DateTimeFormatter

class MealListAdapter(
    private val onMealClicked: (MealEntity) -> Unit
) : RecyclerView.Adapter<MealListAdapter.MealViewHolder>() {

    private var meals: List<MealEntity> = emptyList()

    private val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

    fun submit(newMeals: List<MealEntity>) {
        meals = newMeals
        notifyDataSetChanged()
    }

    class MealViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val date: TextView = view.findViewById(R.id.textMealDate)
        val name: TextView = view.findViewById(R.id.textMealName)
        val nutrients: TextView = view.findViewById(R.id.textMealNutrients)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meal, parent, false)
        return MealViewHolder(view)
    }

    override fun getItemCount(): Int = meals.size

    override fun onBindViewHolder(holder: MealViewHolder, position: Int) {
        val meal = meals[position]

        // Name + macros
        holder.name.text = "${meal.type} - ${meal.name}"
        holder.nutrients.text =
            "${meal.calories} kcal | P:${meal.protein}g  C:${meal.carbs}g  F:${meal.fats}g"

        // Date header logic
        val showDateHeader =
            position == 0 || meal.date != meals[position - 1].date

        if (showDateHeader) {
            holder.date.visibility = View.VISIBLE
            holder.date.text = meal.date.format(dateFormatter)
        } else {
            holder.date.visibility = View.GONE
        }

        // Click → open detail screen
        holder.itemView.setOnClickListener {
            onMealClicked(meal)
        }
    }
}
