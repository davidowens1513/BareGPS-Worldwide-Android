package ie.baregps.ireland

import ie.baregps.ireland.data.StartPlaceProvider

object StartPlaceProviderCodec {
    fun rawValue(provider: StartPlaceProvider): String = when (provider) {
        StartPlaceProvider.MountainViews -> "mountainViews"
        StartPlaceProvider.SportIreland -> "sportIreland"
        StartPlaceProvider.Coillte -> "coillte"
        StartPlaceProvider.Outscape -> "outscape"
        StartPlaceProvider.Unknown -> "unknown"
    }
}
