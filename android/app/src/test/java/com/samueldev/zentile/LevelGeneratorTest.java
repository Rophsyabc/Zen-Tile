package com.samueldev.zentile;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LevelGeneratorTest {

    @Test
    public void testLevelGenerationBasics() {
        // Generate Level 1 (Medium difficulty)
        List<Tile> tiles = LevelGenerator.generateLevel(1, "Medium", false);
        
        assertNotNull("Generated tiles should not be null", tiles);
        assertTrue("Level 1 should have tiles", tiles.size() > 0);
        
        // Assert that the total number of tiles is a multiple of 3 (for matching)
        assertEquals("Total number of tiles must be a multiple of 3", 0, tiles.size() % 3);
    }

    @Test
    public void testLevelGenerationDeterministicForDaily() {
        // Test seeded generation consistency for daily challenge
        List<Tile> tiles1 = LevelGenerator.generateLevel(20260521, "Hard", true);
        List<Tile> tiles2 = LevelGenerator.generateLevel(20260521, "Hard", true);
        
        assertNotNull(tiles1);
        assertNotNull(tiles2);
        assertEquals("Seeded generation should produce the same amount of tiles", tiles1.size(), tiles2.size());
        
        for (int i = 0; i < tiles1.size(); i++) {
            Tile t1 = tiles1.get(i);
            Tile t2 = tiles2.get(i);
            assertEquals("Tile ids must match at index " + i, t1.getId(), t2.getId());
            assertEquals("Tile types must match at index " + i, t1.getType(), t2.getType());
            assertEquals("Tile X position must match", t1.getX(), t2.getX(), 0.001f);
            assertEquals("Tile Y position must match", t1.getY(), t2.getY(), 0.001f);
            assertEquals("Tile Z position must match", t1.getZ(), t2.getZ());
        }
    }

    @Test
    public void testLevelGenerationDifficultyDifferences() {
        // Generate levels with different difficulties
        List<Tile> easyTiles = LevelGenerator.generateLevel(5, "Easy", false);
        List<Tile> hardTiles = LevelGenerator.generateLevel(5, "Hard", false);
        
        assertNotNull(easyTiles);
        assertNotNull(hardTiles);
        
        // Hard levels should have more or equal tiles due to more layers and size multiplier
        assertTrue("Hard level should be larger or equal to Easy level", hardTiles.size() >= easyTiles.size());
    }

    @Test
    public void testTileTypesValidation() {
        List<Tile> tiles = LevelGenerator.generateLevel(10, "Medium", false);
        
        // Collect all types into a set
        Set<String> validTypes = new HashSet<>();
        for (String type : LevelGenerator.TILE_TYPES) {
            validTypes.add(type);
        }
        
        for (Tile tile : tiles) {
            assertTrue("Tile type '" + tile.getType() + "' must be one of the predefined types", 
                    validTypes.contains(tile.getType()));
        }
    }
}
