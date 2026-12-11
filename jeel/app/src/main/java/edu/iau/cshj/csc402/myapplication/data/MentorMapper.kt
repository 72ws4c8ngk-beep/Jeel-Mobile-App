package edu.iau.cshj.csc402.myapplication.data

import edu.iau.cshj.csc402.myapplication.R
import edu.iau.cshj.csc402.myapplication.data.local.MentorProfile
import org.json.JSONObject

internal fun MentorProfile.savedExpertise(): List<String> {
    val details = runCatching {
        JSONObject(profileData)
    }.getOrNull() ?: return emptyList()

    val key = if (details.has("expertise")) {
        "expertise"
    } else {
        "skills"
    }

    return details.optString(key)
        .split("|", ",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}

internal fun MentorProfile.toDisplayMentor(): Mentor {

    val details = runCatching {
        JSONObject(profileData)
    }.getOrNull()

    val topics = details?.optString("topics").orEmpty()
        .split("|", ",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    val savedBio = details?.let {
        if (it.has("bio")) {
            it.optString("bio")
        } else {
            it.optString("description")
        }
    }.orEmpty()

    return Mentor(
        name = fullName,

        job = details?.optString("job")
            ?.ifBlank { details.optString("jobTitle") }
            ?.ifBlank { "Mentor" } ?: "Mentor",

        area = specialization,

        years = yearsOfExperience,

        rating = rating.toString(),

        image = details?.optString("photo")
            ?.toIntOrNull() ?: R.drawable.jeel_omar,

        tags = topics,

        available = hasAvailability,

        bio = savedBio,

        photoUri = details?.optString("photoUri")
            ?.takeIf { it.isNotBlank() },

        avatarColorHex = details?.optString("avatarColor")
            .orEmpty()
    )
}