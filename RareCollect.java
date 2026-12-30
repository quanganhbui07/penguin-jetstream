//A RareCollect is a rare kind of Collect that spawns more infrequently than the regular Collect
//When collided with, RareCollects increase the Player's score by the same amount as a standard Collect,
//but also increase the Player's HP.  Otherwise, behaves the same as a regular Collect.
public class RareCollect extends Collect{
    
    //Location of image file to be drawn for a RareCollect
    private static final String RCOLLECT_IMAGE_FILE = "images/rare_collect.gif";

    //Dimensions of the Collect  
    private static final int RCOLLECT_WIDTH = 50;
    private static final int RCOLLECT_HEIGHT = 50;   

    //The amount of HP restored when the player collides with a RareCollect
    private static final int RCOLLECT_HP_RESTORED = 1;    


    public RareCollect(){
        this(0, 0);        
    }
    
    public RareCollect(int x, int y){
        this(x, y, RCOLLECT_IMAGE_FILE);  
    }

    public RareCollect(int x, int y, String image){
        this(x, y, RCOLLECT_WIDTH, RCOLLECT_HEIGHT, image);  
    }  
    
    public RareCollect(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }

    
    public int getHPEffect(){
        return RCOLLECT_HP_RESTORED;
    }
    //I'm missing something here...
    //What's special about RareCollects?
   
}
