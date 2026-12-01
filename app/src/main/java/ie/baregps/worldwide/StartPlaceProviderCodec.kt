package ie.baregps.worldwide

import ie.baregps.worldwide.data.StartPlaceProvider

object StartPlaceProviderCodec {
    fun rawValue(provider: StartPlaceProvider): String = when (provider) {
        StartPlaceProvider.MountainViews -> "mountainViews"
        StartPlaceProvider.SportIreland -> "sportIreland"
        StartPlaceProvider.Coillte -> "coillte"
        StartPlaceProvider.Outscape -> "outscape"
        StartPlaceProvider.Unknown -> "unknown"
    }
}
