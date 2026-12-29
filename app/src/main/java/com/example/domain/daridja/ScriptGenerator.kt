package com.example.domain.daridja

import com.example.domain.model.ScriptCategory
import com.example.domain.model.ScriptLanguageMix
import com.example.domain.model.VoiceStyle

/**
 * Offline BEAUTIZY ad script composer (zero paid API required).
 * Generates structured, natural Algerian Daridja, mixed FR-DZ, or chic French-DZ ad scripts.
 */
object ScriptGenerator {

    fun generate(
        category: ScriptCategory,
        style: VoiceStyle,
        languageMix: ScriptLanguageMix,
        productName: String,
        promoText: String,
        includeDelivery: Boolean,
        variationIndex: Int = 0
    ): String {
        val cleanProduct = productName.trim().ifEmpty { defaultProductName(category) }
        val cleanPromo = promoText.trim()

        val hook = pickHook(category, style, languageMix, variationIndex)
        val body = pickBody(category, cleanProduct, languageMix, variationIndex)
        val promo = if (cleanPromo.isNotEmpty()) {
            when (languageMix) {
                ScriptLanguageMix.DARIDJA_NATUREL -> "واليوم راهو متوفر مع عرض خاص: $cleanPromo."
                ScriptLanguageMix.MIX_FR_DZ -> "W lyoum kayen offre spéciale : $cleanPromo !"
                ScriptLanguageMix.FR_TOUCHE_DZ -> "Et aujourd'hui, profitez d'un privilège exclusif : $cleanPromo."
            }
        } else {
            ""
        }

        val delivery = if (includeDelivery) {
            when (languageMix) {
                ScriptLanguageMix.DARIDJA_NATUREL -> "التوصيل سريع ومضمون لـ 58 ولاية، والخلاص عند الاستلام."
                ScriptLanguageMix.MIX_FR_DZ -> "La livraison dispo لـ 58 wilaya، و paiement à la livraison."
                ScriptLanguageMix.FR_TOUCHE_DZ -> "Livraison rapide vers les 58 wilayas, partout en Algérie."
            }
        } else {
            ""
        }

        val closing = pickClosing(style, languageMix, variationIndex)

        return listOf(hook, body, promo, delivery, closing)
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }

    private fun defaultProductName(category: ScriptCategory): String = when (category) {
        ScriptCategory.SERUM -> "Sérum Éclat Or BEAUTIZY"
        ScriptCategory.CREME -> "Crème Velours BEAUTIZY"
        ScriptCategory.PARFUM -> "Élixir Ambre & Jasmin BEAUTIZY"
        ScriptCategory.MAQUILLAGE -> "Rouge Satin BEAUTIZY"
        ScriptCategory.COFFRET -> "Coffret Signature BEAUTIZY"
    }

    private fun pickHook(
        category: ScriptCategory,
        style: VoiceStyle,
        mix: ScriptLanguageMix,
        idx: Int
    ): String {
        val hooks = when (mix) {
            ScriptLanguageMix.DARIDJA_NATUREL -> when (style) {
                VoiceStyle.ELEGANTE -> listOf(
                    "بعض اللحظات... تكفي باش يبان إشراقك الحقيقي.",
                    "الجمال ماشي صواب، الجمال هو عناية هادئة وراقية.",
                    "لأنك تستاهلي الأرقى... BEAUTIZY تقدم لك سرّ الإشراق."
                )
                VoiceStyle.CHALEUREUSE -> listOf(
                    "سلام حبيبتي، قولي لي... شحال ما دللتي روحك؟",
                    "بنت بلادي، جبتلك اليوم حاجة هايلة بزاف!",
                    "مرحبا بيك، راني جبتلك السرّ اللي يفرّح بشرتك."
                )
                VoiceStyle.DYNAMIQUE -> listOf(
                    "حبسي السكرول! شوفي الجديد اللي راهو يدير حالة!",
                    "راكي تحوسي على نتيجة تبان بالخف؟ أسمعي مليح!",
                    "درك ولات متوفرة! العرض اللي قاع راكم تسناو فيه!"
                )
                VoiceStyle.HOMME_PRO -> listOf(
                    "الثقة تبدا من اختيار عناية موثوقة وفعّالة.",
                    "مع BEAUTIZY، الجودة والشفافية هما الأساس.",
                    "في كل تفاصيل الروتين... كاين معيار واحد: الإتقان."
                )
            }
            ScriptLanguageMix.MIX_FR_DZ -> when (style) {
                VoiceStyle.ELEGANTE -> listOf(
                    "L'élégance الحقيقية... تبدا بـ un rituel raffiné.",
                    "Pour un éclat naturel و راقي، découvrez la signature BEAUTIZY.",
                    "كل تفصيل محسوب... باش بشرتك تلمع بكل confiance."
                )
                VoiceStyle.CHALEUREUSE -> listOf(
                    "Coucou حبيبتي، aujourd'hui جبتلك mon coup de cœur.",
                    "بنت بلادي، إذا تحبي le soin naturel، هذا lik.",
                    "Salut les filles ! جربت حاجة بزاف douce w efficace."
                )
                VoiceStyle.DYNAMIQUE -> listOf(
                    "Stop ! شوفي هاد le lancement من عند BEAUTIZY !",
                    "جاهزة للـ glow up ؟ هاد البرودوي راهو يدير buzz !",
                    "C'est le moment ! لا تفوّتي هاد l'édition spéciale !"
                )
                VoiceStyle.HOMME_PRO -> listOf(
                    "La qualité authentique، مع service fiable في كل الجزائر.",
                    "Chez BEAUTIZY، كل منتج choisi بـ rigueur w sécurité.",
                    "Pour un cadeau d'exception، اختار la valeur sûre."
                )
            }
            ScriptLanguageMix.FR_TOUCHE_DZ -> when (style) {
                VoiceStyle.ELEGANTE -> listOf(
                    "Une signature lumineuse, pensée pour la femme algérienne... يعطيك الصحة.",
                    "Quand la haute beauté rencontre la douceur d'ici."
                )
                VoiceStyle.CHALEUREUSE -> listOf(
                    "Parce que votre beauté mérite un geste tendre, كل يوم.",
                    "Un secret simple, chaleureux et naturel... على خاطر تستاهلي."
                )
                VoiceStyle.DYNAMIQUE -> listOf(
                    "Nouveau drop BEAUTIZY ! جاهزة باش تتألقي ؟",
                    "Éclat immédiat, texture légère... هايلة بزاف !"
                )
                VoiceStyle.HOMME_PRO -> listOf(
                    "BEAUTIZY s'engage pour l'authenticité et votre sérénité.",
                    "Des formules certifiées, un service soigné partout en Algérie."
                )
            }
        }
        val offset = category.ordinal + idx
        return hooks[offset % hooks.size]
    }

    private fun pickBody(
        category: ScriptCategory,
        product: String,
        mix: ScriptLanguageMix,
        idx: Int
    ): String {
        return when (mix) {
            ScriptLanguageMix.DARIDJA_NATUREL -> when (category) {
                ScriptCategory.SERUM -> "$product يرطّب البشرة بعمق، ينقّيها، ويعطيها لمعة طبيعية من أول أسبوع."
                ScriptCategory.CREME -> "مع $product، ترطيب يدوم طول النهار بملمس خفيف وناعم ما يخلّيش أثر."
                ScriptCategory.PARFUM -> "جرّبي $product، نفحة راقية وثابتة تخلي حضورك مميز في كل مكان."
                ScriptCategory.MAQUILLAGE -> "$product يعطيك لون غني وثبات عالي بلا ما ينشّف، مناسب لكل إطلالة."
                ScriptCategory.COFFRET -> "$product فيه كل اللي تحتاجيه لروتين كامل أو هدية فخمة تفرحي بيها عزيزة عليك."
            }
            ScriptLanguageMix.MIX_FR_DZ -> when (category) {
                ScriptCategory.SERUM -> "$product يعطي hydration intense w un teint lumineux بلا ما يثقّل البشرة."
                ScriptCategory.CREME -> "La texture veloutée تاع $product ترطّب طول اليوم مع finition mate و ناعمة."
                ScriptCategory.PARFUM -> "$product، une fragrance raffinée و ثابتة، تليق بكل occasions."
                ScriptCategory.MAQUILLAGE -> "Avec $product، un fini chic w tenue longue durée من الصباح لليل."
                ScriptCategory.COFFRET -> "$product يجمع essentials تاعك dans un écrin doré... هدية راقية بزاف."
            }
            ScriptLanguageMix.FR_TOUCHE_DZ -> when (category) {
                ScriptCategory.SERUM -> "Découvrez $product : un éclat visible et une peau souple, بزاف douce."
                ScriptCategory.CREME -> "$product hydrate en profondeur avec une texture légère et aérienne."
                ScriptCategory.PARFUM -> "$product signe votre présence avec un sillage ambré, élégant et mémorable."
                ScriptCategory.MAQUILLAGE -> "$product sublime vos traits avec une tenue irréprochable, من أول لحظة."
                ScriptCategory.COFFRET -> "Offrez $product : l'alliance du raffinement et de la tendresse dans un coffret doré."
            }
        }
    }

    private fun pickClosing(
        style: VoiceStyle,
        mix: ScriptLanguageMix,
        idx: Int
    ): String {
        val list = when (mix) {
            ScriptLanguageMix.DARIDJA_NATUREL -> when (style) {
                VoiceStyle.DYNAMIQUE -> listOf(
                    "كوموندي درك قبل ما يخلاص الستوك! BEAUTIZY... إشراقك يستاهل.",
                    "ابعثينا ميساج توا وأحجزي نسختك! BEAUTIZY."
                )
                else -> listOf(
                    "BEAUTIZY... لأن جمالك يستحق اللمسة الذهبية.",
                    "اكتشفي المزيد واطلبي بكل سهولة مع BEAUTIZY."
                )
            }
            ScriptLanguageMix.MIX_FR_DZ -> listOf(
                "Commandez dès maintenant... BEAUTIZY، l'or de votre beauté.",
                "ابعثينا ميساج في Privé و profitez ! BEAUTIZY."
            )
            ScriptLanguageMix.FR_TOUCHE_DZ -> listOf(
                "BEAUTIZY. L'élégance dorée, pensée pour vous.",
                "Commandez votre moment d'éclat dès aujourd'hui avec BEAUTIZY."
            )
        }
        return list[idx % list.size]
    }
}
