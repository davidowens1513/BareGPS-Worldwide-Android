package ie.baregps.worldwide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BatteryOptimizationWarningPolicyTest {
    @Test
    fun `shows once when app is battery optimized`() {
        assertTrue(
            BatteryOptimizationWarningPolicy.shouldShow(
                warningWasShown = false,
                ignoresBatteryOptimizations = false,
            )
        )
    }

    @Test
    fun `does not show after warning has been seen`() {
        assertFalse(
            BatteryOptimizationWarningPolicy.shouldShow(
                warningWasShown = true,
                ignoresBatteryOptimizations = false,
            )
        )
    }

    @Test
    fun `does not show when app already ignores battery optimizations`() {
        assertFalse(
            BatteryOptimizationWarningPolicy.shouldShow(
                warningWasShown = false,
                ignoresBatteryOptimizations = true,
            )
        )
    }
}
