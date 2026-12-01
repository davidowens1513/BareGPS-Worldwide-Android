package ie.baregps.worldwide

import java.util.Locale

object MapPointDisplay {
    fun referenceText(
        latitude: Double,
        longitude: Double,
        gridReferenceForCoordinate: (Double, Double) -> String?,
        locale: Locale = Locale.getDefault(),
    ): String =
        gridReferenceForCoordinate(latitude, longitude)
            ?: "%.5f, %.5f".format(locale, latitude, longitude)

    fun goToSubtitle(referenceText: String): String =
        "Grid Ref: $referenceText"
}
