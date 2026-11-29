package edu.iau.cshj.csc402.myapplication.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/** Mentor-only notes are kept out of shared session records. */
@Entity(
    tableName = "session_private_notes",
    foreignKeys = [ForeignKey(
        entity = SessionEntity::class,
        parentColumns = ["sessionId"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class SessionPrivateNoteEntity(
    @PrimaryKey val sessionId: Int,
    val note: String
)
