public class Fishes extends Collect{

    private static final String FISHES_IMAGE_FILE = "images/fishes.gif";

    private static final int FISHES_WIDTH = 35;
    private static final int FISHES_HEIGHT = 23;
    private static final int FISHES_POINT_VALUE = 1;


    public Fishes(){
        this(0, 0);
    }

    public Fishes(int x, int y){
        this(x, y, FISHES_IMAGE_FILE);
    }

    public Fishes(int x, int y, String image){
        this(x, y, FISHES_WIDTH, FISHES_HEIGHT, image);
    }

    public Fishes(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }

    public int getScoreEffect(){
        return FISHES_POINT_VALUE;
    }
}
