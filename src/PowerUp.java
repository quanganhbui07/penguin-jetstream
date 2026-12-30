public class PowerUp extends Collect{

    private static final String POWER_IMAGE_FILE = "images/power.gif";

    private static final int POWER_WIDTH = 78;
    private static final int POWER_HEIGHT = 54;


    public PowerUp(){
        this(0, 0);
    }

    public PowerUp(int x, int y){
        this(x, y, POWER_IMAGE_FILE);
    }

    public PowerUp(int x, int y, String image){
        this(x, y, POWER_WIDTH, POWER_HEIGHT, image);
    }

    public PowerUp(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
    }
}
