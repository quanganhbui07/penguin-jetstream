public class Bullet extends Entity{

    protected static final String BULLET_IMAGE_FILE = "images/bullet.gif";

    protected static final int BULLET_WIDTH = 40;
    protected static final int BULLET_HEIGHT = 40;
    protected static final int BULLET_SCROLL_DIST = 3;
    protected int scrollDist;


    public Bullet(){
        this(0, 0);
    }

    public Bullet(int x, int y){
        this(x, y, BULLET_IMAGE_FILE);
    }

    public Bullet(int x, int y, String image){
        this(x, y, BULLET_WIDTH, BULLET_HEIGHT, image);
    }

    public Bullet(int x, int y, int width, int height, String image){
        super(x, y, width, height, image);
        this.scrollDist = BULLET_SCROLL_DIST;
    }
}
