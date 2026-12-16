package me.rerere.rikkahub.data.ai

import me.rerere.ai.provider.BuiltInTools
import me.rerere.ai.provider.CustomHeader
import me.rerere.ai.provider.Modality
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ModelAbility
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import kotlin.uuid.Uuid

class UpstreamModelSyncTest {
    @Test
    fun `mergeUpstreamModels sorts, deduplicates, preserves existing customizations, and drops removed models`() {
        val existingGpt4o = Model(
            id = Uuid.random(),
            modelId = "gpt-4o",
            displayName = "Custom GPT-4o",
            customHeaders = listOf(CustomHeader("X-Test", "1")),
            tools = setOf(BuiltInTools.Search),
        )
        val removedModel = Model(
            id = Uuid.random(),
            modelId = "legacy-model",
            displayName = "Legacy",
        )

        val upstream = listOf(
            Model(modelId = "o3-mini", displayName = "o3-mini"),
            Model(modelId = "gpt-4o", displayName = "gpt-4o"),
            Model(modelId = "claude-sonnet-4", displayName = "claude-sonnet-4"),
            Model(modelId = "o3-mini", displayName = "o3-mini-dup"),
        )

        val enrichedIds = mutableListOf<String>()
        val merged = mergeUpstreamModels(
            existingModels = listOf(existingGpt4o, removedModel),
            upstreamModels = upstream,
            enrich = { model ->
                enrichedIds += model.modelId
                model.copy(
                    inputModalities = listOf(Modality.TEXT, Modality.IMAGE),
                    abilities = listOf(ModelAbility.REASONING),
                )
            },
        )

        assertEquals(listOf("claude-sonnet-4", "gpt-4o", "o3-mini"), merged.map { it.modelId })
        assertEquals(listOf("claude-sonnet-4", "o3-mini"), enrichedIds)
        assertSame(existingGpt4o, merged[1])
        assertEquals("Custom GPT-4o", merged[1].displayName)
        assertEquals(setOf(BuiltInTools.Search), merged[1].tools)
        assertEquals(listOf(ModelAbility.REASONING), merged[0].abilities)
        assertEquals(listOf(Modality.TEXT, Modality.IMAGE), merged[2].inputModalities)
    }
}
