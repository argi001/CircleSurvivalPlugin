package de.pano.circlesurvivalplugin.minigame.monster;

import java.util.Arrays;

public enum MonsterWaveEnum {
    EASY(1, "Easy"),
    MEDIUM(2, "Medium"),
    HARD(3, "Hard"),
    DEFAULT(0, "");

    private final int id;
    private final String name;

    MonsterWaveEnum(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public static MonsterWaveEnum byId(int id) {
        return Arrays.stream(
                        MonsterWaveEnum
                                .values())
                .filter(monsterWaveEnum -> monsterWaveEnum.id == id)
                .findFirst()
                .orElse(DEFAULT);
    }
}
