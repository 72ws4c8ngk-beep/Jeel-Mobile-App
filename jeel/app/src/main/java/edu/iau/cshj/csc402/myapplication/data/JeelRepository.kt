
package edu.iau.cshj.csc402.myapplication.data

import android.content.Context
import edu.iau.cshj.csc402.myapplication.data.local.GoalEntity
import edu.iau.cshj.csc402.myapplication.data.local.JeelDao
import edu.iau.cshj.csc402.myapplication.data.local.JeelDatabase
import edu.iau.cshj.csc402.myapplication.data.local.MentorEntity
import edu.iau.cshj.csc402.myapplication.data.local.SessionEntity
import edu.iau.cshj.csc402.myapplication.data.local.UserEntity
import edu.iau.cshj.csc402.myapplication.data.local.MentorProfile
import edu.iau.cshj.csc402.myapplication.data.local.AvailabilityEntity
import kotlinx.coroutines.flow.Flow
import edu.iau.cshj.csc402.myapplication.data.security.PasswordHasher

/** Local persistence boundary. Suspend operations must be called from a coroutine. */
class JeelRepository(private val dao: JeelDao) {

    fun observeGoals(menteeId: Int) = dao.observeGoals(menteeId)

    suspend fun addGoal(menteeId: Int, title: String, description: String): Boolean {
        if (title.isBlank() || dao.getUserById(menteeId)?.role != "Mentee") return false
        dao.insertGoal(GoalEntity(
            menteeId = menteeId,
            title = title.trim(),
            description = description.trim(),
            createdAt = System.currentTimeMillis()
        ))
        return true
    }

    suspend fun addAction(menteeId: Int, goalId: Int, title: String): Boolean =
        title.isNotBlank() && dao.addActionForMentee(menteeId, goalId, title.trim())

    suspend fun setActionCompleted(menteeId: Int, actionId: Int, completed: Boolean): Boolean =
        dao.setActionCompleted(menteeId, actionId, completed) == 1

    fun observeUser(id: Int) = dao.observeUser(id)
    fun observeReadNotifications(id: Int) = dao.observeReadNotifications(id)
    suspend fun markNotificationsRead(id: Int, keys: List<String>) =
        dao.markNotificationsRead(keys.map { edu.iau.cshj.csc402.myapplication.data.local.NotificationReadEntity(id, it) })

    suspend fun saveProfile(id: Int, name: String, email: String, profile: Map<String, String>) {
        val cleanEmail = email.trim().lowercase()
        require(name.isNotBlank()) { "Please enter your full name." }
        require(android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) { "Please enter a valid email address." }
        val age = profile["age"].orEmpty().toIntOrNull()
        require(age != null && age in 1..120) { "Please enter a valid age." }
        val current = requireNotNull(dao.getUserById(id)) { "Account not found." }
        val existing = dao.getUserByEmail(cleanEmail)
        require(existing == null || existing.userId == id) { "This email belongs to another account." }
        val mentor = dao.getMentorByUserId(id)?.let {
            val years = profile["years"].orEmpty().toIntOrNull()
            require(years != null && years in 0..100) { "Please enter valid years of experience." }
            it.copy(specialization = profile["specialization"].orEmpty().ifBlank { it.specialization }, yearsOfExperience = years)
        }
        dao.saveProfile(current.copy(fullName = name.trim(), email = cleanEmail,
            bio = profile["bio"].orEmpty(), experience = profile["years"].orEmpty(),
            profileData = runCatching { org.json.JSONObject(current.profileData) }.getOrDefault(org.json.JSONObject()).apply {
                profile.forEach { (key, value) -> put(key, value) }
            }.toString()), mentor)
    }

    suspend fun insertUser(user: UserEntity): Long = dao.insertUser(user)
    suspend fun getUserById(userId: Int): UserEntity? = dao.getUserById(userId)
    suspend fun getUserByEmail(email: String): UserEntity? = dao.getUserByEmail(email)
    suspend fun updateUser(user: UserEntity) = dao.updateUser(user)

    suspend fun changePassword(userId: Int, currentPassword: String, newPassword: String): Boolean {
        if (currentPassword.isEmpty() || newPassword.length < 8 || newPassword == currentPassword) return false
        val user = dao.getUserById(userId) ?: return false
        if (user.passwordHash.isBlank() || user.passwordSalt.isBlank()) return false

        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            if (!PasswordHasher.verifyPassword(currentPassword, user.passwordSalt, user.passwordHash)) {
                return@withContext false
            }
            val newSalt = PasswordHasher.generateSalt()
            val newHash = PasswordHasher.hashPassword(newPassword, newSalt)
            dao.replacePassword(userId, user.passwordHash, user.passwordSalt, newHash, newSalt) == 1
        }
    }

    suspend fun resetPassword(email: String, newPassword: String): Boolean {
        val cleanEmail = email.trim().lowercase()

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(cleanEmail).matches()
        ) {
            return false
        }

        if (newPassword.length < 8) {
            return false
        }

        val user = dao.getUserByEmail(cleanEmail) ?: return false

        val newSalt = PasswordHasher.generateSalt()
        val newHash = PasswordHasher.hashPassword(newPassword, newSalt)

        dao.updateUser(
            user.copy(
                passwordSalt = newSalt,
                passwordHash = newHash
            )
        )

        return true
    }

    suspend fun insertMentor(mentor: MentorEntity): Long = dao.insertMentor(mentor)
    fun getAllMentors(): Flow<List<MentorEntity>> = dao.getAllMentors()
    fun getMentorProfiles(): Flow<List<MentorProfile>> = dao.getMentorProfiles()
    suspend fun getMentorById(mentorId: Int): MentorEntity? = dao.getMentorById(mentorId)
    suspend fun getMentorByUserId(userId: Int): MentorEntity? = dao.getMentorByUserId(userId)
    suspend fun updateMentor(mentor: MentorEntity) = dao.updateMentor(mentor)

    suspend fun insertSession(session: SessionEntity): Long = dao.insertSession(session)
    suspend fun countExistingBookings(
        mentorId: Int,
        sessionDate: String,
        sessionTime: String
    ): Int = dao.countExistingBookings(
        mentorId,
        sessionDate,
        sessionTime
    )
    fun getSessionsByMentee(menteeId: Int): Flow<List<SessionEntity>> =
        dao.getSessionsByMentee(menteeId)
    fun getSessionsByMentor(mentorId: Int): Flow<List<SessionEntity>> =
        dao.getSessionsByMentor(mentorId)
    suspend fun getSessionById(sessionId: Int): SessionEntity? = dao.getSessionById(sessionId)
    suspend fun updateSession(session: SessionEntity) = dao.updateSession(session)
    suspend fun rescheduleSession(
        sessionId: Int,
        menteeId: Int,
        newDate: String,
        newTime: String
    ): Boolean {
        return dao.rescheduleSession(
            sessionId,
            menteeId,
            newDate,
            newTime
        ) == 1
    }
    suspend fun getPrivateSessionNote(sessionId: Int, mentorUserId: Int): String? =
        dao.getPrivateSessionNote(sessionId, mentorUserId)

    suspend fun savePrivateSessionNote(sessionId: Int, mentorUserId: Int, note: String): Boolean =
        dao.savePrivateSessionNote(sessionId, mentorUserId, note.trim())

    suspend fun completeSession(id: Int, mentorId: Int): Boolean =
        dao.completeSession(id, mentorId) == 1

    suspend fun cancelSession(id: Int, menteeId: Int?, mentorId: Int?): Boolean =
        dao.cancelSession(id, menteeId, mentorId) == 1

    suspend fun submitReview(id: Int, menteeId: Int, rating: Int, feedback: String): Boolean {
        require(rating in 1..5) { "Select a rating from 1 to 5." }
        return dao.saveReview(id, menteeId, rating, feedback.trim()) == 1
    }

    // MENTOR AVAILABILITY

    suspend fun insertAvailability(availability: AvailabilityEntity): Long =
        dao.insertAvailability(availability)

    fun getAvailabilityByMentor(mentorId: Int): Flow<List<AvailabilityEntity>> =
        dao.getAvailabilityByMentor(mentorId)

    suspend fun updateAvailability(availability: AvailabilityEntity) =
        dao.updateAvailability(availability)

    suspend fun deleteAvailability(availability: AvailabilityEntity) =
        dao.deleteAvailability(availability)

    companion object {
        fun getRepository(context: Context): JeelRepository =
            JeelRepository(JeelDatabase.getDatabase(context).jeelDao())
    }
}
