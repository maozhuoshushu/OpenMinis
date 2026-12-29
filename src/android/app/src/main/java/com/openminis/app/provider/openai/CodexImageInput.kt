package com.openminis.app.provider.openai

import com.openminis.app.data.model.AgentContentPart
import com.openminis.app.data.model.LLMMessage
import org.json.JSONArray
import org.json.JSONObject

/** Both Codex image routes currently build text-only requests (#700). */
internal object CodexImageInput {
    const val EDIT_ERROR =
        "Image editing with reference images is not supported by the ChatGPT sign-in image routes. " +
            "No image request was sent. Use an image-editing provider or omit the images for text-to-image."

    fun hasReference(messages: List<LLMMessage>, imageParts: List<LLMMessage.ImagePart>): Boolean =
        imageParts.isNotEmpty() || messages.any { message ->
            message.role == LLMMessage.Role.USER &&
                (message.imageParts.isNotEmpty() || message.contentParts.any { it is AgentContentPart.ImageData })
        }

    // The CLI also accepts image fields outside the messages array, including extra_body.
    fun hasImageFields(body: Map<String, Any?>): Boolean =
        listOf("image", "images", "image_url", "input_image").any { key ->
            when (val field = body[key]) {
                null, JSONObject.NULL -> false
                is String -> field.isNotBlank()
                is JSONArray -> field.length() > 0
                else -> true
            }
        }
}
