package de.pdzierzon.reissbrett.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ClientConfigTest {
    /** NeoForge generates the settings screen and would show the raw keys. */
    @ParameterizedTest
    @ValueSource(strings = {"de_de", "en_us"})
    void everySettingIsTranslated(String language) throws IOException {
        List<String> keys = new ArrayList<>(List.of(
                "title", "section.reissbrett.client.toml", "section.reissbrett.client.toml.title"));
        collectKeys(ClientConfig.SPEC.getSpec(), keys);

        JsonObject translations = readTranslations(language);
        assertEquals(
                List.of(),
                keys.stream().filter(key -> !translations.has("reissbrett.configuration." + key)).toList());
    }

    private static void collectKeys(UnmodifiableConfig section, List<String> keys) {
        section.valueMap().forEach((key, value) -> {
            keys.add(key);
            keys.add(key + ".tooltip");
            if (value instanceof UnmodifiableConfig subsection) {
                keys.add(key + ".button");
                collectKeys(subsection, keys);
            }
        });
    }

    private static JsonObject readTranslations(String language) throws IOException {
        String path = "/assets/reissbrett/lang/" + language + ".json";
        try (Reader reader =
                new InputStreamReader(ClientConfigTest.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
