//Collects are entities that the player wants to collide with, as they increase
//their score.
public class Collect extends Entity implements Collideable, Scrollable {
    
    //Location of image file to be drawn for a Collect
    private static final String COLLECT_IMAGE_FILE = "images/collect.gif";
    //Dimensions of the Collect  
    private static final int COLLECT_WIDTH = 75;
    private static final int COLLECT_HEIGHT = 75;
    //Number of pixels that the Collect moves left each time the game scrolls
    private static final int COLLECT_DEFAULT_SCROLL_DIST = 5;
    //Amount of points received when player collides with a Collect
    private static final int COLLECT_POINT_VALUE = 20;
    
    private int scrollDist;
    

    public Collect(){
        this(0, 0);
    }
    
    public Collect(int x, int y){
        this(x, y, COLLECT_IMAGE_FILE);
    }
    
    public Collect(int x, int y, String imageFileName){
        this(x, y, COLLECT_WIDTH, COLLECT_HEIGHT, imageFileName);
    }

    public Collect(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
        this.scrollDist = COLLECT_DEFAULT_SCROLL_DIST;
    }    
    
    public int getScrollDist(){
        return this.scrollDist;
    }
    
    //Sets the scroll distance to the argument amount
    public void setScrollDist(int newSpeed){
       this.scrollDist = newSpeed;
    }
    
    //Move the Collect left by its scroll distance
    public void scroll(){
       //implement me!
       setX(getX() - this.scrollDist);
    }
    
    //Colliding with a Collect increases the player's score by the specified amount
    public int getScoreEffect(){
        return COLLECT_POINT_VALUE;
    }

    //Colliding with a Collect does not affect the player's HP
    public int getHPEffect(){
        return 0;
    }

    
}
