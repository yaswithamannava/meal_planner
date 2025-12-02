package com.example.nutritionlogger.ui.addmeal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.nutritionlogger.data.api.FoodItem
import com.example.nutritionlogger.databinding.ItemFoodSearchBinding

// Adapter now takes a click listener so we know which FoodItem was tapped
class FoodSearchAdapter(
    private val onItemClick: (FoodItem) -> Unit
) : RecyclerView.Adapter<FoodSearchAdapter.ViewHolder>() {

    private val items = mutableListOf<FoodItem>()

    fun submitList(list: List<FoodItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFoodSearchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    inner class ViewHolder(
        private val binding: ItemFoodSearchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FoodItem) {
            binding.textName.text = item.description

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}
