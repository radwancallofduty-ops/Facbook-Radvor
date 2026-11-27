package com.radvor.glass

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.radvor.glass.data.ThemeStore
import com.radvor.glass.theme.Builtins
import com.radvor.glass.theme.GlassTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class ThemeViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ThemeStore(app)
    private val _theme = MutableStateFlow(Builtins.classic)
    val theme = _theme.asStateFlow()
    val saved = store.saved().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val undoStack = ArrayDeque<GlassTheme>()
    private val redoStack = ArrayDeque<GlassTheme>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo = _canRedo.asStateFlow()
    private var lastKey: String? = null
    private var lastEditAt = 0L
    private var persistJob: Job? = null

    init {
        viewModelScope.launch { store.active()?.let { _theme.value = it } }
    }

    private fun updateHistoryState() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    private fun persist(theme: GlassTheme) {
        persistJob?.cancel()
        persistJob = viewModelScope.launch { delay(250); store.setActive(theme) }
    }

    /** Slider edits with the same key are grouped into one undo operation. */
    fun edit(key: String, transform: (GlassTheme) -> GlassTheme) {
        val current = _theme.value
        val now = SystemClock.uptimeMillis()
        if (key != lastKey || now - lastEditAt > 750L) {
            undoStack.addLast(current)
            if (undoStack.size > 60) undoStack.removeFirst()
            redoStack.clear()
        }
        lastKey = key
        lastEditAt = now
        var next = transform(current)
        if (next.builtIn) next = next.copy(id = UUID.randomUUID().toString(), name = "My Glass Theme", builtIn = false)
        _theme.value = next
        persist(next)
        updateHistoryState()
    }

    fun apply(theme: GlassTheme) = edit("apply-${theme.id}") { theme.copy(id = UUID.randomUUID().toString(), builtIn = false) }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            redoStack.addLast(_theme.value)
            _theme.value = undoStack.removeLast()
            persist(_theme.value)
        }
        lastKey = null
        updateHistoryState()
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            undoStack.addLast(_theme.value)
            _theme.value = redoStack.removeLast()
            persist(_theme.value)
        }
        lastKey = null
        updateHistoryState()
    }

    fun reset() = edit("reset") { Builtins.classic.copy(id = UUID.randomUUID().toString(), builtIn = false, name = "My Glass Theme") }

    fun saveCurrent(name: String) = viewModelScope.launch {
        store.save(_theme.value.copy(id = UUID.randomUUID().toString(), name = name.trim().take(48), builtIn = false))
    }

    fun duplicate(theme: GlassTheme) = viewModelScope.launch {
        store.save(theme.copy(id = UUID.randomUUID().toString(), name = (theme.name + " Copy").take(48), builtIn = false))
    }

    fun delete(theme: GlassTheme) = viewModelScope.launch { store.delete(theme.id) }
    fun export(): String = _theme.value.toJson()
    fun import(json: String): Boolean {
        val imported = GlassTheme.fromJson(json) ?: return false
        apply(imported.copy(id = UUID.randomUUID().toString(), name = imported.name.ifBlank { "Imported Theme" }))
        return true
    }
}
