package com.openminis.app.provider

import com.openminis.app.data.model.AgentContentPart
import com.openminis.app.data.model.LLMMessage
import com.openminis.app.provider.openai.CodexImageInput
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CodexImageInputTest {
    private val bytes = byteArrayOf(1, 2, 3)
    private val image = LLMMessage.ImagePart(bytes, "image/png")
    private val user = LLMMessage(LLMMessage.Role.USER, "Change the background")

    @Test
    fun `reject reference images regardless of how they reached the provider`() {
        assertTrue(CodexImageInput.hasReference(listOf(user), listOf(image)))
        val first = user.copy(imageParts = listOf(image))
        assertTrue(CodexImageInput.hasReference(listOf(first, user), emptyList()))
        val parts = listOf(AgentContentPart.ImageData(bytes, "image/png"), AgentContentPart.Text("edit"))
        assertTrue(CodexImageInput.hasReference(listOf(user.copy(contentParts = parts)), emptyList()))
    }

    @Test
    fun `a previous generated image does not turn a new text prompt into an edit`() {
        val previous = LLMMessage(LLMMessage.Role.ASSISTANT, "", imageParts = listOf(image))
        assertFalse(CodexImageInput.hasReference(listOf(previous, user), emptyList()))
        assertFalse(CodexImageInput.hasReference(listOf(user), emptyList()))
    }

    @Test
    fun `check image parameters without rejecting empty arrays or generation settings`() {
        assertTrue(CodexImageInput.hasImageFields(mapOf("image" to "data:image/png;base64,AQID")))
        assertTrue(CodexImageInput.hasImageFields(mapOf("images" to JSONArray().put("ref.png"))))
        assertFalse(CodexImageInput.hasImageFields(mapOf("images" to JSONArray(), "image" to JSONObject.NULL)))
        assertFalse(CodexImageInput.hasImageFields(mapOf("n" to 1, "image_size" to "1024x1024")))
    }
}
