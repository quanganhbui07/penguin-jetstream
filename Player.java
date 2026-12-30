//The entity that the human player controls in the game window
//The player moves in reaction to player input
public class Player extends Entity {
   
   //Location of image file to be drawn for a Player
   private static final String PLAYER_IMAGE_FILE = "images/player.gif";
   //Dimensions of the Player
   private static final int PLAYER_WIDTH = 75;
   private static final int PLAYER_HEIGHT = 75;
   //Default distance that the Player moves (in pixels) each time the user moves it
   private static final int DEFAULT_MOVEMENT_DIST = 7;
   //Starting hit points
   private static final int STARTING_HP = 3;
   
   //Current movement distance.  This is the number of pixels the Player moves by anytime
   //the user moves the Player (ie presses any movement key)
   private int moveDist;
   //Remaining Hit Points (HP) -- indicates the number of "hits" (ie collisions
   //with Avoids) that the player can take before the game is over
   private int hp;
   private int height;
   private int width;
   
   
   public Player(){
      this(0, 0);        
   }
   
   public Player(int x, int y){
      this(x, y, PLAYER_IMAGE_FILE);  
   }

   public Player(int x, int y, String image){
      this(x, y, PLAYER_WIDTH, PLAYER_HEIGHT, image);  
   }   

   public Player(int x, int y, int width, int height, String image){
      super(x, y, width, height, image);
      this.hp = STARTING_HP;
      this.moveDist = DEFAULT_MOVEMENT_DIST;
      this.height = height;
      this.width = width;
   }
   
   
   //Retrieve and set the Player's current movement distance 
   //(i.e. the number of pixels the Player Entity moves by when
   //the user presses the arrow keys to move)
   public int getMoveDist(){
       //implement me!
       return this.moveDist;
   }
   

   public void setMoveDist(int newSpeed){
      this.moveDist = newSpeed;
   }  

   
   //Retrieve the Player's current HP
   public int getHP(){
      return hp;
   }

   public int getPlayerWidth() {
    return this.width;
   }

   public int getPlayerHeight() {
    return this.height;
   }

   public void setPlayerHeight(int height) {
    super.setHeight(height);
   }

   public void setPlayerWidth(int width) {
    super.setWidth(width);
   }

   public void setPlayerImage(String image) {

   }

   public int getOriginalSpeed() {
    return this.DEFAULT_MOVEMENT_DIST;
   }
   
   //Set the player's HP to a specific value.
   //Returns an boolean indicating if Player still has HP remaining
   public boolean setHP(int newHP){
      this.hp = newHP;
      return (this.hp > 0);
   }
   
   
   //Set the player's HP to a specific value.
   //Returns an boolean indicating if Player still has HP remaining
   public boolean changeHP(int delta){
      this.hp += delta;
      return (this.hp > 0);
   }    
   
   
   
   
   
   
   
}
