package ie.baregps.worldwide

class GoToSessionState {
    var target: GoToTarget? = null
        private set

    val isActive: Boolean
        get() = target != null

    fun start(target: GoToTarget) {
        this.target = target
    }

    fun clear() {
        target = null
    }
}
