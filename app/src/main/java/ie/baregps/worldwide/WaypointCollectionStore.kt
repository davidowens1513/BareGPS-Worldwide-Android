package ie.baregps.worldwide

class WaypointCollectionStore(private val preferences: AppPreferences) {
    fun collections(): List<WaypointCollection> = preferences.loadWaypointCollections()

    fun visibleWaypoints(): List<SavedWaypoint> {
        val collections = collections()
        return if (preferences.loadShowsAllWaypointCollections()) collections.flatMap { it.waypoints }
        else collections.filter { it.id == preferences.loadSelectedWaypointCollectionId() }.flatMap { it.waypoints }
    }

    fun collectionForWaypoint(id: String): WaypointCollection? = collections().firstOrNull { collection -> collection.waypoints.any { it.id == id } }

    fun add(collection: WaypointCollection) = save(collections() + collection)
    fun rename(id: String, name: String) = save(collections().map { if (it.id == id) it.copy(name = name) else it })
    fun delete(id: String) {
        save(collections().filter { it.id != id })
        if (preferences.loadSelectedWaypointCollectionId() == id) showAll()
    }
    fun updateWaypoint(collectionId: String, waypoint: SavedWaypoint?) {
        save(collections().map { collection ->
            if (collection.id != collectionId) collection
            else collection.copy(waypoints = if (waypoint == null) collection.waypoints else collection.waypoints.map { if (it.id == waypoint.id) waypoint else it })
        })
    }
    fun deleteWaypoint(collectionId: String, waypointId: String) = save(collections().map { collection ->
        if (collection.id == collectionId) collection.copy(waypoints = collection.waypoints.filter { it.id != waypointId }) else collection
    })
    fun showAll() {
        preferences.saveShowsAllWaypointCollections(true)
        preferences.saveSelectedWaypointCollectionId(null)
    }
    fun showOnly(id: String) {
        preferences.saveShowsAllWaypointCollections(false)
        preferences.saveSelectedWaypointCollectionId(id)
    }
    fun showsAll(): Boolean = preferences.loadShowsAllWaypointCollections()
    private fun save(collections: List<WaypointCollection>) = preferences.saveWaypointCollections(collections)
}
