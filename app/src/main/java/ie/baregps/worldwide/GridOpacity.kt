package ie.baregps.worldwide

enum class GridOpacity(
    val raw: String,
    val title: String,
    val backgroundAlpha: Int,
) {
    Transparent("transparent", "Transparent", 0),
    SemiTransparent("semi-transparent", "Semi-transparent", 130),
    Opaque("opaque", "Opaque", 255);

    companion object {
        fun fromRaw(raw: String?): GridOpacity =
            entries.firstOrNull { it.raw == raw } ?: SemiTransparent
    }
}
