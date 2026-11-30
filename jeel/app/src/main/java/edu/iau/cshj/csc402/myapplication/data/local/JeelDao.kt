
package edu.iau.cshj.csc402.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface JeelDao {

    @androidx.room.Transaction
    @Query("SELECT * FROM goals WHERE menteeId = :menteeId ORDER BY createdAt DESC, goalId DESC")
    fun observeGoals(menteeId: Int): Flow<List<GoalWithActions>>

    @Insert
    suspend fun insertGoal(goal: GoalEntity)

    @Insert
    suspend fun insertAction(action: ActionItemEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM goals WHERE goalId = :goalId AND menteeId = :menteeId)")
    suspend fun ownsGoal(menteeId: Int, goalId: Int): Boolean

    @androidx.room.Transaction
    suspend fun addActionForMentee(menteeId: Int, goalId: Int, title: String): Boolean {
        if (!ownsGoal(menteeId, goalId)) return false
        insertAction(ActionItemEntity(goalId = goalId, title = title))
        return true
    }

    @Query("""
        UPDATE action_items SET isCompleted = :completed
        WHERE actionId = :actionId AND goalId IN (SELECT goalId FROM goals WHERE menteeId = :menteeId)
    """)
    suspend fun setActionCompleted(menteeId: Int, actionId: Int, completed: Boolean): Int

    @Query("SELECT * FROM users WHERE userId = :userId")
    fun observeUser(userId: Int): Flow<UserEntity?>

    @Query("SELECT eventKey FROM notification_reads WHERE userId = :userId")
    fun observeReadNotifications(userId: Int): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markNotificationsRead(reads: List<NotificationReadEntity>)

    @androidx.room.Transaction
    suspend fun saveProfile(user: UserEntity, mentor: MentorEntity?) {
        updateUser(user)
        if (mentor != null) updateMentor(mentor)
    }

    @Query("UPDATE mentors SET rating = COALESCE((SELECT AVG(rating) FROM sessions WHERE mentorId = :mentorId AND rating IS NOT NULL), 0.0) WHERE mentorId = :mentorId")
    suspend fun refreshMentorRating(mentorId: Int)

    @androidx.room.Transaction
    suspend fun saveReview(id: Int, menteeId: Int, rating: Int, feedback: String): Int {
        val updated = submitReview(id, menteeId, rating, feedback)
        if (updated == 1) getSessionById(id)?.let { refreshMentorRating(it.mentorId) }
        return updated
    }

    // USERS

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUserById(userId: Int): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("""
        UPDATE users SET passwordHash = :newHash, passwordSalt = :newSalt
        WHERE userId = :userId AND passwordHash = :oldHash AND passwordSalt = :oldSalt
    """)
    suspend fun replacePassword(
        userId: Int,
        oldHash: String,
        oldSalt: String,
        newHash: String,
        newSalt: String
    ): Int


    // MENTORS

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMentor(mentor: MentorEntity): Long

    @Query("SELECT * FROM mentors WHERE userId = :userId LIMIT 1")
    suspend fun getMentorByUserId(userId: Int): MentorEntity?

    @Query("SELECT * FROM mentors")
    fun getAllMentors(): Flow<List<MentorEntity>>

    @Query("""
    SELECT
        m.mentorId,
        m.userId,
        u.fullName,
        m.specialization,
        m.yearsOfExperience,
        m.rating,
        u.bio,
        u.profileData,
        EXISTS(SELECT 1 FROM availability AS a WHERE a.mentorId = m.mentorId) AS hasAvailability
    FROM mentors AS m
    INNER JOIN users AS u ON m.userId = u.userId
    """)
    fun getMentorProfiles(): Flow<List<MentorProfile>>

    @Query("SELECT * FROM mentors WHERE mentorId = :mentorId")
    suspend fun getMentorById(mentorId: Int): MentorEntity?

    @Update
    suspend fun updateMentor(mentor: MentorEntity)


    // SESSIONS

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: SessionEntity): Long
    @Query("""
    SELECT COUNT(*) FROM sessions
    WHERE mentorId = :mentorId
    AND sessionDate = :sessionDate
    AND sessionTime = :sessionTime
    AND status IN ('Pending', 'Accepted')
""")
    suspend fun countExistingBookings(
        mentorId: Int,
        sessionDate: String,
        sessionTime: String
    ): Int
    @Query("SELECT * FROM sessions WHERE menteeId = :menteeId")
    fun getSessionsByMentee(
        menteeId: Int
    ): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE mentorId = :mentorId")
    fun getSessionsByMentor(
        mentorId: Int
    ): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE sessionId = :sessionId")
    suspend fun getSessionById(
        sessionId: Int
    ): SessionEntity?

    @Update
    suspend fun updateSession(session: SessionEntity)
    @Query("""
    UPDATE sessions
    SET sessionDate = :newDate,
        sessionTime = :newTime,
        status = 'Pending',
        zoomMeetingLink = ''
    WHERE sessionId = :sessionId
    AND menteeId = :menteeId
    AND status IN ('Pending', 'Accepted')
    AND NOT (
        sessionDate = :newDate
        AND sessionTime = :newTime
    )
    AND NOT EXISTS (
        SELECT 1 FROM sessions AS other
        WHERE other.mentorId = sessions.mentorId
        AND other.sessionDate = :newDate
        AND other.sessionTime = :newTime
        AND other.sessionId != :sessionId
        AND other.status IN ('Pending', 'Accepted')
    )
    AND EXISTS (
        SELECT 1 FROM availability AS a
        WHERE a.mentorId = sessions.mentorId
        AND a.startTime = :newTime
        AND a.dayOfWeek = CASE strftime('%w', :newDate)
            WHEN '0' THEN 'Sun'
            WHEN '1' THEN 'Mon'
            WHEN '2' THEN 'Tue'
            WHEN '3' THEN 'Wed'
            WHEN '4' THEN 'Thu'
            WHEN '5' THEN 'Fri'
            WHEN '6' THEN 'Sat'
        END
    )
""")
    suspend fun rescheduleSession(
        sessionId: Int,
        menteeId: Int,
        newDate: String,
        newTime: String
    ): Int

    @Query("""
        SELECT COALESCE(n.note, '') FROM sessions s
        INNER JOIN mentors m ON m.mentorId = s.mentorId
        INNER JOIN users u ON u.userId = m.userId
        LEFT JOIN session_private_notes n ON n.sessionId = s.sessionId
        WHERE s.sessionId = :sessionId AND u.userId = :mentorUserId AND u.role = 'Mentor'
    """)
    suspend fun getPrivateSessionNote(sessionId: Int, mentorUserId: Int): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrivateSessionNote(note: SessionPrivateNoteEntity)

    @androidx.room.Transaction
    suspend fun savePrivateSessionNote(sessionId: Int, mentorUserId: Int, note: String): Boolean {
        if (getPrivateSessionNote(sessionId, mentorUserId) == null) return false
        upsertPrivateSessionNote(SessionPrivateNoteEntity(sessionId, note))
        return true
    }


    @Query("UPDATE sessions SET status = 'Completed' WHERE sessionId = :id AND mentorId = :mentorId AND status = 'Accepted'")
    suspend fun completeSession(id: Int, mentorId: Int): Int

    @Query("UPDATE sessions SET status = 'Cancelled' WHERE sessionId = :id AND (menteeId = :menteeId OR mentorId = :mentorId) AND status IN ('Pending', 'Accepted')")
    suspend fun cancelSession(id: Int, menteeId: Int?, mentorId: Int?): Int

    @Query("UPDATE sessions SET rating = :rating, feedback = :feedback WHERE sessionId = :id AND menteeId = :menteeId AND status = 'Completed' AND rating IS NULL")
    suspend fun submitReview(id: Int, menteeId: Int, rating: Int, feedback: String): Int

    // MENTOR AVAILABILITY

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAvailability(
        availability: AvailabilityEntity
    ): Long

    @Query("""
        SELECT * FROM availability
        WHERE mentorId = :mentorId
        ORDER BY dayOfWeek, startTime
    """)
    fun getAvailabilityByMentor(
        mentorId: Int
    ): Flow<List<AvailabilityEntity>>

    @Update
    suspend fun updateAvailability(
        availability: AvailabilityEntity
    )

    @Delete
    suspend fun deleteAvailability(
        availability: AvailabilityEntity
    )
}
