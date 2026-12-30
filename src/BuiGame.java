import java.awt.*;
import java.awt.event.*;

public class BuiGame extends BasicGame {

    protected static final int RCOLOR = 0;
    protected static final int GCOLOR = 220;
    protected static final int BCOLOR = 225;

    public static final String INTRO_SPLASH_FILE = "images/opening.gif";
    public static final String SECOND_INTRO_SPLASH_FILE = "images/introduction.gif";
    public static final String THIRD_INTRO_SPLASH_FILE = "images/power_ups.gif";

    protected static final int STARTING_PLAYER_X = 100;

    protected static final int SCORE_TO_WIN = 300;

    protected static final int MAX_GAME_SPEED = 140;
    protected static final int ORIGINAL_SPEED = 100;

    protected static final int SPEED_CHANGE_INTERVAL = 10;

    protected static final int LARGE_CHANCE = 25;
    protected static final int MEDIUM_CHANCE = 25;
    protected static final int SMALL_CHANCE = 25;
    protected static final int TOTAL_CHANCE = 100;

    protected static final int HORIZONTAL_CHANCE = 50;

    protected static final int ZERO_ENTITIES_CHANCE = 15;

    public static final int ADVANCE_SPLASH_KEY = KeyEvent.VK_ENTER;
    public static final int RESTART_GAME_KEY = KeyEvent.VK_R;
    public static final int MENU_KEY = KeyEvent.VK_M;

    protected static final int SPAWN_INTERVAL = 90;
    protected static final int SHARK_SPAWN_INTERVAL = 400;

    protected static final int SPEED_UP_INTERVAL = 1400;

    protected static final int MIN_POWER_INTERVAL = 1000;
    protected static final int MAX_POWER_INTERVAL = 2000;

    protected static final int MIN_MAGNET_INTERVAL = 1000;
    protected static final int MAX_MAGNET_INTERVAL = 2000;

    protected static final int MAGNET_DURATION = 1600;
    protected static final int MAGNET_PULL_SPEED = 9;
    protected static final int DISTANCE_TO_PULL = 400;

    protected static final int FALL_SPEED = 5;

    protected static final int TIME_AFTER_FINAL_WARNING = 20;
    protected static final int TIME_AFTER_INITIAL_WARNING = 140;
    protected static final int DISTANCE_WARNING_FROM_WINDOW = 80;
    protected static final int SHARK_HOMING_SPEED = 3;

    protected static final int BULLET_SPEED = 13;
    protected static final int SHOOT_COOLDOWN = 30;
    protected static final int OBSTACLE_SHOT_SCORE_GAIN = 5;

    protected static final int NUM_OF_SHARK_IN_POWER = 3;

    protected static final int NUM_OF_FISH_PATTERNS = 3;

    protected static final int FISH_LINE = 0;
    protected static final int FISH_LINE_WIDTH = 9;
    protected static final int FISH_LINE_LENGTH = 2;

    protected static final int FISH_DIAGONAL = 1;
    protected static final int FISH_DIAGONAL_LENGTH = 8;
    protected static final int FISH_DIAGONAL_WIDTH = 9;

    private static final int MAX_SPAWN_ATTEMPTS = 32;
    private int scrollPercent = ORIGINAL_SPEED;

    protected boolean hit = false;
    protected boolean isPower = false;
    protected boolean isMagnet = false;
    protected boolean isFlying = false;

    protected int warningSpawnTime = 0;
    protected int finalWarningTime = 0;
    protected boolean finalWarning = false;

    protected int nextPowerSpawn;

    protected int nextMagnetSpawn;
    protected int lastMagnet = 0;

    protected int lastShotTime = -SHOOT_COOLDOWN;

    protected int newGameTime = 0;

    protected boolean roundOver = false;


    protected void initGame(){
        this.setBGColor(new Color(RCOLOR, GCOLOR, BCOLOR));
        this.player = new Penguin(STARTING_PLAYER_X, 0);
        ((Penguin) player).runningAnimation(false, getWindowHeight());
        this.entities.add(player);
        this.score = 0;
        this.nextPowerSpawn = MIN_POWER_INTERVAL + rand.nextInt(MAX_POWER_INTERVAL - MIN_POWER_INTERVAL);
        this.nextMagnetSpawn = MIN_MAGNET_INTERVAL + rand.nextInt(MAX_MAGNET_INTERVAL - MIN_MAGNET_INTERVAL);
        super.setSplashImage(INTRO_SPLASH_FILE);
        this.setTitleText("PENGUIN DIVER");

    }

    protected void updateGameState(){
        if (roundOver || isPaused) return;

        handleAutoSpeedIncrease();
        handleAutoPlayerAnimation();

        scrollEntities();

        handleSharkSpawns();
        handleSharkWarnings();

        handlePowerSpawnTiming();
        handlePowerEffects();

        handleMagnetSpawn();
        handleMagnetEffect();

        handleEntitySpawning();

        checkColliding();
        gcOutOfWindowEntities();

        updateTitle();
        handleRoundOver();
    }

    //Handling auto functions ************************************************************************************

    protected void handleAutoSpeedIncrease() {
        int steps = getTicksElapsed() / SPEED_UP_INTERVAL;
        scrollPercent = Math.min(MAX_GAME_SPEED, ORIGINAL_SPEED + steps * SPEED_CHANGE_INTERVAL);
    }

    // Scale horizontal travel only. Keep the frame clock and power-up timers steady.
    @Override
    protected void scrollEntities() {
        int phase = getTicksElapsed() % 100;
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            if (!(e instanceof Scrollable) || e.getGCFlag()) continue;
            int rate = ((Scrollable) e).getScrollDist() * scrollPercent;
            // Difference of cumulative distances preserves fractional pixels between ticks.
            int pixels = (phase + 1) * rate / 100 - phase * rate / 100;
            e.setX(e.getX() - pixels);
        }
    }

    protected void handleEntitySpawning() {
        if (getTicksElapsed() % SPAWN_INTERVAL == 0)
            spawnEntities();
    }

    protected void handleAutoPlayerAnimation() {
        if (!isFlying) {
            ((Penguin) player).fallingAnimation(isPower);
            player.setY(player.getY() + FALL_SPEED);
            if (player.getY() + player.getHeight() >= getWindowHeight()) {
                ((Penguin) player).runningAnimation(isPower, getWindowHeight());
            }
        }
        isFlying = false;
    }

    protected void handleSharkWarnings() {
        handleWarningsHoming();
        handleFinalWarning();
        handleSpawnSharks();
    }

    protected void handleWarningsHoming() {
        for (int i = 0; i < this.entities.size(); i++) {
            if (this.entities.get(i) instanceof Warning && !finalWarning && !isPower) {
                Entity warning = this.entities.get(i);
                int warningY = warning.getY();
                if (warningY < this.player.y && warningY < super.getWindowHeight() - warning.getHeight()) {
                    if (warningY >= super.getWindowHeight() - warning.getHeight() - SHARK_HOMING_SPEED)
                        warning.setY(super.getWindowHeight() - warning.getHeight());
                    else
                        warning.setY(warningY + SHARK_HOMING_SPEED);
                }
                if (warningY > this.player.y && warningY > 0) {
                    if (warningY <= SHARK_HOMING_SPEED)
                        warning.setY(0);
                    else
                        warning.setY(warningY - SHARK_HOMING_SPEED);
                }
            }
        }
    }

    protected void handleFinalWarning() {
        if (getTicksElapsed() - warningSpawnTime == TIME_AFTER_INITIAL_WARNING && getTicksElapsed() > 0) {
            for (int i = 0; i < this.entities.size(); i++) {
                if (this.entities.get(i) instanceof Warning) {
                    ((Warning)this.entities.get(i)).changeToFinalWarning();
                    finalWarning = true;

                }
            }
            finalWarningTime = getTicksElapsed();
        }
    }

    protected void handleSpawnSharks() {
        if (getTicksElapsed() - finalWarningTime == TIME_AFTER_FINAL_WARNING && finalWarning) {
            int y = 0;
            for (int i = 0; i < this.entities.size(); i++) {
                if (this.entities.get(i) instanceof Warning) {
                    y = this.entities.get(i).getY();
                    int height = this.entities.get(i).getHeight();
                    this.entities.get(i).setGCFlag(true);
                    Shark shark = new Shark(super.getWindowWidth(), 0);
                    shark.setY(y + (height/2 - shark.getHeight()/2));
                    this.entities.add(shark);
                }
            }
        }
    }

    protected void handleSharkSpawns() {
        if (getTicksElapsed() <= 0 || getTicksElapsed() % SHARK_SPAWN_INTERVAL != 0) return;
        int remaining = isPower ? NUM_OF_SHARK_IN_POWER : 1;
        for (int attempt = 0; remaining > 0 && attempt < MAX_SPAWN_ATTEMPTS; attempt++) {
            Warning warning = new Warning(getWindowWidth() - DISTANCE_WARNING_FROM_WINDOW, 0);
            int maxY = getWindowHeight() - warning.getHeight();
            if (maxY < 0) return;
            warning.setY(rand.nextInt(maxY + 1));
            if (checkOverlap(warning)) continue;
            entities.add(warning);
            warningSpawnTime = getTicksElapsed();
            finalWarning = false;
            remaining--;
        }
    }

    protected boolean checkOverlap(Entity entity) {
            for (int i = 0; i < this.entities.size(); i++) {
                if (this.entities.get(i) instanceof Warning && entity.isCollidingWith(this.entities.get(i))) {
                    return true;
                }
            }
            return false;
    }

    //Handling power spawns and effects ************************************************************************************

    protected void handlePowerSpawnTiming() {
        if (!isPower && getTicksElapsed() >= nextPowerSpawn) {
            spawnPower();
        }
    }

    protected void spawnPower() {
        Entity pickup = avoidSpawnCollision(new PowerUp(getWindowWidth(), 0));
        if (pickup != null) entities.add(pickup);
        // Schedule even if the pickup goes uncollected. Retry blocked spawns sooner.
        nextPowerSpawn = getTicksElapsed() + (pickup == null ? SPAWN_INTERVAL
            : MIN_POWER_INTERVAL + rand.nextInt(MAX_POWER_INTERVAL - MIN_POWER_INTERVAL));
    }

    protected void handlePowerEffects() {
        if (isPower) {
            handleBulletEffect();
        }
    }

    protected void handleBulletEffect(){
        for (int i = 0; i < this.entities.size(); i++) {
            if (this.entities.get(i) instanceof Bullet) {
                Entity bullet = entities.get(i);
                bullet.setX(bullet.getX() + BULLET_SPEED);
                if (bullet.getX() >= super.getWindowWidth())
                    bullet.setGCFlag(true);
                else if (checkBulletColliding(bullet))
                    this.score += OBSTACLE_SHOT_SCORE_GAIN;
            }
        }
        return;
    }

    protected boolean checkBulletColliding(Entity e) {
        for (int j = 0; j < entities.size(); j++) {
            Entity other = entities.get(j);
            if (other instanceof LargeObstacle || other instanceof MediumObstacle || other instanceof SmallObstacle) {
                if (!other.getGCFlag() && hitbox(e).intersects(hitbox(other))) {
                    e.setGCFlag(true);
                    other.setGCFlag(true);
                    return true;
                }
            }
        }
        return false;
    }

    //Handling magnet spawns and warning ************************************************************************************

    protected void handleMagnetSpawn() {
        if (!isMagnet && getTicksElapsed() >= nextMagnetSpawn) {
            spawnMagnet();
        }
    }

    protected void spawnMagnet() {
        Entity pickup = avoidSpawnCollision(new Magnet(getWindowWidth(), 0));
        if (pickup != null) entities.add(pickup);
        // Schedule even if the pickup goes uncollected. Retry blocked spawns sooner.
        nextMagnetSpawn = getTicksElapsed() + (pickup == null ? SPAWN_INTERVAL
            : MIN_MAGNET_INTERVAL + rand.nextInt(MAX_MAGNET_INTERVAL - MIN_MAGNET_INTERVAL));
    }

    protected void handleMagnetEffect() {
        if (isMagnet) {
            collectAll();
            if (getTicksElapsed() - lastMagnet >= MAGNET_DURATION) {
                for (int i = 0; i < this.entities.size(); i++) {
                    if (this.entities.get(i) instanceof MagnetCountdown) {
                        this.entities.get(i).setGCFlag(true);
                    }
                }
                isMagnet = false;

                int now = getTicksElapsed();
                int delay = MIN_MAGNET_INTERVAL + rand.nextInt(MAX_MAGNET_INTERVAL - MIN_MAGNET_INTERVAL);
                nextMagnetSpawn = now + delay;
            }
        }
    }

    protected void collectAll() {
        for (int i = 0; i < entities.size(); i++) {
            Entity fish = entities.get(i);
            if (!(fish instanceof Fishes) || fish.getGCFlag()) continue;
            double dx = player.getX() - fish.getX() + (player.getWidth() - fish.getWidth()) / 2.0;
            double dy = player.getY() - fish.getY() + (player.getHeight() - fish.getHeight()) / 2.0;
            double distance = Math.hypot(dx, dy);
            if (distance == 0 || distance > DISTANCE_TO_PULL) continue;
            double scale = Math.min(1, MAGNET_PULL_SPEED / distance);
            fish.setX(fish.getX() + (int) Math.round(dx * scale));
            fish.setY(fish.getY() + (int) Math.round(dy * scale));
        }
    }

    // Inset the transparent sprite borders. Spawning still uses the entire image.
    private static Rectangle hitbox(Entity e) {
        int w = e.getWidth(), h = e.getHeight();
        int xPad = w / 10, yPad = h / 10;
        if (e instanceof Penguin || e instanceof Shark) {
            xPad = w / 7;
            yPad = h / 7;
        } else if (e instanceof Bullet) {
            xPad = w / 5;
            yPad = h / 5;
        }
        return new Rectangle(e.getX() + xPad, e.getY() + yPad, w - 2 * xPad, h - 2 * yPad);
    }

    //Handling player collision and effects ************************************************************************************

    protected void checkColliding() {
        Rectangle body = hitbox(player);
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            if (e.getGCFlag() || !(e instanceof Collideable)) continue;
            // Keep pickups generous while avoiding deaths from grazing a sprite edge.
            if (e instanceof Collect) {
                if (!player.isCollidingWith(e)) continue;
                if (e instanceof Fishes) collideFish(e);
                else if (e instanceof PowerUp) collidePowerUp(e);
                else if (e instanceof Magnet) collideMagnet(e);
            } else if (body.intersects(hitbox(e))) {
                collideObstacles(e);
                if (hit) return;
            }
        }
    }

    protected void collideFish(Entity e) {
        this.score += ((Collideable) e).getScoreEffect();
        e.setGCFlag(true);
    }

    protected void collidePowerUp(Entity e) {
        isPower = true;
        e.setGCFlag(true);
    }

    protected void collideMagnet(Entity e) {
        isMagnet = true;
        lastMagnet = getTicksElapsed();
        e.setGCFlag(true);

        MagnetCountdown newCountdown = new MagnetCountdown();
        this.entities.add(newCountdown);
    }

    protected void collideObstacles(Entity e) {
        if (isPower) {
            wipeAll();
            isPower = false;

            int now = getTicksElapsed();
            int delay = MIN_POWER_INTERVAL + rand.nextInt(MAX_POWER_INTERVAL - MIN_POWER_INTERVAL);
            nextPowerSpawn = now + delay;
        }
        else {
            ((Penguin) this.player).impactAnimation(e.getX());
            hit = true;
        }
    }

    protected void wipeAll() {
        for (int i = 1; i < this.entities.size(); i++) {
            if (!(this.entities.get(i) instanceof Collect) && !(this.entities.get(i) instanceof MagnetCountdown))
                this.entities.get(i).setGCFlag(true);
        }
    }

    //Handling spawning entities ************************************************************************************

    protected void spawnEntities() {
        if (randomEntitiesNum() == 0) return;
        Entity next = createRandomEntity();
        if (next != null) entities.add(next);
    }

    protected int randomEntitiesNum() {
        int num = rand.nextInt(TOTAL_CHANCE);
        if (num < ZERO_ENTITIES_CHANCE)
            return 0;
        else
            return 1;
    }

    protected Entity createRandomEntity() {
        Entity newEnt = generateRandomEntity();
        if (newEnt != null) {
            int num = rand.nextInt(TOTAL_CHANCE);
            if (num < HORIZONTAL_CHANCE)
                newEnt.turnHorizontal();
            newEnt = avoidSpawnCollision(newEnt);
        }
        return newEnt;
    }

    protected Entity generateRandomEntity() {
        Entity newEnt;
        int num = rand.nextInt(TOTAL_CHANCE);
        if (num < SMALL_CHANCE)
            newEnt = new SmallObstacle(super.getWindowWidth(), 0);
        else if (num < SMALL_CHANCE + MEDIUM_CHANCE)
            newEnt = new MediumObstacle(super.getWindowWidth(), 0);
        else if (num < SMALL_CHANCE + MEDIUM_CHANCE + LARGE_CHANCE)
            newEnt = new LargeObstacle(super.getWindowWidth(), 0);
        else {
            spawnFishes();
            return null;
        }
        return newEnt;
    }

    protected Entity avoidSpawnCollision(Entity newEnt) {
        int maxY = super.getWindowHeight() - newEnt.getHeight();
        if (maxY < 0) return null;
        for (int attempt = 0; attempt < MAX_SPAWN_ATTEMPTS; attempt++) {
            newEnt.setY(rand.nextInt(maxY + 1));
            boolean collides = false;
            for (int j = 0; j < this.entities.size(); j++) {
                Entity existing = this.entities.get(j);
                if (existing.getGCFlag())
                    continue;
                if (existing instanceof Bullet)
                    continue;
                if (existing.isCollidingWith(newEnt)) {
                    collides = true;
                    break;
                }
            }
            if (!collides) {
                return newEnt;
            }
        }
        return null;
    }

    protected void spawnFishes() {
        Fishes newEnt = new Fishes(super.getWindowWidth(), 0);
        int chance = rand.nextInt(NUM_OF_FISH_PATTERNS);

        if (chance == FISH_LINE)
            spawnFishesLine(newEnt);
        else if (chance == FISH_DIAGONAL)
            spawnFishesDiagonal(newEnt);
        else
            spawnFishesReverseDiagonal(newEnt);
    }

    protected void spawnFishesLine(Entity newEnt) {
        int maxY = super.getWindowHeight() - newEnt.getHeight() * FISH_LINE_LENGTH;
        int num = rand.nextInt(maxY);
        for (int i = 0; i < FISH_LINE_WIDTH; i++) {
            for (int j = 0; j < FISH_LINE_LENGTH; j++) {
                Fishes fish = new Fishes(super.getWindowWidth() + newEnt.getWidth()*i, num + newEnt.getHeight()*j);
                this.entities.add(fish);
            }
        }
    }

    protected void spawnFishesDiagonal(Entity newEnt) {
        int maxY = super.getWindowHeight() - newEnt.getHeight() * (FISH_DIAGONAL_WIDTH + 1);
        int num = rand.nextInt(maxY);
        int k = FISH_DIAGONAL_LENGTH;
        for (int i = 0; i < FISH_DIAGONAL_WIDTH; i++) {
            Fishes fish = new Fishes(super.getWindowWidth() + newEnt.getWidth()*k, num + newEnt.getHeight()*i);
            Fishes fish2 = new Fishes(super.getWindowWidth() + newEnt.getWidth()*k, num + newEnt.getHeight()*(i+1));
            this.entities.add(fish);
            this.entities.add(fish2);
            k--;
        }
    }

    protected void spawnFishesReverseDiagonal(Entity newEnt) {
        int maxY = super.getWindowHeight() - newEnt.getHeight() * (FISH_DIAGONAL_WIDTH + 1);
        int num = rand.nextInt(maxY);
        int k = 0;
        for (int i = 0; i < FISH_DIAGONAL_WIDTH; i++) {
            Fishes fish = new Fishes(super.getWindowWidth() + newEnt.getWidth()*k, num + newEnt.getHeight()*i);
            Fishes fish2 = new Fishes(super.getWindowWidth() + newEnt.getWidth()*k, num + newEnt.getHeight()*(i+1));
            this.entities.add(fish);
            this.entities.add(fish2);
            k++;
        }
    }

    //Responding to keys ************************************************************************************

    protected void respondToKey(int key){
        respondToStartOver(key);
        respondToSplashScreen(key);
        respondToSKeys(key);
        respondToArrows(key);
    }

    protected void respondToStartOver(int key) {
        if (roundOver|| this.isPaused) {
            if (key == RESTART_GAME_KEY)
                restartRound();
            if (key == MENU_KEY) {
                restartRound();
                super.setSplashImage(INTRO_SPLASH_FILE);
                this.setTitleText("PENGUIN DIVER");
            }
            return;
        }

    }

    protected void respondToSplashScreen(int key) {
        if (INTRO_SPLASH_FILE.equals(getSplashImage())){
            if (key == ADVANCE_SPLASH_KEY)
                super.setSplashImage(SECOND_INTRO_SPLASH_FILE);
            return;
        }
        if ((SECOND_INTRO_SPLASH_FILE.equals(getSplashImage()))) {
            if (key == ADVANCE_SPLASH_KEY)
                super.setSplashImage(THIRD_INTRO_SPLASH_FILE);
            return;
        }
        if ((THIRD_INTRO_SPLASH_FILE.equals(getSplashImage()))) {
            if (key == ADVANCE_SPLASH_KEY)
                super.setSplashImage(null);
            return;
        }
    }

    protected void respondToSKeys(int key) {
        if (key == ScrollerGame.KEY_PAUSE_GAME && !roundOver && this.getSplashImage() == null) {
            this.isPaused = !this.isPaused;
            setTitleText("SCORE: " + this.score + "   PRESS -R- TO PLAY AGAIN OR -M- FOR MENU");
        }
    }

    protected void respondToArrows(int key) {
        if (!isPaused && getSplashImage() == null) {
            respondToUpKey(key);
        }
    }

    protected void respondToUpKey(int key) {
        if (key != ScrollerGame.UP_KEY || hit) return;
        ((Penguin) player).flyingAnimation(isPower);
        player.setY(Math.max(0, player.getY() - player.getMoveDist()));
        isFlying = true;
    }

    protected MouseEvent respondToMouseClick(MouseEvent click){
        if (isPower && !isPaused && !roundOver && getSplashImage() == null) {
            int now = getTicksElapsed();
            if (now - lastShotTime >= SHOOT_COOLDOWN) {
                Bullet bullet = new Bullet(this.player.x, this.player.y);
                this.entities.add(bullet);
                lastShotTime = now;
            }
        }
        return click;
    }

    //Handling game states and restarts ************************************************************************************

    protected void handleRoundOver() {
        if (!roundOver && (hit || this.score >= SCORE_TO_WIN)) {
            roundOver = true;
            this.isPaused = true;
            postGame();
        }
    }

    protected boolean isGameOver() {
        return false; // Rounds restart in place. Window handles Escape.
    }

    protected void updateTitle(){
        setTitleText("SCORE: " + this.score);
    }

    protected void postGame() {
       if (this.score >= SCORE_TO_WIN)
            super.setTitleText("CONGRATS! YOU WON! PRESS -R- TO PLAY AGAIN OR -M- FOR MENU!");
       if (hit)
            super.setTitleText("GAME OVER! YOU LOSE! PRESS -R- TO RETRY OR -M- FOR MENU!");
    }

    protected void restartRound() {
        for (int i = 0; i < this.entities.size(); i++) {
            this.entities.get(i).setGCFlag(true);
        }

        hit = false;
        this.score = 0;

        this.player = new Penguin(STARTING_PLAYER_X, 0);
        ((Penguin) player).runningAnimation(false, getWindowHeight());
        this.isPower = false;
        this.isMagnet = false;
        this.isFlying = false;
        this.finalWarning = false;

        this.nextPowerSpawn = MIN_POWER_INTERVAL + rand.nextInt(MAX_POWER_INTERVAL - MIN_POWER_INTERVAL);
        this.nextMagnetSpawn = MIN_MAGNET_INTERVAL + rand.nextInt(MAX_MAGNET_INTERVAL - MIN_MAGNET_INTERVAL);
        this.lastMagnet = 0;
        this.warningSpawnTime = 0;
        this.finalWarningTime = 0;
        this.lastShotTime = -SHOOT_COOLDOWN;
        scrollPercent = ORIGINAL_SPEED;

        this.isPaused = false;
        this.roundOver = false;
        this.entities.add(player);
        this.newGameTime = super.getTicksElapsed();

        setTitleText("SCORE: " + this.score);
    }

    protected int getTicksElapsed(){
        return super.getTicksElapsed() - newGameTime;
    }

}
