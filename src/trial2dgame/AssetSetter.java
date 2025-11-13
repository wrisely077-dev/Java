package trial2dgame;

import entity.Entity;
import entity.NPC_Merchant;
import entity.NPC_OldMan;
import monster.MON_GreenSlime;
import monster.MON_LHound;
import object.*;

import java.util.Random;
import java.awt.Point;
import java.util.HashSet;

public class AssetSetter {

    GamePanel gp;
    public int currentWave = 0;
    private final int totalWaves = 3;
    public boolean allMonstersDefeated = false;

    public AssetSetter(GamePanel gp) {
        this.gp = gp;
    }

    // ===========================
    // HELPER METHODS
    // ===========================

    private void addObject(int mapNum, int index, Entity obj, int tileX, int tileY) {
        gp.obj[mapNum][index] = obj;
        gp.obj[mapNum][index].worldX = tileX * gp.tileSize;
        gp.obj[mapNum][index].worldY = tileY * gp.tileSize;
    }

    private void addNPC(int mapNum, int index, Entity npc, int tileX, int tileY) {
        gp.npc[mapNum][index] = npc;
        gp.npc[mapNum][index].worldX = tileX * gp.tileSize;
        gp.npc[mapNum][index].worldY = tileY * gp.tileSize;
    }

    private void addMonster(int mapNum, int index, Entity monster, int tileX, int tileY) {
        gp.monster[mapNum][index] = monster;
        gp.monster[mapNum][index].worldX = tileX * gp.tileSize;
        gp.monster[mapNum][index].worldY = tileY * gp.tileSize;
    }

    // ===========================
    // RANDOM MONSTER SPAWNER
    // ===========================
    // THIS IS THE CHANGED PART: assigns answerIndex to slimes for map 0
    public void spawnRandomMonsters(int mapNum, Class<? extends Entity> monsterClass, int count) {
        Random rand = new Random();
        HashSet<Point> usedTiles = new HashSet<>();

        for (int i = 0; i < count; ) {
            int randomTileX = rand.nextInt(gp.maxWorldCol);
            int randomTileY = rand.nextInt(gp.maxWorldRow);
            Point pos = new Point(randomTileX, randomTileY);

            if (usedTiles.contains(pos)) continue;
            boolean blocked = gp.tileM.tile[gp.tileM.mapTileNum[mapNum][randomTileX][randomTileY]].collision;
            if (blocked) continue;

            Entity monster = null;
            try {
                monster = monsterClass.getConstructor(GamePanel.class).newInstance(gp);

                // 🌟 Assign answerIndex for slimes if map 0
                if (mapNum == 0 && monster instanceof MON_GreenSlime) {
                    int nextIndex = 0;
                    // find next unused question
                    for (int j = 0; j < gp.map0QuestionsOrder.length; j++) {
                        int idx = gp.map0QuestionsOrder[j];
                        if (!gp.questionCompleted[idx]) {
                            nextIndex = idx;
                            gp.questionCompleted[idx] = true; // mark as assigned
                            break;
                        }
                    }
                    ((MON_GreenSlime) monster).answerIndex = nextIndex;
                }

            } catch (Exception e) {
                e.printStackTrace();
                return;
            }

            // find empty slot
            for (int j = 0; j < gp.monster[mapNum].length; j++) {
                if (gp.monster[mapNum][j] == null) {
                    addMonster(mapNum, j, monster, randomTileX, randomTileY);
                    usedTiles.add(pos);
                    i++;
                    break;
                }
            }
        }
    }

    // ===========================
    // OBJECTS
    // ===========================
    public void setObject() {
        // your old object setup code
    }

    // ===========================
    // NPC
    // ===========================
    public void setNPC() {
        int mapNum = 0, i = 0;
        addNPC(mapNum, i++, new NPC_OldMan(gp), 25, 14);

        // MAP 1
        mapNum = 1;
        i = 0;
        addNPC(mapNum, i++, new NPC_Merchant(gp), 25, 31);
    }

    // ===========================
    // MONSTER WAVES
    // ===========================
    public void setMonster() {
        currentWave = 0; // reset for new map
        startNextWave(0); // starts wave 1 automatically
    }

    public void startNextWave(int mapNum) {
        if (currentWave >= totalWaves) return;
        currentWave++;
        int monsterCount = 0;
        Class<? extends Entity> monsterType = null;

        if (mapNum == 0) {
            monsterType = MON_GreenSlime.class;
            switch (currentWave) {
                case 1 -> monsterCount = 5;
                case 2 -> monsterCount = 6;
                case 3 -> monsterCount = 7;
            }
        } 
        else if (mapNum == 1) {
            monsterType = MON_LHound.class;
            switch (currentWave) {
                case 1 -> monsterCount = 3;
                case 2 -> monsterCount = 4;
                case 3 -> monsterCount = 5;
            }
        }

        if (monsterType != null && monsterCount > 0) {
            spawnRandomMonsters(mapNum, monsterType, monsterCount); // <-- spawns monsters with answerIndex
            allMonstersDefeated = false;
        }
    }
}
