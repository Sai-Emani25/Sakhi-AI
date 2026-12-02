package com.example.data.model

enum class TrafficLightZone {
    GREEN,
    YELLOW,
    RED
}

data class TrafficLightAssessment(
    val zone: TrafficLightZone,
    val title: String,
    val summary: String,
    val dietAndCareTips: List<String>,
    val shouldRecommendCheckup: Boolean
)

data class AiPatternInsight(
    val gentleSummary: String,
    val foodSuggestion: String,
    val nextStep: String
)

data class FirstPeriodCard(
    val id: Int,
    val title: String,
    val badge: String,
    val storyText: String,
    val audioScript: String
)

data class ShgCatalogItem(
    val id: String,
    val name: String,
    val description: String,
    val disguisedLabel: String,
    val shgSource: String,
    val subsidyNote: String
)

object SakhiStaticContent {
    val firstPeriodCards: List<FirstPeriodCard> = listOf(
        FirstPeriodCard(
            id = 1,
            title = "Why Periods Happen",
            badge = "Normal & Healthy",
            storyText = "Chhoti, getting your period around age 11 to 15 means your body is growing strong and healthy. Nothing is broken, and it is never shameful.",
            audioScript = "Chhoti, getting your period around age 11 to 15 means your body is growing strong and healthy. Nothing is broken, and it is never shameful. Every woman experiences this natural cycle."
        ),
        FirstPeriodCard(
            id = 2,
            title = "Clean & Safe Hygiene",
            badge = "Every 4–6 Hours",
            storyText = "Change your clean cotton cloth or pad every 4 to 6 hours. Wash with clean water and mild soap, and dry reusable cloth in direct sunlight.",
            audioScript = "Change your clean cotton cloth or pad every 4 to 6 hours. Wash with clean water and dry reusable cotton cloth directly in bright sunlight to keep germs away."
        ),
        FirstPeriodCard(
            id = 3,
            title = "Easing Belly Cramps",
            badge = "Warm Care",
            storyText = "Place a warm water bottle or warm seed pack on your lower belly, sip warm jeera or ginger water, and rest gently when cramps feel heavy.",
            audioScript = "If your lower belly hurts, place a warm cloth or seed heat pack on your tummy, sip warm ginger or jeera water, and take gentle rest."
        ),
        FirstPeriodCard(
            id = 4,
            title = "Strength Foods",
            badge = "Iron & Energy",
            storyText = "Eat a small piece of jaggery (gur) with roasted chana, ragi roti, drumstick leaves (moringa), and spinach so you do not feel dizzy or tired.",
            audioScript = "During your period, eat jaggery with roasted chana, ragi, spinach, and moringa leaves to keep your blood strong and prevent tiredness."
        )
    )

    val shgCatalog: List<ShgCatalogItem> = listOf(
        ShgCatalogItem(
            id = "bio_pads",
            name = "Biodegradable Cotton Pads (Pack of 16)",
            description = "Soft, rash-free banana-fiber & cotton pads made by Mahila Mandal SHG.",
            disguisedLabel = "Plain Box: Craft & Paper Supplies",
            shgSource = "Nari Shakti SHG Unit",
            subsidyNote = "Subsidized Community Rate"
        ),
        ShgCatalogItem(
            id = "cloth_pads",
            name = "Reusable Soft Cloth Pads (Set of 4)",
            description = "Washable, breathable double-layer cotton pads that last 18+ months.",
            disguisedLabel = "Plain Box: Cotton Handkerchief Pack",
            shgSource = "Gramin Mahila Weaver Group",
            subsidyNote = "Eco-Friendly & Long-Lasting"
        ),
        ShgCatalogItem(
            id = "heat_pack",
            name = "Warm Seed & Herb Heat Pack",
            description = "Reusable flaxseed & ajwain pouch to soothe period cramps naturally.",
            disguisedLabel = "Plain Box: Kitchen Spice & Grain Pouch",
            shgSource = "Seva Didi Collective",
            subsidyNote = "Warm Compress Care"
        ),
        ShgCatalogItem(
            id = "iron_kit",
            name = "Iron & Herbal Wellness Kit",
            description = "Ragi-jaggery laddoo mix, moringa powder sachets, and hygiene wash guide.",
            disguisedLabel = "Plain Box: Household Nutrition Pack",
            shgSource = "Poshan Sakhi SHG",
            subsidyNote = "Supports Energy & Hemoglobin"
        )
    )
}
