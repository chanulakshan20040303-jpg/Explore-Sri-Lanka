package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.SriLankaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {

    private const val TAG = "GeminiClient"
    private const val MODEL = "gemini-3.5-flash"
    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Sends a query to the Gemini 3.5 Flash API.
     * Includes a local system prompt that seeds the model with the Sri Lanka destination database,
     * ensuring it answers with professional precision.
     */
    suspend fun getTravelAdvice(userPrompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        // Graceful check if the API key is empty or set to placeholder
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("placeholder", ignoreCase = true)) {
            Log.w(TAG, "Gemini API key is empty or default. Using offline local matching.")
            return@withContext getOfflineLocalResponse(userPrompt)
        }

        // Build the system prompt of our destination database to seed context
        val destinationsSummary = SriLankaDatabase.destinations.joinToString("\n") { 
            "- ${it.name} (${it.category}): ${it.description}. Historical details: ${it.history}. Price: ${it.ticketPrice}. Suitable best during: ${it.bestTime}."
        }
        
        val systemInstruction = """
            You are 'Ayubowan AI', a premium, helpful, luxury tourism assistant for Sri Lanka.
            Answer the user's travel query with rich details, using emojis, bullet points, and highly professional, readable advice.
            Use this official database of premium Sri Lankan destinations where relevant, but you can also suggest other famous spots:
            $destinationsSummary
            
            Keep your answer structured and welcoming! Format with neat sections.
        """.trimIndent()

        // Construct JSON payload manually to keep dependencies lightweight and fully bulletproof
        val jsonPayload = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "System Instructions:\n$systemInstruction\n\nUser Question: $userPrompt")
                        })
                    })
                })
            })
        }

        val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
        val url = "$ENDPOINT?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("Content-Type", "application/json")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string()
                if (response.isSuccessful && bodyString != null) {
                    val outerObj = JSONObject(bodyString)
                    val candidates = outerObj.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val contentObj = firstCandidate.optJSONObject("content")
                        if (contentObj != null) {
                            val parts = contentObj.optJSONArray("parts")
                            if (parts != null && parts.length() > 0) {
                                return@withContext parts.getJSONObject(0).optString("text", "No advice text returned.")
                            }
                        }
                    }
                    return@withContext "I could not generate recommendations right now. Let me try compiling your request in detail later!"
                } else {
                    Log.e(TAG, "API failed. Code: ${response.code}, Msg: ${response.message}, Body: $bodyString")
                    return@withContext getOfflineLocalResponse(userPrompt)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network exception in call: ${e.message}", e)
            return@withContext getOfflineLocalResponse(userPrompt)
        }
    }

    /**
     * Bulletproof offline matching logic that answers standard queries perfectly
     * if the internet is down, or if the Gemini API is blocked/not configured yet.
     */
    private fun getOfflineLocalResponse(prompt: String): String {
        val query = prompt.lowercase()
        return when {
            query.contains("ella") -> """
                🏝️ **Ayubowan! (Local Offline Guide)**
                
                Ella is Sri Lanka's misty mountain wonderland. Here are the **best places in Ella**:
                
                ⛰️ **Ella Rock Peak**: An active 4-hour hike with misty peak lookouts of Ella Gap.
                🌅 **Little Adam's Peak**: An absolute beginner-friendly trail weaving through tea valleys.
                🚆 **Nine Arch Bridge**: The world-famous colonial stone arch railway bridge.
                🌊 **Ravana Falls**: Beautiful cascading waterfall visible right from the roadside!
                
                *Traveler Tip:* Have dinner at *Café Chill* on Main Street for excellent Kottu Roti.
            """.trimIndent()
            
            query.contains("beach") || query.contains("beaches") -> """
                🌊 **Ayubowan! (Local Beach Guide)**
                
                Here are Sri Lanka's finest coastal treasures:
                
                🌅 **Mirissa Beach**: Golden crescent sandy bay with coconut-lined sunsets, famous for morning Blue Whale watching.
                🏄‍♂️ **Arugam Bay**: Sri Lanka's surf epicentre. Famous for point breaks and bohemian beach shack bars.
                🐢 **Hikkaduwa Marine Sanctuary**: Coral reef snorkeling where giant sea turtles swim directly up to the shallow shore!
                🏖️ **Unawatuna**: Banana-shaped bay protected by shallow reef, perfect for safe swimming.
            """.trimIndent()
            
            query.contains("budget") || query.contains("cheap") -> """
                🎒 **Ayubowan! (Budget Backpacker Advice)**
                
                Sri Lanka is an incredibly pocket-friendly destination if planned carefully:
                
                1. **Transport**: Use public trains! The Kandy-to-Ella train ride is only $2-$4 and is cited as the most beautiful train journey on earth.
                2. **Stay**: Cozy local homestays and hostels (like *The Clock Tower Hostel*) average only $12 to $25 per night.
                3. **Eat**: Enjoy local street food. Rice and curry, hoppers, and Kottu Roti are nutritious, delicious, and cost less than $2 a plate.
                4. **Hike**: Most scenic trails like Little Adam's Peak, Pidurangala, and Diyaluma Falls are completely free or cost under $3!
            """.trimIndent()

            query.contains("family") || query.contains("kids") -> """
                👨‍👩‍👧‍👦 **Ayubowan! (Family-Friendly Explorer Ideas)**
                
                Sri Lanka is a beautiful, warm, and highly safe destination for family vacations:
                
                🐘 **Udawalawe elephant watch**: Safely see dozens of wild baby elephant herds.
                🐢 **Turtle hatcheries in Bentota**: Kids can safely release newborn sea turtles into the ocean!
                🐚 **Unawatuna Bay**: Calm, shallow, reef-protected beach ideal for safe swimming and paddling.
                🏰 **Galle Fort**: Walk the ancient grassy ramparts, try local ice-cream, and fly kites with friendly locals.
            """.trimIndent()

            query.contains("romantic") || query.contains("honeymoon") || query.contains("love") -> """
                💕 **Ayubowan! (Romantic & Honeymoon Ideas)**
                
                For couples seeking luxury scenery and intimacy, Sri Lanka is unmatched:
                
                🏡 **Ceylon Tea Trails**: Spend misty mornings in premium, restored colonial tea bungalows surrounded by lakes.
                🌅 **Coconut Tree Hill, Mirissa**: Stand on a private red-dirt headland as palm saplings sway against crimson sunsets.
                🌊 **Cape Weligama**: Stay in clifftop private villas with a shared crescent-shaped infinity pool facing the Indian Ocean.
                ⛰️ **Diyaluma pools**: Hike to the upper falls and swim in secluded infinity plunge pools.
            """.trimIndent()

            query.contains("adventure") || query.contains("hike") || query.contains("climb") -> """
                🌋 **Ayubowan! (Extreme Adventure Guides)**
                
                Get your adrenaline pumping with these activities:
                
                🧗 **Pidurangala Bouldering**: A raw, final-stretch rock scramble to view Sigiriya castle.
                🌊 **Kitulgala White Water Rafting**: Class II-III rapids down the Kelani River gorges.
                🧗 **Knuckles Mountain Range**: Multi-day wilderness trekking across raw highland ridges.
                🪁 **Kalpitiya Kitesurfing**: World-famous lagoon kite-launch wind basin.
            """.trimIndent()

            else -> """
                🦁 **Ayubowan! Welcome to Explore Sri Lanka AI assistant.**
                
                I am your digital travel concierge, powered by Gemini. Ask me anything to plan your dreamy tropical escape!
                
                *You can ask ideas like:*
                * "What are the best beaches?"
                * "Suggest a budget plan"
                * "Best hiking trails in Ella"
                * "Ideas for a romantic honeymoon"
                
                *Did you know?* Sigiriya Rock was home to an ancient cloud-palace built in 477 AD. Explore destinations in our main menu to read full guides!
            """.trimIndent()
        }
    }
}
