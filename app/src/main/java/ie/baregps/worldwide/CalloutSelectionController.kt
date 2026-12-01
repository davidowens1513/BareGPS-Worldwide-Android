package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace

class CalloutSelectionController {
    var selectedPeakId: String? = null
        private set

    var selectedStartPlaceKey: String? = null
        private set

    fun selectPeak(peak: Peak) {
        selectedPeakId = peak.mvIndex
        selectedStartPlaceKey = null
    }

    fun selectPeak(peak: Peak, onChanged: () -> Unit) {
        selectPeak(peak)
        onChanged()
    }

    fun selectStart(start: StartPlace, selectionKey: (StartPlace) -> String) {
        selectedPeakId = null
        selectedStartPlaceKey = selectionKey(start)
    }

    fun selectStart(start: StartPlace, selectionKey: (StartPlace) -> String, onChanged: () -> Unit) {
        selectStart(start, selectionKey)
        onChanged()
    }

    fun clear(): Boolean {
        if (selectedPeakId == null && selectedStartPlaceKey == null) return false
        selectedPeakId = null
        selectedStartPlaceKey = null
        return true
    }

    fun clear(onChanged: () -> Unit) {
        if (clear()) onChanged()
    }
}
