package com.github.polystyreeni.gamelauncher.data;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class GameVersionTest {
    @Test
    public void testVersionParse() {
        final String noVersion = "0.0.0";

        try {
            final GameVersion parsed = GameVersion.parse(noVersion);
            Assertions.assertEquals(GameVersion.UNINITIALIZED_VERSION, parsed);
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
    }    
}