package com.example

import com.example.domain.model.AssistantLanguage
import com.example.domain.model.AssistantTaskDoc
import com.example.domain.model.ChatMessageDoc
import com.example.domain.model.MayaCharacter
import com.example.domain.model.MemoryDoc
import com.example.domain.model.UserProfileDoc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun characterLookupFallsBackToMaya() {
        assertEquals(MayaCharacter.MAYA, MayaCharacter.fromId("unknown"))
        assertEquals(MayaCharacter.NIXON, MayaCharacter.fromId("nixon"))
        assertEquals(MayaCharacter.BABE, MayaCharacter.fromId("BABE"))
        assertEquals(MayaCharacter.MH, MayaCharacter.fromId("mh"))
    }

    @Test
    fun languageLookupSupportsAllConfiguredModes() {
        assertEquals(AssistantLanguage.HINDI, AssistantLanguage.fromCode("hi"))
        assertEquals(AssistantLanguage.ENGLISH, AssistantLanguage.fromCode("en"))
        assertEquals(AssistantLanguage.HINGLISH, AssistantLanguage.fromCode("hinglish"))
    }

    @Test
    fun firestoreMapsExcludeDocumentIdAndFilterNulls() {
        val profile = UserProfileDoc(userId = "u1", displayName = "Test", email = null)
        val pMap = profile.toCreateMap("u1")
        assertFalse(pMap.containsKey("id"))
        assertFalse(pMap.containsKey("email"))
        assertTrue(pMap.containsKey("createdAt"))

        val mem = MemoryDoc(userId = "u1", title = "Note", content = "Hello", category = "invalid_cat")
        val mMap = mem.toCreateMap("u1")
        assertEquals("note", mMap["category"])
        assertFalse(mMap.containsKey("id"))

        val msg = ChatMessageDoc(userId = "u1", sender = "assistant", characterId = "maya", text = "Hi", taskStepSummary = null)
        val msgMap = msg.toCreateMap("u1")
        assertFalse(msgMap.containsKey("taskStepSummary"))
        assertFalse(msgMap.containsKey("id"))

        val task = AssistantTaskDoc(userId = "u1", title = "Open YT", steps = listOf("Step 1"), status = "bad", actionType = "youtube")
        val tMap = task.toCreateMap("u1")
        assertEquals("pending", tMap["status"])
        assertEquals("youtube", tMap["actionType"])
    }
}
