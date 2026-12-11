
package edu.iau.cshj.csc402.myapplication.ui.screens.mentor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import edu.iau.cshj.csc402.myapplication.navigation.JeelWorkspace
import edu.iau.cshj.csc402.myapplication.state.JeelUiState
import edu.iau.cshj.csc402.myapplication.ui.components.*
import edu.iau.cshj.csc402.myapplication.ui.theme.*

@Composable
internal fun ColumnScope.MentorEditProfileScreen(state: JeelUiState) {

    val draft = remember(state) {
        JeelUiState(
            state.role,
            state.name,
            state.email
        ).apply {
            applyProfile(
                state.profileValues(),
                state.name,
                state.email
            )
        }
    }

    with(draft) {

        // Gallery photo picker
        val pickProfilePhoto = rememberProfilePhotoPicker { uri ->
            photoUri = uri
            avatarColorHex = ""
            photoOptions = false
        }

        PageHead(
            "EDIT PROFILE · MENTOR",
            "Your experience, their possibility",
            state::back
        )

        // Profile photo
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

            Heading(name, 23)

            Caption(professionalTitle)

            Badge("Editing your ${role.lowercase()} profile")

            TextButton(
                onClick = {
                    photoOptions = !photoOptions
                }
            ) {
                Text(
                    "Change profile photo",
                    color = Gold
                )
            }
        }

        // Photo and color options
        if (photoOptions) {
            ProfileAvatarOptions(
                selectedColor = avatarColorHex,
                onColorSelected = { selected ->
                    avatarColorHex = selected
                    photoUri = null
                    photoOptions = false
                },
                onChoosePhoto = {
                    pickProfilePhoto()
                }
            )
        }

        // Personal information
        Heading("Personal information", 18)

        EditBox("Age", age) {
            age = it
        }

        EditBox("Full name", name) {
            name = it
        }

        EditBox("Email", email) {
            email = it
        }

        EditBox("Location", location) {
            location = it
        }

        // Professional background
        Heading("Professional background", 18)

        EditBox("Professional title", professionalTitle) {
            professionalTitle = it
        }

        Picker(
            "Industry",
            industry,
            listOf(
                "Fintech",
                "Technology",
                "Education",
                "Healthcare",
                "Other"
            )
        ) {
            industry = it
        }

        EditBox("Years of experience", years) {
            years = it.filter(Char::isDigit)
        }

        EditBox("Professional bio", bio, 5) {
            bio = it
        }

        // Expertise and skills
        TagEditor(
            "Expertise & skills",
            "Add skill",
            listOf(
                "Product strategy",
                "Leadership",
                "Roadmapping",
                "Stakeholder communication",
                "UX & design",
                "Data & analytics"
            ),
            expertise
        ) {
            expertise = it
        }

        // Mentorship topics
        TagEditor(
            "Mentorship topics",
            "Add topic",
            listOf(
                "Career roadmap",
                "CV review",
                "Leadership",
                "Interview preparation"
            ),
            topics
        ) {
            topics = it
        }

        Picker(
            "Session language",
            "English",
            listOf("English")
        ) {}

        Caption("Online mentorship · 45 min sessions")

        Info(
            "A profile that grows with you",
            "Keep your experience, expertise and mentorship topics up to date so mentees can find the right guidance."
        )

        // Save changes
        Action(
            if (state.profileSaving) "Saving..." else "Save changes",
            enabled = !state.profileSaving
        ) {
            state.saveProfile(draft)
        }

        // Discard changes
        Action(
            "Discard changes",
            secondary = true
        ) {
            state.confirmation = "discard"
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun MentorEditProfileScreenPreview() {
    JeelWorkspace(
        "Mentor",
        "",
        "",
        initialRoute = "editProfile"
    ) {}
}
