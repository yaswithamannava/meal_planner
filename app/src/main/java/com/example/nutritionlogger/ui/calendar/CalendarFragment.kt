package com.example.nutritionlogger.ui.calendar
import com.example.nutritionlogger.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import android.widget.TextView
import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.nutritionlogger.databinding.FragmentCalendarBinding
import com.example.nutritionlogger.ui.calendar.CalendarViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
//import com.kizitonwose.calendar.core.daysOfWeek
import java.time.YearMonth
import java.time.LocalDate
//import com.kizitonwose.calendar.compose.WeekCalendar

//import com.kizitonwose.calendar.compose.HorizontalCalendar
//import com.kizitonwose.calendar.compose.HorizontalCalendar
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
class CalendarFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_calendar, container, false)

        val calendarView: CalendarView = root.findViewById(R.id.calendarView)

        // Optional: handle date selection
        calendarView.setOnDateChangeListener { view, year, month, dayOfMonth ->
            val selectedDate = "$dayOfMonth/${month + 1}/$year"
            Toast.makeText(requireContext(), "Selected: $selectedDate", Toast.LENGTH_SHORT).show()
        }

        return root
    }
}




/*
class CalendarFragment : Fragment() {
    private val viewModel: CalendarViewModel by viewModels()
    private lateinit var adapter: DayAdapter
    private var currentMonth: YearMonth = YearMonth.now()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.fragment_calendar, container, false)
        val monthTitle = root.findViewById<TextView>(R.id.monthTitle)
        val recyclerView: RecyclerView = root.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 7) // 7 days/week

        val adapter = DayAdapter(viewModel)
        recyclerView.adapter = adapter

        fun updateMonth() {
            showMonth(currentMonth)
            monthTitle.text = currentMonth.month.name.lowercase().replaceFirstChar {
                it.uppercase()
            } + " " + currentMonth.year
        }

        // Initial load
        updateMonth()

        root.findViewById<View>(R.id.prevMonthButton).setOnClickListener {
            currentMonth = currentMonth.minusMonths(1)
            updateMonth()
        }

        root.findViewById<View>(R.id.nextMonthButton).setOnClickListener {
            currentMonth = currentMonth.plusMonths(1)
            updateMonth()
        }
        return root
    }



    private fun showMonth(month: YearMonth) {
        val days = mutableListOf<LocalDate?>()

        // Fill empty cells at the start
        val firstDayOfWeek = month.atDay(1).dayOfWeek.value // Monday=1
        for (i in 1 until firstDayOfWeek) {
            days.add(null) // null = empty cell
        }

        // Fill actual days
        for (day in 1..month.lengthOfMonth()) {
            days.add(month.atDay(day))
        }

        // Fill empty cells at the end to complete the last week
        while (days.size % 7 != 0) {
            days.add(null)
        }

        adapter.submitList(days)
    }

    private fun generateMonthDays(): List<LocalDate> {
        val today = LocalDate.now()
        val start = today.withDayOfMonth(1)
        val end = today.withDayOfMonth(today.lengthOfMonth())
        val days = mutableListOf<LocalDate>()
        var current = start
        while (!current.isAfter(end)) {
            days.add(current)
            current = current.plusDays(1)
        }
        return days
    }
}

*/

/*
private val viewModel: CalendarViewModel by viewModels()

override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
): View {
    return ComposeView(requireContext()).apply {
        setContent {
            MaterialTheme {
                MealPlannerCalendarScreen(viewModel)
            }
        }
    }
}
}
*/
    /*
    private var _binding: FragmentCalendarBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        /*val calendarViewModel =
            ViewModelProvider(this).get(CalendarViewModel::class.java)*/

        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.calendarView.setOnDateChangeListener { view, year, month, day ->
            val selected = "$year-${month + 1}-$day"
            Toast.makeText(requireContext(), "Selected: $selected", Toast.LENGTH_SHORT).show()
        }


        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

     */


