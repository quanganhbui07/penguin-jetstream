//Avoids are entities the player needs to avoid colliding with.
//If a player collides with an avoid, it reduces the players Hit Points (HP).
public class Avoid extends Entity implements Collideable, Scrollable {
    
    //Location of image file to be drawn for an Avoid
    protected static final String AVOID_IMAGE_FILE = "images/avoid.gif";
    //Dimensions of the Avoid    
    protected static final int AVOID_WIDTH = 75;
    protected static final int AVOID_HEIGHT = 75;
    //Number of pixels that the Avoid moves left each time the game scrolls
    protected static final int AVOID_SCROLL_DIST = 5;
    //Amount of HP deducted when Player collides with an Avoid
    protected static final int AVOID_DMG_VALUE = -1;    

    protected int scrollDist;
        
    
    public Avoid(){
        this(0, 0);        
    }
    
    public Avoid(int x, int y){
        this(x, y, AVOID_IMAGE_FILE);  
    }

    public Avoid(int x, int y, String image){
        this(x, y, AVOID_WIDTH, AVOID_HEIGHT, image); 
    }
    
    public Avoid(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
        this.scrollDist = AVOID_SCROLL_DIST;
    }

    public int getScrollDist(){
        return this.scrollDist;
    }
    
    //Sets the scroll distance to the argument amount
    public void setScrollDist(int newSpeed){
       this.scrollDist = newSpeed;
    }
    
    //Move the avoid left by the scroll distance
    public void scroll(){
        setX(getX() - this.scrollDist);
    }
    
    //Colliding with an Avoid does not affect the player's score
    public int getScoreEffect(){
       //implement me!
       return 0;
    }

    public void setWidth(int width) {
        super.setWidth(width);
    }

    public void setHeight(int height) {
    super.setHeight(height);
   }
    
    //Colliding with an Avoid reduces players HP by 1
    public int getHPEffect(){
        return AVOID_DMG_VALUE;
    }
    
}
