package com.vitalvoice.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vitalvoice.app.ui.screens.accessibility.AccessibilityScreen
import com.vitalvoice.app.ui.screens.child.ChildHealthScreen
import com.vitalvoice.app.ui.screens.dashboard.DashboardScreen
import com.vitalvoice.app.ui.screens.dental.DentalHealthScreen
import com.vitalvoice.app.ui.screens.emergency.EmergencyScreen
import com.vitalvoice.app.ui.screens.fitfuel.FitFuelScreen
import com.vitalvoice.app.ui.screens.genetic.GeneticRiskScreen
import com.vitalvoice.app.ui.screens.mentalhealth.MentalHealthScreen
import com.vitalvoice.app.ui.screens.medicine.MedicineReminderScreen
import com.vitalvoice.app.ui.screens.report.ReportExplainerScreen
import com.vitalvoice.app.ui.screens.rural.RuralHealthScreen
import com.vitalvoice.app.ui.screens.symptom.SymptomCheckerScreen

/**
 * NavGraph — wires every screen in the app.
 *
 * All 11 module screens are fully implemented. No placeholder stubs remain.
 * PlaceholderScreens.kt can be safely deleted after this step.
 */
@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Dashboard.route
    ) {

        // ── Dashboard ──────────────────────────────────────────────────────
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }

        // ── Module 1: Symptom Checker ──────────────────────────────────────
        composable(Screen.SymptomChecker.route) {
            SymptomCheckerScreen(navController = navController)
        }

        // ── Module 2: Medicine Reminder ────────────────────────────────────
        composable(Screen.MedicineReminder.route) {
            MedicineReminderScreen(navController = navController)
        }

        // ── Module 3: Mental Health Check-in ──────────────────────────────
        composable(Screen.MentalHealth.route) {
            MentalHealthScreen(navController = navController)
        }

        // ── Module 4: Medical Report Explainer ────────────────────────────
        composable(Screen.ReportExplainer.route) {
            ReportExplainerScreen(navController = navController)
        }

        // ── Module 5: Child Health Tracker ────────────────────────────────
        composable(Screen.ChildHealth.route) {
            ChildHealthScreen(navController = navController)
        }

        // ── Module 6: Emergency First Aid ─────────────────────────────────
        composable(Screen.EmergencyFirstAid.route) {
            EmergencyScreen(navController = navController)
        }

        // ── Module 7: Rural Health Worker ─────────────────────────────────
        composable(Screen.RuralHealth.route) {
            RuralHealthScreen(navController = navController)
        }

        // ── Module 8: Genetic Risk Explainer ──────────────────────────────
        composable(Screen.GeneticRisk.route) {
            GeneticRiskScreen(navController = navController)
        }

        // ── Module 9: Dental Health AI ─────────────────────────────────────
        composable(Screen.DentalHealth.route) {
            DentalHealthScreen(navController = navController)
        }

        // ── Module 10: Accessibility Mode ─────────────────────────────────
        composable(Screen.Accessibility.route) {
            AccessibilityScreen(navController = navController)
        }

        // ── Module 11: FitFuel ─────────────────────────────────────────────
        composable(Screen.FitFuel.route) {
            FitFuelScreen(navController = navController)
        }
    }
}