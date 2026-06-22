package com.example.data.model

object LessonDataProvider {

    fun getQuestionsForLesson(lessonId: String, language: String): List<LocalQuestion> {
        return when (lessonId) {
            "basics" -> getBasicsQuestions(language)
            "greetings" -> getGreetingsQuestions(language)
            "numbers" -> getNumbersQuestions(language)
            else -> getBasicsQuestions(language)
        }
    }

    private fun getBasicsQuestions(language: String): List<LocalQuestion> {
        return when (language) {
            "Spanish" -> listOf(
                LocalQuestion("b1", "Translate: 'Apple'", "la manzana", listOf("la manzana", "el plátano", "el pan", "la leche")),
                LocalQuestion("b2", "Translate: 'The boy'", "el niño", listOf("el niño", "la niña", "el hombre", "la mujer")),
                LocalQuestion("b3", "Translate: 'The girl'", "la niña", listOf("la niña", "el niño", "el agua", "la madre")),
                LocalQuestion("b4", "Translate: 'Yes and No'", "Sí y no", listOf("Sí y no", "Hola", "Gracias", "Por favor")),
                LocalQuestion("b5", "Translate: 'The water' (Type your answer!)", "el agua", emptyList(), isOpenEnded = true)
            )
            "French" -> listOf(
                LocalQuestion("b1", "Translate: 'Apple'", "la pomme", listOf("la pomme", "la banane", "le pain", "le lait")),
                LocalQuestion("b2", "Translate: 'The boy'", "le garçon", listOf("le garçon", "la fille", "l'homme", "la femme")),
                LocalQuestion("b3", "Translate: 'The girl'", "la fille", listOf("la fille", "le garçon", "l'eau", "la mère")),
                LocalQuestion("b4", "Translate: 'Yes and No'", "Oui et non", listOf("Oui et non", "Bonjour", "Merci", "S'il vous plaît")),
                LocalQuestion("b5", "Translate: 'The water' (Type your answer!)", "l'eau", emptyList(), isOpenEnded = true)
            )
            "German" -> listOf(
                LocalQuestion("b1", "Translate: 'Apple'", "der Apfel", listOf("der Apfel", "die Banane", "das Brot", "die Milch")),
                LocalQuestion("b2", "Translate: 'The boy'", "der Junge", listOf("der Junge", "das Mädchen", "der Mann", "die Frau")),
                LocalQuestion("b3", "Translate: 'The girl'", "das Mädchen", listOf("das Mädchen", "der Junge", "das Wasser", "die Mutter")),
                LocalQuestion("b4", "Translate: 'Yes and No'", "Ja und nein", listOf("Ja und nein", "Hallo", "Danke", "Bitte")),
                LocalQuestion("b5", "Translate: 'The water' (Type your answer!)", "das Wasser", emptyList(), isOpenEnded = true)
            )
            else -> { // Italian
                listOf(
                    LocalQuestion("b1", "Translate: 'Apple'", "la mela", listOf("la mela", "la banana", "il pane", "il latte")),
                    LocalQuestion("b2", "Translate: 'The boy'", "il ragazzo", listOf("il ragazzo", "la ragazza", "l'uomo", "la donna")),
                    LocalQuestion("b3", "Translate: 'The girl'", "la ragazza", listOf("la ragazza", "il ragazzo", "l'acqua", "la madre")),
                    LocalQuestion("b4", "Translate: 'Yes and No'", "Sì e no", listOf("Sì e no", "Ciao", "Grazie", "Per favore")),
                    LocalQuestion("b5", "Translate: 'The water' (Type your answer!)", "l'acqua", emptyList(), isOpenEnded = true)
                )
            }
        }
    }

    private fun getGreetingsQuestions(language: String): List<LocalQuestion> {
        return when (language) {
            "Spanish" -> listOf(
                LocalQuestion("g1", "Translate: 'Hello'", "Hola", listOf("Hola", "Adiós", "Gracias", "De nada")),
                LocalQuestion("g2", "Translate: 'Goodbye'", "Adiós", listOf("Adiós", "Hola", "Por favor", "De nada")),
                LocalQuestion("g3", "Translate: 'Thank you'", "Gracias", listOf("Gracias", "Hola", "De nada", "Adiós")),
                LocalQuestion("g4", "Translate: 'You are welcome'", "De nada", listOf("De nada", "Gracias", "Hola", "Por favor")),
                LocalQuestion("g5", "Translate: 'Good morning' (Type your answer!)", "Buenos días", emptyList(), isOpenEnded = true)
            )
            "French" -> listOf(
                LocalQuestion("g1", "Translate: 'Hello'", "Bonjour", listOf("Bonjour", "Au revoir", "Merci", "De rien")),
                LocalQuestion("g2", "Translate: 'Goodbye'", "Au revoir", listOf("Au revoir", "Bonjour", "S'il vous plaît", "De rien")),
                LocalQuestion("g3", "Translate: 'Thank you'", "Merci", listOf("Merci", "Bonjour", "De rien", "Au revoir")),
                LocalQuestion("g4", "Translate: 'You are welcome'", "De rien", listOf("De rien", "Merci", "Bonjour", "S'il vous plaît")),
                LocalQuestion("g5", "Translate: 'Good morning' (Type your answer!)", "Bonjour", emptyList(), isOpenEnded = true)
            )
            "German" -> listOf(
                LocalQuestion("g1", "Translate: 'Hello'", "Hallo", listOf("Hallo", "Tschüss", "Danke", "Bitte")),
                LocalQuestion("g2", "Translate: 'Goodbye'", "Tschüss", listOf("Tschüss", "Hallo", "Bitte", "Danke")),
                LocalQuestion("g3", "Translate: 'Thank you'", "Danke", listOf("Danke", "Hallo", "Bitte", "Tschüss")),
                LocalQuestion("g4", "Translate: 'You are welcome'", "Bitte", listOf("Bitte", "Danke", "Hallo", "Guten Morgen")),
                LocalQuestion("g5", "Translate: 'Good morning' (Type your answer!)", "Guten Morgen", emptyList(), isOpenEnded = true)
            )
            else -> { // Italian
                listOf(
                    LocalQuestion("g1", "Translate: 'Hello'", "Ciao", listOf("Ciao", "Arrivederci", "Grazie", "Prego")),
                    LocalQuestion("g2", "Translate: 'Goodbye'", "Arrivederci", listOf("Arrivederci", "Ciao", "Per favore", "Prego")),
                    LocalQuestion("g3", "Translate: 'Thank you'", "Grazie", listOf("Grazie", "Ciao", "Prego", "Arrivederci")),
                    LocalQuestion("g4", "Translate: 'You are welcome'", "Prego", listOf("Prego", "Grazie", "Ciao", "Buongiorno")),
                    LocalQuestion("g5", "Translate: 'Good morning' (Type your answer!)", "Buongiorno", emptyList(), isOpenEnded = true)
                )
            }
        }
    }

    private fun getNumbersQuestions(language: String): List<LocalQuestion> {
        return when (language) {
            "Spanish" -> listOf(
                LocalQuestion("n1", "Translate: 'One'", "Uno", listOf("Uno", "Dos", "Tres", "Cuatro")),
                LocalQuestion("n2", "Translate: 'Two'", "Dos", listOf("Dos", "Uno", "Tres", "Cinco")),
                LocalQuestion("n3", "Translate: 'Three'", "Tres", listOf("Tres", "Dos", "Cuatro", "Uno")),
                LocalQuestion("n4", "Translate: 'Four'", "Cuatro", listOf("Cuatro", "Cinco", "Tres", "Dos")),
                LocalQuestion("n5", "Translate: 'Five' (Type your answer!)", "Cinco", emptyList(), isOpenEnded = true)
            )
            "French" -> listOf(
                LocalQuestion("n1", "Translate: 'One'", "Un", listOf("Un", "Deux", "Trois", "Quatre")),
                LocalQuestion("n2", "Translate: 'Two'", "Deux", listOf("Deux", "Un", "Trois", "Cinq")),
                LocalQuestion("n3", "Translate: 'Three'", "Trois", listOf("Trois", "Deux", "Quatre", "Un")),
                LocalQuestion("n4", "Translate: 'Four'", "Quatre", listOf("Quatre", "Cinq", "Trois", "Deux")),
                LocalQuestion("n5", "Translate: 'Five' (Type your answer!)", "Cinq", emptyList(), isOpenEnded = true)
            )
            "German" -> listOf(
                LocalQuestion("n1", "Translate: 'One'", "Eins", listOf("Eins", "Zwei", "Drei", "Vier")),
                LocalQuestion("n2", "Translate: 'Two'", "Zwei", listOf("Zwei", "Eins", "Drei", "Fünf")),
                LocalQuestion("n3", "Translate: 'Three'", "Drei", listOf("Drei", "Zwei", "Vier", "Eins")),
                LocalQuestion("n4", "Translate: 'Four'", "Vier", listOf("Vier", "Fünf", "Drei", "Zwei")),
                LocalQuestion("n5", "Translate: 'Five' (Type your answer!)", "Fünf", emptyList(), isOpenEnded = true)
            )
            else -> { // Italian
                listOf(
                    LocalQuestion("n1", "Translate: 'One'", "Uno", listOf("Uno", "Due", "Tre", "Quattro")),
                    LocalQuestion("n2", "Translate: 'Two'", "Due", listOf("Due", "Uno", "Tre", "Cinque")),
                    LocalQuestion("n3", "Translate: 'Three'", "Tre", listOf("Tre", "Due", "Quattro", "Uno")),
                    LocalQuestion("n4", "Translate: 'Four'", "Quattro", listOf("Quattro", "Cinque", "Tre", "Due")),
                    LocalQuestion("n5", "Translate: 'Five' (Type your answer!)", "Cinque", emptyList(), isOpenEnded = true)
                )
            }
        }
    }
}
