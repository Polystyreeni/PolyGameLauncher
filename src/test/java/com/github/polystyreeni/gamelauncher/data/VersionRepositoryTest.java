package com.github.polystyreeni.gamelauncher.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

public class VersionRepositoryTest {

    private static final GameVersion VERSION_NORMAL = new GameVersion(1, 0, 0, false, 0);
    private static final GameVersion VERSION_PATCH = new GameVersion(1, 0, 0, false, 1);
    private static final GameVersion VERSION_EXP = new GameVersion(1, 0, 0, true, 0);
    private static final GameVersion VERSION_NEW = new GameVersion(1, 0, 1, false, 0);
    private static final GameVersion VERSION_2 = new GameVersion(2, 0, 0, false, 0);

    private VersionRepository versionRepository;

    @Test
    public void testFindSorted() {
        initVersionRepository();
        addGameVersion(VERSION_NORMAL);
        addGameVersion(VERSION_NEW);
        addGameVersion(VERSION_EXP);
        addGameVersion(VERSION_2);

        final List<GameVersion> sorted = this.versionRepository.findSorted();
        System.out.println(sorted);
        assertEquals(4, sorted.size());
        assertEquals(VERSION_EXP, sorted.getFirst());
        assertEquals(VERSION_NEW, sorted.get(sorted.size() - 2));
        assertEquals(VERSION_2, sorted.getLast());
    }

    private void initVersionRepository() {
        new LauncherSettings.Builder();
        this.versionRepository = new VersionRepository(LauncherSettings.Builder.defaults().build());
    }

    private void addGameVersion(GameVersion version) {
        this.versionRepository.add(version, "");
    }
}
