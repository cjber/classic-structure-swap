package dev.cjber.classicstructures;

import java.util.List;

public final class StructureCatalog {
    public record Entry(String structureId, String startPool, String displayKey) {}

    public static final List<Entry> ENTRIES = List.of(
            new Entry("minecraft:village_plains", "classic_structures:village/plains/town_centers",
                    "structure.classic_structures.village_plains"),
            new Entry("minecraft:village_desert", "classic_structures:village/desert/town_centers",
                    "structure.classic_structures.village_desert"),
            new Entry("minecraft:village_savanna", "classic_structures:village/savanna/town_centers",
                    "structure.classic_structures.village_savanna"),
            new Entry("minecraft:village_snowy", "classic_structures:village/snowy/town_centers",
                    "structure.classic_structures.village_snowy"),
            new Entry("minecraft:village_taiga", "classic_structures:village/taiga/town_centers",
                    "structure.classic_structures.village_taiga"),
            new Entry("minecraft:mineshaft", "classic_structures:mineshaft/start",
                    "structure.classic_structures.mineshaft"),
            new Entry("minecraft:mineshaft_mesa", "classic_structures:mineshaft/start",
                    "structure.classic_structures.mineshaft_mesa"),
            new Entry("minecraft:desert_pyramid", "classic_structures:desert_pyramid",
                    "structure.classic_structures.desert_pyramid"),
            new Entry("minecraft:jungle_pyramid", "classic_structures:jungle_pyramid",
                    "structure.classic_structures.jungle_pyramid"),
            new Entry("minecraft:swamp_hut", "classic_structures:swamp_hut",
                    "structure.classic_structures.swamp_hut"));

    public static final List<String> SWAPPED_STRUCTURES =
            ENTRIES.stream().map(Entry::structureId).toList();

    private StructureCatalog() {}
}
