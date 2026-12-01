package ie.baregps.worldwide

object NearestHundredDisplay {
    fun statusText(configuration: NearestHundredConfiguration?): String =
        if (configuration == null) {
            "Nearest 100 not active"
        } else {
            "Nearest 100 Active via ${configuration.sourceTitle} at ${configuration.gridReference}"
        }
}
