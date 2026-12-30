public class Shark extends Avoid{

    private static final String SHARK_IMAGE_FILE = "images/shark_obstacle.gif";

    private static final int SHARK_WIDTH = 93;
    private static final int SHARK_HEIGHT = 51;
    private static final int SHARK_SCROLL_DIST = 13;


    public Shark(){
        this(0, 0);
    }

    public Shark(int x, int y){
        this(x, y, SHARK_IMAGE_FILE);
    }

    public Shark(int x, int y, String image){
        this(x, y, SHARK_WIDTH, SHARK_HEIGHT, image);
    }

    public Shark(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
        this.scrollDist = SHARK_SCROLL_DIST;
    }

    public void setScrollDist(int newSpeed){
       super.scrollDist = newSpeed;
    }
}
