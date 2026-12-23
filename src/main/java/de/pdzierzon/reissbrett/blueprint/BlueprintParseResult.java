package de.pdzierzon.reissbrett.blueprint;

import java.util.List;

/** Result of {@link BlueprintParser#parse}. All messages name the blueprint id, the field and the reason. */
public sealed interface BlueprintParseResult {
    /** The blueprint is usable. The warnings point out likely mistakes. */
    record Success(Blueprint blueprint, List<String> warnings) implements BlueprintParseResult {
        public Success {
            warnings = List.copyOf(warnings);
        }
    }

    /** The blueprint was rejected. Contains the first error found. */
    record Failure(String error) implements BlueprintParseResult {
    }
}
