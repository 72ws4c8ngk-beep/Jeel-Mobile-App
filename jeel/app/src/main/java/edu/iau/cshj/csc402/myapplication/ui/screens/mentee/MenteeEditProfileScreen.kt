
package edu.iau.cshj.csc402.myapplication.ui.screens.mentee

import androidx.compose.ui.tooling.preview.Preview
import edu.iau.cshj.csc402.myapplication.navigation.JeelWorkspace

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.iau.cshj.csc402.myapplication.ui.components.*
import edu.iau.cshj.csc402.myapplication.ui.theme.*
import edu.iau.cshj.csc402.myapplication.state.*

@Composable
internal fun ColumnScope.MenteeEditProfileScreen(state: JeelUiState) {

    val draft = remember(state) {
        JeelUiState(state.role, state.name, state.email).apply {
            applyProfile(state.profileValues(), state.name, state.email)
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
            "EDIT PROFILE · MENTEE",
            "Keep your story current",
            state::back
        )

        // Profile photo
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Avatar(
                image = photo,
                size = 76,
                photoUri = photoUri,
                avatarColor = profileAvatarColor(avatarColorHex)
            )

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

        // Study and interests
        Heading("Your study & interests", 18)

        EditBox("Field of study", study) {
            study = it
        }

        Picker(
            "Study stage",
            studyStage,
            listOf(
                "Undergraduate",
                "Final-year undergraduate",
                "Graduate",
                "Postgraduate"
            )
        ) {
            studyStage = it
        }

        EditBox("University", university) {
            university = it
        }

        // Interests
        TagEditor(
            "Your interests",
            "Add interest",
            listOf(
                "Product management",
                "Technology",
                "Design",
                "Business",
                "Data"
            ),
            interests
        ) {
            interests = it
        }

        // Career goal
        EditBox("Career goal", careerGoal, 3) {
            careerGoal = it
        }

        // Skills
        TagEditor(
            "Skills you want to improve",
            "Add skill",
            listOf(
                "Product thinking",
                "Interview skills",
                "Communication",
                "Leadership"
            ),
            skills
        ) {
            skills = it
        }

        // Mentorship topics
        TagEditor(
            "Preferred mentorship topics",
            "Add topic",
            listOf(
                "Career roadmap",
                "CV review",
                "Interview preparation",
                "Portfolio review"
            ),
            topics
        ) {
            topics = it
        }

        Info(
            "A profile that grows with you",
            "Keep your interests, skills and goals current so your mentor can guide your next step."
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
private fun MenteeEditProfileScreenPreview() {
    JeelWorkspace("Mentee", "", "", initialRoute = "editProfile") {}
}
