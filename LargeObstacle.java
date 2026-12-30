public class LargeObstacle extends Avoid{

    private static final String LARGE_OBSTACLE_IMAGE_FILE = "images/large_obstacle.gif";
    private static final String LARGE_OBSTACLE_IMAGE_TURNED_FILE = "images/large_obstacle_turned.gif";

    private static final int LARGE_OBSTACLE_WIDTH = 57;
    private static final int LARGE_OBSTACLE_HEIGHT = 233;
    private static final int LARGE_OBSTACLE_POINTS_PENALTY = -50;


    public LargeObstacle(){
        this(0, 0);
    }

    public LargeObstacle(int x, int y){
        this(x, y, LARGE_OBSTACLE_IMAGE_FILE);
    }

    public LargeObstacle(int x, int y, String image){
        this(x, y, LARGE_OBSTACLE_WIDTH, LARGE_OBSTACLE_HEIGHT, image);
    }

    public LargeObstacle(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }

    public void turnHorizontal() {
        this.setWidth(LARGE_OBSTACLE_HEIGHT);
        this.setHeight(LARGE_OBSTACLE_WIDTH);
        this.setImage(LARGE_OBSTACLE_IMAGE_TURNED_FILE);
    }
}
