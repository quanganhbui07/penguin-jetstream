public class MediumObstacle extends Avoid{

    private static final String MEDIUM_OBSTACLE_IMAGE_FILE = "images/medium_obstacle.gif";
    private static final String MEDIUM_OBSTACLE_IMAGE_TURNED_FILE = "images/medium_obstacle_turned.gif";

    private static final int MEDIUM_OBSTACLE_WIDTH = 57;
    private static final int MEDIUM_OBSTACLE_HEIGHT = 177;


    public MediumObstacle(){
        this(0, 0);
    }

    public MediumObstacle(int x, int y){
        this(x, y, MEDIUM_OBSTACLE_IMAGE_FILE);
    }

    public MediumObstacle(int x, int y, String image){
        this(x, y, MEDIUM_OBSTACLE_WIDTH, MEDIUM_OBSTACLE_HEIGHT, image);
    }

    public MediumObstacle(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }

     public void turnHorizontal() {
        this.setWidth(MEDIUM_OBSTACLE_HEIGHT);
        this.setHeight(MEDIUM_OBSTACLE_WIDTH);
        this.setImage(MEDIUM_OBSTACLE_IMAGE_TURNED_FILE);
    }
}
