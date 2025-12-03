package com.example.nutritionlogger.ui.mealplanner

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.nutritionlogger.databinding.ItemDateBinding
import java.time.LocalDate

class DateAdapter(
    private val days: List<LocalDate>,
    private val onDateClicked: (LocalDate) -> Unit
) : RecyclerView.Adapter<DateAdapter.DateViewHolder>() {

    private var selectedDate: LocalDate = LocalDate.now()

    inner class DateViewHolder(val binding: ItemDateBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
        val binding = ItemDateBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
        val date = days[position]

        holder.binding.textDayNumber.text = date.dayOfMonth.toString()
        holder.binding.textDayName.text   = date.dayOfWeek.toString().take(3)

        // simple highlight
        holder.binding.root.alpha = if (date == selectedDate) 1f else 0.4f

        holder.binding.root.setOnClickListener {
            selectedDate = date
            notifyDataSetChanged()
            onDateClicked(date)
        }
    }

    override fun getItemCount(): Int = days.size
}
