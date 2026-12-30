//A RareAvoid is a rare kind of Avoid that spawns more infrequently than the regular Avoid
//When collided with, RareAvoids lower the Player's HP by the same amount as a standard Avoid,
//but also decrease the Player's score.  Otherwise, behaves the same as a regular Avoid
public class RareAvoid extends Avoid{
    
    //Location of image file to be drawn for a RareAvoid
    private static final String RAVOID_IMAGE_FILE = "images/rare_avoid.gif";

    //Dimensions of the Avoid  
    private static final int RAVOID_WIDTH = 40;
    private static final int RAVOID_HEIGHT = 125; 
    
    //The amount of points lost when the player collides with a RareAvoid
    private static final int RAVOID_POINTS_PENALTY = -50;


    public RareAvoid(){
        this(0, 0);        
    }
    
    public RareAvoid(int x, int y){
        this(x, y, RAVOID_IMAGE_FILE);  
    }

    public RareAvoid(int x, int y, String image){
        this(x, y, RAVOID_WIDTH, RAVOID_HEIGHT, image);  
    }  
    
    public RareAvoid(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }
    

    public int getScoreEffect() {
        return RAVOID_POINTS_PENALTY;
    }

    //I'm missing something here...
    //What's special about RareAvoids?
   

    
}
