package com.model.loader;

public class LevelStats {
    private int currentLevelNumber;
    private int totalLevels;
    private int hpLost;
    private int enemiesMissed;
    private int enemiesDestroyed;

    public void resetForLevel(int levelNumber, int totalLevels) {
        this.currentLevelNumber = levelNumber;
        this.totalLevels = totalLevels;
        this.hpLost = 0;
        this.enemiesMissed = 0;
        this.enemiesDestroyed = 0;
    }

    public void recordHpLost(int amount) { this.hpLost += amount; }
    public void recordEnemyMissed() { this.enemiesMissed++; }
    public void recordEnemyDestroyed() { this.enemiesDestroyed++; }

    public int getCurrentLevelNumber() { return currentLevelNumber; }
    public int getTotalLevels() { return totalLevels; }
    public int getHpLost() { return hpLost; }
    public int getEnemiesMissed() { return enemiesMissed; }
    public int getEnemiesDestroyed() { return enemiesDestroyed; }
}