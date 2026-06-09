package com.samueldev.zentile;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.*;

public class GameEngine {
    public enum GameState {
        PLAYING,
        WON,
        LOST
    }

    public interface GameListener {
        void onStateChanged(GameState newState);
        void onCoinsChanged(int newCoins, int spentDiff);
        void onCollectorUpdated();
        void onPlaySound(String soundKey);
        void onTriggerHaptic(String strength);
        void onSpeech(String text);
        void onReviveRequired();
    }

    private static final int COLLECTOR_SIZE = 7;
    public static final int COST_UNDO = 50;
    public static final int COST_SHUFFLE = 100;
    public static final int COST_HINT = 150;
    public static final int COST_REVIVE = 150;

    private List<Tile> tiles = new ArrayList<>();
    private final List<Tile> collector = new ArrayList<>();
    private GameState gameState = GameState.PLAYING;
    private static class GameStateSnapshot {
        List<Tile> tiles;
        List<String> collectorIds;
        public GameStateSnapshot(List<Tile> tiles, List<String> collectorIds) {
            this.tiles = tiles;
            this.collectorIds = collectorIds;
        }
    }
    private final List<GameStateSnapshot> history = new ArrayList<>();

    // Player Data & Settings
    private int level = 1;
    private int coins = 500;
    private String difficulty = "Medium";
    private int combos = 0;
    private long lastMatchTime = 0;
    private int reviveCount = 0;
    private boolean isDailyChallenge = false;
    private String dailyStatus = ""; // YYYYMMDD if completed
    private int streak = 0;
    private String streakLastDate = ""; // YYYYMMDD
    private long levelStartTime = 0;

    // Stats
    private int totalWon = 0;
    private int totalLost = 0;
    private int highestLevel = 1;
    private int totalCoinsEarned = 0;
    private int levelsCompleted = 0;
    private final Map<Integer, Integer> bestTimePerSize = new HashMap<>(); // levelSize -> seconds

    // Listeners
    private final List<GameListener> listeners = new ArrayList<>();
    private final Gson gson = new Gson();

    public GameEngine() {
        levelStartTime = System.currentTimeMillis();
    }

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public void removeListener(GameListener listener) {
        listeners.remove(listener);
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public List<Tile> getCollector() {
        return collector;
    }

    public GameState getGameState() {
        return gameState;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
        notifyCoinsChanged(coins, 0);
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getCombos() {
        return combos;
    }

    public boolean isDailyChallenge() {
        return isDailyChallenge;
    }

    public void setDailyChallenge(boolean dailyChallenge) {
        isDailyChallenge = dailyChallenge;
    }

    public int getStreak() {
        return streak;
    }

    public String getDailyStatus() {
        return dailyStatus;
    }

    public int getTotalWon() {
        return totalWon;
    }

    public int getTotalLost() {
        return totalLost;
    }

    public int getHighestLevel() {
        return highestLevel;
    }

    public int getTotalCoinsEarned() {
        return totalCoinsEarned;
    }

    public int getLevelsCompleted() {
        return levelsCompleted;
    }

    public boolean isLocked(Tile tile) {
        for (Tile other : tiles) {
            if ((other.getStatus() == Tile.Status.BOARD || other.getStatus() == Tile.Status.COLLECTING) &&
                    other.getZ() > tile.getZ() &&
                    Math.abs(other.getX() - tile.getX()) < 0.9f &&
                    Math.abs(other.getY() - tile.getY()) < 0.9f) {
                return true;
            }
        }
        return false;
    }

    public void selectTile(Tile tile) {
        if (gameState != GameState.PLAYING || isLocked(tile) || collector.size() >= COLLECTOR_SIZE) {
            return;
        }

        notifyPlaySound("click");
        notifyTriggerHaptic("light");

        // Save history state (max 10 steps)
        saveHistorySnapshot();

        tile.setStatus(Tile.Status.COLLECTED);
        collector.add(tile);
        sortCollector();
        notifyCollectorUpdated();

        // Check for matches of 3
        checkMatches();
    }

    private void checkMatches() {
        Map<String, Integer> counts = new HashMap<>();
        for (Tile t : collector) {
            counts.put(t.getType(), counts.getOrDefault(t.getType(), 0) + 1);
        }

        String matchedType = null;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() >= 3) {
                matchedType = entry.getKey();
                break;
            }
        }

        if (matchedType != null) {
            notifyPlaySound("match");
            notifyTriggerHaptic("medium");

            long now = System.currentTimeMillis();
            long timeSinceLastMatch = now - lastMatchTime;
            if (timeSinceLastMatch <= 2500) {
                combos++;
            } else {
                combos = 1;
            }
            lastMatchTime = now;

            int bonus = 30 + (combos * 5);
            addCoins(bonus);

            // Remove 3 tiles of matched type from collector
            int removedCount = 0;
            Iterator<Tile> iterator = collector.iterator();
            List<String> matchedIds = new ArrayList<>();
            while (iterator.hasNext() && removedCount < 3) {
                Tile t = iterator.next();
                if (t.getType().equals(matchedType)) {
                    matchedIds.add(t.getId());
                    iterator.remove();
                    removedCount++;
                }
            }

            for (Tile t : tiles) {
                if (matchedIds.contains(t.getId())) {
                    t.setStatus(Tile.Status.MATCHED);
                }
            }

            notifyCollectorUpdated();
            checkGameStatus();
        } else {
            if (collector.size() == COLLECTOR_SIZE) {
                if (reviveCount < 1 && coins >= COST_REVIVE) {
                    for (GameListener l : listeners) {
                        l.onReviveRequired();
                    }
                } else {
                    setGameState(GameState.LOST);
                }
            }
        }
    }

    private void checkGameStatus() {
        int remainingOnBoard = 0;
        for (Tile t : tiles) {
            if (t.getStatus() == Tile.Status.BOARD || t.getStatus() == Tile.Status.COLLECTING) {
                remainingOnBoard++;
            }
        }

        if (remainingOnBoard == 0 && collector.isEmpty()) {
            setGameState(GameState.WON);
        }
    }

    private void sortCollector() {
        // Group tiles of the same type together, preserving the order of first appearance.
        List<Tile> newCollector = new ArrayList<>();
        Map<String, List<Tile>> groups = new LinkedHashMap<>();
        for (Tile t : collector) {
            if (!groups.containsKey(t.getType())) {
                groups.put(t.getType(), new ArrayList<>());
            }
            groups.get(t.getType()).add(t);
        }
        for (List<Tile> group : groups.values()) {
            newCollector.addAll(group);
        }
        collector.clear();
        collector.addAll(newCollector);
    }

    private void saveHistorySnapshot() {
        if (history.size() >= 10) {
            history.remove(0);
        }
        List<Tile> snapshotTiles = new ArrayList<>();
        for (Tile t : tiles) {
            Tile copy = new Tile(t.getId(), t.getType(), t.getX(), t.getY(), t.getZ());
            copy.setStatus(t.getStatus());
            snapshotTiles.add(copy);
        }
        List<String> snapshotCollectorIds = new ArrayList<>();
        for (Tile t : collector) {
            snapshotCollectorIds.add(t.getId());
        }
        history.add(new GameStateSnapshot(snapshotTiles, snapshotCollectorIds));
    }

    public boolean spendCoins(int amount) {
        if (coins < amount) {
            notifyPlaySound("lose");
            notifyTriggerHaptic("medium");
            return false;
        }
        coins -= amount;
        notifyCoinsChanged(coins, amount);
        notifyPlaySound("buy");
        notifyTriggerHaptic("light");
        return true;
    }

    public void addCoins(int amount) {
        coins += amount;
        totalCoinsEarned += amount;
        notifyCoinsChanged(coins, 0);
    }

    public void handleUndo() {
        if (history.isEmpty() || gameState != GameState.PLAYING) return;
        if (!spendCoins(COST_UNDO)) return;

        GameStateSnapshot lastState = history.remove(history.size() - 1);
        
        // Restore statuses
        tiles = lastState.tiles;
        collector.clear();
        for (String id : lastState.collectorIds) {
            for (Tile t : tiles) {
                if (t.getId().equals(id) && t.getStatus() == Tile.Status.COLLECTED) {
                    collector.add(t);
                    break;
                }
            }
        }
        sortCollector();
        notifyCollectorUpdated();
        notifyStateChanged(gameState);
    }

    public void handleShuffle() {
        if (gameState != GameState.PLAYING) return;
        if (!spendCoins(COST_SHUFFLE)) return;

        List<Tile> boardTiles = new ArrayList<>();
        for (Tile t : tiles) {
            if (t.getStatus() == Tile.Status.BOARD) {
                boardTiles.add(t);
            }
        }

        if (boardTiles.isEmpty()) return;

        List<String> types = new ArrayList<>();
        for (Tile t : boardTiles) {
            types.add(t.getType());
        }

        Collections.shuffle(types);

        int index = 0;
        for (Tile t : tiles) {
            if (t.getStatus() == Tile.Status.BOARD) {
                // Re-assign type
                // Note: since Tile.type is final, we'll replace the tiles in the list
                Tile newTile = new Tile(t.getId(), types.get(index++), t.getX(), t.getY(), t.getZ());
                newTile.setStatus(Tile.Status.BOARD);
                int listIdx = tiles.indexOf(t);
                tiles.set(listIdx, newTile);
            }
        }

        notifyPlaySound("click");
    }

    public List<String> handleHint() {
        if (gameState != GameState.PLAYING) return null;

        List<Tile> unlockedTiles = new ArrayList<>();
        for (Tile t : tiles) {
            if (t.getStatus() == Tile.Status.BOARD && !isLocked(t)) {
                unlockedTiles.add(t);
            }
        }

        Map<String, List<Tile>> groups = new HashMap<>();
        for (Tile t : unlockedTiles) {
            if (!groups.containsKey(t.getType())) {
                groups.put(t.getType(), new ArrayList<Tile>());
            }
            groups.get(t.getType()).add(t);
        }

        String targetType = null;
        for (Map.Entry<String, List<Tile>> entry : groups.entrySet()) {
            if (entry.getValue().size() >= 3) {
                targetType = entry.getKey();
                break;
            }
        }

        if (targetType != null) {
            if (!spendCoins(COST_HINT)) return null;

            List<Tile> targetList = groups.get(targetType);
            List<String> hintIds = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                hintIds.add(targetList.get(i).getId());
            }
            return hintIds;
        }

        // Play failure sound if no hint matches
        notifyPlaySound("lose");
        return null;
    }

    public void handleRevive() {
        if (!spendCoins(COST_REVIVE)) return;
        executeRevive();
    }

    public void executeRevive() {
        reviveCount++;
        
        // Remove 3 tiles from collector and RETURN them to the board
        int removeLimit = Math.min(3, collector.size());
        for (int i = 0; i < removeLimit; i++) {
            Tile removedTile = collector.remove(collector.size() - 1);
            for (Tile t : tiles) {
                if (t.getId().equals(removedTile.getId())) {
                    t.setStatus(Tile.Status.BOARD);
                    break;
                }
            }
        }

        gameState = GameState.PLAYING;
        notifyPlaySound("match");
        notifyTriggerHaptic("heavy");
        notifyCollectorUpdated();
        notifyStateChanged(gameState);
    }

    public void handleGiveUp() {
        setGameState(GameState.LOST);
    }

    public void initLevel(int lvl, boolean forceNew, Context context) {
        isDailyChallenge = false;
        if (!forceNew) {
            // Try loading from saved game state if matching level
            SharedPreferences prefs = context.getSharedPreferences("zen-tile-prefs", Context.MODE_PRIVATE);
            int savedLvl = prefs.getInt("zen-tile-game-state-level", -1);
            if (savedLvl == lvl) {
                String savedTilesJson = prefs.getString("zen-tile-game-state-tiles", "");
                String savedCollectorJson = prefs.getString("zen-tile-game-state-collector", "");
                if (!savedTilesJson.isEmpty()) {
                    try {
                        Type listType = new TypeToken<ArrayList<Tile>>(){}.getType();
                        List<Tile> loadedTiles = gson.fromJson(savedTilesJson, listType);
                        List<Tile> loadedCollector = gson.fromJson(savedCollectorJson, listType);
                        if (loadedTiles != null && !loadedTiles.isEmpty()) {
                            tiles = loadedTiles;
                            collector.clear();
                            if (loadedCollector != null) {
                                collector.addAll(loadedCollector);
                            }
                            level = lvl;
                            gameState = GameState.PLAYING;
                            history.clear();
                            reviveCount = 0;
                            levelStartTime = System.currentTimeMillis();
                            notifyStateChanged(gameState);
                            notifyCollectorUpdated();
                            return;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        level = lvl;
        tiles = LevelGenerator.generateLevel(lvl, difficulty, false);
        collector.clear();
        gameState = GameState.PLAYING;
        history.clear();
        reviveCount = 0;
        levelStartTime = System.currentTimeMillis();
        notifyStateChanged(gameState);
        notifyCollectorUpdated();
    }

    public void initDailyChallenge(int seed) {
        isDailyChallenge = true;
        tiles = LevelGenerator.generateLevel(seed, "Hard", true);
        collector.clear();
        gameState = GameState.PLAYING;
        history.clear();
        reviveCount = 0;
        levelStartTime = System.currentTimeMillis();
        notifyStateChanged(gameState);
        notifyCollectorUpdated();
    }

    public void setGameState(GameState newState) {
        this.gameState = newState;
        notifyStateChanged(newState);

        // Update stats
        if (newState == GameState.WON) {
            totalWon++;
            levelsCompleted++;
            addCoins(50); // Win base coins
            highestLevel = Math.max(highestLevel, level);

            int durationSeconds = (int) ((System.currentTimeMillis() - levelStartTime) / 1000);
            int levelSize = tiles.size();
            if (!bestTimePerSize.containsKey(levelSize) || durationSeconds < bestTimePerSize.get(levelSize)) {
                bestTimePerSize.put(levelSize, durationSeconds);
            }

            notifyPlaySound("win");
            notifySpeech("LEVEL COMPLETE");
            notifyTriggerHaptic("heavy");
        } else if (newState == GameState.LOST) {
            totalLost++;
            notifyPlaySound("lose");
            notifyTriggerHaptic("heavy");
        }
    }

    // Daily Streaks Checking
    public void checkDailyStreak(int todaySeed) {
        if (streakLastDate.isEmpty()) return;

        try {
            int lastDateVal = Integer.parseInt(streakLastDate);
            if (lastDateVal == todaySeed) return;

            // Check if streak was broken yesterday
            int lastYear = lastDateVal / 10000;
            int lastMonth = (lastDateVal % 10000) / 100 - 1;
            int lastDay = lastDateVal % 100;
            Calendar lastCal = Calendar.getInstance();
            lastCal.set(lastYear, lastMonth, lastDay, 0, 0, 0);

            Calendar yesterdayCal = Calendar.getInstance();
            yesterdayCal.add(Calendar.DAY_OF_YEAR, -1);
            yesterdayCal.set(Calendar.HOUR_OF_DAY, 0);
            yesterdayCal.set(Calendar.MINUTE, 0);
            yesterdayCal.set(Calendar.SECOND, 0);

            if (lastCal.getTimeInMillis() < yesterdayCal.getTimeInMillis()) {
                streak = 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void claimDailyReward(int todaySeed) {
        String todayStr = String.valueOf(todaySeed);
        if (!streakLastDate.equals(todayStr)) {
            streak++;
            streakLastDate = todayStr;
        }
        dailyStatus = todayStr;
    }

    // Persistence Save / Load
    public void saveGameStateToPrefs(Context context) {
        SharedPreferences.Editor editor = context.getSharedPreferences("zen-tile-prefs", Context.MODE_PRIVATE).edit();
        
        // Settings and basic stats
        editor.putInt("zen-tile-level", level);
        editor.putInt("zen-tile-coins", coins);
        editor.putString("zen-tile-difficulty", difficulty);
        
        // Streak info
        editor.putInt("zen-tile-streak", streak);
        editor.putString("zen-tile-streak-last-date", streakLastDate);
        editor.putString("zen-tile-daily-status", dailyStatus);

        // Detailed Statistics
        editor.putInt("zen-tile-stat-total-won", totalWon);
        editor.putInt("zen-tile-stat-total-lost", totalLost);
        editor.putInt("zen-tile-stat-highest-level", highestLevel);
        editor.putInt("zen-tile-stat-total-coins-earned", totalCoinsEarned);
        editor.putInt("zen-tile-stat-levels-completed", levelsCompleted);
        editor.putString("zen-tile-stat-best-times", gson.toJson(bestTimePerSize));

        // Active game state to restore if player suspended
        if (gameState == GameState.PLAYING && !tiles.isEmpty()) {
            editor.putInt("zen-tile-game-state-level", level);
            editor.putString("zen-tile-game-state-tiles", gson.toJson(tiles));
            editor.putString("zen-tile-game-state-collector", gson.toJson(collector));
        } else {
            editor.remove("zen-tile-game-state-level");
            editor.remove("zen-tile-game-state-tiles");
            editor.remove("zen-tile-game-state-collector");
        }

        editor.apply();
    }

    public void loadGameStateFromPrefs(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("zen-tile-prefs", Context.MODE_PRIVATE);
        level = prefs.getInt("zen-tile-level", 1);
        coins = prefs.getInt("zen-tile-coins", 500);
        difficulty = prefs.getString("zen-tile-difficulty", "Medium");
        
        streak = prefs.getInt("zen-tile-streak", 0);
        streakLastDate = prefs.getString("zen-tile-streak-last-date", "");
        dailyStatus = prefs.getString("zen-tile-daily-status", "");

        totalWon = prefs.getInt("zen-tile-stat-total-won", 0);
        totalLost = prefs.getInt("zen-tile-stat-total-lost", 0);
        highestLevel = prefs.getInt("zen-tile-stat-highest-level", 1);
        totalCoinsEarned = prefs.getInt("zen-tile-stat-total-coins-earned", 0);
        levelsCompleted = prefs.getInt("zen-tile-stat-levels-completed", 0);

        String bestTimesJson = prefs.getString("zen-tile-stat-best-times", "");
        if (!bestTimesJson.isEmpty()) {
            try {
                Type type = new TypeToken<HashMap<Integer, Integer>>(){}.getType();
                Map<Integer, Integer> loadedTimes = gson.fromJson(bestTimesJson, type);
                if (loadedTimes != null) {
                    bestTimePerSize.clear();
                    bestTimePerSize.putAll(loadedTimes);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Helper notifications
    private void notifyStateChanged(GameState state) {
        for (GameListener l : listeners) {
            l.onStateChanged(state);
        }
    }

    private void notifyCoinsChanged(int newCoins, int spentDiff) {
        for (GameListener l : listeners) {
            l.onCoinsChanged(newCoins, spentDiff);
        }
    }

    private void notifyCollectorUpdated() {
        for (GameListener l : listeners) {
            l.onCollectorUpdated();
        }
    }

    private void notifyPlaySound(String key) {
        for (GameListener l : listeners) {
            l.onPlaySound(key);
        }
    }

    private void notifyTriggerHaptic(String strength) {
        for (GameListener l : listeners) {
            l.onTriggerHaptic(strength);
        }
    }

    private void notifySpeech(String text) {
        for (GameListener l : listeners) {
            l.onSpeech(text);
        }
    }
}
