package com.coolappstore.everdialer.by.svhp.controller.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchUtilsTest {

    @Test
    fun `relevance ordering ranks exact, prefix, word start, substring, and typo in order`() {
        val candidates = listOf(
            "Jhon",          // typo (adjacent swap)
            "Upjohn",        // mid-word substring
            "Mary Johnson",  // second word prefix
            "Mary John",     // second word exact
            "Johnny",        // starts with query
            "John Doe",      // starts with query as full first word
            "John"           // exact match
        )

        val ranked = candidates
            .mapNotNull { name -> fuzzySearchScore(name, "john")?.let { name to it } }
            .sortedByDescending { it.second }
            .map { it.first }

        assertEquals(
            listOf(
                "John",
                "John Doe",
                "Johnny",
                "Mary John",
                "Mary Johnson",
                "Upjohn",
                "Jhon"
            ),
            ranked
        )
    }

    @Test
    fun `typo tolerance handles transpositions, omissions, insertions, and prefix typos`() {
        // Adjacent transpositions (4-char and longer)
        assertNotNull(fuzzySearchScore("John", "jhon"))
        assertNotNull(fuzzySearchScore("Search", "saerch"))
        assertNotNull(fuzzySearchScore("Alex", "alxe"))
        assertNotNull(fuzzySearchScore("Michael", "micheal"))

        // Prefix typos on longer words
        assertNotNull(fuzzySearchScore("Alexander", "alxe"))
        assertNotNull(fuzzySearchScore("Vibration", "vibart"))
        assertNotNull(fuzzySearchScore("Notifications", "notfi"))

        // 3-char missing-letter / swap typos matching short names
        assertNotNull(fuzzySearchScore("John", "jon"))
        assertNotNull(fuzzySearchScore("John", "jhn"))
        assertNotNull(fuzzySearchScore("Alex", "alx"))
        assertNotNull(fuzzySearchScore("Sam", "sma"))

        // Multi-word with typos
        assertNotNull(fuzzySearchScore("John Smith", "jhon smth"))

        // Missing or extra spaces with typo
        assertNotNull(fuzzySearchScore("John Smith", "jhonsmith"))
        assertNotNull(fuzzySearchScore("John", "jo hn"))
    }

    @Test
    fun `diacritics and punctuation are handled transparently`() {
        assertNotNull(fuzzySearchScore("José García", "jose"))
        assertNotNull(fuzzySearchScore("O'Connor", "oconnor"))
        assertNotNull(fuzzySearchScore("Jean-Luc", "jeanluc"))
        assertNotNull(fuzzySearchScore("Dr. Smith", "dr smith"))
    }

    @Test
    fun `irrelevant noise matches are rejected`() {
        // Short 3-char query does not match unrelated 3-letter words with different start
        assertNull(fuzzySearchScore("Pam", "sam"))
        assertNull(fuzzySearchScore("Ram", "sam"))
        assertNull(fuzzySearchScore("Tam", "sam"))

        // Pure numeric query does not fuzz into different numbers
        assertNull(fuzzySearchScore("Room 1235", "1234"))
        assertNotNull(fuzzySearchScore("Room 1234", "1234"))

        // Mixed alphanumeric query is NOT treated as phone-like
        assertFalse(isPhoneQueryLike("alice1"))
        assertNull(scorePhoneNumberMatch("+15551234567", precomputeSearchQuery("alice1")))

        // 1-2 char queries do not fuzzy match non-matching targets
        assertNull(fuzzySearchScore("Bob", "az"))
    }

    @Test
    fun `multi-word order preference ranks in-order above reversed order`() {
        val inOrder = fuzzySearchScore("John Smith", "john smith")!!
        val reversed = fuzzySearchScore("Smith John", "john smith")!!
        assertTrue(inOrder > reversed)
    }

    @Test
    fun `phone number search handles formatting and ranks prefix or exact above mid-substring`() {
        val q = precomputeSearchQuery("5551234")
        val exact = scorePhoneNumberMatch("(555) 123-4", q)!!
        val starts = scorePhoneNumberMatch("+1-555-123-4567", q)
        val startsLocal = scorePhoneNumberMatch("(555) 123-4567", q)!!
        val mid = scorePhoneNumberMatch("99955512340", q)!!

        assertNotNull(starts)
        assertTrue(exact > startsLocal)
        assertTrue(startsLocal > mid)

        // Trunk zero fallback
        val trunkQ = precomputeSearchQuery("0987654321")
        assertNotNull(scorePhoneNumberMatch("+91 98765 43210", trunkQ))
    }

    @Test
    fun `t9 matching handles diacritics, multi-word without zero, and relevance order`() {
        val john = precomputeT9Index("John")
        val johnDoe = precomputeT9Index("John Doe")
        val maryJohnson = precomputeT9Index("Mary Johnson")
        val upjohn = precomputeT9Index("Upjohn")
        val jose = precomputeT9Index("José")

        val sJohn = scoreT9Match(john, "5646")!!
        val sJohnDoe = scoreT9Match(johnDoe, "5646")!!
        val sMaryJohnson = scoreT9Match(maryJohnson, "5646")!!
        val sUpjohn = scoreT9Match(upjohn, "5646")!!

        assertTrue(sJohn > sJohnDoe)
        assertTrue(sJohnDoe > sMaryJohnson)
        assertTrue(sMaryJohnson > sUpjohn)

        // Multi-word T9 without typing '0' for space ("John Doe" -> 5646363)
        assertNotNull(scoreT9Match(johnDoe, "5646363"))

        // Diacritic support ("José" -> 5673)
        assertNotNull(scoreT9Match(jose, "5673"))
    }

    @Test
    fun `note and snippet scoring handles multi-word any-order and small typos`() {
        val q = precomputeSearchQuery("meetng tomorow")
        assertNotNull(scoreNoteOrSnippet("Team meeting scheduled for tomorrow at 5pm", q))
        assertNull(scoreNoteOrSnippet("Grocery list: milk and eggs", q))
    }
}
