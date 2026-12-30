import java.awt.*;
import java.awt.event.*;
import java.util.*;

//A basic version of the scroller game, featuring Avoids, Collects, RareAvoids, and RareCollects
//Players must reach a score threshold to win.
//If player runs out of HP (via too many Avoid/RareAvoid collisions) they lose.
public class BasicGame extends ScrollerGame {


    //Starting Player coordinates
    protected static final int STARTING_PLAYER_X = 0;
    protected static final int STARTING_PLAYER_Y = 100;

    //Score needed to win the game
    protected static final int SCORE_TO_WIN = 300;

    //Maximum that the game speed can be increased to
    //(a percentage, ex: a value of 300 = 300% speed, or 3x regular speed)
    protected static final int MAX_GAME_SPEED = 300;
    protected static final int MIN_GAME_SPEED = 20;
    //Interval that the speed changes when pressing speed up/down keys
    protected static final int SPEED_CHANGE_INTERVAL = 20;

    protected static final int COLLECT_CHANCE = 40;
    protected static final int AVOID_CHANCE = 40;
    protected static final int RARE_AVOID_CHANCE = 10;
    protected static final int RARE_COLLECT_CHANCE = 10;
    protected static final int TOTAL_CHANCE = 100;

    protected static final int ZERO_ENTITIES_CHANCE = 3;
    protected static final int ONE_ENTITIES_CHANCE = 45;
    protected static final int TWO_ENTITIES_CHANCE = 45;
    protected static final int THREE_ENTITIES_CHANCE = 5;
    protected static final int FOUR_ENTITIES_CHANCE = 2;

    public static final String INTRO_SPLASH_FILE = "images/splash.gif";
    //Key pressed to advance past the splash screen
    public static final int ADVANCE_SPLASH_KEY = KeyEvent.VK_ENTER;

    //Interval that Entities get spawned in the game window
    //ie: once every how many ticks does the game attempt to spawn new Entities
    protected static final int SPAWN_INTERVAL = 45;



    //A Random object for all your random number generation needs!
    public static final Random rand = new Random();

    //player's current score
    protected int score;



    //Stores a reference to game's Player object for quick reference (though the Player
    //presumably is also in the DisplayList, but it will need to be referenced often)
    protected Player player;


    public BasicGame(){
        super();
    }

    public BasicGame(int winWidth, int winHeight){
        super(winWidth, winHeight);
    }


    //Performs all of the initialization operations that need to be done before the game starts
    protected void initGame(){
        this.setBGColor(Color.BLACK);
        this.player = new Player(STARTING_PLAYER_X, STARTING_PLAYER_Y);
        this.entities.add(player);
        this.score = 0;
        super.setSplashImage(INTRO_SPLASH_FILE);
    }

    //Called on each game tick
    protected void updateGameState(){
        //scroll all Scrollable Entities on the game board
        //Spawn new entities only at a certain interval
        if (super.getTicksElapsed() % SPAWN_INTERVAL == 0)
            spawnEntities();
        scrollEntities();
        checkColliding();
        gcOutOfWindowEntities();
        updateTitle();
        if (isGameOver())
            postGame();
    }

    protected void checkColliding(){
        for (int i = 0; i < this.entities.size(); i++) {
            if (this.entities.get(i) == this.player)
                continue;
            if (this.player.isCollidingWith(this.entities.get(i))) {
                Entity e = this.entities.get(i);
                if (e instanceof Collideable) {
                    this.score += ((Collideable) e).getScoreEffect();
                    this.player.changeHP(((Collideable) e).getHPEffect());
                    e.setGCFlag(true);
                }
            }
        }
    }

    //Update the text at the top of the game window
    protected void updateTitle(){
        setTitleText("HP: "+ this.player.getHP() + ", Score: " + this.score);
    }


    //Move all Scrollable entities by their respective scroll distances
    protected void scrollEntities(){
        for (int i = 0; i < this.entities.size(); i++) {
            if (this.entities.get(i) == this.player)
                continue;
            Entity e = this.entities.get(i);
            if (e instanceof Scrollable)
                ((Scrollable)e).scroll();
        }
    }


    //Handles "garbage collection" of the entities that have scrolled out
    //of the game window and thus are no longer relevant to the game.  Flags
    //any now irrelevant entities for GC
    protected void gcOutOfWindowEntities(){
        for (int i = 0; i < this.entities.size(); i++) {
            if (this.entities.get(i).getX() + this.entities.get(i).getWidth() < 0) {
                this.entities.get(i).setGCFlag(true);
            }
        }
    }

    protected boolean checkOverlap(Entity entity) {
        boolean overlapped = false;
            for (int i = 0; i < this.entities.size(); i++) {
                if (this.entities.get(i) == this.player)
                    continue;
                if (entity.isCollidingWith(this.entities.get(i))) {
                    overlapped = true;
                    break;
                }
            }
            return overlapped;
    }

    protected int randomEntitiesNum() {
        int num = rand.nextInt(TOTAL_CHANCE);
        if (num < ZERO_ENTITIES_CHANCE)
            return 0;
        else if (num < ZERO_ENTITIES_CHANCE + ONE_ENTITIES_CHANCE)
            return 1;
        else if (num < ZERO_ENTITIES_CHANCE + ONE_ENTITIES_CHANCE + TWO_ENTITIES_CHANCE)
            return 2;
        else if (num < ZERO_ENTITIES_CHANCE + ONE_ENTITIES_CHANCE + TWO_ENTITIES_CHANCE + THREE_ENTITIES_CHANCE)
            return 3;
        else
            return 4;

    }

    protected Entity createRandomEntity() {
        int num = rand.nextInt(TOTAL_CHANCE);
        Entity newEnt;
        if (num < COLLECT_CHANCE)
            newEnt = new Collect(super.getWindowWidth(), 0);
        else if (num < COLLECT_CHANCE + AVOID_CHANCE)
            newEnt = new Avoid(super.getWindowWidth(), 0);
        else if (num < COLLECT_CHANCE + AVOID_CHANCE + RARE_AVOID_CHANCE)
            newEnt = new RareAvoid(super.getWindowWidth(), 0);
        else
            newEnt = new RareCollect(super.getWindowWidth(), 0);

        int maxY = super.getWindowHeight() - newEnt.getHeight();
        newEnt.setY(rand.nextInt(maxY));
        return newEnt;
    }

    //Spawn new Entities on the right edge of the game window
    protected void spawnEntities(){
        int count = 0;
        int num = randomEntitiesNum();
        Entity newEnt = null;
        while (count < num) {
            newEnt = createRandomEntity();
            if (!checkOverlap(newEnt)) {
                this.entities.add(newEnt);
                count++;
            }

        }
    }

    //Called once the game is over, performs any end-of-game operations
    protected void postGame(){
        if (this.score >= SCORE_TO_WIN)
            super.setTitleText("Game is over - You won!");
        if (this.player.getHP() <= 0)
            super.setTitleText("Game is over - You lost!");
    }

    //Returns a boolean indicating if the game is over (true) or not (false)
    //Game can be over due to either a win or lose state
    protected boolean isGameOver(){
        return (this.score >= SCORE_TO_WIN || this.player.getHP() <= 0);

    }

    //Reacts to a single key press on the keyboard
    protected void respondToKey(int key){
        //if a splash screen is up, only react to the advance splash key
        if (getSplashImage() != null){
            if (key == ADVANCE_SPLASH_KEY)
                super.setSplashImage(null);
            return;
        }
        respondToArrows(key);
        respondToSKeys(key);

    }

    protected void respondToSKeys(int key) {
        if (key == ScrollerGame.KEY_PAUSE_GAME)
            this.isPaused = !this.isPaused;
        if (key == ScrollerGame.SPEED_UP_KEY && this.getOverallSpeed() < MAX_GAME_SPEED)
            this.setOverallSpeed(this.getOverallSpeed() + SPEED_CHANGE_INTERVAL);
        if (key == ScrollerGame.SPEED_DOWN_KEY && this.getOverallSpeed() > MIN_GAME_SPEED)
            this.setOverallSpeed(this.getOverallSpeed() - SPEED_CHANGE_INTERVAL);
    }

    protected void respondToArrows(int key) {
        if (!this.isPaused) {
            if (key == ScrollerGame.RIGHT_KEY && this.player.x < this.getWindowWidth() - this.player.getPlayerWidth())
                this.player.x += this.player.getMoveDist();
            if (key == ScrollerGame.LEFT_KEY && this.player.x > 0)
                this.player.x -= this.player.getMoveDist();
            if (key == ScrollerGame.UP_KEY && this.player.y > 0)
                this.player.y -= this.player.getMoveDist();
            if (key == ScrollerGame.DOWN_KEY && this.player.y < this.getWindowHeight() - this.player.getPlayerHeight())
                this.player.y += this.player.getMoveDist();
        }
    }


    //Handles reacting to a single mouse click in the game window
    protected MouseEvent respondToMouseClick(MouseEvent click){

        //Mouse functionality is not used at all in the basic game...
        //you may want to override this function for a CreativeGame feature though!

        return click;//returns the mouse event for any child classes overriding this method
    }



}
