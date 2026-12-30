// Run from the project root on a desktop JDK:
// javac -d build src/*.java tests/GameplayTest.java && java -cp build:. GameplayTest
public class GameplayTest extends BuiGame {
    private int tick;

    @Override
    protected int getTicksElapsed() {
        return tick;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private void reset() {
        restartRound();
        entities.purgeFlaggedEntities();
        tick = 0;
        setSplashImage(null);
    }

    private void testSpawns() {
        reset();
        Entity blocker = new SmallObstacle(getWindowWidth(), 0);
        blocker.setHeight(getWindowHeight());
        entities.add(blocker);
        nextPowerSpawn = nextMagnetSpawn = tick;
        handlePowerSpawnTiming();
        handleMagnetSpawn();
        check(entities.size() == 2, "Blocked spawns should be skipped");
        check(nextPowerSpawn > tick && nextMagnetSpawn > tick, "Blocked spawns should retry");
        blocker.setGCFlag(true);
        entities.purgeFlaggedEntities();
        for (int i = 0; i < 2; i++) {
            tick = Math.max(nextPowerSpawn, nextMagnetSpawn);
            handlePowerSpawnTiming();
            handleMagnetSpawn();
            check(entities.size() == 3, "Missed pickups should return");
            for (int j = 1; j < entities.size(); j++) entities.get(j).setX(-200);
            gcOutOfWindowEntities();
            entities.purgeFlaggedEntities();
        }
        Warning wall = new Warning(getWindowWidth() - DISTANCE_WARNING_FROM_WINDOW, 0);
        wall.setHeight(getWindowHeight());
        entities.add(wall);
        tick = SHARK_SPAWN_INTERVAL;
        isPower = true;
        handleSharkSpawns();
        check(entities.size() == 2, "Blocked warning placement should terminate");
    }

    private void testCollisions() {
        reset();
        player.setY(100);
        SmallObstacle obstacle = new SmallObstacle(player.getX() + player.getWidth() - 1, 100);
        entities.add(obstacle);
        checkColliding();
        check(!hit, "Grazing the transparent edge should be safe");
        obstacle.setX(player.getX());
        checkColliding();
        check(hit, "A direct hit must register");
        reset();
        entities.add(new SmallObstacle(100, 100));
        entities.add(new Bullet(90, 100));
        entities.add(new Bullet(90, 100));
        handleBulletEffect();
        check(score == OBSTACLE_SHOT_SCORE_GAIN, "Score each target only once");
    }

    private void testControls() {
        reset();
        isPower = true;
        respondToKey(KEY_PAUSE_GAME);
        respondToMouseClick(null);
        check(entities.size() == 1, "Paused input must not fire");
        respondToKey(KEY_PAUSE_GAME);
        respondToMouseClick(null);
        respondToMouseClick(null);
        check(entities.size() == 2, "Resume should allow one shot before cooldown");
        respondToUpKey(UP_KEY);
        check(player.getPlayerWidth() == Penguin.CHARACTER_POWER_FLY_WIDTH, "Stale width");
        check(player.getPlayerHeight() == Penguin.CHARACTER_POWER_FLY_HEIGHT, "Stale height");
        player.setPlayerImage("test");
        check("test".equals(player.getImage()), "Player sprite setter");
    }

    private void testMagnetAndSpeed() {
        reset();
        player.setY(510);
        Fishes far = new Fishes(100, 0);
        Fishes near = new Fishes(450, 510);
        entities.add(far);
        entities.add(near);
        collectAll();
        check(far.getY() == 0 && near.getX() < 450, "Magnet radius must use both axes");
        collideMagnet(new Magnet());
        tick = MAGNET_DURATION;
        handleMagnetEffect();
        check(!isMagnet && nextMagnetSpawn > tick, "Magnet must expire and reschedule");
        reset();
        Fishes fish = new Fishes(500, 100);
        entities.add(fish);
        for (tick = SPEED_UP_INTERVAL; tick < SPEED_UP_INTERVAL + 10; tick++) {
            handleAutoSpeedIncrease();
            scrollEntities();
        }
        check(fish.getX() == 445 && getOverallSpeed() == 100, "Speed changed the frame clock");
        tick = 10 * SPEED_UP_INTERVAL;
        handleAutoSpeedIncrease();
        scrollEntities();
        check(fish.getX() == 438, "Scroll speed cap");
        reset();
        fish = new Fishes(438, 100);
        entities.add(fish);
        scrollEntities();
        check(fish.getX() == 433, "Speed must reset on restart");
    }

    public static void main(String[] args) {
        try {
            rand.setSeed(42);
            GameplayTest game = new GameplayTest();
            game.initGame();
            game.testSpawns();
            game.testCollisions();
            game.testControls();
            game.testMagnetAndSpeed();
            System.out.println("Gameplay tests passed");
            System.exit(0);
        } catch (Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }
}
