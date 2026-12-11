package edu.iau.cshj.csc402.myapplication.ui.screens.shared
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.iau.cshj.csc402.myapplication.state.JeelUiState
import edu.iau.cshj.csc402.myapplication.ui.components.Action
import edu.iau.cshj.csc402.myapplication.ui.components.Badge
import edu.iau.cshj.csc402.myapplication.ui.components.BodyText
import edu.iau.cshj.csc402.myapplication.ui.components.Caption
import edu.iau.cshj.csc402.myapplication.ui.components.DangerButton
import edu.iau.cshj.csc402.myapplication.ui.components.Detail
import edu.iau.cshj.csc402.myapplication.ui.components.EditBox
import edu.iau.cshj.csc402.myapplication.ui.components.Heading
import edu.iau.cshj.csc402.myapplication.ui.components.Info
import edu.iau.cshj.csc402.myapplication.ui.components.LocalUiScene
import edu.iau.cshj.csc402.myapplication.ui.components.PageHead
import edu.iau.cshj.csc402.myapplication.ui.components.Panel
import edu.iau.cshj.csc402.myapplication.ui.components.Person
import edu.iau.cshj.csc402.myapplication.ui.components.SessionDetails
import edu.iau.cshj.csc402.myapplication.ui.components.ToggleRow
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext


import edu.iau.cshj.csc402.myapplication.R
@Composable
internal fun ColumnScope.SessionDetailsScreen(state: JeelUiState) {
    val context = LocalContext.current
    with(state) {
        val preview=LocalUiScene.current.state
        val booking = selectedSession
        val status=booking?.status?.let { if(it == "Accepted") "Upcoming" else it } ?: when {
            preview=="Completed"||mentorCompleted -> "Completed"
            preview=="Cancelled"||cancelled -> "Cancelled"
            preview=="Pending approval"||bookingPending -> "Pending"
            else -> "Upcoming"
        }
        val person = sessionPerson.ifBlank { if(isMentor) "Mentee" else "Mentor" }
        val zoomMeetingLink = booking?.zoomMeetingLink?.trim().orEmpty()
        val zoomReady = zoomMeetingLink.isNotEmpty()
        PageHead("SESSIONS · "+status.uppercase(),if(isMentor) "Guide the next step" else "Your session",::back)
        Panel {
            Person(
                name = person,
                job = sessionCounterpartSubtitle,
                image = sessionCounterpartPhoto,
                photoUri = sessionCounterpartPhotoUri,
                avatarColorHex = sessionCounterpartAvatarColor
            )
            Badge(status)
            SessionDetails(sessionDate,sessionTime,currentSession)
            Detail("▣","Meeting platform","Zoom")
            if (zoomReady) {
                Detail("↗️", "Zoom link", zoomMeetingLink)

                Action("Join Zoom meeting") {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(zoomMeetingLink)
                    )
                    context.startActivity(intent)
                }
            } else {
                Caption("The Zoom link will be available before your session.")
                Action("Zoom link not available yet",enabled=false) { }
            }
        }
        Heading(if(isMentor) person.substringBefore(' ')+"'s note" else "Your booking note",18)
        Panel { BodyText(bookingNote.ifBlank { "No booking note provided." }) }
        if(isMentor) {
            if (booking != null) {
                Heading("Private session notes", 18)
                Caption("Only you can see these notes. They are not shared with the mentee.")
                val draft = privateSessionNote
                when {
                    privateNoteError -> Info("Notes unavailable", "Reopen the session to try again.")
                    draft == null -> CircularProgressIndicator()
                    else -> Panel {
                        EditBox("Preparation and follow-up notes", draft, 4) { privateSessionNote = it }
                        Action(
                            "Save private notes", secondary = true,
                            enabled = !sessionSaving && draft.trim() != savedPrivateSessionNote
                        ) { saveSelectedPrivateNote() }
                        if (draft.trim() == savedPrivateSessionNote && draft.isNotBlank()) Caption("Notes saved")
                    }
                }
            }
            Action("Mark as completed",enabled=booking != null && status=="Upcoming" && !sessionSaving) { completeSelectedSession() }
        } else {
            Info("Come with one question","Think about the career decision you'd most like clarity on. Bring a notebook and your curiosity.")
        }
        when(status) {
            "Upcoming", "Pending" -> {
                if (status == "Pending") {
                    Info("Waiting for mentor approval", "Your request is pending.")
                }

                if (!isMentor && booking != null && !sessionSaving) {
                    Action("Reschedule session", secondary = true) {
                        startReschedule()
                    }
                }

                if (booking != null && !sessionSaving) {
                    DangerButton("Cancel session") {
                        confirmation = "cancel"
                    }
                }
            }
            "Completed" -> {
                if (booking?.rating != null) {
                    Heading("Session feedback", 18)
                    Panel {
                        BodyText("${booking.rating} out of 5 stars")
                        if (booking.feedback.isNotBlank()) BodyText(booking.feedback)
                    }
                } else if(!isMentor && booking != null) Action("Review session") { go("review") }
            }

            "Cancelled" -> Info("Session cancelled","This appointment is no longer in your upcoming sessions.")
            "Rejected" -> Info("Booking rejected", "The mentor did not accept this request.")
        }
    }
}
