package ie.baregps.ireland

object HillClassificationOrdering {
    fun orderedCodes(codes: Set<String>, preferredOrder: List<String>): List<String> {
        return preferredOrder.filter { it in codes } + codes.filterNot { it in preferredOrder }.sorted()
    }
}
