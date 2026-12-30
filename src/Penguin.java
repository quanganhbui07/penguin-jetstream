public class Penguin extends Player {

    public static final String CHARACTER_IMAGE = "images/player_run.gif";
    public static final String CHARACTER_UP_IMAGE = "images/player_fly.gif";
    public static final String CHARACTER_DOWN_IMAGE = "images/player_down.gif";

    public static final String CHARACTER_POWER_IMAGE = "images/pow_player.gif";
    public static final String CHARACTER_POWER_UP_IMAGE = "images/pow_player_up.gif";
    public static final String CHARACTER_POWER_DOWN_IMAGE = "images/pow_player_down.gif";

    public static final String CHARACTER_IMPACT_IMAGE = "images/player_impact.gif";

    public static final int CHARACTER_DEFALT_WIDTH = 56;
    public static final int CHARACTER_DEFAULT_HEIGHT = 45;

    public static final int CHARACTER_POWER_DOWN_WIDTH = 78;
    public static final int CHARACTER_POWER_DOWN_HEIGHT = 54;
    public static final int CHARACTER_DOWN_WIDTH = 76;
    public static final int CHARACTER_DOWN_HEIGHT = 50;

    public static final int CHARACTER_POWER_RUN_WIDTH = 78;
    public static final int CHARACTER_POWER_RUN_HEIGHT = 57;
    public static final int CHARACTER_RUN_WIDTH = 60;
    public static final int CHARACTER_RUN_HEIGHT = 47;

    public static final int CHARACTER_POWER_FLY_WIDTH = 78;
    public static final int CHARACTER_POWER_FLY_HEIGHT = 57;
    public static final int CHARACTER_FLY_WIDTH = 76;
    public static final int CHARACTER_FLY_HEIGHT = 50;

    public static final int CHARACTER_IMPACT_WIDTH = 57;
    public static final int CHARACTER_IMPACT_HEIGHT = 51;

    public static final int DISTANCE_AFTER_IMPACT = 30;


    public Penguin(int x, int y) {
        super(x, y, CHARACTER_DEFALT_WIDTH, CHARACTER_DEFAULT_HEIGHT, CHARACTER_IMAGE);
    }

    public void fallingAnimation(boolean isPower) {
         if (isPower) {
            this.setImage(CHARACTER_POWER_DOWN_IMAGE);
            this.setPlayerWidth(CHARACTER_POWER_DOWN_WIDTH);
            this.setPlayerHeight(CHARACTER_POWER_DOWN_HEIGHT);
        }
        else {
            this.setImage(CHARACTER_DOWN_IMAGE);
            this.setPlayerWidth(CHARACTER_DOWN_WIDTH);
            this.setPlayerHeight(CHARACTER_DOWN_HEIGHT);
        }
    }

    public void runningAnimation(boolean isPower, int windowHeight) {
        if (isPower) {
            this.setImage(CHARACTER_POWER_IMAGE);
            this.setPlayerHeight(CHARACTER_POWER_RUN_HEIGHT);
            this.setPlayerWidth(CHARACTER_POWER_RUN_WIDTH);
            this.setY(windowHeight - this.getHeight());
        }
        else {
            this.setImage(CHARACTER_IMAGE);
            this.setPlayerHeight(CHARACTER_RUN_HEIGHT);
            this.setPlayerWidth(CHARACTER_RUN_WIDTH);
            this.setY(windowHeight - this.getHeight());
        }
    }

    public void flyingAnimation(boolean isPower) {
        if (isPower) {
            this.setImage(CHARACTER_POWER_UP_IMAGE);
            this.setPlayerHeight(CHARACTER_POWER_FLY_HEIGHT);
            this.setPlayerWidth(CHARACTER_POWER_FLY_WIDTH);
        }
        else {
            this.setPlayerWidth(CHARACTER_FLY_WIDTH);
            this.setPlayerHeight(CHARACTER_FLY_HEIGHT);
            this.setImage(CHARACTER_UP_IMAGE);
        }
    }

    public void impactAnimation(int location) {
        this.setImage(CHARACTER_IMPACT_IMAGE);
        this.setPlayerHeight(CHARACTER_IMPACT_HEIGHT);
        this.setPlayerWidth(CHARACTER_IMPACT_WIDTH);
        if (this.x <= location)
            this.x += DISTANCE_AFTER_IMPACT;
        else
            this.x -= DISTANCE_AFTER_IMPACT;
    }
}
