public class MagnetCountdown extends Entity{

    protected static final String MAGNET_COUNTDOWN_IMAGE_FILE = "images/magnet.gif";

    protected static final int MAGNET_COUNTDOWN_WIDTH = 40;
    protected static final int MAGNET_COUNTDOWN_HEIGHT = 35;


    public MagnetCountdown(){
        this(10, 5);
    }

    public MagnetCountdown(int x, int y){
        this(x, y, MAGNET_COUNTDOWN_IMAGE_FILE);
    }

    public MagnetCountdown(int x, int y, String image){
        this(x, y, MAGNET_COUNTDOWN_WIDTH, MAGNET_COUNTDOWN_HEIGHT, image);
    }

    public MagnetCountdown(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }
}
