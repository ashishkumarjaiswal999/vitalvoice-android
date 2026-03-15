package com.vitalvoice.app.navigation

/**
 * Sealed class defining every navigation destination in VitalVoice.
 * Add new screens here — NavGraph picks them up automatically.
 */
sealed class Screen(val route: String) {

    // ── Root ──────────────────────────────────────────────────────────────
    data object Dashboard : Screen("dashboard")

    // ── Module 1: Symptom Checker ─────────────────────────────────────────
    data object SymptomChecker : Screen("symptom_checker")

    // ── Module 2: Medicine Reminder ────────────────────────────────────────
    data object MedicineReminder : Screen("medicine_reminder")

    // ── Module 3: Mental Health Check-in ──────────────────────────────────
    data object MentalHealth : Screen("mental_health")

    // ── Module 4: Medical Report Explainer ────────────────────────────────
    data object ReportExplainer : Screen("report_explainer")

    // ── Module 5: Child Health Tracker ────────────────────────────────────
    data object ChildHealth : Screen("child_health")

    // ── Module 6: Emergency First Aid ─────────────────────────────────────
    data object EmergencyFirstAid : Screen("emergency_first_aid")

    // ── Module 7: Rural Health Worker ─────────────────────────────────────
    data object RuralHealth : Screen("rural_health")

    // ── Module 8: Genetic Risk Explainer ──────────────────────────────────
    data object GeneticRisk : Screen("genetic_risk")

    // ── Module 9: Dental Health AI ────────────────────────────────────────
    data object DentalHealth : Screen("dental_health")

    // ── Module 10: Accessibility Mode ─────────────────────────────────────
    data object Accessibility : Screen("accessibility")

    // ── Module 11: FitFuel – Fitness & Nutrition AI ───────────────────────
    data object FitFuel : Screen("fitfuel")
}
