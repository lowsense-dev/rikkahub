package me.rerere.rikkahub.data.model

import me.rerere.rikkahub.data.datastore.DEFAULT_ASSISTANTS
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.uuid.Uuid

class AssistantInitialPromptTest {
    @Test
    fun `resolvedInitialSystemPrompt returns explicit initialSystemPrompt when set`() {
        val assistant = Assistant(
            id = DEFAULT_ASSISTANTS.last().id,
            systemPrompt = "modified",
            initialSystemPrompt = "imported initial",
        )
        assertEquals("imported initial", assistant.resolvedInitialSystemPrompt())
    }

    @Test
    fun `resolvedInitialSystemPrompt falls back to built-in default prompt for default assistants`() {
        val builtIn = DEFAULT_ASSISTANTS.last()
        val modified = builtIn.copy(systemPrompt = "custom prompt", initialSystemPrompt = null)
        assertEquals(builtIn.systemPrompt, modified.resolvedInitialSystemPrompt())
    }

    @Test
    fun `resolvedInitialSystemPrompt returns empty string for custom assistant without initialSystemPrompt`() {
        val custom = Assistant(
            id = Uuid.random(),
            systemPrompt = "custom",
            initialSystemPrompt = null,
        )
        assertEquals("", custom.resolvedInitialSystemPrompt())
    }
}
