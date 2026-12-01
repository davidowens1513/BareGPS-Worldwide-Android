package ie.baregps.worldwide

class LoggedPeakState {
    private val mutableIds = mutableSetOf<String>()

    val ids: Set<String>
        get() = mutableIds

    fun load(preferences: AppPreferences) {
        replaceWith(preferences.loadLoggedPeakIds())
    }

    fun replaceWith(ids: Set<String>) {
        mutableIds.replaceWith(ids)
    }

    fun toggle(id: String, preferences: AppPreferences) {
        if (id in mutableIds) {
            mutableIds.remove(id)
        } else {
            mutableIds.add(id)
        }
        preferences.saveLoggedPeakIds(mutableIds.toSet())
    }

    fun isLogged(id: String): Boolean =
        id in mutableIds

    fun loggedCount(ids: Iterable<String>): Int =
        ids.count(::isLogged)

    private fun <T> MutableSet<T>.replaceWith(values: Set<T>) {
        clear()
        addAll(values)
    }
}
