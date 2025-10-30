package com.example.disasterreliefmanagementsystem.utils

object AppStrings {

    // Default language (can be changed globally)
    var defaultLanguage: String = "en"

    private val strings = mapOf(
        // General Screens
        "Settings" to mapOf(
            "en" to "Settings",
            "es" to "Configuración",
            "fr" to "Paramètres",
            "de" to "Einstellungen",
            "ny" to "Zokonzera"
        ),
        "Dark Theme" to mapOf(
            "en" to "Dark Theme",
            "es" to "Tema Oscuro",
            "fr" to "Thème Sombre",
            "de" to "Dunkles Thema",
            "ny" to "Mtundu Wakuda"
        ),
        "Select Language" to mapOf(
            "en" to "Select Language",
            "es" to "Seleccionar idioma",
            "fr" to "Choisir la langue",
            "de" to "Sprache auswählen",
            "ny" to "Sankhani Chiyankhulo"
        ),
        // User Dashboard
        "User Dashboard" to mapOf(
            "en" to "User Dashboard",
            "es" to "Panel de Usuario",
            "fr" to "Tableau de Bord Utilisateur",
            "de" to "Benutzer-Dashboard",
            "ny" to "Dashibodi ya Ogwiritsa Ntchito"
        ),
        "Report Incident" to mapOf(
            "en" to "Report Incident",
            "es" to "Reportar Incidente",
            "fr" to "Signaler un Incident",
            "de" to "Vorfall Melden",
            "ny" to "Lipoti la Choopsa"
        ),
        "Request Help" to mapOf(
            "en" to "Request Help",
            "es" to "Solicitar Ayuda",
            "fr" to "Demander de l'Aide",
            "de" to "Hilfe Anfordern",
            "ny" to "Pempho Lachithandizo"
        ),
        "View Resources" to mapOf(
            "en" to "View Resources",
            "es" to "Ver Recursos",
            "fr" to "Voir les Ressources",
            "de" to "Ressourcen Anzeigen",
            "ny" to "Onani Zothandizira"
        ),
        "Emergency Contacts" to mapOf(
            "en" to "Emergency Contacts",
            "es" to "Contactos de Emergencia",
            "fr" to "Contacts d'Urgence",
            "de" to "Notfallkontakte",
            "ny" to "Ma nambala Oyankha Mwachangu"
        ),
        "Profile / Settings" to mapOf(
            "en" to "Profile / Settings",
            "es" to "Perfil / Configuración",
            "fr" to "Profil / Paramètres",
            "de" to "Profil / Einstellungen",
            "ny" to "Mbiri / Zokonzera"
        ),
        "Type" to mapOf(
            "en" to "Type",
            "es" to "Tipo",
            "fr" to "Type",
            "de" to "Typ",
            "ny" to "Mtundu"
        ),
        "Quantity" to mapOf(
            "en" to "Quantity",
            "es" to "Cantidad",
            "fr" to "Quantité",
            "de" to "Menge",
            "ny" to "Chiwerengero"
        ),
        "Location" to mapOf(
            "en" to "Location",
            "es" to "Ubicación",
            "fr" to "Emplacement",
            "de" to "Ort",
            "ny" to "Malo"
        ),
        "No resources available" to mapOf(
            "en" to "No resources available",
            "es" to "No hay recursos disponibles",
            "fr" to "Aucune ressource disponible",
            "de" to "Keine Ressourcen verfügbar",
            "ny" to "Palibe zothandizira zomwe zilipo"
        ),
        "Filter by Location" to mapOf(
            "en" to "Filter by Location",
            "es" to "Filtrar por Ubicación",
            "fr" to "Filtrer par Localisation",
            "de" to "Nach Standort filtern",
            "ny" to "Sankhani Malo"
        ),
        "All" to mapOf(
            "en" to "All",
            "es" to "Todos",
            "fr" to "Tous",
            "de" to "Alle",
            "ny" to "Onse"
        ),
        "No emergency contacts for location" to mapOf(
            "en" to "No emergency contacts found for \"{location}\".",
            "es" to "No se encontraron contactos de emergencia para \"{location}\".",
            "fr" to "Aucun contact d'urgence trouvé pour \"{location}\".",
            "de" to "Keine Notfallkontakte für \"{location}\" gefunden.",
            "ny" to "Palibe ma contact a mwachangu a \"{location}\"."
        ),
        "Call" to mapOf(
            "en" to "Call",
            "es" to "Llamar",
            "fr" to "Appeler",
            "de" to "Anrufen",
            "ny" to "Foni"
        ),
        "Send SMS" to mapOf(
            "en" to "Send SMS",
            "es" to "Enviar SMS",
            "fr" to "Envoyer SMS",
            "de" to "SMS senden",
            "ny" to "Tumizani SMS"
        ),
        "Back" to mapOf(
            "en" to "Back",
            "es" to "Atrás",
            "fr" to "Retour",
            "de" to "Zurück",
            "ny" to "Bwerera"
        ),
        "Use Current Location" to mapOf(
            "en" to "Use Current Location",
            "es" to "Usar Ubicación Actual",
            "fr" to "Utiliser l'Emplacement Actuel",
            "de" to "Aktuellen Standort Verwenden",
            "ny" to "Gwiritsani Malo Otsogola"
        ),
        "Location permission denied" to mapOf(
            "en" to "Location permission denied.",
            "es" to "Permiso de ubicación denegado.",
            "fr" to "Permission de localisation refusée.",
            "de" to "Standortberechtigung verweigert.",
            "ny" to "Mvuto la chilolezo cha malo."
        ),
        "Location permission permanently denied" to mapOf(
            "en" to "Location permission permanently denied. Enable from settings.",
            "es" to "Permiso de ubicación denegado permanentemente. Habilitar desde la configuración.",
            "fr" to "Permission de localisation refusée définitivement. Activez depuis les paramètres.",
            "de" to "Standortberechtigung dauerhaft verweigert. Aktivieren Sie sie in den Einstellungen.",
            "ny" to "Mvuto la chilolezo cha malo kwanthawi zonse. Konzani kuchokera ku mapangidwe."
        )
    )

    /**
     * Returns the translated string for the given key and language.
     * Supports placeholders in the form {placeholder}.
     * If language is not provided, uses the defaultLanguage.
     */
    fun get(
        key: String,
        language: String? = null,
        placeholders: Map<String, String> = emptyMap()
    ): String {
        val langKey = when ((language ?: defaultLanguage).lowercase()) {
            "chichewa", "ny" -> "ny"
            "english", "en" -> "en"
            "spanish", "es" -> "es"
            "french", "fr" -> "fr"
            "german", "de" -> "de"
            else -> "en"
        }

        var value = strings[key]?.get(langKey) ?: key

        // Replace placeholders if any
        placeholders.forEach { (placeholder, replacement) ->
            value = value.replace("{$placeholder}", replacement)
        }

        return value
    }
}
