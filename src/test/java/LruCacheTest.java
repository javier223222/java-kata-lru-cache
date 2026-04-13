import static org.junit.jupiter.api.Assertions.*;

import org.example.LruCache;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Pro, table-driven tests for LruCache using typed steps + parameterized scenarios.
 * - No fragile "Get"/"Put" strings
 * - No Object[][] index juggling
 * - Clear failure messages with step index + operation detail
 */
class LruCacheProTest {

    // Typed operation instead of strings
    enum Op { PUT, GET }

    /**
     * One step in a scenario:
     * - PUT: key + value required, expected must be null
     * - GET: key required, expected required, value must be null
     */
    record Step(Op op, String key, Integer value, Optional<Integer> expected) {
        static Step put(String key, int value) {
            return new Step(Op.PUT, key, value, null);
        }

        static Step get(String key, Optional<Integer> expected) {
            return new Step(Op.GET, key, null, expected);
        }
    }

    /**
     * A full scenario: capacity + steps
     */
    record Scenario(String name, int capacity, List<Step> steps) {}

    // ---- Scenarios (data) ----------------------------------------------------

    static Stream<Scenario> scenarios() {
        return Stream.of(
                new Scenario(
                        "Basic: miss -> put -> hit",
                        2,
                        List.of(
                                Step.get("A", Optional.empty()),
                                Step.put("A", 1),
                                Step.get("A", Optional.of(1))
                        )
                ),
                new Scenario(
                        "Eviction: cap=2, put A,B,C => evict A",
                        2,
                        List.of(
                                Step.put("A", 1),
                                Step.put("B", 2),
                                Step.put("C", 3),
                                Step.get("A", Optional.empty()),
                                Step.get("B", Optional.of(2)),
                                Step.get("C", Optional.of(3))
                        )
                ),
                new Scenario(
                        "Recency via GET: cap=2, put A,B, get A, put C => evict B",
                        2,
                        List.of(
                                Step.put("A", 1),
                                Step.put("B", 2),
                                Step.get("A", Optional.of(1)),
                                Step.put("C", 3),
                                Step.get("B", Optional.empty()),
                                Step.get("A", Optional.of(1)),
                                Step.get("C", Optional.of(3))
                        )
                ),
                new Scenario(
                        "Recency via PUT update: cap=2, put A,B, put A(10), put C => evict B",
                        2,
                        List.of(
                                Step.put("A", 1),
                                Step.put("B", 2),
                                Step.put("A", 10),
                                Step.put("C", 3),
                                Step.get("A", Optional.of(10)),
                                Step.get("B", Optional.empty()),
                                Step.get("C", Optional.of(3))
                        )
                ),
                new Scenario(
                        "Capacity 1: put A then put B => evict A",
                        1,
                        List.of(
                                Step.put("A", 1),
                                Step.get("A", Optional.of(1)),
                                Step.put("B", 2),
                                Step.get("A", Optional.empty()),
                                Step.get("B", Optional.of(2))
                        )
                ),
                new Scenario(
                        "Miss does not change recency: cap=2, put A,B, miss X, put C => evict A",
                        2,
                        List.of(
                                Step.put("A", 1),
                                Step.put("B", 2),
                                Step.get("X", Optional.empty()),
                                Step.put("C", 3),
                                Step.get("A", Optional.empty()),
                                Step.get("B", Optional.of(2)),
                                Step.get("C", Optional.of(3))
                        )
                )
        );
    }



    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void lru_scenarios(Scenario scenario) {
        assertScenario(scenario);
    }

    @Test
    @DisplayName("Constructor: capacity <= 0 throws IllegalArgumentException")
    void constructor_invalidCapacity_throws() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache<String, Integer>(0));
        assertThrows(IllegalArgumentException.class, () -> new LruCache<String, Integer>(-1));
    }



    private static void assertScenario(Scenario scenario) {
        LruCache<String, Integer> cache = new LruCache<>(scenario.capacity());

        List<Step> steps = scenario.steps();
        for (int i = 0; i < steps.size(); i++) {
            Step s = steps.get(i);

            // Defensive validation so bad test data fails loudly (pro practice)
            validateStep(s, i, scenario.name());

            switch (s.op()) {
                case PUT -> cache.put(s.key(), s.value());
                case GET -> {
                    Optional<Integer> actual = cache.get(s.key());
                    assertEquals(
                            s.expected(),
                            actual,
                            failureMsg(scenario.name(), i, s, actual)
                    );
                }
            }
        }
    }

    private static void validateStep(Step s, int index, String scenarioName) {
        if (s.key() == null) {
            fail("Scenario '" + scenarioName + "' step " + index + " has null key");
        }
        if (s.op() == Op.PUT) {
            if (s.value() == null) {
                fail("Scenario '" + scenarioName + "' step " + index + " PUT requires a non-null value");
            }
            if (s.expected() != null) {
                fail("Scenario '" + scenarioName + "' step " + index + " PUT must not define expected");
            }
        } else { // GET
            if (s.expected() == null) {
                fail("Scenario '" + scenarioName + "' step " + index + " GET requires an expected Optional");
            }
            if (s.value() != null) {
                fail("Scenario '" + scenarioName + "' step " + index + " GET must not define value");
            }
        }
    }

    private static String failureMsg(String scenarioName, int index, Step s, Optional<Integer> actual) {
        return "Scenario='" + scenarioName + "', step=" + index +
                ", op=" + s.op() +
                ", key=" + s.key() +
                ", value=" + s.value() +
                ", expected=" + s.expected() +
                ", actual=" + actual;
    }
}