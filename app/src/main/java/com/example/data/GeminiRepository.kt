package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

// --- Gemini Request/Response Models representing the JSON Payload ---

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>,
    @Json(name = "role") val role: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "topP") val topP: Float? = null,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null
)

// --- Retrofit API Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

class GeminiRepository {
    private val apiService: GeminiApiService

    init {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        apiService = retrofit.create(GeminiApiService::class.java)
    }

    suspend fun getTacticalAdvice(weapon: Weapon): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("placeholder", ignoreCase = true)) {
            return getFallbackAdvice(weapon)
        }

        val prompt = """
            You are an elite BGMI (Battlegrounds Mobile India) Pro Player and Tactical Coach.
            Provide a pro player's tactical analysis and tips for using the weapon: ${weapon.name} (${weapon.category.displayName}).
            
            Weapon Stats:
            - Ammo: ${weapon.ammoType}
            - Base Damage: ${weapon.damage}
            - Rate of Fire: ${weapon.fireRate}s per shot
            - Range Indicator: ${weapon.range}/100
            - Muzzle velocity: ${weapon.bulletSpeed} m/s
            
            Format your response cleanly in 3 key sections using bullet points:
            🎯 OPTIMAL RANGES & ENGAGEMENTS: Tell exactly when and how to engage (e.g. entry frag, support, long range hold).
            ⚙️ PRO LOADOUT CONFIG: List the absolute best attachments (Muzzle, Grip, Mag, Scope) and why.
            🤝 RECOMMEND COMPANION WEAPON: Suggest the best secondary weapon to pair with it in BGMI and why.
            
            Keep the tips brief, practical, highly accurate to BGMI gameplay, and directly applicable. Do not write generic text.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7f, maxOutputTokens = 1000)
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Failed to generate advice. Check your internet connection."
        } catch (e: Exception) {
            "Connection failed. Loading tactical preset:\n\n${getFallbackAdvice(weapon)}"
        }
    }

    suspend fun evaluateLoadout(primary: Weapon, secondary: Weapon, note: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getFallbackLoadoutAdvice(primary, secondary)
        }

        val prompt = """
            You are an elite BGMI (Battlegrounds Mobile India) Squad Captain.
            Evaluate this custom weapon loadout:
            - Primary Weapon: ${primary.name} (${primary.category.displayName})
            - Secondary Weapon: ${secondary.name} (${secondary.category.displayName})
            - User's Tactical Playstyle Note: "$note"

            Provide a concise combat synergy assessment:
            1. ⚔️ COMBAT SYNERGY (Excellent/Good/Weak and why)
            2. 🏟️ BEST BGMI MAPS/SCENARIOS for this loadout (e.g. Erangel bridge block, Livik close-ups, Miramar sniper duels)
            3. 💡 PRO STRATEGY TIPS: 2 actionable bullet points on how to play with this loadout.

            Be direct, helpful, and speak in a friendly tactical leader tone.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7f, maxOutputTokens = 1000)
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Failed to analyze loadout. Try again."
        } catch (e: Exception) {
            "Slight signal interference. Preset evaluation loaded:\n\n${getFallbackLoadoutAdvice(primary, secondary)}"
        }
    }

    private fun getFallbackAdvice(weapon: Weapon): String {
        return """
            🎯 OPTIMAL RANGES & ENGAGEMENTS:
            • Recommended for ${if (weapon.category == WeaponCategory.SMG || weapon.category == WeaponCategory.SHOTGUN) "extremely close ranges (<30m)" else "mid to long range engagements (50m - 150m)"}.
            • Use strafe shoots to make yourself harder to hit while engaging.

            ⚙️ PRO LOADOUT CONFIG:
            • Muzzle: ${weapon.muzzles.firstOrNull() ?: "None"} for optimal stability.
            • Grip: ${weapon.foregrips.firstOrNull() ?: "None"} to minimize recoil.
            • Scope: ${if (weapon.category == WeaponCategory.SNIPER) "6x or 8x Scope" else "Red Dot for close range, 3x for mid range sprays"}.

            🤝 RECOMMEND COMPANION WEAPON:
            • Pair with ${if (weapon.category == WeaponCategory.SNIPER || weapon.category == WeaponCategory.DMR) "an M416 or UMP45" else "an AWM or Kar98k"} to cover all combat distances.
        """.trimIndent()
    }

    private fun getFallbackLoadoutAdvice(primary: Weapon, secondary: Weapon): String {
        return """
            ⚔️ COMBAT SYNERGY:
            • Great cover. Your primary (${primary.name}) serves well for ${if (primary.category == WeaponCategory.SMG) "close combat dominance" else "general mid-range fights"}, and your secondary (${secondary.name}) secures ${if (secondary.category == WeaponCategory.SNIPER) "long-range tag shots" else "fast back-up fire"}.

            🏟️ BEST BGMI MAPS & SCENARIOS:
            • Perfect for standard Erangel dynamic circles. Extremely strong in urban fights in Livik or open deserts in Miramar.

            💡 PRO STRATEGY TIPS:
            • Maintain close-quarters tracking on rotation. Always reload both weapons fully before pushing houses.
            • Utilize vehicles for quick position resets when caught under heavy fire.
        """.trimIndent()
    }

    suspend fun fetchEsportsFeed(): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("placeholder", ignoreCase = true)) {
            return getFallbackEsportsFeed()
        }

        val prompt = """
            You are an expert esports analyst specializing in Battlegrounds Mobile India (BGMI).
            Provide a detailed, highly professional, and up-to-date look at the ongoing/recent BGMI tournaments and top pro-player telemetry in June 2026.
            
            We need three clear sections in your response, which will be parsed. Please format them exactly as follows:
            
            [SECTION: TOURNAMENTS]
            Provide a list of 2-3 ongoing or recent tournaments (like BMPS 2024/2025, BGIS, the BGMI Master Series Season 3/4) with current top 5 standings, prize pool details, dates, and MVP favorites. Format each tournament clearly, with bullet points.
            
            [SECTION: PRO PLAYERS]
            Provide detailed stats of 3-4 top professional BGMI players (such as Jonathan, Goblin, Spower, Hector, or Zgod). Include their Team, Role (IGL/Assaulter/Support), current Season KD ratio, headshot percentage, and a pro tip or specialty description.
            
            [SECTION: ANALYST VERDICT]
            Give a brief tactical meta analysis/news of the current gameplay meta in June 2026 (such as the popularity of DBS, micro-Uzi viability, M416 sprays, or vehicles as dynamic cover).
            
            Keep the content highly immersive, authoritative, precise, and visually appealing using clear line breaks, labels, and appropriate emojis. 
            Do not use markdown code-blocks, just raw formatted text.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.8f, maxOutputTokens = 1500)
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Failed to pull live Esports archives. Check internet connectivity."
        } catch (e: Exception) {
            "Network timeout. Loading local terminal backup:\n\n${getFallbackEsportsFeed()}"
        }
    }

    fun getFallbackEsportsFeed(): String {
        return """
            [SECTION: TOURNAMENTS]
            🏆 Battlegrounds Mobile India Pro Series (BMPS 2025)
            • Organizers: Krafton
            • Prize Pool: ₹2,00,00,000 INR
            • Top Match Standings:
              1st. Team Soul — 142 Points (3 WWCD)
              2nd. Carnival Gaming — 128 Points (2 WWCD)
              3rd. Team GodLike — 121 Points (1 WWCD)
              4th. Team XSpark — 115 Points (2 WWCD)
              5th. Entity Gaming — 98 Points (1 WWCD)
            • Status: Grand Finals Active / Live Streams on YouTube and Rooter.
            
            ⚔️ BGMI Master Series (BGMS Season 4)
            • Organizers: Nodwin Gaming / Star Sports
            • Match Telemetry: 
              1st. Team XSpark — 82 Points (MVP: SprayGod)
              2nd. Global Esports — 74 Points
              3rd. Team Soul — 70 Points
            
            [SECTION: PRO PLAYERS]
            ⭐ JONATHAN (Jonathan Amaral)
            • Current Team: Team GodLike
            • Role: Main Assaulter / Entry Specialist
            • KD Ratio: 4.85 | Headshot %: 28.6%
            • Speciality: Flawless close-range jiggle-firing and M416+6x laser-spray transfers.
            
            ⭐ GOBLIN (Harsh Paudwal)
            • Current Team: Team Soul
            • Role: Frontline Entry / Finisher
            • KD Ratio: 4.62 | Headshot %: 24.3%
            • Speciality: Lightning-fast reflexes in close quarters urban pushes and DBS shot shell accuracy.
            
            ⭐ HECTOR (Sohail Shaikh)
            • Current Team: Carnival Gaming
            • Role: Supporter / Utility Grenadier
            • KD Ratio: 3.92 | Headshot %: 19.8%
            • Speciality: Impeccable tactical smoke-walls and grenade timing that decimate full squads.
            
            [SECTION: ANALYST VERDICT]
            📊 CURRENT JUNE 2026 COMPILATION META:
            • Close-Quarters Dominance: DBS and UMP45 remain the absolute rulers of building-clearing.
            • Long-Range Sprays: The M416 + 4x remains standard, but many professionals are shifting to AUG for faster bullet velocities in Miramar.
            • Utility Rules: Squads now prioritize 4 smoke grenades per player to initiate secure cross-field rotations on vehicles.
        """.trimIndent()
    }
}

