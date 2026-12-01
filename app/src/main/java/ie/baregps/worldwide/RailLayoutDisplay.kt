package ie.baregps.worldwide

object RailLayoutDisplay {
    private val iOSGapsTopToBottom = listOf(10, 10, 24, 10, 24, 10, 10)

    fun bottomMarginsDp(count: Int, buttonDp: Int = 44, recenterBottomDp: Int = 44): List<Int> {
        val itemCount = count.coerceAtLeast(1)
        val margins = MutableList(itemCount) { recenterBottomDp }
        for (index in itemCount - 2 downTo 0) {
            val gap = iOSGapsTopToBottom.getOrElse(index) { 10 }
            margins[index] = margins[index + 1] + buttonDp + gap
        }
        return margins
    }
}
