package edu.iau.cshj.csc402.myapplication.data

import edu.iau.cshj.csc402.myapplication.R

internal const val Note = "I'm exploring product management after graduation. I'd love help identifying the skills and first steps for an associate PM role."
internal data class Mentor(
    val name: String,
    val job: String,
    val area: String,
    val years: Int,
    val rating: String,
    val image: Int,
    val tags: List<String>,
    val available: Boolean = true,
    val bio: String = "",

    // New avatar properties
    val photoUri: String? = null,
    val avatarColorHex: String = ""
)
internal val mentors get() = listOf(
Mentor("Dr. Omar Haddad","Retired Product Director","Product strategy",28,"4.9",R.drawable.jeel_omar,listOf("Career roadmap","Leadership")),
Mentor("Leila Mansour","Head of Design · Noon","UX & design",16,"4.8",R.drawable.jeel_leila,listOf("Portfolio review","UX research")),
Mentor("Nadia Saleh","Senior Data Scientist","Data & analytics",18,"4.9",R.drawable.jeel_nadia,listOf("Data careers","Technical skills"),false)
)
