
package edu.iau.cshj.csc402.myapplication.state

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import edu.iau.cshj.csc402.myapplication.R
import edu.iau.cshj.csc402.myapplication.data.*
import edu.iau.cshj.csc402.myapplication.ui.components.*
import edu.iau.cshj.csc402.myapplication.ui.theme.*
import edu.iau.cshj.csc402.myapplication.data.local.MentorProfile
import org.json.JSONObject
import edu.iau.cshj.csc402.myapplication.data.local.SessionEntity
import edu.iau.cshj.csc402.myapplication.data.local.bookingTopic
import edu.iau.cshj.csc402.myapplication.data.local.bookingNote
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.text.SimpleDateFormat

@Stable
internal class JeelUiState(
    initialRole: String,
    initialName: String,
    initialEmail: String,
    initialRoute: String = "home",
    private val initialProfile: Map<String, String> = emptyMap()
) {

    var role by mutableStateOf(initialRole)
    val isMentor get() = role == "Mentor"
    var route by mutableStateOf(initialRoute)
    var history by mutableStateOf(listOf<String>())
    var mentorIndex by mutableIntStateOf(0)
    var requestPerson by mutableStateOf("Aisha Rahman")
    var requestStates by mutableStateOf(listOf("Pending", "Pending"))
    var sessionTab by mutableStateOf("Upcoming")
    var requestTab by mutableStateOf("Pending")
    var currentSession by mutableStateOf("Mentorship session")
    var sessionPerson by mutableStateOf("")
    var cancelled by mutableStateOf(false)
    var mentorCompleted by mutableStateOf(false)
    var bookingPending by mutableStateOf(false)

    var menteeSessions by mutableStateOf<List<SessionEntity>>(emptyList())
    var mentorSessions by mutableStateOf<List<SessionEntity>>(emptyList())
    var selectedMentorSessions by mutableStateOf<List<SessionEntity>>(emptyList())
    var selectedRequestId by mutableIntStateOf(0)

    var menteeNames by mutableStateOf<Map<Int, String>>(emptyMap())
    var menteeProfiles by mutableStateOf<Map<Int, Map<String, String>>>(emptyMap())

    fun getMenteePhoto(menteeId: Int): Int {
        return validProfilePhoto(
            menteeProfiles[menteeId]?.get("photo")
        )
    }

    // Mentee gallery photo
    fun getMenteePhotoUri(menteeId: Int): String? {
        return menteeProfiles[menteeId]
            ?.get("photoUri")
            ?.takeIf { it.isNotBlank() }
    }

    // Mentee avatar color
    fun getMenteeAvatarColor(menteeId: Int): String {
        return menteeProfiles[menteeId]
            ?.get("avatarColor")
            .orEmpty()
    }

    var selectedSessionId by mutableIntStateOf(0)

    val selectedSession
        get() = (if (isMentor) mentorSessions else menteeSessions)
            .firstOrNull { it.sessionId == selectedSessionId }

    val sessionCounterpartProfile get() = selectedSession?.let { booking ->
        if (isMentor) {
            menteeProfiles[booking.menteeId].orEmpty()
        } else {
            val raw = mentorProfiles
                .firstOrNull { it.mentorId == booking.mentorId }
                ?.profileData.orEmpty()

            runCatching { JSONObject(raw) }
                .getOrNull()
                ?.let { json ->
                    json.keys().asSequence()
                        .associateWith { json.optString(it) }
                }.orEmpty()
        }
    }.orEmpty()

    val sessionCounterpartPhoto
        get() = validProfilePhoto(sessionCounterpartProfile["photo"])

    val sessionCounterpartPhotoUri
        get() = sessionCounterpartProfile["photoUri"]
            ?.takeIf { it.isNotBlank() }

    val sessionCounterpartAvatarColor
        get() = sessionCounterpartProfile["avatarColor"].orEmpty()

    val sessionCounterpartSubtitle get() = if (isMentor) {
        (sessionCounterpartProfile["study"]
            ?: sessionCounterpartProfile["fieldOfStudy"])
            .orEmpty()
            .ifBlank { "Mentee" }
    } else {
        (sessionCounterpartProfile["job"]
            ?: sessionCounterpartProfile["jobTitle"])
            .orEmpty()
            .ifBlank { "Mentor" }
    }

    var sessionSaving by mutableStateOf(false)
    var completeSelectedSession: () -> Unit = {}
    var submitSelectedReview: () -> Unit = {}
    var privateSessionNote by mutableStateOf<String?>(null)
    var savedPrivateSessionNote by mutableStateOf<String?>(null)
    var privateNoteError by mutableStateOf(false)
    var saveSelectedPrivateNote: () -> Unit = {}

    fun openSession(booking: SessionEntity) {
        privateSessionNote = null
        savedPrivateSessionNote = null
        privateNoteError = false
        selectedSessionId = booking.sessionId
        selectedRoomMentorId = booking.mentorId

        sessionPerson = if (isMentor) {
            menteeNames[booking.menteeId] ?: "Mentee"
        } else {
            mentorProfiles
                .firstOrNull { it.mentorId == booking.mentorId }
                ?.fullName ?: "Mentor"
        }

        sessionDate = booking.sessionDate
        sessionTime = booking.sessionTime
        bookingNote = booking.bookingNote
        currentSession = booking.bookingTopic
        rating = booking.rating ?: 0
        feedback = booking.feedback
        go("session")
    }

    fun startReschedule() {
        val booking = selectedSession ?: return

        if (isMentor || booking.status !in listOf("Pending", "Accepted")) return

        selectedRoomMentorId = booking.mentorId
        sessionDate = booking.sessionDate
        sessionTime = booking.sessionTime
        bookingTopic = booking.bookingTopic
        bookingNote = booking.bookingNote

        val dateParts = booking.sessionDate.split("-")

        if (dateParts.size == 3) {
            year = dateParts[0].toInt()
            month = dateParts[1].toInt()
            date = dateParts[2].toInt()
        }

        time = ""
        rescheduling = true
        notice = ""

        go("book")
    }

    var profileSaving by mutableStateOf(false)
    var saveProfile: (JeelUiState) -> Unit = {}

    var readNotificationKeys by mutableStateOf<List<String>>(emptyList())
    var markNotificationsRead: (List<String>) -> Unit = {}

    fun notificationKey(booking: SessionEntity) =
        "${booking.sessionId}:${booking.status}:${booking.rating ?: 0}"

    val notificationSessions
        get() = (if (isMentor) mentorSessions else menteeSessions)
            .sortedByDescending { it.sessionId }

    // ==============================
    // PROFILE VALUES
    // ==============================

    fun profileValues(): Map<String, String> = mapOf(
        "age" to age,
        "location" to location,
        "stage" to studyStage,
        "study" to study,
        "university" to university,
        "goal" to careerGoal,
        "bio" to bio,
        "industry" to industry,
        "job" to professionalTitle,
        "years" to years,
        "skills" to skills.joinToString("|"),
        "interests" to interests.joinToString("|"),
        "topics" to topics.joinToString("|"),
        "expertise" to expertise.joinToString("|"),
        "photo" to photo.toString(),
        "photoUri" to photoUri.orEmpty(),
        "avatarColor" to avatarColorHex,
        "specialization" to expertise.firstOrNull().orEmpty()
    )

    fun applyProfile(
        values: Map<String, String>,
        fullName: String,
        accountEmail: String
    ) {
        name = fullName
        email = accountEmail

        age = values["age"].orEmpty()
        location = values["location"].orEmpty()

        studyStage =
            (values["stage"] ?: values["studyStage"]).orEmpty()

        study =
            (values["study"] ?: values["fieldOfStudy"]).orEmpty()

        university = values["university"].orEmpty()
        careerGoal = values["goal"].orEmpty()

        bio =
            (values["bio"] ?: values["description"]).orEmpty()

        industry = values["industry"].orEmpty()

        professionalTitle =
            (values["job"] ?: values["jobTitle"]).orEmpty()

        years = (
                values["years"]
                    ?: Regex("\\d+").find(values["experience"].orEmpty())?.value
                ).orEmpty()

        fun tags(key: String) =
            values[key]
                ?.split("|", ",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                .orEmpty()

        skills = tags("skills")
        interests = tags("interests")
        topics = tags("topics")

        expertise =
            if (values.containsKey("expertise")) {
                tags("expertise")
            } else {
                tags("skills")
            }

        photo = validProfilePhoto(values["photo"])

        // Restore selected gallery photo and avatar color
        photoUri = values["photoUri"]?.takeIf { it.isNotBlank() }
        avatarColorHex = values["avatarColor"].orEmpty()
    }

    // ==============================
    // PROFILE DATA
    // ==============================

    var savedMentors by mutableStateOf(listOf<Int>())

    var name by mutableStateOf(initialName)
    var email by mutableStateOf(initialEmail)

    var age by mutableStateOf(initialProfile["age"].orEmpty())

    var studyStage by mutableStateOf(
        (initialProfile["stage"] ?: initialProfile["studyStage"]).orEmpty()
    )

    var location by mutableStateOf(initialProfile["location"].orEmpty())

    var study by mutableStateOf(
        (initialProfile["study"] ?: initialProfile["fieldOfStudy"]).orEmpty()
    )

    var university by mutableStateOf(initialProfile["university"].orEmpty())
    var careerGoal by mutableStateOf(initialProfile["goal"].orEmpty())

    var bio by mutableStateOf(
        (initialProfile["bio"] ?: initialProfile["description"]).orEmpty()
    )

    var industry by mutableStateOf(initialProfile["industry"].orEmpty())

    var professionalTitle by mutableStateOf(
        (initialProfile["job"] ?: initialProfile["jobTitle"]).orEmpty()
    )

    var years by mutableStateOf(
        (
                initialProfile["years"]
                    ?: Regex("\\d+").find(initialProfile["experience"].orEmpty())?.value
                ).orEmpty()
    )

    private fun initialTags(key: String) =
        initialProfile[key]
            ?.split("|", ",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            .orEmpty()

    var interests by mutableStateOf(initialTags("interests"))
    var skills by mutableStateOf(initialTags("skills"))
    var topics by mutableStateOf(initialTags("topics"))

    var expertise by mutableStateOf(
        if (initialProfile.containsKey("expertise")) {
            initialTags("expertise")
        } else {
            initialTags("skills")
        }
    )

    var filterArea by mutableStateOf("All expertise")
    var filterIndustry by mutableStateOf("All industries")
    var filterSkills by mutableStateOf("Any")
    var customFilterArea by mutableStateOf("")
    var customFilterIndustry by mutableStateOf("")
    var customFilterSkill by mutableStateOf("")
    var filterAvailability by mutableStateOf("Any time")
    var filterRating by mutableStateOf("Any")
    var query by mutableStateOf("")

    var mentorProfiles by mutableStateOf<List<MentorProfile>>(emptyList())
    var selectedRoomMentorId by mutableStateOf<Int?>(null)

    var bookingAvailabilitySlots by mutableStateOf(
        emptyList<edu.iau.cshj.csc402.myapplication.data.local.AvailabilityEntity>()
    )

    var allMentorAvailabilitySlots by mutableStateOf(
        emptyList<edu.iau.cshj.csc402.myapplication.data.local.AvailabilityEntity>()
    )

    var date by mutableIntStateOf(18)
    var month by mutableIntStateOf(10)
    var year by mutableIntStateOf(2026)
    var time by mutableStateOf("10:00 AM")
    var bookingTopic by mutableStateOf("Career roadmap")
    var bookingNote by mutableStateOf("")
    var rescheduling by mutableStateOf(false)
    var sessionDate by mutableStateOf("Sun, 18 Oct 2026")
    var sessionTime by mutableStateOf("10:00 AM")

    var availableDays by mutableStateOf(
        initialProfile["days"]?.split("|") ?: listOf("Sun")
    )

    var selectedDay by mutableStateOf("Sun")
    var slots by mutableStateOf(listOf("11:00 AM", "2:00 PM"))

    // MENTOR AVAILABILITY
    var availabilitySlots by mutableStateOf(
        listOf<edu.iau.cshj.csc402.myapplication.data.local.AvailabilityEntity>()
    )

    var slotEndText by mutableStateOf("3:45 PM")
    var deletingSlotId by mutableStateOf<Int?>(null)
    var slotDialog by mutableStateOf(false)
    var editSlot by mutableIntStateOf(-1)
    var slotText by mutableStateOf("3:00 PM")

    var rating by mutableIntStateOf(0)
    var feedback by mutableStateOf("")
    var reviewSent by mutableStateOf(false)
    var allRead by mutableStateOf(false)
    var reminders by mutableStateOf(true)
    var updates by mutableStateOf(true)
    var shareProfile by mutableStateOf(true)
    var language by mutableStateOf("English")

    var editSnapshot by mutableStateOf(listOf<String>())

    // ==============================
    // PROFILE PHOTO
    // ==============================

    private fun validProfilePhoto(value: String?): Int =
        value?.toIntOrNull()?.takeIf {
            it in listOf(
                R.drawable.jeel_aisha,
                R.drawable.jeel_omar,
                R.drawable.jeel_leila
            )
        } ?: R.drawable.ic_launcher_foreground

    fun mentorSessionPhoto(mentorId: Int): Int {
        val profileData = mentorProfiles
            .firstOrNull { it.mentorId == mentorId }
            ?.profileData.orEmpty()

        val photoValue = runCatching {
            JSONObject(profileData).optString("photo")
        }.getOrNull()

        return validProfilePhoto(photoValue)
    }

    // Mentor gallery photo
    fun mentorSessionPhotoUri(mentorId: Int): String? {
        val profileData = mentorProfiles
            .firstOrNull { it.mentorId == mentorId }
            ?.profileData.orEmpty()

        return runCatching {
            JSONObject(profileData).optString("photoUri")
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    // Mentor avatar color
    fun mentorSessionAvatarColor(mentorId: Int): String {
        val profileData = mentorProfiles
            .firstOrNull { it.mentorId == mentorId }
            ?.profileData.orEmpty()

        return runCatching {
            JSONObject(profileData).optString("avatarColor")
        }.getOrDefault("")
    }

    var photo by mutableIntStateOf(
        validProfilePhoto(initialProfile["photo"])
    )

    var photoUri by mutableStateOf(
        initialProfile["photoUri"]?.takeIf { it.isNotBlank() }
    )

    var avatarColorHex by mutableStateOf(
        initialProfile["avatarColor"].orEmpty()
    )

    var photoOptions by mutableStateOf(false)

    var notice by mutableStateOf("")
    var confirmation by mutableStateOf("")
    var zoomMeetingLink by mutableStateOf("")

    val selectedMentor: Mentor
        get() = selectedRoomMentorId
            ?.let { id ->
                mentorProfiles.firstOrNull { it.mentorId == id }
                    ?.toDisplayMentor()
            }
            ?: mentors[mentorIndex]

    val requesterIndex
        get() = if (requestPerson == "Aisha Rahman") 0 else 1

    val roots = listOf(
        "home",
        "explore",
        "sessions",
        "progress",
        "profile",
        "requests"
    )

    // ==============================
    // NAVIGATION
    // ==============================

    fun go(next: String) {
        if (next == "editProfile") {
            editSnapshot = listOf(
                name,
                email,
                location,
                study,
                university,
                careerGoal,
                bio,
                professionalTitle,
                years,
                interests.joinToString("|"),
                skills.joinToString("|"),
                topics.joinToString("|"),
                expertise.joinToString("|"),
                photo.toString(),
                industry,
                photoUri.orEmpty(),
                avatarColorHex
            )
        }

        history = history + route
        route = next
        notice = ""
    }

    fun tab(next: String) {
        history = emptyList()
        route = next
        notice = ""
    }

    fun back() {
        if (route == "book" && rescheduling) {
            rescheduling = false

            selectedSession?.let { booking ->
                bookingNote = booking.bookingNote
                bookingTopic = booking.bookingTopic
            }
        }

        if (route == "editProfile" && editSnapshot.size == 17) {
            name = editSnapshot[0]
            email = editSnapshot[1]
            location = editSnapshot[2]
            study = editSnapshot[3]
            university = editSnapshot[4]
            careerGoal = editSnapshot[5]
            bio = editSnapshot[6]
            professionalTitle = editSnapshot[7]
            years = editSnapshot[8]
            interests = editSnapshot[9].split("|")
            skills = editSnapshot[10].split("|")
            topics = editSnapshot[11].split("|")
            expertise = editSnapshot[12].split("|")
            photo = editSnapshot[13].toInt()
            industry = editSnapshot[14]

            // Restore original photo selection if user cancels editing
            photoUri = editSnapshot[15].takeIf { it.isNotBlank() }
            avatarColorHex = editSnapshot[16]

            editSnapshot = emptyList()
        }

        if (history.isNotEmpty()) {
            route = history.last()
            history = history.dropLast(1)
        } else {
            route = "home"
        }

        notice = ""
    }

    fun openMentor(index: Int) {
        selectedRoomMentorId = null
        mentorIndex = index
        go("mentor")
    }

    fun openRoomMentor(mentorId: Int) {
        selectedRoomMentorId = mentorId
        go("mentor")
    }

    fun session(person: String, topic: String) {
        selectedSessionId = 0
        sessionPerson = person
        currentSession = topic

        val index = mentors.indexOfFirst {
            it.name == person
        }

        if (index >= 0) mentorIndex = index

        go("session")
    }

    fun filtered(): List<IndexedValue<Mentor>> =
        mentors.withIndex().toList()
    private fun filterOptions(
        defaultValue: String,
        values: List<String>
    ): List<String> =
        listOf(defaultValue) + values
            .map { it.trim() }
            .filter {
                it.isNotBlank() &&
                        !it.equals("Other", ignoreCase = true) &&
                        !it.equals(defaultValue, ignoreCase = true)
            }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .sortedBy { it.lowercase(Locale.ROOT) }

    val expertiseOptions: List<String>
        get() = filterOptions(
            "All expertise",
            mentorProfiles.map { it.specialization }
        )

    val industryOptions: List<String>
        get() = filterOptions(
            "All industries",
            mentorProfiles.map { mentor ->
                runCatching {
                    JSONObject(mentor.profileData)
                        .optString("industry")
                }.getOrDefault("")
            }
        )

    val skillOptions: List<String>
        get() = filterOptions(
            "Any",
            mentorProfiles.flatMap { it.savedExpertise() }
        )
    val hasActiveMentorFilters: Boolean
        get() = filterArea != "All expertise" ||
                filterIndustry != "All industries" ||
                filterSkills != "Any" ||
                filterAvailability != "Any time" ||
                filterRating != "Any"

    fun resetMentorFilters() {
        filterArea = "All expertise"
        filterIndustry = "All industries"
        filterSkills = "Any"
        customFilterArea = ""
        customFilterIndustry = ""
        customFilterSkill = ""
        filterAvailability = "Any time"
        filterRating = "Any"
        query = ""
    }

    // ==============================
    // AVAILABILITY
    // ==============================

    private fun matchingAvailabilityMentorIds(): Set<Int> {
        val zone = TimeZone.getTimeZone("Asia/Riyadh")
        val now = Calendar.getInstance(zone, Locale.US)

        val daysUntilSunday =
            (Calendar.SUNDAY - now.get(Calendar.DAY_OF_WEEK) + 7) % 7

        val offsets = when (filterAvailability) {
            "This week" -> 0..daysUntilSunday
            "Next week" ->
                (daysUntilSunday + 1)..(daysUntilSunday + 7)
            "Weekends" -> 0..7
            else -> return emptySet()
        }

        val dayFormat = SimpleDateFormat("EEE", Locale.US).apply {
            timeZone = zone
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = zone
        }

        val dateTimeFormat =
            SimpleDateFormat("yyyy-MM-dd h:mm a", Locale.US).apply {
                timeZone = zone
                isLenient = false
            }

        val matchingIds = mutableSetOf<Int>()

        for (offset in offsets) {
            val day = (now.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }

            val weekday = dayFormat.format(day.time)

            if (
                filterAvailability == "Weekends" &&
                weekday !in listOf("Fri", "Sat")
            ) {
                continue
            }

            allMentorAvailabilitySlots
                .filter { it.dayOfWeek == weekday }
                .forEach { slot ->

                    val slotDateTime = runCatching {
                        dateTimeFormat.parse(
                            "${dateFormat.format(day.time)} ${slot.startTime.trim()}"
                        )
                    }.getOrNull()

                    if (
                        slotDateTime != null &&
                        slotDateTime.after(now.time)
                    ) {
                        matchingIds.add(slot.mentorId)
                    }
                }
        }

        return matchingIds
    }

    fun filteredRoomMentors(): List<MentorProfile> {
        val searchText = query.trim()

        val availableMentorIds =
            if (filterAvailability == "Any time") {
                emptySet()
            } else {
                matchingAvailabilityMentorIds()
            }

        return mentorProfiles.filter { mentor ->

            val mentorSkills = mentor.savedExpertise().joinToString("|")

            val matchesSearch =
                searchText.isEmpty() ||
                        mentor.fullName.contains(searchText, ignoreCase = true) ||
                        mentor.specialization.contains(searchText, ignoreCase = true) ||
                        mentorSkills.contains(searchText, ignoreCase = true)

            val matchesArea = when (filterArea) {
                "All expertise" -> true

                "Other" -> customFilterArea.isNotBlank() &&
                        mentor.specialization.trim().equals(
                            customFilterArea.trim(), ignoreCase = true
                        )

                else -> mentor.specialization.trim().equals(
                    filterArea, ignoreCase = true
                )
            }

            val matchesRating = when (filterRating) {
                "4.0+" -> mentor.rating >= 4.0
                "4.5+" -> mentor.rating >= 4.5
                "4.8+" -> mentor.rating >= 4.8
                else -> true
            }

            val matchesSkills = when (filterSkills) {
                "Any" -> true

                "Other" -> customFilterSkill.isNotBlank() &&
                        mentor.savedExpertise().any {
                            it.equals(customFilterSkill.trim(), ignoreCase = true)
                        }

                else -> mentor.savedExpertise().any {
                    it.equals(filterSkills, ignoreCase = true)
                }
            }

            val mentorIndustry = runCatching {
                JSONObject(mentor.profileData).optString("industry", "")
            }.getOrDefault("")

            val matchesIndustry = when (filterIndustry) {
                "All industries" -> true

                "Other" -> customFilterIndustry.isNotBlank() &&
                        mentorIndustry.trim().equals(
                            customFilterIndustry.trim(), ignoreCase = true
                        )

                else -> mentorIndustry.trim().equals(
                    filterIndustry, ignoreCase = true
                )
            }

            val matchesAvailability =
                filterAvailability == "Any time" ||
                        mentor.mentorId in availableMentorIds

            matchesSearch &&
                    matchesArea &&
                    matchesRating &&
                    matchesSkills &&
                    matchesIndustry &&
                    matchesAvailability
        }
    }
}
