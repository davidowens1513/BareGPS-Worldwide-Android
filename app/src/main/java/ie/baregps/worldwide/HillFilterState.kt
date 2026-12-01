package ie.baregps.worldwide

class HillFilterState {
    var selectedSchema: FilterSchema = FilterSchema.Classification
        private set

    private val mutableSelectedClassificationCodes: MutableSet<String> = mutableSetOf()
    private val mutableSelectedHeightBandIds: MutableSet<String> = mutableSetOf()

    val selectedClassificationCodes: Set<String>
        get() = mutableSelectedClassificationCodes

    val selectedHeightBandIds: Set<String>
        get() = mutableSelectedHeightBandIds

    val hasActiveFilter: Boolean
        get() = when (selectedSchema) {
            FilterSchema.Classification -> mutableSelectedClassificationCodes.isNotEmpty()
            FilterSchema.Height -> mutableSelectedHeightBandIds.isNotEmpty()
        }

    fun load(preferences: AppPreferences) {
        selectedSchema = preferences.loadSelectedFilterSchema()
        mutableSelectedClassificationCodes.replaceWith(preferences.loadSelectedClassificationCodes())
        mutableSelectedHeightBandIds.replaceWith(preferences.loadSelectedHeightBandIds())
    }

    fun selectSchema(schema: FilterSchema) {
        selectedSchema = schema
    }

    fun toggleClassification(code: String) {
        if (code in mutableSelectedClassificationCodes) {
            mutableSelectedClassificationCodes.remove(code)
        } else {
            mutableSelectedClassificationCodes.add(code)
            mutableSelectedHeightBandIds.clear()
        }
        selectedSchema = FilterSchema.Classification
    }

    fun toggleHeightBand(id: String) {
        if (id in mutableSelectedHeightBandIds) {
            mutableSelectedHeightBandIds.remove(id)
        } else {
            mutableSelectedHeightBandIds.add(id)
            mutableSelectedClassificationCodes.clear()
        }
        selectedSchema = FilterSchema.Height
    }

    fun removeClassification(code: String) {
        mutableSelectedClassificationCodes.remove(code)
    }

    fun save(preferences: AppPreferences) {
        preferences.saveFilterSelections(
            selectedSchema,
            mutableSelectedClassificationCodes.toSet(),
            mutableSelectedHeightBandIds.toSet(),
        )
    }

    private fun <T> MutableSet<T>.replaceWith(values: Set<T>) {
        clear()
        addAll(values)
    }
}
