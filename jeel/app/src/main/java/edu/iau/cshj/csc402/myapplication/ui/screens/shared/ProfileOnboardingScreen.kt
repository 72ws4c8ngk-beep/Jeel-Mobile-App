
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

    // Custom options
    var customStudy by rememberSaveable { mutableStateOf("") }
    var customUniversity by rememberSaveable { mutableStateOf("") }
    var customInterest by rememberSaveable { mutableStateOf("") }
    var customSkill by rememberSaveable { mutableStateOf("") }
    var customTopic by rememberSaveable { mutableStateOf("") }

    var interests by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }

    var skills by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }

    var topics by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }

    // Profile photo
    var photo by rememberSaveable {
        mutableIntStateOf(R.drawable.jeel_aisha)
    }

    var photoUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var avatarColorHex by rememberSaveable {
        mutableStateOf("#DCE9E2")
    }

    var photoOptions by rememberSaveable {
        mutableStateOf(false)
    }

    val pickProfilePhoto = rememberProfilePhotoPicker { uri ->
        photoUri = uri
        avatarColorHex = ""
        photoOptions = false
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

                // Field of study - Optional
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

                if (study == "Other") {
                    EditBox("Enter your field of study", customStudy) {
                        customStudy = it
                    }
                }

                // University - Optional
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

                if (university == "Other") {
                    EditBox("Enter your university", customUniversity) {
                        customUniversity = it
                    }
                }

                // Interests
                Heading("Your interests", 18)

                MultiChips(
                    listOf(
                        "Product management",
                        "Technology",
                        "UX design",
                        "Entrepreneurship",
                        "Other"
                    ),
                    interests
                ) {
                    interests = it
                }

                if ("Other" in interests) {
                    EditBox("Add your interest", customInterest) {
                        customInterest = it
                    }

                    TextButton(
                        onClick = {
                            val value = customInterest.trim()

                            if (value.isNotEmpty() && value !in interests) {
                                interests = interests + value
                            }

                            customInterest = ""
                        }
                    ) {
                        Text("Add interest", color = Gold)
                    }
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

                // Skills to improve
                Heading("Skills to improve", 18)

                MultiChips(
                    listOf(
                        "Product thinking",
                        "Interview skills",
                        "Communication",
                        "Leadership",
                        "Other"
                    ),
                    skills
                ) {
                    skills = it
                }

                if ("Other" in skills) {
                    EditBox("Add your skill", customSkill) {
                        customSkill = it
                    }

                    TextButton(
                        onClick = {
                            val value = customSkill.trim()

                            if (value.isNotEmpty() && value !in skills) {
                                skills = skills + value
                            }

                            customSkill = ""
                        }
                    ) {
                        Text("Add skill", color = Gold)
                    }
                }

                // Preferred mentorship topics
                Heading("Preferred mentorship topics", 18)

                MultiChips(
                    listOf(
                        "Career roadmap",
                        "CV review",
                        "Interview preparation",
                        "Portfolio review",
                        "Networking",
                        "Leadership",
                        "Other"
                    ),
                    topics
                ) {
                    topics = it
                }

                if ("Other" in topics) {
                    EditBox("Add your topic", customTopic) {
                        customTopic = it
                    }

                    TextButton(
                        onClick = {
                            val value = customTopic.trim()

                            if (value.isNotEmpty() && value !in topics) {
                                topics = topics + value
                            }

                            customTopic = ""
                        }
                    ) {
                        Text("Add topic", color = Gold)
                    }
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

                                "fieldOfStudy" to if (study == "Other")
                                    customStudy.trim()
                                else study,

                                "university" to if (university == "Other")
                                    customUniversity.trim()
                                else university,

                                "description" to description,
                                "goal" to goal,

                                "interests" to (
                                        interests.filterNot { it == "Other" } +
                                                listOfNotNull(
                                                    customInterest.trim().takeIf {
                                                        "Other" in interests && it.isNotEmpty()
                                                    }
                                                )
                                        ).distinct().joinToString(", "),

                                "skills" to (
                                        skills.filterNot { it == "Other" } +
                                                listOfNotNull(
                                                    customSkill.trim().takeIf {
                                                        "Other" in skills && it.isNotEmpty()
                                                    }
                                                )
                                        ).distinct().joinToString(", "),

                                "topics" to (
                                        topics.filterNot { it == "Other" } +
                                                listOfNotNull(
                                                    customTopic.trim().takeIf {
                                                        "Other" in topics && it.isNotEmpty()
                                                    }
                                                )
                                        ).distinct().joinToString(", "),

                                "photo" to photo.toString(),
                                "photoUri" to (photoUri ?: ""),
                                "avatarColor" to avatarColorHex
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

    // Custom options
    var customExpertise by rememberSaveable { mutableStateOf("") }
    var customIndustry by rememberSaveable { mutableStateOf("") }
    var customSkill by rememberSaveable { mutableStateOf("") }
    var customTopic by rememberSaveable { mutableStateOf("") }

    var skills by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }

    var topics by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }

    var skillOptions by rememberSaveable {
        mutableStateOf(
            listOf(
                "Product strategy",
                "Leadership",
                "Roadmapping",
                "Stakeholder communication",
                "Other"
            )
        )
    }

    var topicOptions by rememberSaveable {
        mutableStateOf(
            listOf(
                "Career roadmap",
                "CV review",
                "Interview preparation",
                "Portfolio review",
                "Networking",
                "Leadership",
                "Other"
            )
        )
    }

    var days by rememberSaveable {
        mutableStateOf(emptyList<String>())
    }

    var times by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf("") }

    // Profile photo
    var photo by rememberSaveable {
        mutableIntStateOf(R.drawable.jeel_omar)
    }

    var photoUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var avatarColorHex by rememberSaveable {
        mutableStateOf("#DCE9E2")
    }

    var photoOptions by rememberSaveable {
        mutableStateOf(false)
    }

    var showValidation by rememberSaveable {
        mutableStateOf(false)
    }

    val pickProfilePhoto = rememberProfilePhotoPicker { uri ->
        photoUri = uri
        avatarColorHex = ""
        photoOptions = false
    }

    val validAge = age.toIntOrNull()?.let { it > 0 } == true

    val canContinue =
        validAge &&
                job.isNotBlank() &&
                expertise.isNotBlank() &&
                (expertise != "Other" || customExpertise.isNotBlank()) &&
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
                        "Data & analytics",
                        "Other"
                    )
                ) {
                    expertise = it
                }

                if (expertise == "Other") {
                    EditBox("Enter your expertise", customExpertise) {
                        customExpertise = it
                    }
                }

                if (
                    showValidation &&
                    (
                            expertise.isBlank() ||
                                    (expertise == "Other" && customExpertise.isBlank())
                            )
                ) {
                    Text(
                        if (expertise == "Other") {
                            "Please enter your expertise"
                        } else {
                            "Please select your expertise"
                        },
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                // Industry - Optional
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

                if (industry == "Other") {
                    EditBox("Enter your industry", customIndustry) {
                        customIndustry = it
                    }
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

                // Your skills
                Heading("Your skills", 18)

                MultiChips(
                    skillOptions,
                    skills
                ) {
                    skills = it
                }

                if ("Other" in skills) {
                    EditBox("Add your skill", customSkill) {
                        customSkill = it
                    }

                    TextButton(
                        onClick = {
                            val value = customSkill.trim()

                            if (value.isNotEmpty()) {
                                if (value !in skillOptions) {
                                    skillOptions = skillOptions + value
                                }

                                skills = (skills + value).distinct()
                            }

                            customSkill = ""
                        }
                    ) {
                        Text("Add skill", color = Gold)
                    }
                }

                // Mentorship topics
                Heading("Mentorship topics", 18)

                MultiChips(
                    topicOptions,
                    topics
                ) {
                    topics = it
                }

                if ("Other" in topics) {
                    EditBox("Add your topic", customTopic) {
                        customTopic = it
                    }

                    TextButton(
                        onClick = {
                            val value = customTopic.trim()

                            if (value.isNotEmpty()) {
                                if (value !in topicOptions) {
                                    topicOptions = topicOptions + value
                                }

                                topics = (topics + value).distinct()
                            }

                            customTopic = ""
                        }
                    ) {
                        Text("Add topic", color = Gold)
                    }
                }

                // Availability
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

                                "specialization" to if (expertise == "Other")
                                    customExpertise.trim()
                                else expertise,

                                "age" to age,
                                "jobTitle" to job,

                                "industry" to if (industry == "Other")
                                    customIndustry.trim()
                                else industry,

                                "experience" to experience,
                                "description" to description,

                                "skills" to (
                                        skills.filterNot { it == "Other" } +
                                                listOfNotNull(
                                                    customSkill.trim().takeIf {
                                                        "Other" in skills && it.isNotEmpty()
                                                    }
                                                )
                                        ).distinct().joinToString(", "),

                                "topics" to (
                                        topics.filterNot { it == "Other" } +
                                                listOfNotNull(
                                                    customTopic.trim().takeIf {
                                                        "Other" in topics && it.isNotEmpty()
                                                    }
                                                )
                                        ).distinct().joinToString(", "),

                                "days" to days.joinToString(", "),
                                "times" to times,
                                "language" to language,
                                "photo" to photo.toString(),
                                "photoUri" to (photoUri ?: ""),
                                "avatarColor" to avatarColorHex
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
