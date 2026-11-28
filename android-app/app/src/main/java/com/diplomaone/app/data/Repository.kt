package com.diplomaone.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.util.concurrent.TimeUnit

data class Branch(val key: String, val nameEn: String, val nameGu: String, val code: String, val semesters: Map<String, List<String>>)
data class SubjectMeta(val nameEn: String, val nameGu: String, val category: String, val credits: Int)
data class PaperSession(val code: String, val session: String, val label: String, val isFree: Boolean)

object Repository {
    // CDN commit pinned to current deployed web version
    private const val COMMIT = "e7f7730"
    private const val BASE = "https://cdn.jsdelivr.net/gh/Sunilpa4/diplomaone-content@$COMMIT"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    // Static catalog data matching the website
    val branches: List<Branch> = listOf(
        Branch("computer", "Computer Engineering", "કમ્પ્યુટર એન્જિનિયરિંગ", "07", mapOf(
            "1" to listOf("DI01000131","DI01000151","DI01000021"),
            "2" to listOf("DI02000101"),
            "3" to listOf("DI03000021","DI03000011","DI03000031","DI03000041","DI03000051"),
            "4" to listOf("DI04000021","DI04000011")
        )),
        Branch("mechanical", "Mechanical Engineering", "મિકેનિકલ એન્જિનિયરિંગ", "19", mapOf(
            "1" to listOf("DI01000021","DI01000191","DI01000181"),
            "2" to listOf("DI01000121"),
            "3" to listOf("DI03000141","DI03000161","DI03000171","DI03019011","DI03000151","DI03000201"),
            "4" to listOf("DI04019011","DI04000241","DI04000251")
        )),
        Branch("civil", "Civil Engineering", "સિવિલ એન્જિનિયરિંગ", "06", mapOf(
            "1" to listOf("DI01000021","DI01000121","DI01006021")
        )),
        Branch("electrical", "Electrical Engineering", "ઇલેક્ટ્રિકલ એન્જિનિયરિંગ", "09", mapOf(
            "1" to listOf("DI01000021","DI01000081","DI01009011"),
            "2" to listOf("DI02000161","DI02000171"),
            "3" to listOf("DI03000081","DI03000091","DI03000101","DI03009011","DI03009021"),
            "4" to listOf("DI04000171","DI04000321","DI04009011")
        )),
        Branch("chemical", "Chemical Engineering", "કેમિકલ એન્જિનિયરિંગ", "05", mapOf(
            "1" to listOf("DI01000021","DI01005011","DI01005021"),
            "2" to listOf("DI02005021","DI02005011","DI01000121"),
            "3" to listOf("DI03005031","DI03005021","DI03005061","DI03005011"),
            "4" to listOf("DI04005021","DI04005041","DI04005071")
        ))
    )

    private val subjectNamesEn = mapOf(
        "DI01000021" to "Mathematics - I",
        "DI01000081" to "DC Circuit",
        "DI01000121" to "Applied Physics",
        "DI01000131" to "Computer Programming Fundamentals (C)",
        "DI01000151" to "Basics of Electronics",
        "DI01000181" to "Engineering Materials Science",
        "DI01000191" to "Elements of Mechanical Engineering",
        "DI01005011" to "Plant Utilities",
        "DI01005021" to "Material Science and Technology",
        "DI01006021" to "Construction Material",
        "DI01009011" to "Electronics Devices & Circuits",
        "DI02000101" to "Scripting Language (Python)",
        "DI02000161" to "Fundamental of Digital Electronics",
        "DI02000171" to "AC Fundamental",
        "DI02005011" to "Basic Chemical Engineering Calculations",
        "DI02005021" to "Mechanical Operation",
        "DI03000011" to "Digital Electronics Fundamentals",
        "DI03000021" to "Data Structures",
        "DI03000031" to "Relational Database Management System",
        "DI03000041" to "Fundamentals of Operating System",
        "DI03000051" to "Computer Networks",
        "DI03000081" to "Electrical Machines I",
        "DI03000091" to "Electrical Instrumentation",
        "DI03000101" to "Electrical Power Transmission & Distribution",
        "DI03000141" to "Theory of Machines and Mechanisms",
        "DI03000151" to "Measurements and Metrology",
        "DI03000161" to "Manufacturing Engineering-I",
        "DI03000171" to "Fluid Mechanics and Hydraulic Machinery",
        "DI03000201" to "Basics of Applied Mechanics",
        "DI03005011" to "Basics of Process Instrumentations",
        "DI03005021" to "Fluid Flow Operation",
        "DI03005031" to "Process Heat Transfer",
        "DI03005061" to "Process Calculation",
        "DI03009011" to "Electrical Wiring Estimating & Contracting",
        "DI03009021" to "Electrical Power Generation",
        "DI03019011" to "Engineering Thermodynamics",
        "DI04000011" to "Software Engineering",
        "DI04000021" to "Object Oriented Programming - Java",
        "DI04000171" to "Microcontroller & its Applications",
        "DI04000241" to "Manufacturing Engineering - II",
        "DI04000251" to "Design of Machine Elements",
        "DI04000321" to "Electrical Machines - II",
        "DI04005021" to "Mass Transfer-I",
        "DI04005041" to "Chemical Engineering Thermodynamics",
        "DI04005071" to "Petroleum Refining and Petroleum Technology",
        "DI04009011" to "Substation Engineering",
        "DI04019011" to "Thermal Engineering - I"
    )

    private val sessionMap = mapOf(
        "DI01000021" to listOf("winter-2025","summer-2026"),
        "DI01000081" to listOf("summer-2026"),
        "DI01000121" to listOf("winter-2025","summer-2026"),
        "DI01000131" to listOf("summer-2026"),
        "DI01000151" to listOf("summer-2026"),
        "DI01000181" to listOf("winter-2025","summer-2025","summer-2026"),
        "DI01000191" to listOf("winter-2025","summer-2025","summer-2026"),
        "DI01005011" to listOf("winter-2025","summer-2026"),
        "DI01005021" to listOf("winter-2025","summer-2026"),
        "DI01006021" to listOf("winter-2025","summer-2026"),
        "DI01009011" to listOf("summer-2026"),
        "DI02000101" to listOf("summer-2026"),
        "DI02000161" to listOf("summer-2026"),
        "DI02000171" to listOf("summer-2026"),
        "DI02005011" to listOf("winter-2025","summer-2026"),
        "DI02005021" to listOf("winter-2025","summer-2026"),
        "DI03000011" to listOf("summer-2026"),
        "DI03000021" to listOf("summer-2026"),
        "DI03000031" to listOf("summer-2026"),
        "DI03000041" to listOf("summer-2026"),
        "DI03000051" to listOf("summer-2026"),
        "DI03000081" to listOf("summer-2026"),
        "DI03000091" to listOf("summer-2026"),
        "DI03000101" to listOf("summer-2026"),
        "DI03000141" to listOf("summer-2026"),
        "DI03000151" to listOf("summer-2026"),
        "DI03000161" to listOf("winter-2025","summer-2026"),
        "DI03000171" to listOf("winter-2025","summer-2026"),
        "DI03000201" to listOf("winter-2025","summer-2026"),
        "DI03005011" to listOf("winter-2025","summer-2026"),
        "DI03005021" to listOf("winter-2025","summer-2026"),
        "DI03005031" to listOf("winter-2025","summer-2026"),
        "DI03005061" to listOf("winter-2025","summer-2026"),
        "DI03009011" to listOf("summer-2026"),
        "DI03009021" to listOf("summer-2026"),
        "DI03019011" to listOf("winter-2025","summer-2026"),
        "DI04000011" to listOf("summer-2026"),
        "DI04000021" to listOf("summer-2026"),
        "DI04000171" to listOf("summer-2026"),
        "DI04000241" to listOf("summer-2026"),
        "DI04000251" to listOf("summer-2026"),
        "DI04000321" to listOf("summer-2026"),
        "DI04005021" to listOf("summer-2026"),
        "DI04005041" to listOf("summer-2026"),
        "DI04005071" to listOf("summer-2026"),
        "DI04009011" to listOf("summer-2026"),
        "DI04019011" to listOf("summer-2026")
    )

    val sessionLabels = mapOf(
        "winter-2025" to "Winter 2025",
        "summer-2025" to "Summer 2025",
        "summer-2026" to "Summer 2026"
    )

    fun subjectName(code: String): String = subjectNamesEn[code] ?: code
    fun sessionsFor(code: String): List<PaperSession> {
        val sess = sessionMap[code] ?: return emptyList()
        return sess.map { s ->
            PaperSession(code, s, sessionLabels[s] ?: s, isFree = s == "winter-2025" || s == "summer-2025")
        }
    }
    fun paperUrl(code: String, session: String): String = "$BASE/papers/$code/$session.html"

    suspend fun fetchPaperHtml(url: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext Result.failure(Exception("HTTP ${resp.code}"))
                val html = resp.body?.string() ?: return@withContext Result.failure(Exception("Empty response"))
                // Extract <main> or <body> content
                val doc = Jsoup.parse(html)
                val content = doc.selectFirst("main, article, .page, #content, body") ?: doc.body() ?: doc
                // Rewrite relative image URLs
                content.select("img").forEach { img ->
                    val src = img.attr("src")
                    if (src.isNotEmpty() && !src.startsWith("http")) {
                        val base = url.substringBeforeLast("/")
                        img.attr("src", "$base/$src")
                    }
                }
                Result.success(content.html())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
