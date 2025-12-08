package com.example.nutritionlogger.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.nutritionlogger.databinding.FragmentNotificationsBinding
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nutritionlogger.databinding.ItemDayBinding
import java.time.LocalDate
import android.app.AlertDialog
import android.graphics.Color


class DayAdapter(
    private val viewModel: CalendarViewModel
) : ListAdapter<LocalDate, DayAdapter.DayViewHolder>(DIFF_CALLBACK) {

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<LocalDate>() {
            override fun areItemsTheSame(oldItem: LocalDate, newItem: LocalDate) =
                oldItem == newItem

            override fun areContentsTheSame(oldItem: LocalDate, newItem: LocalDate) =
                oldItem == newItem
        }
    }

    inner class DayViewHolder(val binding: ItemDayBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemDayBinding.inflate(inflater, parent, false)
        return DayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val day = getItem(position)

        if (day == null) {
            // Empty cell
            holder.binding.dayText.text = ""
            holder.binding.root.setBackgroundColor(Color.TRANSPARENT)
            holder.binding.root.setOnClickListener(null)
        } else {
            holder.binding.dayText.text = day.dayOfMonth.toString()

            val selection = viewModel.daySelection[day]
            holder.binding.root.setBackgroundColor(
                when (selection) {
                    true -> Color.GREEN
                    false -> Color.RED
                    else -> Color.TRANSPARENT
                }
            )

            // Handle click
            holder.binding.root.setOnClickListener {
                AlertDialog.Builder(holder.itemView.context)
                    .setTitle("Select Yes or No")
                    .setMessage("Did you meet your goal today? ${day.dayOfMonth}/${day.monthValue}/${day.year}?")
                    .setPositiveButton("Yes") { dialog, _ ->
                        viewModel.setDaySelection(day, true)
                        notifyItemChanged(position)
                        dialog.dismiss()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        viewModel.setDaySelection(day, false)
                        notifyItemChanged(position)
                        dialog.dismiss()
                    }
                    .show()
            }
        }
    }
}

