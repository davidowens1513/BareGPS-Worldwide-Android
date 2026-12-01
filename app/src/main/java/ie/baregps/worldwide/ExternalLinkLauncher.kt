package ie.baregps.worldwide

import android.content.Context
import android.content.Intent
import android.net.Uri
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace

class ExternalLinkLauncher(
    private val context: Context,
) {
    fun openMountainViewsSummit(peak: Peak) {
        MapExternalLinks.mountainViewsSummitUrl(peak)?.let(::openUri)
    }

    fun openMountainViewsStart(start: StartPlace) {
        MapExternalLinks.mountainViewsStartUrl(start)?.let(::openUri)
    }

    fun openGoogleMapsDirections(start: StartPlace) {
        openUri(MapExternalLinks.googleMapsDirectionsUrl(start))
    }

    fun openUri(uri: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
    }
}
