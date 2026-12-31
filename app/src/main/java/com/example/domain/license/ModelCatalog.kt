package com.example.domain.license

import com.example.domain.model.EngineModelSpec
import com.example.domain.model.LicenseStatus

object ModelCatalog {

    val models: List<EngineModelSpec> = listOf(
        EngineModelSpec(
            id = "hadra_tts_piper",
            displayName = "Hadra-TTS-piper",
            repoId = "touati-kamel/Hadra-TTS-piper",
            author = "Kamel Touati / algerian-nlp",
            architecture = "VITS / ONNX compact (Piper)",
            licenseName = "MIT License",
            licenseStatus = LicenseStatus.COMMERCIAL_PERMITTED_WITH_NOTICE,
            commercialVerdict = "Usage commercial autorisé sous réserve de conserver la notice MIT et de vérifier les droits de tout composant amont.",
            details = "Voix Daridja algérienne neural Piper ONNX. SawtDZ la télécharge au premier usage (~63 Mo), puis génère les WAV sur le téléphone sans serveur ni Internet. Trois styles de débit (Kahwa/Rawi/Loubna) à valider côté intégration.",
            hardwareNote = "Android ARM64 · modèle ~63 Mo · RAM et vitesse à mesurer sur OPPO A18",
            supportsSpeed = true,
            supportsPauses = true,
            supportsExpressiveness = true,
            supportsVoiceCloning = false
        ),
        EngineModelSpec(
            id = "kasbah_tts_v0",
            displayName = "KasbahTTS-V0",
            repoId = "Voice213/KasbahTTS-V0",
            author = "Voice213",
            architecture = "F5-TTS (DiT Flow Matching) sur Habibi-TTS ALG",
            licenseName = "MIT License (base ALG : Apache 2.0)",
            licenseStatus = LicenseStatus.COMMERCIAL_PERMITTED_WITH_NOTICE,
            commercialVerdict = "Poids Hugging Face sous licence MIT (base Habibi-TTS ALG en Apache 2.0). Vérifier impérativement le consentement de chaque voix de référence avant campagne.",
            details = "Haute expressivité et prosodie algérienne naturelle avec clonage vocal à partir d'un extrait autorisé. Les services cloud managés de Voice213 ont leurs propres conditions.",
            hardwareNote = "GPU recommandé (Colab / Kaggle / PC 6 Go+ VRAM)",
            supportsSpeed = true,
            supportsPauses = true,
            supportsExpressiveness = true,
            supportsVoiceCloning = true
        ),
        EngineModelSpec(
            id = "el_harrachi_lite",
            displayName = "EL-HARRACHI-Lite",
            repoId = "algerian-nlp/EL-HARRACHI-Lite",
            author = "Algerian NLP Collective",
            architecture = "Kokoro / StyleTTS2 multi-locuteurs léger",
            licenseName = "algerian-nlp-community-model-1.0",
            licenseStatus = LicenseStatus.NON_COMMERCIAL_ONLY,
            commercialVerdict = "NON COMMERCIAL UNIQUEMENT. Tout usage pour ou au nom d'une entreprise (tests internes, évaluations, pubs BEAUTIZY) exige un accord écrit payant préalable.",
            details = "Modèle compact multi-locuteurs dédié à la daridja algérienne. À réserver aux recherches personnelles / académiques sauf obtention d'une licence commerciale officielle.",
            hardwareNote = "CPU rapide ou petit GPU · léger",
            supportsSpeed = true,
            supportsPauses = false,
            supportsExpressiveness = false,
            supportsVoiceCloning = false
        ),
        EngineModelSpec(
            id = "hadra_tts_xtts",
            displayName = "Hadra-TTS-xtts",
            repoId = "touati-kamel/Hadra-TTS-xtts",
            author = "Kamel Touati / algerian-nlp",
            architecture = "Coqui XTTS-v2 (code-switching FR/DZ)",
            licenseName = "Coqui Public Model License 1.0.0 (CPML)",
            licenseStatus = LicenseStatus.NON_COMMERCIAL_ONLY,
            commercialVerdict = "NON COMMERCIAL UNIQUEMENT (CPML 1.0.0). Adapté à la recherche, aux tests personnels ou à l'éducation ; pas pour les campagnes commerciales.",
            details = "Très naturel sur le mélange français–daridja et le clonage vocal, mais restreint par la licence publique Coqui CPML.",
            hardwareNote = "GPU 6–8 Go VRAM recommandé",
            supportsSpeed = true,
            supportsPauses = true,
            supportsExpressiveness = true,
            supportsVoiceCloning = true
        )
    )

    fun findById(id: String): EngineModelSpec = models.find { it.id == id } ?: models.first()
}
