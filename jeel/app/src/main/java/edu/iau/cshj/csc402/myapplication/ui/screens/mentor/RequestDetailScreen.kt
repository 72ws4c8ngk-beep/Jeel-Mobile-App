package edu.iau.cshj.csc402.myapplication.ui.screens.mentor

import androidx.compose.ui.tooling.preview.Preview
import edu.iau.cshj.csc402.myapplication.navigation.JeelWorkspace

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import org.json.JSONException
import org.json.JSONObject
import edu.iau.cshj.csc402.myapplication.R
import edu.iau.cshj.csc402.myapplication.data.*
import edu.iau.cshj.csc402.myapplication.ui.components.*
import edu.iau.cshj.csc402.myapplication.ui.theme.*
import edu.iau.cshj.csc402.myapplication.state.*
import androidx.compose.material3.OutlinedTextField

@Composable
internal fun ColumnScope.RequestDetailScreen(state:JeelUiState) {
    with(state){
        val selectedSession = mentorSessions.firstOrNull {
            it.sessionId == selectedRequestId
        }
        if (selectedSession == null) {
            PageHead(
                "REQUEST DETAILS",
                "Request not found",
                ::back
            )

            Info(
                "No request selected",
                "Please return to Mentorship Requests and select a booking."
            )

            return@with
        }
        val rawNotes = selectedSession.notes
        var zoomLinkError by remember { mutableStateOf(false) }
        LaunchedEffect(selectedSession.sessionId) {
            zoomMeetingLink = selectedSession.zoomMeetingLink
        }
        val bookingDetails = try {
            JSONObject(rawNotes)
        } catch (_: JSONException) {
            null
        }
        val topic = (bookingDetails?.opt("topic") as? String)?.trim()
        val bookingNote = if (bookingDetails == null) rawNotes.trim()
            else (bookingDetails.opt("note") as? String)?.trim().orEmpty()

        PageHead(
            "REQUESTS · ${selectedSession?.status?.uppercase() ?: "NOT FOUND"}",
            "Meet ${requestPerson.substringBefore(' ')}",
            ::back
        )
        Panel {
            Person(
                name = requestPerson,
                job = "Mentee",
                image = getMenteePhoto(selectedSession.menteeId),
                photoUri = getMenteePhotoUri(selectedSession.menteeId),
                avatarColorHex = getMenteeAvatarColor(selectedSession.menteeId)
            )

            Badge(selectedSession?.status ?: "Unknown")

            Detail(
                "◇",
                "Request ID",
                selectedSession?.sessionId?.toString() ?: "Unavailable"
            )

            Detail(
                "◎",
                "Session status",
                selectedSession?.status ?: "Unavailable"
            )
        }

        Panel(Mist){
            SessionDetails(
                selectedSession?.sessionDate ?: "Date unavailable",
                selectedSession?.sessionTime ?: "Time unavailable",
                topic?.takeIf { it.isNotEmpty() } ?: "Mentorship session"
            )
            Detail("▣","Format","Zoom session · English")
        }
        if (bookingNote.isNotEmpty()) {
            Heading("Booking notes", 18)
            Panel { BodyText(bookingNote) }
        }
        if (selectedSession.status == "Pending") {
            Heading("Zoom Meeting Link", 18)

            OutlinedTextField(
                value = zoomMeetingLink,
                onValueChange = {
                    zoomMeetingLink = it
                    if (it.isNotBlank()) {
                        zoomLinkError = false
                    }
                },
                label = { androidx.compose.material3.Text("Paste Zoom meeting link") },
                placeholder = {
                    androidx.compose.material3.Text("https://zoom.us/j/...")
                },
                isError = zoomLinkError,
                supportingText = {
                    if (zoomLinkError) {
                        androidx.compose.material3.Text(
                            "Please enter a Zoom meeting link."
                        )
                    }
                },
                singleLine = true,
                modifier = androidx.compose.ui.Modifier.fillMaxWidth()
            )
        }
        if (selectedSession?.status == "Pending") {
            Action("✓ Accept request") {
                if (zoomMeetingLink.isBlank()) {
                    zoomLinkError = true
                } else {
                    zoomLinkError = false
                    confirmation = "accept"
                }
            }
            DangerButton("Reject request"){
                confirmation="reject"
            }
        } else Action("View sessions",secondary=true){
            tab("sessions")
        }
        Caption("Meet online with Zoom · 45 min mentorship")
    }
}

@Preview(showBackground=true,widthDp=412,heightDp=892)
@Composable
private fun RequestDetailScreenPreview() {
    JeelWorkspace("Mentor","","",initialRoute="request"){}
}
