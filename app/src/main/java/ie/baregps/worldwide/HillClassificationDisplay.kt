package ie.baregps.worldwide

object HillClassificationDisplay {
    private val cardLabelByCode = linkedMapOf(
        "A" to "Ard",
        "AB" to "Ard Beg",
        "VL" to "VL",
        "HH" to "HH",
        "4" to "Carn",
        "BIN" to "Bin",
        "L100" to "L100",
        "RHP" to "RHP",
        "COH" to "CHP",
        "OTHER" to "Other",
    )

    fun expandedText(codes: Iterable<String>, titleForCode: (String) -> String = AppFormatters::classificationTitle): String? {
        val names = codes.map(titleForCode).distinct()
        return names.takeIf { it.isNotEmpty() }?.joinToString(", ")
    }

    fun cardText(codes: Iterable<String>): String? {
        val codeSet = codes.toSet()
        val labels = cardLabelByCode
            .filterKeys { it in codeSet }
            .values
            .distinct()
        return labels.takeIf { it.isNotEmpty() }?.joinToString(", ")
    }
}
