package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CustomLoadout
import com.example.data.FavoriteWeapon
import com.example.data.GeminiRepository
import com.example.data.Weapon
import com.example.data.WeaponCategory
import com.example.data.WeaponDao
import com.example.data.WeaponData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WeaponViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.weaponDao()
    private val geminiRepository = GeminiRepository()

    // --- Search & Filter State ---
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow(WeaponCategory.ALL)

    // --- Weapon Selection & Comparison State ---
    val selectedWeapon = MutableStateFlow<Weapon?>(null)
    val compareWeaponA = MutableStateFlow<Weapon?>(null)
    val compareWeaponB = MutableStateFlow<Weapon?>(null)

    // --- Favorites Flow ---
    val favoriteWeaponIds: StateFlow<Set<String>> = dao.getFavorites()
        .map { list -> list.map { it.weaponId }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    // --- Custom Loadouts Flow ---
    val savedLoadouts: StateFlow<List<CustomLoadout>> = dao.getAllLoadouts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Filtered Weapon List ---
    val filteredWeapons: StateFlow<List<Weapon>> = combine(
        searchQuery,
        selectedCategory,
        favoriteWeaponIds
    ) { query, category, favorites ->
        WeaponData.weapons.filter { weapon ->
            // Category check
            val categoryMatches = category == WeaponCategory.ALL || weapon.category == category
            
            // Query check
            val nameMatches = weapon.name.contains(query, ignoreCase = true)
            val ammoMatches = weapon.ammoType.contains(query, ignoreCase = true)
            val queryMatches = nameMatches || ammoMatches
            
            categoryMatches && queryMatches
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeaponData.weapons
    )

    // --- AI Tactical Advice State ---
    private val _tacticalAdviceMap = MutableStateFlow<Map<String, AdviceState>>(emptyMap())
    val tacticalAdviceMap: StateFlow<Map<String, AdviceState>> = _tacticalAdviceMap

    // --- Loadout Builder State ---
    val loadoutPrimary = MutableStateFlow<Weapon?>(null)
    val loadoutSecondary = MutableStateFlow<Weapon?>(null)
    val loadoutNote = MutableStateFlow("")
    val isEvaluatingLoadout = MutableStateFlow(false)
    val loadoutEvaluation = MutableStateFlow<String?>(null)

    // --- Favorites Management ---
    fun toggleFavorite(weaponId: String) {
        viewModelScope.launch {
            val currentFavs = favoriteWeaponIds.value
            if (currentFavs.contains(weaponId)) {
                dao.removeFavorite(weaponId)
            } else {
                dao.insertFavorite(FavoriteWeapon(weaponId = weaponId))
            }
        }
    }

    // --- Loadouts Management ---
    fun saveCustomLoadout(name: String) {
        val primary = loadoutPrimary.value ?: return
        val secondary = loadoutSecondary.value ?: return
        viewModelScope.launch {
            val newLoadout = CustomLoadout(
                name = name,
                primaryWeaponId = primary.id,
                secondaryWeaponId = secondary.id,
                tacticalNote = loadoutNote.value
            )
            dao.insertLoadout(newLoadout)
        }
    }

    fun deleteLoadout(id: Int) {
        viewModelScope.launch {
            dao.deleteLoadout(id)
        }
    }

    // --- Fetch Tactical Advice for Selected Weapon ---
    fun fetchAdviceForWeapon(weapon: Weapon) {
        val currentStates = _tacticalAdviceMap.value
        // If already loaded or loading, do not trigger again
        if (currentStates[weapon.id] is AdviceState.Success || currentStates[weapon.id] is AdviceState.Loading) {
            return
        }

        _tacticalAdviceMap.value = currentStates + (weapon.id to AdviceState.Loading)

        viewModelScope.launch {
            try {
                val advice = geminiRepository.getTacticalAdvice(weapon)
                _tacticalAdviceMap.value = _tacticalAdviceMap.value + (weapon.id to AdviceState.Success(advice))
            } catch (e: Exception) {
                _tacticalAdviceMap.value = _tacticalAdviceMap.value + (weapon.id to AdviceState.Error(e.localizedMessage ?: "Unknown Error"))
            }
        }
    }

    // --- Evaluate Current Loadout ---
    fun evaluateCurrentBuilderLoadout() {
        val primary = loadoutPrimary.value ?: return
        val secondary = loadoutSecondary.value ?: return
        
        isEvaluatingLoadout.value = true
        loadoutEvaluation.value = null

        viewModelScope.launch {
            try {
                val evaluation = geminiRepository.evaluateLoadout(primary, secondary, loadoutNote.value)
                loadoutEvaluation.value = evaluation
            } catch (e: Exception) {
                loadoutEvaluation.value = "Loadout analysis interrupted. Try running with active connection."
            } finally {
                isEvaluatingLoadout.value = false
            }
        }
    }

    // --- Esports Hub Feed State ---
    private val _esportsFeedState = MutableStateFlow<EsportsFeedState>(EsportsFeedState.Loading)
    val esportsFeedState: StateFlow<EsportsFeedState> = _esportsFeedState

    init {
        loadEsportsFeed()
    }

    fun loadEsportsFeed() {
        _esportsFeedState.value = EsportsFeedState.Loading
        viewModelScope.launch {
            try {
                val raw = geminiRepository.fetchEsportsFeed()
                _esportsFeedState.value = parseEsportsFeed(raw)
            } catch (e: Exception) {
                _esportsFeedState.value = EsportsFeedState.Error(e.localizedMessage ?: "Connection error.")
            }
        }
    }

    private fun parseEsportsFeed(raw: String): EsportsFeedState.Success {
        var tournaments = ""
        var players = ""
        var verdict = ""
        
        val parts = raw.split("[SECTION:")
        for (part in parts) {
            val trimmed = part.trim()
            if (trimmed.startsWith("TOURNAMENTS]")) {
                tournaments = trimmed.substringAfter("TOURNAMENTS]").trim()
            } else if (trimmed.startsWith("PRO PLAYERS]")) {
                players = trimmed.substringAfter("PRO PLAYERS]").trim()
            } else if (trimmed.startsWith("ANALYST VERDICT]")) {
                verdict = trimmed.substringAfter("ANALYST VERDICT]").trim()
            }
        }
        
        if (tournaments.isEmpty() && players.isEmpty() && verdict.isEmpty()) {
            tournaments = raw
        }
        
        return EsportsFeedState.Success(raw, tournaments, players, verdict)
    }

    // --- Simple Factory class ---
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WeaponViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return WeaponViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

sealed interface AdviceState {
    object Loading : AdviceState
    data class Success(val text: String) : AdviceState
    data class Error(val message: String) : AdviceState
}

sealed interface EsportsFeedState {
    object Loading : EsportsFeedState
    data class Success(
        val rawContent: String,
        val tournaments: String,
        val players: String,
        val verdict: String
    ) : EsportsFeedState
    data class Error(val message: String) : EsportsFeedState
}
