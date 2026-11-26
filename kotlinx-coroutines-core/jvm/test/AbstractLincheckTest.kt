package kotlinx.coroutines

import kotlinx.coroutines.testing.*
import org.jetbrains.lincheck.*
import org.jetbrains.lincheck.LincheckSettings.*
import org.jetbrains.lincheck.LincheckSettings.TestingStrategy.*
import org.junit.*

abstract class AbstractLincheckTest {
    open fun ScenarioGeneration.customize(isStressTest: Boolean) {}
    open fun ModelChecking.customize(isStressTest: Boolean) {}

    @Test
    fun modelCheckingTest() = Lincheck.runConcurrentTest(LincheckSettings {
        modelChecking { customize(isStressTest) }
        scenarioGeneration { commonConfiguration() }
    }, this::class)

    @Test
    fun stressTest() = Lincheck.runConcurrentTest(LincheckSettings {
        stress()
        scenarioGeneration { commonConfiguration() }
    }, this::class)

    private fun ScenarioGeneration.commonConfiguration() {
        randomScenarios = 20 * stressTestMultiplierSqrt
        invocationsPerScenario = 1_000 * stressTestMultiplierSqrt
        operationsBefore = if (isStressTest) 3 else 1
        // All the bugs we have discovered so far
        // were reproducible on at most 3 threads
        threads = 3
        // 3 operations per thread is sufficient,
        // while increasing this number declines
        // the model checking coverage.
        operationsPerThread = if (isStressTest) 3 else 2
        operationsAfter = if (isStressTest) 3 else 0
        customize(isStressTest)
    }
}
