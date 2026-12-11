package edu.iau.cshj.csc402.myapplication.ui.screens.mentee

import androidx.compose.ui.tooling.preview.Preview
import edu.iau.cshj.csc402.myapplication.navigation.JeelWorkspace

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import edu.iau.cshj.csc402.myapplication.data.*
import edu.iau.cshj.csc402.myapplication.ui.components.*
import edu.iau.cshj.csc402.myapplication.ui.theme.*
import edu.iau.cshj.csc402.myapplication.state.*

@Composable
internal fun ColumnScope.MentorDetailScreen(state:JeelUiState) {
    with(state){
        PageHead("EXPLORE · PROFILE","Meet your mentor",::back,trailing={
            TextButton(onClick={
            }){
                Text(if(mentorIndex in savedMentors)"★" else "☆",fontSize=25.sp)
            }
        })
        ProfileHero(
            name = selectedMentor.name,
            subtitle = selectedMentor.job,
            image = selectedMentor.image,
            badge = "Verified mentor",
            photoUri = selectedMentor.photoUri,
            avatarColorHex = selectedMentor.avatarColorHex
        )
        Chips(listOf(selectedMentor.area,"${selectedMentor.years} years of experience"),""){
        }
        val mentorReviews = selectedMentorSessions.filter { it.rating != null }

        val averageRating = if (mentorReviews.isEmpty()) {
            "—"
        } else {
            String.format(
                Locale.US,
                "%.1f",
                mentorReviews.mapNotNull { it.rating }.average()
            )
        }

        Stats(
            listOf(
                "$averageRating ★" to "${mentorReviews.size} reviews",

                selectedMentorSessions.count { it.status == "Completed" }
                    .toString() to "Sessions guided",

                selectedMentor.years.toString() to "Years of experience"
            )
        )
        Heading("About ${selectedMentor.name.removePrefix("Dr. ").substringBefore(' ')}", 18)

        BodyText(
            selectedMentor.bio.ifBlank {
                "No professional bio added yet."
            }
        )

        Heading("Skills & expertise", 18)

        val savedSkills = mentorProfiles
            .firstOrNull { it.mentorId == selectedRoomMentorId }
            ?.savedExpertise()
            .orEmpty()

        if (savedSkills.isNotEmpty()) {
            Chips(savedSkills, "") {}
        } else {
            BodyText("No skills added yet.")
        }
        Heading("Areas of mentorship", 18)

        if (selectedMentor.tags.isNotEmpty()) {
            Panel {
                selectedMentor.tags.forEach { topic ->
                    BodyText("• $topic")
                }
            }
        } else {
            BodyText("No mentorship topics added yet.")
        }
        Heading("Reviews", 18)

        if (mentorReviews.isEmpty()) {
            Info(
                "No reviews yet",
                "Reviews will appear here after mentees rate completed sessions."
            )
        } else {
            mentorReviews.forEach { review ->
                Panel {
                    BodyText("${review.rating} out of 5 stars")

                    if (review.feedback.isNotBlank()) {
                        BodyText(review.feedback)
                    }
                }
            }
        }
        val days = bookingAvailabilitySlots
            .filter { it.mentorId == selectedRoomMentorId }
            .map { it.dayOfWeek }
            .toSet()
        val dates = buildList {
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Riyadh"))
            repeat(21) {
                val weekday = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.ENGLISH)
                if (weekday in days && size < 3) {
                    add(calendar.clone() as Calendar)
                }
                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        val labels = dates.map { day ->
            val weekday = day.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.ENGLISH)
            "$weekday, ${day.get(Calendar.DAY_OF_MONTH)} ${monthName(day.get(Calendar.MONTH) + 1)}"
        }
        var selectedLabel by remember(selectedRoomMentorId) { mutableStateOf("") }
        val selectedDate = dates.getOrNull(labels.indexOf(selectedLabel)) ?: dates.firstOrNull()

        Heading("Available dates",18)
        if (dates.isNotEmpty()) {
            Chips(labels, selectedLabel.takeIf { it in labels } ?: labels.first()) {
                selectedLabel = it
            }
        } else {
            Info("No available dates", "This mentor has not added available times yet.")
        }
        Caption("Arabia Standard Time (UTC+3)")
        Action(
            if (selectedDate != null) "Book session" else "No available slots",
            enabled = selectedDate != null
        ) {
            val day = selectedDate ?: return@Action
            rescheduling = false
            go("book")
            year = day.get(Calendar.YEAR)
            month = day.get(Calendar.MONTH) + 1
            date = day.get(Calendar.DAY_OF_MONTH)
            time = ""
            bookingNote = ""
        }
    }
}

@Preview(showBackground=true,widthDp=412,heightDp=892)
@Composable
private fun MentorDetailScreenPreview() {
    JeelWorkspace("Mentee","","",initialRoute="mentor"){}
}
