package me.rerere.rikkahub.data.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ProviderManager
import me.rerere.ai.registry.ModelRegistry
import me.rerere.rikkahub.AppScope
import me.rerere.rikkahub.data.datastore.SettingsStore
import java.util.concurrent.ConcurrentHashMap
import kotlin.uuid.Uuid

fun enrichModelWithRegistry(model: Model): Model = model.copy(
    inputModalities = ModelRegistry.MODEL_INPUT_MODALITIES.getData(model.modelId),
    outputModalities = ModelRegistry.MODEL_OUTPUT_MODALITIES.getData(model.modelId),
    abilities = ModelRegistry.MODEL_ABILITIES.getData(model.modelId),
)

fun mergeUpstreamModels(
    existingModels: List<Model>,
    upstreamModels: List<Model>,
    enrich: (Model) -> Model = ::enrichModelWithRegistry,
): List<Model> {
    val existingByModelId = existingModels.associateBy { it.modelId }
    return upstreamModels
        .sortedBy { it.modelId }
        .distinctBy { it.modelId }
        .map { remote -> existingByModelId[remote.modelId] ?: enrich(remote) }
}

data class UpstreamSyncState(
    val syncing: Boolean = false,
    val error: String? = null,
    val lastSyncedAt: Long = 0L,
)

class UpstreamModelSyncManager(
    private val providerManager: ProviderManager,
    private val settingsStore: SettingsStore,
    private val appScope: AppScope,
) {
    private val _syncStates = MutableStateFlow<Map<Uuid, UpstreamSyncState>>(emptyMap())
    val syncStates: StateFlow<Map<Uuid, UpstreamSyncState>> = _syncStates.asStateFlow()

    private val mutexes = ConcurrentHashMap<Uuid, Mutex>()

    suspend fun syncProvider(providerId: Uuid, force: Boolean = false): Result<List<Model>> {
        val mutex = mutexes.computeIfAbsent(providerId) { Mutex() }
        return mutex.withLock {
            val currentSettings = if (settingsStore.settingsFlow.value.init) {
                settingsStore.awaitLoaded()
            } else {
                settingsStore.settingsFlow.value
            }
            val provider = currentSettings.providers.find { it.id == providerId }
                ?: return@withLock Result.success(emptyList())
            if (!provider.useAllUpstreamModels || (!force && !provider.enabled)) {
                return@withLock Result.success(provider.models)
            }

            val prevState = _syncStates.value[providerId]
            val now = System.currentTimeMillis()
            if (!force && prevState != null && now - prevState.lastSyncedAt < SYNC_COOLDOWN_MS && provider.models.isNotEmpty()) {
                return@withLock Result.success(provider.models)
            }

            _syncStates.update { states ->
                states + (providerId to (prevState ?: UpstreamSyncState()).copy(syncing = true, error = null))
            }

            try {
                val remoteModels = providerManager.getProviderByType(provider).listModels(provider)
                var finalModels = provider.models
                settingsStore.update { latest ->
                    val target = latest.providers.find { it.id == providerId } ?: return@update latest
                    if (!target.useAllUpstreamModels) {
                        finalModels = target.models
                        return@update latest
                    }
                    val merged = mergeUpstreamModels(target.models, remoteModels)
                    finalModels = merged
                    if (merged == target.models) return@update latest
                    latest.copy(
                        providers = latest.providers.map {
                            if (it.id == providerId) target.copyProvider(models = merged) else it
                        }
                    )
                }
                _syncStates.update { states ->
                    states + (
                        providerId to UpstreamSyncState(
                            syncing = false,
                            error = null,
                            lastSyncedAt = System.currentTimeMillis(),
                        )
                    )
                }
                Result.success(finalModels)
            } catch (e: CancellationException) {
                _syncStates.update { states ->
                    val current = states[providerId] ?: UpstreamSyncState()
                    states + (providerId to current.copy(syncing = false))
                }
                throw e
            } catch (e: Exception) {
                _syncStates.update { states ->
                    val current = states[providerId] ?: UpstreamSyncState()
                    states + (
                        providerId to current.copy(
                            syncing = false,
                            error = e.message ?: e.javaClass.simpleName,
                        )
                    )
                }
                Result.failure(e)
            }
        }
    }

    fun syncAllEnabled(force: Boolean = false) {
        appScope.launch {
            val settings = settingsStore.awaitLoaded()
            settings.providers
                .filter { it.enabled && it.useAllUpstreamModels }
                .forEach { provider ->
                    appScope.launch {
                        syncProvider(provider.id, force = force)
                    }
                }
        }
    }

    init {
        syncAllEnabled(force = false)
    }

    companion object {
        private const val SYNC_COOLDOWN_MS = 30_000L
    }
}
