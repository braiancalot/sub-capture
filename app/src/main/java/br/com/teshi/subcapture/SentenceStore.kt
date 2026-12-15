package br.com.teshi.subcapture

import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
data class CapturedSentence(
    val text: String,
    val capturedAtMillis: Long,
    val markedWordIndices: Set<Int> = emptySet(),
    val isSentToSpreadsheet: Boolean = false,
)

private val sentenceListSerializer = ListSerializer(CapturedSentence.serializer())

class SentenceStore(private val sentencesFile: File) {
    private val newestFirstSentences = MutableStateFlow(readSentences())
    val sentences: StateFlow<List<CapturedSentence>> = newestFirstSentences.asStateFlow()

    fun prepend(text: String, capturedAtMillis: Long): CapturedSentence? {
        if (newestFirstSentences.value.any { it.text == text }) return null
        val added = CapturedSentence(text, capturedAtMillis)
        replaceWith(listOf(added) + newestFirstSentences.value)
        return added
    }

    fun discard(capture: CapturedSentence) {
        replaceWith(newestFirstSentences.value.filterNot {
            it.text == capture.text && it.capturedAtMillis == capture.capturedAtMillis
        })
    }

    fun restore(sentence: CapturedSentence) {
        val current = newestFirstSentences.value
        if (current.any { it.text == sentence.text }) return
        val firstOlder = current.indexOfFirst { it.capturedAtMillis < sentence.capturedAtMillis }
        val restored = current.toMutableList()
        restored.add(if (firstOlder == -1) current.size else firstOlder, sentence)
        replaceWith(restored)
    }

    fun removeAll(indices: Set<Int>) {
        replaceWith(newestFirstSentences.value.filterIndexed { position, _ -> position !in indices })
    }

    fun toggleMarkedWord(index: Int, wordIndex: Int) {
        val sentence = newestFirstSentences.value[index]
        val marked = sentence.copy(markedWordIndices = toggledSelection(sentence.markedWordIndices, wordIndex))
        replaceWith(newestFirstSentences.value.toMutableList().also { it[index] = marked })
    }

    fun setSent(texts: Set<String>, isSent: Boolean) {
        replaceWith(newestFirstSentences.value.map { if (it.text in texts) it.copy(isSentToSpreadsheet = isSent) else it })
    }

    private fun replaceWith(updatedSentences: List<CapturedSentence>) {
        newestFirstSentences.value = updatedSentences
        sentencesFile.writeText(Json.encodeToString(sentenceListSerializer, updatedSentences))
    }

    private fun readSentences(): List<CapturedSentence> {
        if (!sentencesFile.exists()) return emptyList()
        val savedJson = sentencesFile.readText()
        if (savedJson.isBlank()) return emptyList()
        return Json.decodeFromString(sentenceListSerializer, savedJson)
    }
}
