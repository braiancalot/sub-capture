package br.com.teshi.subcapture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

fun toggledSelection(selectedIndices: Set<Int>, index: Int): Set<Int> =
    if (index in selectedIndices) selectedIndices - index else selectedIndices + index

fun selectionAfterListChange(
    selectedIndices: Set<Int>,
    before: List<CapturedSentence>,
    after: List<CapturedSentence>,
): Set<Int> {
    // Indices shift when a line comes or goes, so a stale selection MUST be dropped
    if (before.map { it.text } != after.map { it.text }) return emptySet()
    val isAnyNewlySent = selectedIndices.any { after[it].isSentToSpreadsheet && !before[it].isSentToSpreadsheet }
    return if (isAnyNewlySent) emptySet() else selectedIndices
}

@Composable
fun rememberSentenceSelection(sentences: List<CapturedSentence>): MutableState<Set<Int>> {
    val selection = remember { mutableStateOf(emptySet<Int>()) }
    val lastSentences = remember { mutableStateOf(sentences) }
    if (lastSentences.value !== sentences) {
        selection.value = selectionAfterListChange(selection.value, lastSentences.value, sentences)
        lastSentences.value = sentences
    }
    return selection
}
