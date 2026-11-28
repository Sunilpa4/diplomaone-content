package com.diplomaone.app.navigation

object Routes {
    const val BRANCHES = "branches"
    const val SEMESTERS = "semesters/{branchKey}"
    const val SUBJECTS = "subjects/{branchKey}/{sem}"
    const val SESSIONS = "sessions/{branchKey}/{sem}/{code}"
    const val PAPER = "paper/{code}/{session}"

    fun semesters(branchKey: String) = "semesters/$branchKey"
    fun subjects(branchKey: String, sem: String) = "subjects/$branchKey/$sem"
    fun sessions(branchKey: String, sem: String, code: String) = "sessions/$branchKey/$sem/$code"
    fun paper(code: String, session: String) = "paper/$code/$session"
}
