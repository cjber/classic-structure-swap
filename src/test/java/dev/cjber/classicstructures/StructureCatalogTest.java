package dev.cjber.classicstructures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class StructureCatalogTest {
    @Test
    void everyVanillaStructureHasOneUniqueEntry() {
        assertEquals(10, StructureCatalog.ENTRIES.size());
        Set<String> ids = new HashSet<>();
        for (StructureCatalog.Entry entry : StructureCatalog.ENTRIES) {
            assertTrue(ids.add(entry.structureId()), "Duplicate structure " + entry.structureId());
            assertTrue(entry.structureId().startsWith("minecraft:"), entry.structureId());
            assertTrue(entry.startPool().startsWith("classic_structures:"), entry.startPool());
            assertTrue(entry.displayKey().startsWith("structure.classic_structures."),
                    entry.displayKey());
        }
        assertEquals(10, StructureCatalog.SWAPPED_STRUCTURES.size());
        assertTrue(StructureCatalog.SWAPPED_STRUCTURES.contains("minecraft:village_desert"));
        assertTrue(StructureCatalog.SWAPPED_STRUCTURES.contains("minecraft:swamp_hut"));
    }
}
