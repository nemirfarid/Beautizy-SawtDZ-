package com.example.domain.daridja

import com.example.domain.model.NormalizationChange
import com.example.domain.model.NormalizationResult
import com.example.domain.model.PauseMode

/**
 * Offline Algerian Daridja text normalizer and ad-copy cleaner.
 * Handles common Arabizi expressions, marketing abbreviations, brand pronunciation,
 * DZD currency wording, and breath/prosody pause punctuation.
 */
object DaridjaNormalizer {

    private data class Rule(
        val regex: Regex,
        val replacement: String,
        val label: String,
        val reason: String
    )

    private val arabiziToDaridjaRules = listOf(
        Rule(Regex("\\b(bezzaf|bzzf|bzf)\\b", RegexOption.IGNORE_CASE), "بزاف", "bzzf/bezzaf", "Normalisation Arabizi vers daridja"),
        Rule(Regex("\\b(chbab|shbab|chaba|shaba)\\b", RegexOption.IGNORE_CASE), "شباب", "chbab", "Normalisation Arabizi vers daridja"),
        Rule(Regex("\\b(sahla|sahl)\\b", RegexOption.IGNORE_CASE), "ساهلة", "sahla", "Normalisation Arabizi vers daridja"),
        Rule(Regex("\\b(3la\\s*khatr|3la\\s*khater|ala\\s*khater)\\b", RegexOption.IGNORE_CASE), "على خاطر", "3la khater", "Expression daridja normalisée"),
        Rule(Regex("\\b(3la|ala)\\b", RegexOption.IGNORE_CASE), "على", "3la", "Chiffre Arabizi '3' -> ع"),
        Rule(Regex("\\b(machi|mashi|mkach)\\b", RegexOption.IGNORE_CASE), "ماشي", "machi", "Normalisation Arabizi vers daridja"),
        Rule(Regex("\\b(makanch|makanche)\\b", RegexOption.IGNORE_CASE), "مكانش", "makanch", "Normalisation daridja"),
        Rule(Regex("\\b(dork|dorka)\\b", RegexOption.IGNORE_CASE), "درك", "dork", "Normalisation daridja"),
        Rule(Regex("\\b(tawa|taw)\\b", RegexOption.IGNORE_CASE), "توا", "tawa", "Normalisation daridja"),
        Rule(Regex("\\b(rani)\\b", RegexOption.IGNORE_CASE), "راني", "rani", "Normalisation daridja"),
        Rule(Regex("\\b(rak|raki)\\b", RegexOption.IGNORE_CASE), "راكي", "raki", "Accord féminin publicitaire beauté"),
        Rule(Regex("\\b(7aja|haja)\\b", RegexOption.IGNORE_CASE), "حاجة", "7aja", "Chiffre Arabizi '7' -> ح"),
        Rule(Regex("\\b(7loua|hloua|7lowa)\\b", RegexOption.IGNORE_CASE), "حلوة", "7loua", "Chiffre Arabizi '7' -> ح"),
        Rule(Regex("\\b(9a3|ga3|kamal)\\b", RegexOption.IGNORE_CASE), "قاع", "ga3", "Expression algérienne unifiée"),
        Rule(Regex("\\b(9rib|grib)\\b", RegexOption.IGNORE_CASE), "قريب", "9rib", "Chiffre Arabizi '9' -> ق"),
        Rule(Regex("\\b(5las|khlas)\\b", RegexOption.IGNORE_CASE), "خلاص", "5las", "Chiffre Arabizi '5' -> خ"),
        Rule(Regex("\\b(khti|okhti)\\b", RegexOption.IGNORE_CASE), "أختي", "khti", "Adresse chaleureuse daridja"),
        Rule(Regex("\\b(walah|wallah)\\b", RegexOption.IGNORE_CASE), "والله", "wallah", "Orthographe arabe standardisée"),
        Rule(Regex("\\b(marhba|mar7ba)\\b", RegexOption.IGNORE_CASE), "مرحبا", "marhba", "Formule d'accueil normalisée"),
        Rule(Regex("\\b(ya3tik|yatik)\\s*sa7a\\b", RegexOption.IGNORE_CASE), "يعطيك الصحة", "ya3tik sa7a", "Expression de courtoisie normalisée"),
        Rule(Regex("\\b(lyoum|lyom)\\b", RegexOption.IGNORE_CASE), "اليوم", "lyoum", "Normalisation daridja"),
        Rule(Regex("\\b(b1|bien\\s*sur)\\b", RegexOption.IGNORE_CASE), "بيان سور", "bien sûr", "Adaptation phonétique FR-DZ"),
        Rule(Regex("\\b(58\\s*wilaya|58w)\\b", RegexOption.IGNORE_CASE), "58 ولاية", "58 wilaya", "Formulation livraison Algérie"),
        Rule(Regex("\\b(livraison\\s*dispo|liv\\s*dispo)\\b", RegexOption.IGNORE_CASE), "التوصيل متوفر", "liv dispo", "Abréviation commerciale développée"),
        Rule(Regex("\\b(cmnd|cmd)\\b", RegexOption.IGNORE_CASE), "كوموندي", "cmd", "Abréviation marketing développée"),
        Rule(Regex("\\b(dm|inbox)\\b", RegexOption.IGNORE_CASE), "ابعثينا ميساج", "DM/inbox", "CTA social adapté à la daridja"),
        Rule(Regex("\\b(dz|algerie|alg)\\b", RegexOption.IGNORE_CASE), "الجزائر", "DZ", "Nom de pays normalisé"),
        Rule(Regex("\\bbeautisy\\b|\\bbeutizy\\b|\\bbeautizi\\b", RegexOption.IGNORE_CASE), "BEAUTIZY", "Beautizy (orthographe)", "Verrouillage du nom de marque")
    )

    private val arabicDaridjaPolishRules = listOf(
        Rule(Regex("كثير\\s*مليح|كتير\\s*مليح"), "هايل بزاف", "كثير مليح", "Formulation plus naturelle en daridja"),
        Rule(Regex("الآن"), "درك", "الآن", "Remplacement MSA par daridja naturelle"),
        Rule(Regex("جداً|جدا"), "بزاف", "جداً", "Remplacement MSA par daridja"),
        Rule(Regex("لأن"), "على خاطر", "لأن", "Connecteur daridja plus spontané"),
        Rule(Regex("هذا\\s+المنتج"), "هاد البرودوي", "هذا المنتج", "Tournure publicitaire DZ courante"),
        Rule(Regex("بسرعة"), "بالخف", "بسرعة", "Tournure orale algérienne naturelle"),
        Rule(Regex("(\\d+)\\s*(DA|DZD|دج)\\b", RegexOption.IGNORE_CASE), "$1 دينار", "DA/DZD", "Unité monétaire lisible à l'oral"),
        Rule(Regex("-%?(\\d+)\\s*%"), "ناقص $1 بالمئة", "%", "Pourcentage lisible à la synthèse")
    )

    val quickExpressions: List<Pair<String, String>> = listOf(
        "مرحبا بيكم" to "Accueil chaleureux",
        "هايل بزاف" to "Très réussi",
        "على خاطر تستاهلي" to "Parce que tu le mérites",
        "بنت بلادي" to "Touche complice DZ",
        "التوصيل لـ 58 ولاية" to "Livraison nationale",
        "درك متوفر" to "Disponible maintenant",
        "يعطيك الصحة" to "Remerciement naturel",
        "ما شاء الله" to "Valorisation"
    )

    fun normalize(
        input: String,
        pauseMode: PauseMode = PauseMode.MOYENNES,
        convertArabizi: Boolean = true,
        polishToDaridja: Boolean = true,
        insertProsodyPauses: Boolean = true
    ): NormalizationResult {
        if (input.isBlank()) {
            return NormalizationResult(input, "", emptyList())
        }

        val changes = mutableListOf<NormalizationChange>()
        var text = input.trim().replace(Regex("[ \\t]{2,}"), " ")

        if (convertArabizi) {
            for (rule in arabiziToDaridjaRules) {
                if (rule.regex.containsMatchIn(text)) {
                    val matchSample = rule.regex.find(text)?.value ?: rule.label
                    val updated = rule.regex.replace(text, rule.replacement)
                    if (updated != text) {
                        changes.add(
                            NormalizationChange(
                                original = matchSample,
                                normalized = rule.replacement,
                                reason = rule.reason
                            )
                        )
                        text = updated
                    }
                }
            }
        }

        if (polishToDaridja) {
            for (rule in arabicDaridjaPolishRules) {
                if (rule.regex.containsMatchIn(text)) {
                    val matchSample = rule.regex.find(text)?.value ?: rule.label
                    val updated = rule.regex.replace(text, rule.replacement)
                    if (updated != text) {
                        changes.add(
                            NormalizationChange(
                                original = matchSample,
                                normalized = rule.replacement,
                                reason = rule.reason
                            )
                        )
                        text = updated
                    }
                }
            }
        }

        // Clean repeated punctuation
        val punctuationCleaned = text
            .replace(Regex("!{2,}"), "!")
            .replace(Regex("\\?{2,}"), "؟")
            .replace(Regex("\\.{4,}"), "...")
        if (punctuationCleaned != text) {
            changes.add(NormalizationChange("!!! / ....", "!/...", "Ponctuation vocale équilibrée"))
            text = punctuationCleaned
        }

        // Apply prosody pause marker cleanly where line breaks or semicolons indicate breath points
        if (insertProsodyPauses) {
            val withPauses = text
                .replace(Regex("\\s*[;]\\s*"), pauseMode.marker)
                .replace(Regex("\\s*\\n+\\s*"), if (pauseMode == PauseMode.LONGUES) " ... " else "، ")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (withPauses != text && changes.none { it.reason.contains("Respirations") }) {
                changes.add(
                    NormalizationChange(
                        original = "Sauts / ;",
                        normalized = pauseMode.marker.trim(),
                        reason = "Respirations (${pauseMode.label.lowercase()})"
                    )
                )
            }
            text = withPauses
        }

        return NormalizationResult(
            originalText = input,
            normalizedText = text,
            changes = changes
        )
    }

    fun estimateDurationSeconds(text: String, speed: Float, pauseMode: PauseMode): Double {
        val clean = text.trim()
        if (clean.isEmpty()) return 0.0
        val words = clean.split(Regex("\\s+")).count { it.isNotBlank() }
        val pauseCount = clean.count { it == '،' || it == ',' || it == '!' || it == '.' || it == '؟' }
        val baseWordsPerSecond = 2.35 * speed.coerceIn(0.6f, 1.6f)
        val pauseSec = pauseCount * (pauseMode.silenceMs / 1000.0) * 0.45
        return (words / baseWordsPerSecond) + pauseSec + 0.4
    }
}
