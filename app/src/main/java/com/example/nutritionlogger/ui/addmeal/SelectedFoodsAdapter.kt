package com.example.nutritionlogger.ui.addmeal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nutritionlogger.data.MealFoodItem
import com.example.nutritionlogger.R

class SelectedFoodsAdapter(
    private val items: MutableList<MealFoodItem>,
    private val onDeleteClicked: (Int) -> Unit
) : RecyclerView.Adapter<SelectedFoodsAdapter.FoodViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selected_food, parent, false)
        return FoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val item = items[position]

        holder.txtFoodName.text = item.name
        holder.txtFoodGrams.text = "${item.grams} g"
        holder.txtFoodMacros.text =
            "Calories: ${item.calories} | Protein: ${item.protein}g | Carbs: ${item.carbs}g | Fats: ${item.fats}g"

        holder.btnDeleteFood.setOnClickListener {
            onDeleteClicked(position)
        }
    }

    override fun getItemCount(): Int = items.size

    inner class FoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtFoodName: TextView = view.findViewById(R.id.txtFoodName)
        val txtFoodGrams: TextView = view.findViewById(R.id.txtFoodGrams)
        val txtFoodMacros: TextView = view.findViewById(R.id.txtFoodMacros)
        val btnDeleteFood: TextView = view.findViewById(R.id.btnDeleteFood)
    }
}
