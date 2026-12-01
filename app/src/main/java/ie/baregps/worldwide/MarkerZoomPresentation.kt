package ie.baregps.worldwide

/** Mirrors the iOS MapAnnotationImages.ZoomPresentation thresholds and dot diameters. */
enum class MarkerZoomPresentation(val dotDiameterDp: Int?) {
    Full(null), MediumDot(12), SmallDot(9), TinyDot(6);
    companion object {
        fun at(zoom: Double): MarkerZoomPresentation = when {
            zoom >= 11.0 -> Full
            zoom >= 9.0 -> MediumDot
            zoom >= 7.0 -> SmallDot
            else -> TinyDot
        }
    }
}
