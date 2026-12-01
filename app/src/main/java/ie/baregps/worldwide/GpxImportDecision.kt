package ie.baregps.worldwide

sealed class GpxImportDecision {
    data object ShowImport : GpxImportDecision()
    data class EmptyImportDialog(val title: String, val message: String) : GpxImportDecision()
}

object GpxImportDecisions {
    fun forImportedGpx(imported: GpxImport): GpxImportDecision =
        if (imported.waypoints.isEmpty() && imported.trackSegments.isEmpty()) {
            GpxImportDecision.EmptyImportDialog(
                title = "No Usable GPX Data Found",
                message = if (imported.encounteredContent) {
                    "The selected file contained GPX data, but none of it could be imported."
                } else {
                    "The selected file did not contain any GPX waypoints, routes, or tracks."
                },
            )
        } else {
            GpxImportDecision.ShowImport
        }
}
