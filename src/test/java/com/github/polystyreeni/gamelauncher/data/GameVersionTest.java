package com.github.polystyreeni.gamelauncher.data;

import org.junit.jupiter.api.Test;

import java.util.List;

import org.junit.jupiter.api.Assertions;

public class GameVersionTest {
    @Test
    public void testVersionParse() {
        final List<StringAndVersion> versions = List.of(
            new StringAndVersion("0.0.0", GameVersion.UNINITIALIZED_VERSION),
            new StringAndVersion("1.0.0", new GameVersion(1, 0, 0, false, 0)),
            new StringAndVersion("1.0.0.E", new GameVersion(1, 0, 0, true, 0)),
            new StringAndVersion("1.0.0.S", new GameVersion(1, 0, 0, false, 0)),
            new StringAndVersion("1.0.0.E.2", new GameVersion(1, 0, 0, true, 2)),
            new StringAndVersion("1.0.0.1", new GameVersion(1, 0, 0, false, 1))
        );

        try {
            for (StringAndVersion sav : versions) {
                Assertions.assertEquals(sav.version, GameVersion.parse(sav.versionStr));
            }
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
    }

    private static class StringAndVersion {
        private final String versionStr;
        private final GameVersion version;

        public StringAndVersion(String versionStr, GameVersion version) {
            this.versionStr = versionStr;
            this.version = version;
        }
    }
}