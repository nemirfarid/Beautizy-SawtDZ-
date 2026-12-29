package com.example.domain.model

enum class VoiceStyle(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val defaultSpeed: Float,
    val defaultExpressiveness: Float,
    val defaultPauseMode: PauseMode,
    val recommendedFor: String
) {
    ELEGANTE(
        id = "femme_elegante",
        title = "Femme élégante & premium",
        shortTitle = "Élégante",
        subtitle = "Timbre soyeux, posé et raffiné pour haute beauté et parfums.",
        defaultSpeed = 0.94f,
        defaultExpressiveness = 0.55f,
        defaultPauseMode = PauseMode.MOYENNES,
        recommendedFor = "Sérums, parfums, coffrets luxe"
    ),
    CHALEUREUSE(
        id = "femme_chaleureuse",
        title = "Femme chaleureuse & naturelle",
        shortTitle = "Chaleureuse",
        subtitle = "Voix proche, souriante et complice comme un conseil entre sœurs.",
        defaultSpeed = 1.00f,
        defaultExpressiveness = 0.65f,
        defaultPauseMode = PauseMode.MOYENNES,
        recommendedFor = "Soins quotidiens, routines peau"
    ),
    DYNAMIQUE(
        id = "femme_dynamique",
        title = "Femme dynamique (pub)",
        shortTitle = "Dynamique",
        subtitle = "Rythme énergique, accrocheur et vendeur pour Reels & TikTok Ads.",
        defaultSpeed = 1.08f,
        defaultExpressiveness = 0.82f,
        defaultPauseMode = PauseMode.COURTES,
        recommendedFor = "Promos flash, lancements, réseaux"
    ),
    HOMME_PRO(
        id = "homme_pro",
        title = "Homme professionnel & rassurant",
        shortTitle = "Homme pro",
        subtitle = "Voix grave, calme et crédible pour messages de confiance et livraison.",
        defaultSpeed = 0.96f,
        defaultExpressiveness = 0.48f,
        defaultPauseMode = PauseMode.LONGUES,
        recommendedFor = "Engagement qualité, garanties, branding"
    );

    companion object {
        fun fromId(id: String): VoiceStyle = entries.find { it.id == id } ?: ELEGANTE
    }
}

enum class PauseMode(
    val id: String,
    val label: String,
    val silenceMs: Int,
    val marker: String
) {
    COURTES("short", "Courtes", 220, "، "),
    MOYENNES("medium", "Moyennes", 420, "... "),
    LONGUES("long", "Longues", 680, " — ")
}

enum class BackendAdapter(
    val id: String,
    val label: String,
    val description: String,
    val exampleUrl: String
) {
    FASTAPI_BEAUTIZY(
        id = "fastapi_beautizy",
        label = "Serveur BEAUTIZY (FastAPI)",
        description = "Recommandé. Backend Python local ou cloud gratuit (Colab/Space) compatible KasbahTTS, Hadra-TTS-piper et EL-HARRACHI-Lite.",
        exampleUrl = "http://192.168.1.15:8000"
    ),
    HUGGINGFACE_INFERENCE(
        id = "hf_inference",
        label = "Hugging Face Inference",
        description = "Appelle directement un endpoint Hugging Face dédié (URL complète https://...). Token gratuit recommandé.",
        exampleUrl = "https://api-inference.huggingface.co/models/touati-kamel/Hadra-TTS-piper"
    ),
    PIPER_COMPATIBLE(
        id = "piper_compat",
        label = "Serveur Piper / ONNX HTTP",
        description = "Moteur ultra-léger sur CPU gratuit acceptant POST /api/tts en JSON et retournant audio/wav.",
        exampleUrl = "http://192.168.1.15:5000"
    );

    companion object {
        fun fromId(id: String): BackendAdapter = entries.find { it.id == id } ?: FASTAPI_BEAUTIZY
    }
}

enum class LicenseStatus {
    COMMERCIAL_PERMITTED_WITH_NOTICE,
    NON_COMMERCIAL_ONLY
}

data class EngineModelSpec(
    val id: String,
    val displayName: String,
    val repoId: String,
    val author: String,
    val architecture: String,
    val licenseName: String,
    val licenseStatus: LicenseStatus,
    val commercialVerdict: String,
    val details: String,
    val hardwareNote: String,
    val supportsSpeed: Boolean,
    val supportsPauses: Boolean,
    val supportsExpressiveness: Boolean,
    val supportsVoiceCloning: Boolean
)

sealed interface ConnectionStatus {
    data object Disconnected : ConnectionStatus
    data object Checking : ConnectionStatus
    data class Connected(
        val engineName: String,
        val latencyMs: Long,
        val isHttps: Boolean,
        val capabilitiesNote: String
    ) : ConnectionStatus
    data class Error(val message: String) : ConnectionStatus
}

enum class ScriptCategory(val id: String, val label: String) {
    SERUM("serum", "Sérum éclat"),
    CREME("creme", "Crème hydratante"),
    PARFUM("parfum", "Parfum signature"),
    MAQUILLAGE("maquillage", "Maquillage luxe"),
    COFFRET("coffret", "Coffret cadeau")
}

enum class ScriptLanguageMix(val id: String, val label: String) {
    DARIDJA_NATUREL("daridja", "Daridja algérien naturel"),
    MIX_FR_DZ("mix_fr_dz", "Mix FR-DZ chic"),
    FR_TOUCHE_DZ("fr_dz", "Français + touche DZ")
}

data class NormalizationChange(
    val original: String,
    val normalized: String,
    val reason: String
)

data class NormalizationResult(
    val originalText: String,
    val normalizedText: String,
    val changes: List<NormalizationChange>
)

data class EngineConfig(
    val endpointUrl: String = "",
    val bearerToken: String = "",
    val adapter: BackendAdapter = BackendAdapter.FASTAPI_BEAUTIZY,
    val selectedModelId: String = "hadra_tts_piper",
    val lastKnownEngineName: String = "",
    val lastLatencyMs: Long = -1L
)

enum class HistoryFilter(val label: String) {
    ALL("Tous"),
    BACKEND_DARIDJA("Backend Daridja"),
    SYSTEM_PREVIEW("Aperçu système"),
    SCRIPTS("Scripts")
}

enum class StudioDestination(val route: String, val label: String) {
    STUDIO("studio", "Studio"),
    VOICES("voices", "Voix"),
    HISTORY("history", "Historique"),
    ENGINE("engine", "Moteur")
}
