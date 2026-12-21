package dev.cjber.classicstructures;

import java.util.List;

public final class StructureCatalog {
  public record Entry(String structureId, String startPool, String displayKey) {}

  public static final List<Entry> ENTRIES =
      List.of(
          new Entry(
              "minecraft:village_plains",
              "classic_structures:village/plains/town_centers",
              "structure.classic_structures.village_plains"),
          new Entry(
              "minecraft:village_desert",
              "classic_structures:village/desert/town_centers",
              "structure.classic_structures.village_desert"),
          new Entry(
              "minecraft:village_savanna",
              "classic_structures:village/savanna/town_centers",
              "structure.classic_structures.village_savanna"),
          new Entry(
              "minecraft:village_snowy",
              "classic_structures:village/snowy/town_centers",
              "structure.classic_structures.village_snowy"),
          new Entry(
              "minecraft:village_taiga",
              "classic_structures:village/taiga/town_centers",
              "structure.classic_structures.village_taiga"));

  public static final List<String> SWAPPED_STRUCTURES =
      ENTRIES.stream().map(Entry::structureId).toList();

  private StructureCatalog() {}
}
