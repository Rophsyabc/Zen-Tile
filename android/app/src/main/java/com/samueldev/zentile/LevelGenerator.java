package com.samueldev.zentile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class LevelGenerator {

    public static final String[] TILE_TYPES = {
        "🍉", "❄️", "🍋", "🍇", "🍓", "🍎", 
        "💧", "🥕", "🍃", "🔭", "🔥", "🌸", "🎈", "🍒",
        "🍌", "🫐", "🍄", "⚡", "💎", "🥝", "🥑", "🍔", "🍦"
    };

    public static final String[] PATTERNS = {"diamond", "heart", "cross", "star", "grid", "circle"};

    public static class Slot {
        public float x;
        public float y;
        public int z;

        public Slot(float x, float y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static double currentSeed;
    private static boolean isDailyGlobal;

    private static double seededRandom() {
        if (!isDailyGlobal) {
            return Math.random();
        }
        double x = Math.sin(currentSeed++) * 10000.0;
        return x - Math.floor(x);
    }

    public static List<Tile> generateLevel(int level, String difficulty, boolean isDaily) {
        isDailyGlobal = isDaily;
        currentSeed = level;

        List<Slot> slots = new ArrayList<>();

        // Select pattern
        int patternIndex;
        if (isDaily) {
            patternIndex = (int) (seededRandom() * PATTERNS.length);
        } else {
            patternIndex = (level - 1) % PATTERNS.length;
        }
        String pattern = PATTERNS[patternIndex];

        // Determine total layers and max pattern size
        int totalLayers;
        int maxPatternSize;
        if (isDaily) {
            totalLayers = 6;
            maxPatternSize = 6;
        } else {
            // Layer progression: Level 1-2 (3 layers), Level 3-5 (4 layers), Level 6-10 (5 layers), Level 11+ (6 layers)
            if (level <= 2) {
                totalLayers = 3;
                maxPatternSize = 4;
            } else if (level <= 5) {
                totalLayers = 4;
                maxPatternSize = 5;
            } else if (level <= 10) {
                totalLayers = 5;
                maxPatternSize = 5;
            } else {
                totalLayers = 6;
                maxPatternSize = 6;
            }

            // Difficulty adjustments
            if ("Easy".equalsIgnoreCase(difficulty)) {
                totalLayers = Math.max(2, totalLayers - 1);
                maxPatternSize = Math.max(4, maxPatternSize - 1);
            } else if ("Hard".equalsIgnoreCase(difficulty)) {
                totalLayers = Math.min(8, totalLayers + 1);
                maxPatternSize = Math.min(6, maxPatternSize + 1);
            }
        }

        for (int z = 0; z < totalLayers; z++) {
            // Stacks in layers of 4, 5, and 6 respectively in a centered, clean pyramid
            int layerSize = maxPatternSize - (z / 2);
            if (layerSize < 2) {
                break;
            }

            switch (pattern) {
                case "heart":
                    addHeart(z, layerSize, slots);
                    break;
                case "cross":
                    addCross(z, layerSize, slots);
                    break;
                case "star":
                    addStar(z, layerSize, slots);
                    break;
                case "grid":
                    addGrid(z, layerSize, slots);
                    break;
                case "circle":
                    addCircle(z, layerSize / 2, slots);
                    break;
                default:
                    addDiamond(z, layerSize, slots);
                    break;
            }
        }

        // Safety fallback for very small levels or failed patterns
        if (slots.size() < 9) {
            addGrid(0, 4, slots);
            addGrid(1, 3, slots);
        }

        int totalSlots = (slots.size() / 3) * 3;
        List<Slot> finalSlots = slots.subList(0, totalSlots);
        int numGroups = totalSlots / 3;

        // Smooth difficulty progression of tile types
        int baseTypesCount;
        if (level <= 2) {
            baseTypesCount = 5;
        } else if (level <= 4) {
            baseTypesCount = 6;
        } else if (level <= 6) {
            baseTypesCount = 7;
        } else if (level <= 9) {
            baseTypesCount = 8;
        } else if (level <= 12) {
            baseTypesCount = 9;
        } else if (level <= 15) {
            baseTypesCount = 10;
        } else if (level <= 20) {
            baseTypesCount = 11;
        } else if (level <= 25) {
            baseTypesCount = 12;
        } else if (level <= 30) {
            baseTypesCount = 13;
        } else if (level <= 40) {
            baseTypesCount = 14;
        } else if (level <= 50) {
            baseTypesCount = 15;
        } else {
            baseTypesCount = 16 + (level - 50) / 10;
        }

        int typeAdd = 0;
        if ("Easy".equalsIgnoreCase(difficulty)) {
            typeAdd = -1;
        } else if ("Hard".equalsIgnoreCase(difficulty)) {
            typeAdd = 2;
        }

        int numTypes = Math.min(isDaily ? 15 : (baseTypesCount + typeAdd), TILE_TYPES.length);
        numTypes = Math.max(3, numTypes); // Ensure at least 3 types

        List<String> typesToUse = new ArrayList<>();
        for (int i = 0; i < numTypes; i++) {
            typesToUse.add(TILE_TYPES[i]);
        }

        List<String> pool = new ArrayList<>();
        for (int i = 0; i < numGroups; i++) {
            String type = typesToUse.get(i % typesToUse.size());
            pool.add(type);
            pool.add(type);
            pool.add(type);
        }

        // Shuffle pool
        if (isDaily) {
            // Seeded shuffle
            for (int i = pool.size() - 1; i > 0; i--) {
                int j = (int) (seededRandom() * (i + 1));
                String temp = pool.get(i);
                pool.set(i, pool.get(j));
                pool.set(j, temp);
            }
        } else {
            // Standard random shuffle
            Collections.shuffle(pool, new Random());
        }

        // Create Tiles
        List<Tile> tiles = new ArrayList<>();
        for (int i = 0; i < finalSlots.size(); i++) {
            Slot slot = finalSlots.get(i);
            String id = "tile-" + level + "-" + slot.z + "-" + slot.x + "-" + slot.y + "-" + i;
            tiles.add(new Tile(id, pool.get(i), slot.x, slot.y, slot.z));
        }

        return tiles;
    }

    private static void addDiamond(int z, int maxHeight, List<Slot> slots) {
        int mid = maxHeight / 2;
        for (int r = 0; r < maxHeight; r++) {
            int rowWidth = (r <= mid) ? (r * 2 + 1) : ((maxHeight - r - 1) * 2 + 1);
            int colStart = -rowWidth / 2;
            for (int c = 0; c < rowWidth; c++) {
                float xOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                float yOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                slots.add(new Slot(colStart + c + xOffset, r - mid + yOffset, z));
            }
        }
    }

    private static void addHeart(int z, int size, List<Slot> slots) {
        int offset = size / 2;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                double x = (c - offset) * 0.5;
                double y = -(r - offset) * 0.5;
                double heartVal = Math.pow(x, 2) + Math.pow(y - Math.sqrt(Math.abs(x)), 2);
                if (heartVal < 1.3 + (size * 0.05)) {
                    float xOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                    float yOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                    slots.add(new Slot((c - offset) + xOffset, r - offset + yOffset, z));
                }
            }
        }
    }

    private static void addCross(int z, int size, List<Slot> slots) {
        int mid = size / 2;
        int thick = 1 + (size / 6);
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                boolean inCross = Math.abs(r - mid) < thick || Math.abs(c - mid) < thick;
                boolean inDiag = Math.abs(Math.abs(r - mid) - Math.abs(c - mid)) < thick;
                if (inCross || inDiag) {
                    float xOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                    slots.add(new Slot(c - mid + xOffset, r - mid, z));
                }
            }
        }
    }

    private static void addStar(int z, int size, List<Slot> slots) {
        int mid = size / 2;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                double dx = c - mid;
                double dy = r - mid;
                double dist = Math.sqrt(dx * dx + dy * dy);
                double angle = Math.atan2(dy, dx);
                double starShape = 0.5 + 0.5 * Math.cos(5 * angle);
                if (dist < (size / 2.0) * starShape + 1.0) {
                    float xOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                    float yOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                    slots.add(new Slot((float) dx + xOffset, (float) dy + yOffset, z));
                }
            }
        }
    }

    private static void addGrid(int z, int size, List<Slot> slots) {
        int mid = size / 2;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                float xOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                float yOffset = (z % 2 == 1) ? 0.0f : 0.5f;
                slots.add(new Slot(c - mid + xOffset, r - mid + yOffset, z));
            }
        }
    }

    private static void addCircle(int z, int radius, List<Slot> slots) {
        for (int r = 0; r < radius * 2 + 1; r++) {
            for (int c = 0; c < radius * 2 + 1; c++) {
                int x = c - radius;
                int y = r - radius;
                if (Math.sqrt(x * x + y * y) <= radius + 0.2) {
                    float xOffset = (z % 2 == 0) ? 0.0f : 0.5f;
                    slots.add(new Slot(x + xOffset, y, z));
                }
            }
        }
    }
}
