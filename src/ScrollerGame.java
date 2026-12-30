import java.awt.Color;
import java.awt.event.*;
import java.util.*;

//Abstract class which handles the fundamental properties and actions
//for a Super Scroller game.


//************************************************************************************
//*                                                                                  *
//*                                                                                  *
//*                    YOU ARE NOT ALLOWED TO MODIFY THIS CLASS                      *
//*         (though you'll need to read, trace, and use the methods in it)           *
//*                                                                                  *
//*                                                                                  *
//************************************************************************************



public abstract class ScrollerGame {
    
    
    //********        KEYBOARD KEY VALES      ******** 
    
    //The Java API stores the values for various keys on the keyboard
    //as integer values.  These values are used by the keyPress methods
    //in order to determine which key(s) the player has pressed.  The KeyEvent
    //class stores a large collection of finals for all the different keys.
    
    //See the following API page for more info:
    //https://docs.oracle.com/javase/7/docs/api/java/awt/event/KeyEvent.html
    
    public static final int KEY_QUIT_GAME = KeyEvent.VK_ESCAPE;//quit the game
    public static final int KEY_PAUSE_GAME = KeyEvent.VK_P;//pause the game
    public static final int KEY_TOGGLE_DEBUG = KeyEvent.VK_D;//toggle debug mode on/off  
    
    public static final int SPEED_DOWN_KEY = KeyEvent.VK_MINUS;//make game run slower
    public static final int SPEED_UP_KEY = KeyEvent.VK_EQUALS;//make game run faster
    
    public static final int UP_KEY = KeyEvent.VK_UP;//move the player up
    public static final int DOWN_KEY = KeyEvent.VK_DOWN;//.... down
    public static final int LEFT_KEY = KeyEvent.VK_LEFT;//.... left
    public static final int RIGHT_KEY = KeyEvent.VK_RIGHT;//.... right
    
    //A collection of all the movement keys 
    //These keys are handled differently by the game engine in that they can be held down
    //to be considered repeatedly "pressed"
    public static final int[] MOVEMENT_KEYS = {UP_KEY, DOWN_KEY, LEFT_KEY, RIGHT_KEY};    
    
    //************************************************
    
    
    //Dimensions of game window
    private static final int DEFAULT_WIDTH = 900;
    private static final int DEFAULT_HEIGHT = 600;     
    
    //tracks if the game is currently paused or not (i.e. the player pressed the 'P' key).
    protected boolean isPaused;
    
    //Number of ticks (ie, iterations of the game loop) since the game started running
    private int ticksElapsed;
    
    //the graphical window where the game is played and the entities are drawn
    private Window window;
        
    //A collection of entities to be drawn on the screen
    //Whatever Entities are in this DisplayList are drawn to the game window
    //(per their individual attributes) on each call to window.redraw();
    //
    //Entities are drawn in order of appearance in the DisplayList.
    //First element is drawn underneath all entities, last element ontop of all entities.
    protected DisplayList entities = new DisplayList();
    
       
    
    
    public ScrollerGame(){
      this(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }
    
    
    //Constructor, taking the width and height of the game window (in pixels)
    public ScrollerGame(int winWidth, int winHeight){
        initGame(winWidth, winHeight);
    }
    
    //Initializes the game and window, performed before the game launches    
    private void initGame(int winWidth, int winHeight){
        //We need to pass DisplayList a reference to our Window at instantation
        this.window = new Window(winWidth, winHeight, entities); 
        this.isPaused = false;
        this.ticksElapsed = 0;
    }
    
    
    //Runs the game once, start to finish
    public void launchGame(){
        initGame(); //perform any pre-game tasks
        runGameLoop(); //play the game
        postGame(); //perform any post-game tasks 
        window.stopUpdating();//stops the game window from redrawing any further
    }
    
    
    //Plays the game.
    //This is the "heart" of your Scroller Game code.  
    private void runGameLoop(){
        //This is our game loop.  It keeps iterating until the game is over (player 
        //wins or loses).  One iteration of this loop is referred to as a "tick".
       
        //Each tick the game updates the state of the game by reacting to user input and
        //advancing the game state/redrawing the graphics accordingly.         
        while(!isGameOver()){  
            //react to keyboard/mouse input
            checkForInput();
            
            //determine if the game state should be updated on this tick
            if (!isPaused && this.getSplashImage() == null){
                //update the state of the game (scroll, deal with collisions, etc)
                updateGameState();
                ticksElapsed++;
            }
            //Removes any entities flagged for garbage collection from the display list
            entities.purgeFlaggedEntities();
            //redraws the game window (including everything in entities)
            window.redraw(); 
        }                
    }    
    
   
    
    
    //Handles reacting to any keyboard keys the player has pressed on the keyboard 
    //and/or mouse clicks.
    private void checkForInput(){
        //Returns a Collection of all the keys currently being pressed.
        //The player could be pressing multiple keys simultaneously, ex: moving diagonally.
        Collection<Integer> keysCurrentlyPressed = window.getKeysPressed();       
        for(Integer key : keysCurrentlyPressed)
            this.respondToKey(key); //handle each key individually
        
        //...also handle any mouse clicks 
        MouseEvent click = window.getLastMousePress();
        if (click != null)
            respondToMouseClick(click);
    }
    
    
    
    
    //Returns the width of the game window, in pixels
    public int getWindowWidth(){
        return window.getWidth();
    }
    
    
    //Returns the height of the game window, in pixels    
    public int getWindowHeight(){
        return window.getHeight();
    }    
    
    
    //retrieves the background image currently being drawn in the window.
    //returns the filename of the background image, or null if there is 
    //no background image currently being drawn.
    public String getBGImage(){
        return window.getBGImage();
    }
    
    
    //Sets the background image of the window to the argument image.
    //Background is draw UNDERNEATH all the entities
    //Argument passed is the filename of the image file.
    public void setBGImage(String imageFilename){
        window.setBGImage(imageFilename);
    }
    
    //Sets the splashscreen image drawn in the window to the argument image.
    //Splash is drawn ON TOP of all the entities.
    //Argument passed is the filename of the image file.
    public void setSplashImage(String splashFilename){
        window.setSplashImage(splashFilename);
    }    
    
    
    //Collects the splash screen image of the window.
    //returns the filename of the splash screen image, or null if there is no background.
    public String getSplashImage(){
        return window.getSplashImage();
    }    
    
    
    //Collects the current background color of the game window.
    //This background color will only be visible if there is no background
    //image, or if the background image has transparency.
    public Color getBGColor(Color bgColor){
        return window.getBGColor();
    }    
    
    //Sets the background color of the game window to the argument Color.
    //This background color will only be visible if there is no background
    //image, or if the background image has transparency.
    public void setBGColor(Color bgColor){
        window.setBGColor(bgColor);
    }
    
    
    //Checks for a collision in the game window at the argument coordinate.
    //This method returns a Collection containing any Entities that are being
    //drawn at the argument x,y coordinate
    protected Collection<Entity> getAllCollidingWith(int x, int y){
        Collection<Entity> collisions = new HashSet<Entity>();
        for (int i = 0; i < entities.size(); i++){
            Entity e = entities.get(i);
            if (e.containsPoint(x, y))
                collisions.add(e);
        }
        return collisions;            
    }
    
    
    //Checks to see if the argument entity is colliding with ANYTHING in the game window.
    //This method returns a Collection containing any Entities that are colliding with
    //the argument Entity
    protected Collection<Entity> getAllCollidingWith(Entity toCheck){
        Collection<Entity> collisions = new HashSet<Entity>();
        for (int i = 0; i < entities.size(); i++){
            Entity e = entities.get(i);
            //the argument Entity won't be detected as colliding with
            //itself if it is currently in entities
            if (e != toCheck && e.isCollidingWith(toCheck))
                collisions.add(e);
        }
        return collisions;            
    }    
    
    
    //Sets the title text to the argument String.
    //This text is drawn in the top bar of the game window.
    protected void setTitleText(String text){
        window.setTitleText(text);    
    }    
        
    
    //Returns the current game speed.
    //The game speed is represented as an integer indicating a percentage.
    //a value of 100 indicates the game is running at 100% speed, ie the default, normal game speed.
    //150 and 50 would indicate game running 50% faster and 50% slower, respectively.
    public int getOverallSpeed(){
        return window.getOverallSpeed();
    }
    
    
    //Returns the number of iterations of the game loop since the game has been runninng.
    //Used by child classes to govern timing of certain game events
    protected int getTicksElapsed(){
      return this.ticksElapsed;      
    }
    
    
    //Sets the current game speed to the argument percentage.
    //The game speed is represented as integer indicating a percentage.
    //a value of 100 indicates the game is running at 100% speed, ie the default game speed.
    //150 and 50 would indicate game running 50% faster and 50% slower, respectively.    
    public void setOverallSpeed(int newGameSpeed){
        if (newGameSpeed <= 0)
            throw new IllegalStateException("ERROR! Game speed set to invalid value: " + newGameSpeed);
        window.setOverallSpeed(newGameSpeed);
    }
    
    
    
    
    //******** Abstract methods to be implemented by child classes ******** 
    
    //called on each "tick" (if not paused) to update the state of the game
    protected abstract void updateGameState(); 
    
    //called once before the game starts
    protected abstract void initGame();
    
    //called once after the game ends
    protected abstract void postGame();
    
    //Returns a boolean indicating whether the game is over (true) or not (false).
    //Does not indicate if the player won or lost the game.
    protected abstract boolean isGameOver();
    
    //Handles reacting to a single key the player has pressed on the keyboard.
    protected abstract void respondToKey(int keyCode);   
    
    //Handles reacting to a single mouse click in the game window
    protected abstract MouseEvent respondToMouseClick(MouseEvent click);    
    
    //********************************************************************* 
    
}
