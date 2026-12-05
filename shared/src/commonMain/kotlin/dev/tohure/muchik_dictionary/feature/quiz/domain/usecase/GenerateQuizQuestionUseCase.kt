package dev.tohure.muchik_dictionary.feature.quiz.domain.usecase

import dev.tohure.muchik_dictionary.feature.dictionary.domain.repository.DictionaryRepository
import dev.tohure.muchik_dictionary.feature.quiz.domain.model.QuizQuestion
import kotlinx.coroutines.flow.first

private const val OPTIONS_COUNT = 4

class GenerateQuizQuestionUseCase(
    private val repository: DictionaryRepository,
) {
    suspend operator fun invoke(): QuizQuestion? {
        // distinctBy garantiza que no haya dos opciones con la misma traducción en una pregunta.
        val playable =
            repository
                .observeAll()
                .first()
                .filterNot { it.spanishTranslation.contains("clasificador", ignoreCase = true) }
                .distinctBy { it.spanishTranslation }
        if (playable.size < OPTIONS_COUNT) return null

        val question = playable.random()
        val distractors =
            playable
                .filter { it.id != question.id }
                .shuffled()
                .take(OPTIONS_COUNT - 1)
                .map { it.spanishTranslation }

        return QuizQuestion(
            muchikTerm = question.muchikTerm,
            emoji = question.emoji,
            correctAnswer = question.spanishTranslation,
            options = (distractors + question.spanishTranslation).shuffled(),
        )
    }
}
