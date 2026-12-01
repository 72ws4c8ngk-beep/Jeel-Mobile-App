
package edu.iau.cshj.csc402.myapplication.ui.screens.shared

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.iau.cshj.csc402.myapplication.data.*
import edu.iau.cshj.csc402.myapplication.state.*
import edu.iau.cshj.csc402.myapplication.ui.components.*
import edu.iau.cshj.csc402.myapplication.ui.theme.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import edu.iau.cshj.csc402.myapplication.R

@Composable
internal fun ProfileOnboardingScreen(
    role: String,
    fullName: String,
    back: () -> Unit,
    complete: (Map<String, String>) -> Unit
) {
    if (role == "Mentor") {
        MentorOnboardingScreen(fullName, back, complete)
    } else {
        MenteeOnboardingScreen(fullName, back, complete)
    }
}

@Composable
private fun MenteeOnboardingScreen(
    fullName: String,
    back: () -> Unit,
    complete: (Map<String, String>) -> Unit
) {
    val role = "Mentee"

    var age by rememberSaveable { mutableStateOf("") }
    var studyStage by rememberSaveable { mutableStateOf("") }
    var study by rememberSaveable { mutableStateOf("") }
    var university by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable { mutableStateOf("") }

    var interests by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }
    var skills by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }
    var topics by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }

    var photo by rememberSaveable {
        mutableIntStateOf(R.drawable.jeel_aisha)
    }

    var photoOptions by rememberSaveable {
        mutableStateOf(false)
    }

    var showValidation by rememberSaveable {
        mutableStateOf(false)
    }

    val validAge = age.toIntOrNull()?.let { it > 0 } == true

    val canContinue =
        validAge &&
                studyStage.isNotBlank() &&
                goal.isNotBlank()

    BackHandler {
        back()
    }

    Surface(
        color = Cream,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            UiStatePresentation {

                PageHead(
                    "PROFILE ONBOARDING · ${role.uppercase()}",
                    "Let's get to know you",
                    back
                )

                BodyText(
                    "Tell us where you are today. We'll help you find the right experience for what comes next."
                )

                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Avatar(photo, 76)

                    TextButton(
                        onClick = { photoOptions = !photoOptions }
                    ) {
                        Text(
                            "Change profile photo",
                            color = Gold,
                            fontSize = 12.sp
                        )
                    }
                }

                if (photoOptions) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        listOf(
                            R.drawable.jeel_aisha,
                            R.drawable.jeel_omar,
                            R.drawable.jeel_leila
                        ).forEach { image ->
                            Box(
                                Modifier.clickable {
                                    photo = image
                                    photoOptions = false
                                }
                            ) {
                                Avatar(image, 52)
                            }
                        }
                    }
                }

                // Age - Required
                EditBox("Age", age) {
                    age = it
                }

                if (showValidation && !validAge) {
                    Text(
                        text = if (age.isBlank()) {
                            "Age is required"
                        } else {
                            "Please enter a valid age"
                        },
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                // Study Stage - Required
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

                if (showValidation && studyStage.isBlank()) {
                    Text(
                        "Please select your study stage",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                // Optional
                Picker(
                    "Field of study",
                    study,
                    listOf(
                        "Computer Science",
                        "Business",
                        "Design",
                        "Engineering",
                        "Other"
                    )
                ) {
                    study = it
                }

                // Optional
                Picker(
                    "University",
                    university,
                    listOf(
                        "King Saud University",
                        "Imam Abdulrahman Bin Faisal University",
                        "Other"
                    )
                ) {
                    university = it
                }

                Heading("Your interests", 18)

                MultiChips(
                    listOf(
                        "Product management",
                        "Technology",
                        "UX design",
                        "Entrepreneurship"
                    ),
                    interests
                ) {
                    interests = it
                }

                // Career Goal - Required
                EditBox("Career goal", goal, 3) {
                    goal = it
                }

                if (showValidation && goal.isBlank()) {
                    Text(
                        "Career goal is required",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                Heading("Skills to improve", 18)

                MultiChips(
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

                Heading("Preferred mentorship topics", 18)

                MultiChips(
                    listOf(
                        "Career roadmap",
                        "CV review",
                        "Interview preparation",
                        "Portfolio review",
                        "Networking",
                        "Leadership"
                    ),
                    topics
                ) {
                    topics = it
                }

                // Optional
                EditBox("A little about you · optional", description, 3) {
                    description = it
                }

                Action("→ Save and continue") {

                    showValidation = true

                    if (canContinue) {
                        complete(
                            mapOf(
                                "fullName" to fullName,
                                "role" to role,
                                "age" to age,
                                "studyStage" to studyStage,
                                "fieldOfStudy" to study,
                                "university" to university,
                                "description" to description,
                                "goal" to goal,
                                "interests" to interests.joinToString(", "),
                                "skills" to skills.joinToString(", "),
                                "topics" to topics.joinToString(", "),
                                "photo" to photo.toString()
                            )
                        )
                    }
                }

                Caption(
                    "You can edit these details later from Edit Profile."
                )
            }
        }
    }
}


@Composable
private fun MentorOnboardingScreen(
    fullName: String,
    back: () -> Unit,
    complete: (Map<String, String>) -> Unit
) {
    val role = "Mentor"

    var expertise by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf("") }
    var job by rememberSaveable { mutableStateOf("") }
    var industry by rememberSaveable { mutableStateOf("") }
    var experience by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    var skills by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }
    var topics by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }
    var days by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }

    var times by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf("") }

    var photo by rememberSaveable {
        mutableIntStateOf(R.drawable.jeel_omar)
    }

    var photoOptions by rememberSaveable {
        mutableStateOf(false)
    }

    var showValidation by rememberSaveable {
        mutableStateOf(false)
    }

    val validAge = age.toIntOrNull()?.let { it > 0 } == true

    val canContinue =
        validAge &&
                job.isNotBlank() &&
                expertise.isNotBlank() &&
                experience.isNotBlank()

    BackHandler {
        back()
    }

    Surface(
        color = Cream,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            UiStatePresentation {

                PageHead(
                    "PROFILE ONBOARDING · ${role.uppercase()}",
                    "Share your experience",
                    back
                )

                BodyText(
                    "Your experience can become someone else's turning point. Help mentees get to know you."
                )

                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Avatar(photo, 76)

                    TextButton(
                        onClick = { photoOptions = !photoOptions }
                    ) {
                        Text(
                            "Change profile photo",
                            color = Gold,
                            fontSize = 12.sp
                        )
                    }
                }

                if (photoOptions) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        listOf(
                            R.drawable.jeel_aisha,
                            R.drawable.jeel_omar,
                            R.drawable.jeel_leila
                        ).forEach { image ->
                            Box(
                                Modifier.clickable {
                                    photo = image
                                    photoOptions = false
                                }
                            ) {
                                Avatar(image, 52)
                            }
                        }
                    }
                }

                // Age - Required
                EditBox("Age", age) {
                    age = it
                }

                if (showValidation && !validAge) {
                    Text(
                        text = if (age.isBlank()) {
                            "Age is required"
                        } else {
                            "Please enter a valid age"
                        },
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                // Job Title - Required
                EditBox("Job title", job) {
                    job = it
                }

                if (showValidation && job.isBlank()) {
                    Text(
                        "Job title is required",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                // Expertise - Required
                Picker(
                    "Expertise",
                    expertise,
                    listOf(
                        "Product strategy",
                        "UX & design",
                        "Data & analytics"
                    )
                ) {
                    expertise = it
                }

                if (showValidation && expertise.isBlank()) {
                    Text(
                        "Please select your expertise",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                // Optional
                Picker(
                    "Industry",
                    industry,
                    listOf(
                        "Fintech",
                        "Technology",
                        "Education",
                        "Healthcare"
                    )
                ) {
                    industry = it
                }

                // Years of Experience - Required
                Picker(
                    "Years of experience",
                    experience,
                    listOf(
                        "5–10 years",
                        "10–20 years",
                        "20+ years",
                        "28 years"
                    )
                ) {
                    experience = it
                }

                if (showValidation && experience.isBlank()) {
                    Text(
                        "Please select your years of experience",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                // Optional
                EditBox("Professional bio", description, 4) {
                    description = it
                }

                Heading("Your skills", 18)

                MultiChips(
                    listOf(
                        "Product strategy",
                        "Leadership",
                        "Roadmapping",
                        "Stakeholder communication"
                    ),
                    skills
                ) {
                    skills = it
                }

                Heading("Mentorship topics", 18)

                MultiChips(
                    listOf(
                        "Career roadmap",
                        "CV review",
                        "Interview preparation",
                        "Portfolio review",
                        "Networking",
                        "Leadership"
                    ),
                    topics
                ) {
                    topics = it
                }

                Heading("Your availability", 18)

                MultiChips(
                    listOf(
                        "Mon",
                        "Tue",
                        "Wed",
                        "Thu",
                        "Fri",
                        "Sat",
                        "Sun"
                    ),
                    days
                ) {
                    days = it
                }

                // Optional
                EditBox("Available time slots", times) {
                    times = it
                }

                // Optional
                Picker(
                    "Session language",
                    language,
                    listOf("English", "العربية", "Both")
                ) {
                    language = it
                }

                Info(
                    "Your time, your pace",
                    "Sessions are 45 min. You can adjust your schedule or pause availability at any time."
                )

                Action("→ Save and continue") {

                    showValidation = true

                    if (canContinue) {
                        complete(
                            mapOf(
                                "fullName" to fullName,
                                "role" to role,
                                "specialization" to expertise,
                                "age" to age,
                                "jobTitle" to job,
                                "industry" to industry,
                                "experience" to experience,
                                "description" to description,
                                "skills" to skills.joinToString(", "),
                                "topics" to topics.joinToString(", "),
                                "days" to days.joinToString(", "),
                                "times" to times,
                                "language" to language,
                                "photo" to photo.toString()
                            )
                        )
                    }
                }

                Caption(
                    "You can edit these details later from Edit Profile."
                )
            }
        }
    }
}
