
package edu.iau.cshj.csc402.myapplication.ui.screens.shared

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.iau.cshj.csc402.myapplication.data.*
import edu.iau.cshj.csc402.myapplication.state.*
import edu.iau.cshj.csc402.myapplication.ui.components.*
import edu.iau.cshj.csc402.myapplication.ui.theme.*

@Composable
internal fun ColumnScope.MyProfileScreen(state: JeelUiState) {

    with(state) {

        PageHead(
            "JEEL · " + role.uppercase(),
            "Your profile"
        )

        val subtitle = (
                if (isMentor)
                    listOf(professionalTitle, industry)
                else
                    listOf(studyStage, study)
                ).filter { it.isNotBlank() }
            .joinToString(" · ")
            .ifBlank { role }

        // Profile photo and information
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Avatar(
                image = photo,
                size = 76,
                photoUri = photoUri,
                avatarColor = profileAvatarColor(avatarColorHex)
            )

            Heading(
                name.ifBlank { role },
                22
            )

            Caption(subtitle)
        }

        Action(
            "Edit Profile",
            secondary = true
        ) {
            go("editProfile")
        }

        Action(
            "Notifications",
            secondary = true
        ) {
            go("notifications")
        }

        if (isMentor) {

            val reviews = mentorSessions.filter {
                it.rating != null
            }

            val average =
                if (reviews.isEmpty()) {
                    "—"
                } else {
                    "%.1f".format(
                        reviews.mapNotNull { it.rating }.average()
                    )
                }

            Stats(
                listOf(
                    years.ifBlank { "—" } to "Years of experience",
                    average to "Average rating",
                    mentorSessions.count {
                        it.status == "Completed"
                    }.toString() to "Sessions guided"
                )
            )

            Heading("Professional bio", 18)

            BodyText(
                bio.ifBlank { "No bio provided." }
            )

            Heading("Expertise & skills", 18)

            if (expertise.isEmpty()) {
                Caption("No expertise added.")
            } else {
                Labels(expertise)
            }

            Heading("Mentorship topics", 18)

            if (topics.isEmpty()) {
                Caption("No topics added.")
            } else {
                Labels(topics)
            }

            Heading("Latest review", 18)

            val latest = mentorSessions.lastOrNull {
                it.rating != null
            }

            if (latest == null) {
                Caption("No reviews yet")
            } else {
                Panel {
                    BodyText("${latest.rating} out of 5 stars")
                    BodyText(latest.feedback)
                }
            }
        }

        // Personal information
        Heading("Personal information", 18)

        Panel {
            Detail(
                "✉",
                "Email",
                email.ifBlank { "Not provided" }
            )

            Detail(
                "◷",
                "Age",
                if (age.isBlank()) "Not provided" else "$age years"
            )

            Detail(
                "◎",
                "Location",
                location.ifBlank { "Not provided" }
            )

            if (!isMentor) {

                Detail(
                    "◇",
                    "Field of study",
                    study.ifBlank { "Not provided" }
                )

                Detail(
                    "◇",
                    "Study stage",
                    studyStage.ifBlank { "Not provided" }
                )

                Detail(
                    "◇",
                    "University",
                    university.ifBlank { "Not provided" }
                )
            }
        }

        if (!isMentor) {

            Heading("Your interests", 18)

            if (interests.isEmpty()) {
                Caption("No interests added.")
            } else {
                Labels(interests)
            }

            Heading("Your career goal", 18)

            Info(
                careerGoal.ifBlank { "No career goal added." },
                if (skills.isEmpty()) {
                    "No focus skills added."
                } else {
                    "Focus skills: " + skills.joinToString()
                }
            )

            Heading("Preferred topics", 18)

            if (topics.isEmpty()) {
                Caption("No topics added.")
            } else {
                Labels(topics)
            }

        } else {

            Action(
                "Manage availability",
                secondary = true
            ) {
                go("availability")
            }
        }

        Action(
            "Settings",
            secondary = true
        ) {
            go("settings")
        }

        Caption("Jeel 1.0 · Guidance for every generation")
    }
}
