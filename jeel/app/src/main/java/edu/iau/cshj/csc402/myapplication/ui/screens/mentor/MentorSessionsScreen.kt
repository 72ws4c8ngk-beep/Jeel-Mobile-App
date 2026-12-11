package edu.iau.cshj.csc402.myapplication.ui.screens.mentor

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import edu.iau.cshj.csc402.myapplication.R
import edu.iau.cshj.csc402.myapplication.state.JeelUiState
import edu.iau.cshj.csc402.myapplication.ui.components.Heading
import edu.iau.cshj.csc402.myapplication.ui.components.Info
import edu.iau.cshj.csc402.myapplication.ui.components.PageHead
import edu.iau.cshj.csc402.myapplication.ui.components.Segments
import edu.iau.cshj.csc402.myapplication.ui.components.SessionCard

@Composable
internal fun ColumnScope.MentorSessionsScreen(state: JeelUiState) {
    with(state) {
        PageHead("YOUR SESSIONS", "Your conversations")
        Segments(listOf("Upcoming", "Completed", "Cancelled"), sessionTab) { sessionTab = it }
        Heading(sessionTab, 18)
        val sessions = mentorSessions.filter {
            when(sessionTab) {
                "Completed" -> it.status == "Completed"
                "Cancelled" -> it.status == "Cancelled"
                else -> it.status in listOf("Accepted")
            }
        }
        if (sessions.isEmpty()) Info("No sessions", "Your sessions will appear here.")
        sessions.forEach { booking ->
            val mentor = mentorProfiles.firstOrNull { it.mentorId == booking.mentorId }
            SessionCard(
                name = menteeNames[booking.menteeId] ?: "Mentee",

                job = "Mentee",

                topic = "Mentorship session",

                status = if (booking.status == "Accepted")
                    "Upcoming" else booking.status,

                image = getMenteePhoto(booking.menteeId),

                date = "${booking.sessionDate} · ${booking.sessionTime}",

                photoUri = getMenteePhotoUri(booking.menteeId),

                avatarColorHex = getMenteeAvatarColor(booking.menteeId)

            ) {
                openSession(booking)
            }
        }
    }
}
