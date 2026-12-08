package chronorunner.world;

import chronorunner.entity.boss.TimeGuardian;
import chronorunner.entity.boss.TheVoidCore;
import chronorunner.entity.boss.Boss;
import chronorunner.entity.boss.Frieza;
import chronorunner.core.Game;

/** Builds the campaign and challenge arenas. */
public final class LevelFactory {

    public static final String SPECIAL_BACKDROP = "assets/backgrounds/chapter_special.png";

    private LevelFactory() {
    }

    public static Level create(int chapter) {
        return create(chapter, false);
    }

    /** Builds an arena without a boss for 1v1 PvP duels with symmetric spawns. */
    public static Level createPvp(int chapter) {
        if (chapter == 3) {
            ArenaBackdrop art = new ArenaBackdrop(SPECIAL_BACKDROP, Game.HEIGHT);
            int[][] caps = {
                    {0, 249, 316}, {0, 393, 146},
                    {1299, 284, 301}, {1421, 401, 179},
                    {525, 374, 162}, {956, 375, 169},
                    {666, 254, 102}, {814, 193, 148}
            };
            double ground = art.toWorld(543);
            LevelBuilder builder = new LevelBuilder().chapter(TileType.SPECIAL.chapter).backdrop(art)
                    .groundY(ground).addGround()
                    .spawns(art.toWorld(470), art.toWorld(1080));
            for (int[] cap : caps) {
                builder.addPlatform(art.toWorld(cap[0]), art.toWorld(cap[1]),
                        art.toWorld(cap[2]), art.toWorld(12));
            }
            return builder.build();
        }
        if (chapter == 2) {
            ArenaBackdrop art = new ArenaBackdrop("assets/backgrounds/chapter_2.png", Game.HEIGHT);
            int[][] caps = {
                    {0, 155, 241}, {255, 243, 185}, {0, 319, 278},
                    {142, 415, 249}, {611, 397, 242},
                    {1533, 243, 77}, {1671, 319, 242}, {1588, 431, 178},
                    {1090, 397, 226}
            };
            double ground = art.toWorld(568);
            LevelBuilder builder = new LevelBuilder().chapter(2).backdrop(art)
                    .groundY(ground).addGround()
                    .spawns(art.toWorld(640), art.toWorld(1220));
            for (int[] cap : caps) {
                builder.addPlatform(art.toWorld(cap[0]), art.toWorld(cap[1]),
                        art.toWorld(cap[2]), art.toWorld(12));
            }
            return builder.build();
        }
        ArenaBackdrop art = new ArenaBackdrop("assets/backgrounds/chapter_1.png", Game.HEIGHT);
        int[][] caps = {
                {0, 290, 314}, {438, 348, 177}, {253, 435, 141},
                {582, 466, 174}, {0, 536, 350},
                {1607, 290, 313}, {1307, 348, 177}, {1535, 435, 139},
                {1166, 466, 175}, {1572, 536, 348}
        };
        double ground = art.toWorld(638);
        LevelBuilder builder = new LevelBuilder().chapter(1).backdrop(art)
                .groundY(ground).addGround()
                .spawns(art.toWorld(640), art.toWorld(1220));
        for (int[] cap : caps) {
            builder.addPlatform(art.toWorld(cap[0]), art.toWorld(cap[1]),
                    art.toWorld(cap[2]), art.toWorld(12));
        }
        return builder.build();
    }

    public static Level create(int chapter, boolean friezaChallenge) {
        if (friezaChallenge) return special();
        return chapter == 2 ? future() : past();
    }

    private static Level special() {
        ArenaBackdrop art = new ArenaBackdrop(SPECIAL_BACKDROP, Game.HEIGHT);
        // Top edges measured on the supplied 1600 x 672 image. Stairs,
        // flames and ground fissures are part of the backdrop.
        int[][] caps = {
                {0, 249, 316}, {0, 393, 146},
                {1299, 284, 301}, {1421, 401, 179},
                {525, 374, 162}, {956, 375, 169},
                {666, 254, 102}, {814, 193, 148}
        };
        double ground = art.toWorld(543);
        Boss boss = new Frieza(art.toWorld(874), 0);
        boss.y = ground - boss.height;
        boss.grounded = true;
        LevelBuilder builder = new LevelBuilder().chapter(TileType.SPECIAL.chapter).backdrop(art)
                .groundY(ground).addGround().boss(boss)
                .spawns(art.toWorld(325), art.toWorld(406));
        for (int[] cap : caps) {
            builder.addPlatform(art.toWorld(cap[0]), art.toWorld(cap[1]),
                    art.toWorld(cap[2]), art.toWorld(12));
        }
        return builder.build();
    }

    private static Level past() {
        ArenaBackdrop art = new ArenaBackdrop("assets/backgrounds/chapter_1.png", Game.HEIGHT);
        // Measured on the unmodified 1920x819 PNG, in source-image pixels.
        // Each rectangle covers the flat stone/grass cap, not the hanging rock.
        int[][] caps = {
                {0, 290, 314}, {438, 348, 177}, {253, 435, 141},
                {582, 466, 174}, {0, 536, 350},
                {1607, 290, 313}, {1307, 348, 177}, {1535, 435, 139},
                {1166, 466, 175}, {1572, 536, 348}
        };
        double ground = art.toWorld(638);
        double spawn = art.toWorld(1440);
        Boss boss = new TimeGuardian(spawn, 0);
        boss.y = ground - boss.height;
        boss.grounded = true;
        LevelBuilder builder = new LevelBuilder().chapter(1).backdrop(art)
                .groundY(ground).addGround().boss(boss)
                .spawns(art.toWorld(420), art.toWorld(510));
        for (int[] cap : caps) {
            builder.addPlatform(art.toWorld(cap[0]), art.toWorld(cap[1]),
                    art.toWorld(cap[2]), art.toWorld(12));
        }
        return builder.build();
    }

    private static Level future() {
        ArenaBackdrop art = new ArenaBackdrop("assets/backgrounds/chapter_2.png", Game.HEIGHT);
        if (art.sourceWidth() != 1913 || art.sourceHeight() != 822) {
            throw new IllegalStateException("Chapter 2 artwork changed; remeasure its platform caps");
        }
        // Coordinates measured on assets/backgrounds/chapter_2.png.
        // Only the slab tops collide. Cars, containers, fences and the broken
        // structures below the main highway remain background decorations.
        int[][] caps = {
                {0, 155, 241}, {255, 243, 185}, {0, 319, 278},
                {142, 415, 249}, {611, 397, 242},
                {1533, 243, 77}, {1671, 319, 242}, {1588, 431, 178},
                {1090, 397, 226}
        };
        double ground = art.toWorld(568);
        // Airborne start above the right suspended slab. Keep the core's
        // existing center pivot, gravity, teleport/dive and attack behavior.
        Boss boss = new TheVoidCore(art.toWorld(1260), art.toWorld(170));
        LevelBuilder builder = new LevelBuilder().chapter(2).backdrop(art)
                .groundY(ground).addGround().boss(boss)
                .spawns(art.toWorld(650), art.toWorld(730));
        for (int[] cap : caps) {
            builder.addPlatform(art.toWorld(cap[0]), art.toWorld(cap[1]),
                    art.toWorld(cap[2]), art.toWorld(12));
        }
        return builder.build();
    }
}
