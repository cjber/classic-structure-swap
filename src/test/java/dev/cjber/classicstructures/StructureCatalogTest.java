package dev.cjber.classicstructures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StructureCatalogTest {
  @Test
  void everyVillageHasOneUniqueEntry() {
    assertEquals(5, StructureCatalog.ENTRIES.size());
    Set<String> ids = new HashSet<>();
    for (StructureCatalog.Entry entry : StructureCatalog.ENTRIES) {
      assertTrue(ids.add(entry.structureId()), "Duplicate structure " + entry.structureId());
      assertTrue(entry.structureId().startsWith("minecraft:"), entry.structureId());
      assertTrue(entry.startPool().startsWith("classic_structures:"), entry.startPool());
      assertTrue(
          entry.displayKey().startsWith("structure.classic_structures."), entry.displayKey());
    }
    assertEquals(5, StructureCatalog.SWAPPED_STRUCTURES.size());
    assertTrue(StructureCatalog.SWAPPED_STRUCTURES.contains("minecraft:village_desert"));
  }

  @Test
  void housePoolsPlaceAirInsideExistingTerrain() throws IOException {
    for (StructureCatalog.Entry entry : StructureCatalog.ENTRIES) {
      String path =
          "/data/"
              + entry
                  .startPool()
                  .replace(":", "/worldgen/template_pool/")
                  .replace("town_centers", "houses")
              + ".json";
      try (var stream = getClass().getResourceAsStream(path)) {
        assertNotNull(stream, path);
        var reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
        var elements = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("elements");
        assertTrue(elements.size() > 0, path);
        for (var item : elements) {
          var piece = item.getAsJsonObject().getAsJsonObject("element");
          assertEquals(
              "minecraft:single_pool_element",
              piece.get("element_type").getAsString(),
              piece.get("location").getAsString());
        }
      }
    }
  }
}
