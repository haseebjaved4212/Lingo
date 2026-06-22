package com.example.data.api

import com.example.BuildConfig
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DuolingoAiService {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    suspend fun generateQuizQuestions(language: String): List<QuizQuestion> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Return mock questions as high-quality fallback if API key is not configured
            return@withContext getFallbackQuestions(language)
        }

        val prompt = """
            Generate a beginners language learning quiz with 5 questions for learning $language. 
            Each question prompt should be in English (e.g. "Translate: 'Apple'") or simple $language to translate.
            Return a JSON object containing a field 'questions' which is an array of objects.
            Each object must contain:
              - 'question' (String, the translation prompt)
              - 'correct' (String, the single exact correct answer in $language)
              - 'options' (Array of 4 Strings, consisting of the correct answer and 3 tricky wrong answers, shuffled in random order)
            
            Return ONLY raw JSON. No markdown code blocks.
        """.trimIndent()

        val requestBody = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.7f
            )
        )

        try {
            val response = GeminiApiClient.service.generateContent(apiKey, requestBody)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val adapter = moshi.adapter(QuizResponse::class.java)
                val quizResponse = adapter.fromJson(jsonText)
                if (quizResponse != null && quizResponse.questions.isNotEmpty()) {
                    return@withContext quizResponse.questions
                }
            }
            return@withContext getFallbackQuestions(language)
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext getFallbackQuestions(language)
        }
    }

    suspend fun checkOpenEndedAnswer(
        language: String,
        prompt: String,
        correctAnswer: String,
        userAnswer: String
    ): AiGradeResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // High-quality local match fallback if API key is not configured
            val isMatch = userAnswer.trim().equals(correctAnswer.trim(), ignoreCase = true)
            return@withContext if (isMatch) {
                AiGradeResult(true, "Perfect! Excellent translation.")
            } else {
                AiGradeResult(false, "Let's review! The exact answer is '$correctAnswer'.")
            }
        }

        val systemPrompt = """
            You are a helpful language tutor correcting a user's answer.
            The question prompt was: "$prompt"
            The correct translation is: "$correctAnswer"
            The user typed: "$userAnswer"
            Determine if the user's answer is correct or close enough with a small typo.
            Return a JSON object with two fields:
              - "isCorrect": Boolean (true if answer is correct or has minor typos, false if incorrect)
              - "feedback": String (a short, encouraging explanation. If correct, celebrate! If incorrect, friendly point out the correct translation)
            
            Return ONLY raw JSON of the result. No markdown formatting.
        """.trimIndent()

        val requestBody = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = systemPrompt)))
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json"
            )
        )

        try {
            val response = GeminiApiClient.service.generateContent(apiKey, requestBody)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val adapter = moshi.adapter(AiGradeResult::class.java)
                val gradeResult = adapter.fromJson(jsonText)
                if (gradeResult != null) {
                    return@withContext gradeResult
                }
            }
            // fallback if failed to parse JSON
            val isMatch = userAnswer.trim().equals(correctAnswer.trim(), ignoreCase = true)
            return@withContext AiGradeResult(isMatch, if (isMatch) "Correct! Well done!" else "The correct answer is: '$correctAnswer'")
        } catch (e: Exception) {
            e.printStackTrace()
            val isMatch = userAnswer.trim().equals(correctAnswer.trim(), ignoreCase = true)
            return@withContext AiGradeResult(isMatch, if (isMatch) "Correct! Well done!" else "The correct answer is: '$correctAnswer'")
        }
    }

    private fun getFallbackQuestions(language: String): List<QuizQuestion> {
        return when (language) {
            "Spanish" -> listOf(
                QuizQuestion("Translate: 'Good morning'", "Buenos días", listOf("Buenos días", "Buenas noches", "Hola", "Adiós")),
                QuizQuestion("Translate: 'Apple'", "la manzana", listOf("la manzana", "el plátano", "la naranja", "el pan")),
                QuizQuestion("Translate: 'The boy'", "el niño", listOf("el niño", "la niña", "el hombre", "la mujer")),
                QuizQuestion("Translate: 'One, Two, Three'", "Uno, dos, tres", listOf("Uno, dos, tres", "Cuatro, cinco, seis", "Hola, gracias", "Sí, no")),
                QuizQuestion("Translate: 'Thank you very much'", "Muchas gracias", listOf("Muchas gracias", "De nada", "Por favor", "Hola"))
            )
            "French" -> listOf(
                QuizQuestion("Translate: 'Good morning'", "Bonjour", listOf("Bonjour", "Bonsoir", "Salut", "Au revoir")),
                QuizQuestion("Translate: 'Apple'", "la pomme", listOf("la pomme", "la banane", "l'orange", "le pain")),
                QuizQuestion("Translate: 'The boy'", "le garçon", listOf("le garçon", "la fille", "l'homme", "la femme")),
                QuizQuestion("Translate: 'One, Two, Three'", "Un, deux, trois", listOf("Un, deux, trois", "Quatre, cinq, six", "Bonjour, merci", "Oui, non")),
                QuizQuestion("Translate: 'Thank you very much'", "Merci beaucoup", listOf("Merci beaucoup", "De rien", "S'il vous plaît", "Bonjour"))
            )
            "German" -> listOf(
                QuizQuestion("Translate: 'Good morning'", "Guten Morgen", listOf("Guten Morgen", "Guten Abend", "Hallo", "Auf Wiedersehen")),
                QuizQuestion("Translate: 'Apple'", "der Apfel", listOf("der Apfel", "die Banane", "die Orange", "das Brot")),
                QuizQuestion("Translate: 'The boy'", "der Junge", listOf("der Junge", "das Mädchen", "der Mann", "die Frau")),
                QuizQuestion("Translate: 'One, Two, Three'", "Eins, zwei, drei", listOf("Eins, zwei, drei", "Vier, fünf, sechs", "Hallo, danke", "Ja, nein")),
                QuizQuestion("Translate: 'Thank you very much'", "Vielen Dank", listOf("Vielen Dank", "Bitte", "Guten Tag", "Hallo"))
            )
            else -> listOf(
                QuizQuestion("Translate: 'Good morning'", "Buongiorno", listOf("Buongiorno", "Buonasera", "Ciao", "Arrivederci")),
                QuizQuestion("Translate: 'Apple'", "la mela", listOf("la mela", "la banana", "l'arancia", "il pane")),
                QuizQuestion("Translate: 'The boy'", "il ragazzo", listOf("il ragazzo", "la ragazza", "l'uomo", "la donna")),
                QuizQuestion("Translate: 'One, Two, Three'", "Uno, due, tre", listOf("Uno, due, tre", "Quattro, cinque, sei", "Ciao, grazie", "Sì, no")),
                QuizQuestion("Translate: 'Thank you very much'", "Grazie mille", listOf("Grazie mille", "Prego", "Per favore", "Ciao"))
            )
        }
    }
}

@com.squareup.moshi.JsonClass(generateAdapter = true)
data class AiGradeResult(
    val isCorrect: Boolean,
    val feedback: String
)
