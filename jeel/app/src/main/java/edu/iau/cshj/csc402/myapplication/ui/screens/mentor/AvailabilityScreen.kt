package edu.iau.cshj.csc402.myapplication.ui.screens.mentor

import androidx.compose.ui.tooling.preview.Preview
import edu.iau.cshj.csc402.myapplication.navigation.JeelWorkspace

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import edu.iau.cshj.csc402.myapplication.ui.components.*
import edu.iau.cshj.csc402.myapplication.ui.theme.*
import edu.iau.cshj.csc402.myapplication.state.*

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.text.SimpleDateFormat

@Composable
internal fun ColumnScope.AvailabilityScreen(state: JeelUiState) {
    with(state) {

        val days = listOf(
            "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
        )

        // Calculate the current week using Saudi Arabia time.
        val timeZone = TimeZone.getTimeZone("Asia/Riyadh")

        val calendar = Calendar.getInstance(timeZone)
        calendar.firstDayOfWeek = Calendar.MONDAY

        val daysSinceMonday =
            (calendar.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7

        calendar.add(Calendar.DAY_OF_MONTH, -daysSinceMonday)

        val weekStart = calendar.time

        calendar.add(Calendar.DAY_OF_MONTH, 6)

        val weekEnd = calendar.time

        val dateFormat = SimpleDateFormat(
            "d MMMM yyyy",
            Locale.ENGLISH
        )

        dateFormat.timeZone = timeZone

        val weekRange =
            "${dateFormat.format(weekStart)} – ${dateFormat.format(weekEnd)}"

        val daySlots = availabilitySlots.filter {
            it.dayOfWeek == selectedDay
        }.sortedBy { it.startTime }

        PageHead(
            "MANAGE AVAILABILITY",
            "Make room for mentorship",
            ::back
        )

        BodyText(
            "Choose a rhythm that works for you. Your availability repeats weekly."
        )

        Picker(
            "Time zone",
            "Arabia Standard Time (UTC+3)",
            listOf("Arabia Standard Time (UTC+3)")
        ) {}

        Heading("Weekly schedule preview", 18)

        Panel {
            BodyText(weekRange)

            Chips(days, selectedDay) {
                selectedDay = it
            }

            Caption(
                "$selectedDay selected · ${daySlots.size} available slots"
            )
        }

        Heading("Available days", 18)

        MultiChips(days, availableDays) {
            availableDays = it
            selectedDay = it.lastOrNull() ?: "Sun"
        }

        Heading("$selectedDay time slots", 18)

        if (selectedDay in availableDays) {

            if (daySlots.isEmpty()) {
                Info(
                    "No time slots yet",
                    "Add a time slot for $selectedDay."
                )
            }

            daySlots.forEach { slot ->
                Panel {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            BodyText(
                                "${slot.startTime} – ${slot.endTime}"
                            )
                            Caption("Available")
                        }

                        TextButton(
                            onClick = {
                                editSlot = slot.availabilityId
                                slotText = slot.startTime
                                slotEndText = slot.endTime
                                slotDialog = true
                            }
                        ) {
                            Text("Edit")
                        }

                        TextButton(
                            onClick = {
                                deletingSlotId = slot.availabilityId
                                confirmation = "delete"
                            }
                        ) {
                            Text(
                                "Delete",
                                color = Color(0xFFB36A60)
                            )
                        }
                    }
                }
            }

            Action(
                "+ Add new time slot",
                secondary = true
            ) {
                editSlot = -1
                slotText = "3:00 PM"
                slotEndText = "3:45 PM"
                slotDialog = true
                notice = ""
            }

        } else {
            Info(
                "No availability on $selectedDay",
                "Select this day above to add availability."
            )
        }

        Info(
            "Existing bookings stay in place",
            "Weekly availability changes apply only to new requests. Reschedule or cancel a booked session from its details."
        )

        var showSaveConfirmation by remember(
            availabilitySlots,
            availableDays
        ) {
            mutableStateOf(false)
        }

        Action("Save availability") {
            showSaveConfirmation = true
        }

        if (showSaveConfirmation) {
            val hasSavedSlots = availabilitySlots.isNotEmpty()

            Info(
                if (hasSavedSlots)
                    "Availability saved"
                else
                    "No time slots saved",

                if (hasSavedSlots)
                    "Your saved time slots repeat weekly."
                else
                    "Add a time slot and tap Save to make it available for booking."
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun AvailabilityScreenPreview() {
    JeelWorkspace(
        "Mentor",
        "",
        "",
        initialRoute = "availability"
    ) {}
}