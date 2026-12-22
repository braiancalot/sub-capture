package br.com.teshi.subcapture

import org.junit.Assert.assertEquals
import org.junit.Test

class SentenceSelectionTest {
    @Test
    fun `toggling an unselected index selects it`() {
        assertEquals(setOf(0, 2), toggledSelection(setOf(0), 2))
    }

    @Test
    fun `toggling a selected index deselects it`() {
        assertEquals(setOf(0), toggledSelection(setOf(0, 2), 2))
    }

    @Test
    fun `lines marked as not sent stay selected, ready to be sent again`() {
        val before = listOf(sentence("newer", isSent = true), sentence("older", isSent = true))
        val after = listOf(sentence("newer"), sentence("older", isSent = true))
        assertEquals(setOf(0), selectionAfterListChange(setOf(0), before, after))
    }

    @Test
    fun `lines that became sent leave the selection`() {
        val before = listOf(sentence("newer"), sentence("older"))
        val after = listOf(sentence("newer", isSent = true), sentence("older"))
        assertEquals(emptySet<Int>(), selectionAfterListChange(setOf(0, 1), before, after))
    }

    @Test
    fun `a new capture drops the selection, since indices shift`() {
        val before = listOf(sentence("older"))
        val after = listOf(sentence("newer"), sentence("older"))
        assertEquals(emptySet<Int>(), selectionAfterListChange(setOf(0), before, after))
    }

    @Test
    fun `a deleted line drops the selection`() {
        val before = listOf(sentence("newer"), sentence("older"))
        assertEquals(emptySet<Int>(), selectionAfterListChange(setOf(1), before, before.take(1)))
    }

    private fun sentence(text: String, isSent: Boolean = false): CapturedSentence =
        CapturedSentence(text, capturedAtMillis = 0, isSentToSpreadsheet = isSent)
}
