public class SmallObstacle extends Avoid{

    private static final String SMALL_OBSTACLE_IMAGE_FILE = "images/small_obstacle.gif";

    private static final int SMALL_OBSTACLE_WIDTH = 54;
    private static final int SMALL_OBSTACLE_HEIGHT = 117;


    public SmallObstacle(){
        this(0, 0);
    }

    public SmallObstacle(int x, int y){
        this(x, y, SMALL_OBSTACLE_IMAGE_FILE);
    }

    public SmallObstacle(int x, int y, String image){
        this(x, y, SMALL_OBSTACLE_WIDTH, SMALL_OBSTACLE_HEIGHT, image);
    }

    public SmallObstacle(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }

    public void turnHorizontal() {
      return;
    }
}
