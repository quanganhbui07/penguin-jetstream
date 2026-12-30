public class Warning extends Entity{

    protected static final String WARNING_IMAGE_FILE = "images/warning_sign.gif";
    protected static final String FINAL_WARNING = "images/final_warning_sign.gif";

    protected static final int WARNING_WIDTH = 75;
    protected static final int WARNING_HEIGHT = 75;
    protected static final int WARNING_SCROLL_DIST = 5;


    protected int scrollDist;


    public Warning(){
        this(0, 0);
    }

    public Warning(int x, int y){
        this(x, y, WARNING_IMAGE_FILE);
    }

    public Warning(int x, int y, String image){
        this(x, y, WARNING_WIDTH, WARNING_HEIGHT, image);
    }

    public Warning(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
        this.scrollDist = WARNING_SCROLL_DIST;
    }

    public void changeToFinalWarning() {
        this.setImage(FINAL_WARNING);
    }
}
