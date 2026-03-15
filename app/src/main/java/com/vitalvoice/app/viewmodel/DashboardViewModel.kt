package com.vitalvoice.app.viewmodel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.NaturePeople
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalvoice.app.models.ModuleItem
import com.vitalvoice.app.navigation.Screen
import com.vitalvoice.app.ui.theme.AccessibilityGray
import com.vitalvoice.app.ui.theme.AccessibilityGrayLight
import com.vitalvoice.app.ui.theme.ChildOrange
import com.vitalvoice.app.ui.theme.ChildOrangeLight
import com.vitalvoice.app.ui.theme.DentalBlue
import com.vitalvoice.app.ui.theme.DentalBlueLight
import com.vitalvoice.app.ui.theme.EmergencyRed
import com.vitalvoice.app.ui.theme.EmergencyRedLight
import com.vitalvoice.app.ui.theme.FitFuelGreen
import com.vitalvoice.app.ui.theme.FitFuelGreenLight
import com.vitalvoice.app.ui.theme.GeneticCyan
import com.vitalvoice.app.ui.theme.GeneticCyanLight
import com.vitalvoice.app.ui.theme.MedicineTeal
import com.vitalvoice.app.ui.theme.MedicineTealLight
import com.vitalvoice.app.ui.theme.MentalPink
import com.vitalvoice.app.ui.theme.MentalPinkLight
import com.vitalvoice.app.ui.theme.ReportIndigo
import com.vitalvoice.app.ui.theme.ReportIndigoLight
import com.vitalvoice.app.ui.theme.RuralBrown
import com.vitalvoice.app.ui.theme.RuralBrownLight
import com.vitalvoice.app.ui.theme.SymptomPurple
import com.vitalvoice.app.ui.theme.SymptomPurpleLight
import com.vitalvoice.app.utils.AppLanguage
import com.vitalvoice.app.utils.LanguageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {

    val allModules: List<ModuleItem> = listOf(
        ModuleItem(
            id          = 1,
            title       = "Symptom Checker",
            description = "Describe symptoms, get AI insights",
            icon        = Icons.Default.MedicalInformation,
            route       = Screen.SymptomChecker.route,
            cardColor   = SymptomPurpleLight,
            iconColor   = SymptomPurple
        ),
        ModuleItem(
            id          = 2,
            title       = "Medicine Reminder",
            description = "Never miss a dose again",
            icon        = Icons.Default.Medication,
            route       = Screen.MedicineReminder.route,
            cardColor   = MedicineTealLight,
            iconColor   = MedicineTeal
        ),
        ModuleItem(
            id          = 3,
            title       = "Mental Health",
            description = "Daily check-ins & emotional support",
            icon        = Icons.Default.Mood,
            route       = Screen.MentalHealth.route,
            cardColor   = MentalPinkLight,
            iconColor   = MentalPink
        ),
        ModuleItem(
            id          = 4,
            title       = "Report Explainer",
            description = "Scan & understand medical reports",
            icon        = Icons.Default.Search,
            route       = Screen.ReportExplainer.route,
            cardColor   = ReportIndigoLight,
            iconColor   = ReportIndigo
        ),
        ModuleItem(
            id          = 5,
            title       = "Child Health",
            description = "Track growth & milestones",
            icon        = Icons.Default.ChildCare,
            route       = Screen.ChildHealth.route,
            cardColor   = ChildOrangeLight,
            iconColor   = ChildOrange
        ),
        ModuleItem(
            id          = 6,
            title       = "Emergency First Aid",
            description = "Instant guided emergency help",
            icon        = Icons.Default.LocalHospital,
            route       = Screen.EmergencyFirstAid.route,
            cardColor   = EmergencyRedLight,
            iconColor   = EmergencyRed,
            tag         = "Emergency"
        ),
        ModuleItem(
            id          = 7,
            title       = "Rural Health Worker",
            description = "Field-ready health assistance",
            icon        = Icons.Default.NaturePeople,
            route       = Screen.RuralHealth.route,
            cardColor   = RuralBrownLight,
            iconColor   = RuralBrown
        ),
        ModuleItem(
            id          = 8,
            title       = "Genetic Risk",
            description = "Understand your genetic profile",
            icon        = Icons.Default.Biotech,
            route       = Screen.GeneticRisk.route,
            cardColor   = GeneticCyanLight,
            iconColor   = GeneticCyan
        ),
        ModuleItem(
            id          = 9,
            title       = "Dental Health AI",
            description = "Scan & analyze dental concerns",
            icon        = Icons.Default.SentimentSatisfiedAlt,
            route       = Screen.DentalHealth.route,
            cardColor   = DentalBlueLight,
            iconColor   = DentalBlue
        ),
        ModuleItem(
            id          = 10,
            title       = "Accessibility Mode",
            description = "Voice-first, high-contrast UI",
            icon        = Icons.Default.AccessibilityNew,
            route       = Screen.Accessibility.route,
            cardColor   = AccessibilityGrayLight,
            iconColor   = AccessibilityGray
        ),
        ModuleItem(
            id          = 11,
            title       = "FitFuel",
            description = "AI fitness & nutrition coaching",
            icon        = Icons.Default.FitnessCenter,
            route       = Screen.FitFuel.route,
            cardColor   = FitFuelGreenLight,
            iconColor   = FitFuelGreen,
            tag         = "New"
        )
    )

    // ── Search state ───────────────────────────────────────────────────────
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filteredModules = MutableStateFlow(allModules)
    val filteredModules: StateFlow<List<ModuleItem>> = _filteredModules.asStateFlow()

    // ── Language state ─────────────────────────────────────────────────────
    val currentLanguage: StateFlow<AppLanguage> = LanguageManager.currentLanguage
    val supportedLanguages = LanguageManager.supportedLanguages

    private val _showLanguagePicker = MutableStateFlow(false)
    val showLanguagePicker: StateFlow<Boolean> = _showLanguagePicker.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        _filteredModules.value = if (query.isBlank()) {
            allModules
        } else {
            allModules.filter { module ->
                module.title.contains(query, ignoreCase = true) ||
                        module.description.contains(query, ignoreCase = true)
            }
        }
    }

    fun onLanguageSelected(language: AppLanguage) {
        viewModelScope.launch {
            LanguageManager.setLanguage(language)
            _showLanguagePicker.value = false
        }
    }

    fun toggleLanguagePicker() {
        _showLanguagePicker.value = !_showLanguagePicker.value
    }
}