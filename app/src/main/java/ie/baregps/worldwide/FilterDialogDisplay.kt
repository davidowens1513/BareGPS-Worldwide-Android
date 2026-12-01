package ie.baregps.worldwide

object FilterDialogDisplay {
    fun countText(schema: FilterSchema, visibleHillCount: Int): String =
        "Your filter choices are remembered. Turn on one or more ${if (schema == FilterSchema.Height) "height bands" else "classifications"} to filter the map.\nHills currently visible on map: $visibleHillCount"

    fun shareText(visibleHillCount: Int): String =
        "Currently selected: $visibleHillCount hills. Share the current filtered list as PDF or CSV."
}
