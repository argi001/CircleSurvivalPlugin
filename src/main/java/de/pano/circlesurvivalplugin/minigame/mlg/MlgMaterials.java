package de.pano.circlesurvivalplugin.minigame.mlg;

import org.bukkit.Material;

import java.util.Arrays;


public enum MlgMaterials {
    BED(Material.WHITE_BED),
    WATER(Material.WATER_BUCKET),
    WIND(Material.WIND_CHARGE),
    BOAT(Material.BIRCH_BOAT),
    SLIME(Material.SLIME_BLOCK),
    COBWEB(Material.COBWEB),
    SCAFFOLDING(Material.SCAFFOLDING);

    private Material item;

    MlgMaterials(Material item) {
        this.item = item;
    }

    public static MlgMaterials byName(String name) {
        return Arrays.stream(
                MlgMaterials.values())
                .filter(mlgMaterials -> mlgMaterials.name().equalsIgnoreCase(name))
                .findFirst().orElse(WATER);
    }

    public Material getItem() {
        return item;
    }
}
