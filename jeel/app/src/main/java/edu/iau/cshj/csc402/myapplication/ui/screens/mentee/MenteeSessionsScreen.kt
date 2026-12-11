package edu.iau.cshj.csc402.myapplication.ui.screens.mentee

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import edu.iau.cshj.csc402.myapplication.state.JeelUiState
import edu.iau.cshj.csc402.myapplication.ui.components.Heading
import edu.iau.cshj.csc402.myapplication.ui.components.Info
import edu.iau.cshj.csc402.myapplication.ui.components.PageHead
import edu.iau.cshj.csc402.myapplication.ui.components.Segments
import edu.iau.cshj.csc402.myapplication.ui.components.SessionCard

@Composable
internal fun ColumnScope.MenteeSessionsScreen(state: JeelUiState) {
    with(state) {
        PageHead("MY SESSIONS", "Your conversations")

        Segments(listOf("Upcoming", "Completed", "Cancelled"), sessionTab) {
            sessionTab = it
        }

        Heading(sessionTab, 18)

        val sessions = menteeSessions.filter {
            when (sessionTab) {
                "Completed" -> it.status == "Completed"
                "Cancelled" -> it.status in listOf("Cancelled", "Rejected")
                else -> it.status in listOf("Pending", "Accepted")
            }
        }

        if (sessions.isEmpty()) {
            Info("No sessions", "Your sessions will appear here.")
        }

        sessions.forEach { booking ->
            val mentor = mentorProfiles.firstOrNull {
                it.mentorId == booking.mentorId
            }

            SessionCard(
                name = mentor?.fullName ?: "Mentor",

                job = mentor?.specialization ?: "Mentorship",

                topic = "Mentorship session",

                status = if (booking.status == "Accepted")
                    "Upcoming" else booking.status,

                image = mentorSessionPhoto(booking.mentorId),

                date = "${booking.sessionDate} · ${booking.sessionTime}",

                photoUri = mentorSessionPhotoUri(booking.mentorId),

                avatarColorHex = mentorSessionAvatarColor(booking.mentorId)

            ) {
                openSession(booking)
            }
        }
    }
}