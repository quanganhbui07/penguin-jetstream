public class Magnet extends Collect{

    private static final String MAGNET_IMAGE_FILE = "images/magnet.gif";

    private static final int MAGNET_WIDTH = 50;
    private static final int MAGNET_HEIGHT = 43;


    public Magnet(){
        this(0, 0);
    }

    public Magnet(int x, int y){
        this(x, y, MAGNET_IMAGE_FILE);
    }

    public Magnet(int x, int y, String image){
        this(x, y, MAGNET_WIDTH, MAGNET_HEIGHT, image);
    }

    public Magnet(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }
}
