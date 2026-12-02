package com.roadboost.util;

import org.bukkit.Material;

import java.util.EnumSet;
import java.util.Set;

/**
 * Block types treated as vegetation: cleared out of the way when a road or
 * bridge is built, and restored on undo.
 */
public final class Vegetation {

    private static final Set<Material> MATERIALS = EnumSet.noneOf(Material.class);

    static {
        for (Material m : Material.values()) {
            if (!m.isBlock()) continue;
            String n = m.name();
            if (n.endsWith("_LOG") || n.endsWith("_WOOD") || n.endsWith("_LEAVES")
                    || n.endsWith("_SAPLING") || n.endsWith("_BUSH")
                    || n.contains("MUSHROOM") || n.contains("FUNGUS")
                    || n.contains("BAMBOO") || n.contains("CACTUS")
                    || n.contains("CORAL") || n.contains("KELP") || n.contains("SEAGRASS")) {
                MATERIALS.add(m);
            }
        }
        // Looked up by name because some of these only exist in certain
        // Minecraft versions (GRASS was renamed to SHORT_GRASS in 1.20.3).
        for (String name : new String[]{
                "SHORT_GRASS", "GRASS", "TALL_GRASS", "FERN", "LARGE_FERN", "DEAD_BUSH",
                "VINE", "GLOW_LICHEN", "HANGING_ROOTS", "MOSS_BLOCK", "MOSS_CARPET",
                "AZALEA", "FLOWERING_AZALEA", "DANDELION", "POPPY", "ALLIUM",
                "AZURE_BLUET", "RED_TULIP", "ORANGE_TULIP", "WHITE_TULIP", "PINK_TULIP",
                "OXEYE_DAISY", "CORNFLOWER", "LILY_OF_THE_VALLEY", "WITHER_ROSE",
                "SUNFLOWER", "LILAC", "ROSE_BUSH", "PEONY", "SPORE_BLOSSOM",
                "WARPED_ROOTS", "NETHER_SPROUTS", "CRIMSON_ROOTS",
                "SUGAR_CANE", "SWEET_BERRY_BUSH"
        }) {
            try {
                MATERIALS.add(Material.valueOf(name));
            } catch (IllegalArgumentException ignored) {
                // Not present in this server version.
            }
        }
    }

    private Vegetation() {
    }

    public static boolean contains(Material material) {
        return MATERIALS.contains(material);
    }
}
