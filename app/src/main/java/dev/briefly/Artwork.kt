package dev.briefly

private val plates = intArrayOf(
    R.drawable.press0,
    R.drawable.press1,
    R.drawable.press2,
    R.drawable.press3,
    R.drawable.press4,
    R.drawable.press5,
    R.drawable.press6,
    R.drawable.press7,
    R.drawable.press8,
    R.drawable.press9,
    R.drawable.press10,
    R.drawable.press11,
    R.drawable.press12,
    R.drawable.press13,
    R.drawable.press14,
    R.drawable.press15,
    R.drawable.press16,
    R.drawable.press17,
    R.drawable.press18,
    R.drawable.press19,
    R.drawable.press20,
    R.drawable.press21,
    R.drawable.press22,
    R.drawable.press23,
    R.drawable.press24,
    R.drawable.press25,
    R.drawable.press26,
    R.drawable.press27,
    R.drawable.press28,
    R.drawable.press29,
    R.drawable.press30,
)

private val editions = mapOf(18L to 0, 17L to 1, 16L to 2, 19L to 16)
private val topics = listOf(
    "ferry", "park", "swifts", "sails", "bakery", "traffic", "courts", "reeds",
    "printmakers", "cycle", "library", "clock", "moths", "supper", "garden", "tram",
    "footbridge", "rain", "choirs", "platforms", "market", "museum", "meadow", "telescope",
    "satellite", "running", "windmill", "skyline", "boat", "microscope", "sunflower"
)
private val categories = mapOf(
    "transit" to listOf(0, 9, 15, 19, 28),
    "nature" to listOf(2, 7, 12, 22, 30),
    "water" to listOf(7, 17, 28),
    "city" to listOf(1, 11, 16, 27),
    "design" to listOf(3, 8, 14),
    "food" to listOf(4, 13, 20),
    "science" to listOf(23, 24, 29),
    "culture" to listOf(8, 18, 21),
    "sport" to listOf(6, 25),
    "books" to listOf(10, 8)
)

// The wire is immutable. Keep plate IDs stable across app updates.
fun artwork(story: Story): Int {
    editions[story.id]?.let { return plates[it] }
    val words = story.title.lowercase().split(Regex("[^a-z]+")).toSet()
    val match = topics.indexOfFirst { it in words }
    if (match >= 0) return plates[match]
    val pool = categories[story.section.lowercase()] ?: listOf(27, 26, 22)
    return plates[pool[(story.id % pool.size).toInt()]]
}
