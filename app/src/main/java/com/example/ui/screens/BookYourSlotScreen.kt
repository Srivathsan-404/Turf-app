package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TurfRepository
import com.example.model.BookingDraft
import com.example.model.StableList
import com.example.model.TimeSlotOption
import com.example.model.TurfStation
import com.example.model.toStableList
import com.example.ui.theme.BookSlotAccent
import com.example.ui.theme.BookSlotDark
import com.example.ui.theme.BookSlotTint
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.MutedCalendarText
import com.example.ui.theme.SoftLavenderBg
import com.example.ui.theme.SoftLavenderSurface
import com.example.ui.theme.SubtleBorder
import java.util.Calendar
import java.util.Locale

@Immutable
private data class CalendarDayCell(
    val dayNumber: Int,
    val isCurrentMonth: Boolean,
    val isEnabled: Boolean,
    val year: Int,
    val monthZeroBased: Int,
    val dayOfWeekShort: String
)

private val WeekDayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private val MonthFullNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)
private val MonthShortNames = listOf(
    "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
    "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
)

@Composable
fun BookYourSlotScreen(
    turf: TurfStation,
    initialDraft: BookingDraft,
    onBackClick: () -> Unit,
    onConfirmSlot: (
        dayOfWeek: String,
        dayOfMonth: Int,
        monthShort: String,
        monthName: String,
        year: Int,
        timeSlot: TimeSlotOption,
        peopleCount: Int
    ) -> Unit
) {
    val today = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val minYear = remember(today) { today.get(Calendar.YEAR) }
    val minMonth = remember(today) { today.get(Calendar.MONTH) }
    val todayDay = remember(today) { today.get(Calendar.DAY_OF_MONTH) }

    var displayedYear by remember {
        mutableIntStateOf(initialDraft.year.coerceAtLeast(minYear))
    }
    var displayedMonth by remember {
        val initMonth = MonthFullNames.indexOf(initialDraft.monthName).takeIf { it >= 0 } ?: minMonth
        mutableIntStateOf(
            if (displayedYear == minYear) initMonth.coerceAtLeast(minMonth) else initMonth
        )
    }

    var selectedYear by remember { mutableIntStateOf(displayedYear) }
    var selectedMonth by remember { mutableIntStateOf(displayedMonth) }
    var selectedDay by remember {
        mutableIntStateOf(
            if (selectedYear == minYear && selectedMonth == minMonth) {
                initialDraft.dayOfMonth.coerceAtLeast(todayDay)
            } else {
                initialDraft.dayOfMonth
            }
        )
    }

    var selectedSlot by remember { mutableStateOf(initialDraft.timeSlot) }
    var selectedPeople by remember { mutableIntStateOf(initialDraft.peopleCount) }

    val calendarWeeks = remember(displayedYear, displayedMonth, minYear, minMonth, todayDay) {
        buildMonthGrid(displayedYear, displayedMonth, minYear, minMonth, todayDay)
    }

    val selectedDayOfWeekIndex = remember(selectedYear, selectedMonth, selectedDay) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth)
            set(Calendar.DAY_OF_MONTH, selectedDay)
        }.get(Calendar.DAY_OF_WEEK) - 1
    }

    val canGoPrevMonth = displayedYear > minYear || (displayedYear == minYear && displayedMonth > minMonth)
    val peopleRows = remember { TurfRepository.peopleCountOptions.chunked(5).map { it.toStableList() }.toStableList() }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftLavenderBg,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("book_slot_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Back",
                            tint = BookSlotDark,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Book Your Slot",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = BookSlotDark
                )
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BookSlotDark,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            val dow = WeekDayLabels.getOrElse(selectedDayOfWeekIndex) { "Wed" }
                            onConfirmSlot(
                                dow,
                                selectedDay,
                                MonthShortNames[selectedMonth],
                                MonthFullNames[selectedMonth],
                                selectedYear,
                                selectedSlot,
                                selectedPeople
                            )
                        }
                        .testTag("book_slot_confirm_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 28.dp, end = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Confirm Booking",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(LavenderAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = BookSlotDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Monthly Calendar Card
            item(key = "calendar_card", contentType = "calendar_card") {
                val monthTitle = if (displayedYear == minYear) {
                    MonthFullNames[displayedMonth]
                } else {
                    "${MonthFullNames[displayedMonth]} $displayedYear"
                }

                CalendarCard(
                    monthTitle = monthTitle,
                    canGoPrevMonth = canGoPrevMonth,
                    weeks = calendarWeeks,
                    selectedYear = selectedYear,
                    selectedMonth = selectedMonth,
                    selectedDay = selectedDay,
                    activeWeekdayIndex = if (displayedYear == selectedYear && displayedMonth == selectedMonth) {
                        selectedDayOfWeekIndex
                    } else {
                        -1
                    },
                    onPrevMonth = {
                        if (canGoPrevMonth) {
                            if (displayedMonth == 0) {
                                displayedMonth = 11
                                displayedYear -= 1
                            } else {
                                displayedMonth -= 1
                            }
                        }
                    },
                    onNextMonth = {
                        if (displayedMonth == 11) {
                            displayedMonth = 0
                            displayedYear += 1
                        } else {
                            displayedMonth += 1
                        }
                    },
                    onSelectDay = { cell ->
                        if (cell.isEnabled) {
                            selectedYear = cell.year
                            selectedMonth = cell.monthZeroBased
                            selectedDay = cell.dayNumber
                        }
                    }
                )
            }

            // 2. Time Slot Section Header + Container Card
            item(key = "time_slot_section", contentType = "time_slot_section") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Time Slot",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = BookSlotDark
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SubtleBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TurfRepository.slotOptions.forEach { slot ->
                                val isSelected = slot.id == selectedSlot.id
                                TimeSlotCardItem(
                                    slot = slot,
                                    isSelected = isSelected,
                                    onClick = { selectedSlot = slot }
                                )
                            }
                        }
                    }
                }
            }

            // 3. No. of People Selector
            item(key = "people_section", contentType = "people_section") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "No. of People",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = BookSlotDark
                        )
                        Text(
                            text = turf.detailTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        peopleRows.forEach { rowValues ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowValues.forEach { count ->
                                    val isSelected = count == selectedPeople
                                    val label = count.toString().padStart(2, '0')
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) BookSlotDark else SoftLavenderSurface,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isSelected) BookSlotDark else SubtleBorder
                                        ),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable { selectedPeople = count }
                                            .testTag("people_chip_$label")
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontSize = 14.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (isSelected) Color.White else BookSlotDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun CalendarCard(
    monthTitle: String,
    canGoPrevMonth: Boolean,
    weeks: StableList<StableList<CalendarDayCell>>,
    selectedYear: Int,
    selectedMonth: Int,
    selectedDay: Int,
    activeWeekdayIndex: Int,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (CalendarDayCell) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SubtleBorder),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            // Month navigation row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    enabled = canGoPrevMonth,
                    modifier = Modifier.testTag("calendar_prev_month")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "Previous month",
                        tint = if (canGoPrevMonth) BookSlotDark else MutedCalendarText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = BookSlotDark
                )

                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.testTag("calendar_next_month")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Next month",
                        tint = BookSlotDark,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Weekday headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeekDayLabels.forEachIndexed { index, label ->
                    val isActiveDay = index == activeWeekdayIndex
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = if (isActiveDay) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isActiveDay) BookSlotDark else InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Calendar week rows
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                weeks.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        week.forEach { cell ->
                            val isSelected = cell.isCurrentMonth &&
                                cell.year == selectedYear &&
                                cell.monthZeroBased == selectedMonth &&
                                cell.dayNumber == selectedDay

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) BookSlotDark else Color.Transparent)
                                        .clickable(enabled = cell.isEnabled) { onSelectDay(cell) }
                                        .testTag(
                                            if (cell.isCurrentMonth) "calendar_day_${cell.dayNumber}" else "calendar_adjacent_${cell.dayNumber}"
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cell.dayNumber.toString(),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = when {
                                            isSelected -> Color.White
                                            !cell.isCurrentMonth || !cell.isEnabled -> MutedCalendarText
                                            else -> BookSlotDark
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeSlotCardItem(
    slot: TimeSlotOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) BookSlotTint else SoftLavenderSurface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) BookSlotDark else Color.Transparent
        ),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("time_slot_${slot.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = slot.displayLabel,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) BookSlotDark else BookSlotAccent
            )

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected time slot",
                    tint = BookSlotDark,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun buildMonthGrid(
    year: Int,
    monthZeroBased: Int,
    minYear: Int,
    minMonth: Int,
    minDay: Int
): StableList<StableList<CalendarDayCell>> {
    val firstDayCal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val startOffset = firstDayCal.get(Calendar.DAY_OF_WEEK) - 1 // Sunday = 0
    val daysInMonth = firstDayCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val prevMonthCal = (firstDayCal.clone() as Calendar).apply {
        add(Calendar.MONTH, -1)
    }
    val daysInPrevMonth = prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val prevYear = prevMonthCal.get(Calendar.YEAR)
    val prevMonth = prevMonthCal.get(Calendar.MONTH)

    val nextMonthCal = (firstDayCal.clone() as Calendar).apply {
        add(Calendar.MONTH, 1)
    }
    val nextYear = nextMonthCal.get(Calendar.YEAR)
    val nextMonth = nextMonthCal.get(Calendar.MONTH)

    val totalCells = if (startOffset + daysInMonth > 35) 42 else 35
    val cells = ArrayList<CalendarDayCell>(totalCells)

    for (i in 0 until totalCells) {
        val dayIndex = i - startOffset + 1
        val weekday = WeekDayLabels[i % 7]
        when {
            dayIndex <= 0 -> {
                cells.add(
                    CalendarDayCell(
                        dayNumber = daysInPrevMonth + dayIndex,
                        isCurrentMonth = false,
                        isEnabled = false,
                        year = prevYear,
                        monthZeroBased = prevMonth,
                        dayOfWeekShort = weekday
                    )
                )
            }
            dayIndex > daysInMonth -> {
                cells.add(
                    CalendarDayCell(
                        dayNumber = dayIndex - daysInMonth,
                        isCurrentMonth = false,
                        isEnabled = false,
                        year = nextYear,
                        monthZeroBased = nextMonth,
                        dayOfWeekShort = weekday
                    )
                )
            }
            else -> {
                val isPast = year < minYear ||
                    (year == minYear && monthZeroBased < minMonth) ||
                    (year == minYear && monthZeroBased == minMonth && dayIndex < minDay)
                cells.add(
                    CalendarDayCell(
                        dayNumber = dayIndex,
                        isCurrentMonth = true,
                        isEnabled = !isPast,
                        year = year,
                        monthZeroBased = monthZeroBased,
                        dayOfWeekShort = weekday
                    )
                )
            }
        }
    }

    return cells.chunked(7).map { it.toStableList() }.toStableList()
}
