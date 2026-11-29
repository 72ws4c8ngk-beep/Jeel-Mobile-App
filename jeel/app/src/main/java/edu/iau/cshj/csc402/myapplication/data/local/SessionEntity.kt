package edu.iau.cshj.csc402.myapplication.data.local



import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import org.json.JSONObject

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["menteeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MentorEntity::class,
            parentColumns = ["mentorId"],
            childColumns = ["mentorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["menteeId"]),
        Index(value = ["mentorId"])
    ]
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val sessionId: Int = 0,

    val menteeId: Int,
    val mentorId: Int,
    val sessionDate: String,
    val sessionTime: String,
    val status: String = "Pending",
    val notes: String = "",
    val rating: Int? = null,
    val feedback: String = "",
    val zoomMeetingLink: String = ""
)

// Keep existing plain-text bookings readable while storing the selected topic for new ones.
internal fun encodeBookingDetails(topic: String, note: String): String =
    JSONObject().put("topic", topic.trim()).put("note", note.trim()).toString()

private fun SessionEntity.bookingDetails(): JSONObject? = runCatching { JSONObject(notes) }
    .getOrNull()?.takeIf { it.has("topic") && it.has("note") }

internal val SessionEntity.bookingTopic: String
    get() = bookingDetails()?.optString("topic").orEmpty().trim().ifBlank { "Mentorship session" }

internal val SessionEntity.bookingNote: String
    get() = bookingDetails()?.optString("note") ?: notes
