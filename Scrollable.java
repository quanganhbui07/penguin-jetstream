//Interface to be implemented by any Entities which are "Scrollable"
//Scrollable means the implementing Entity is moved by their respective
//scroll distance each time the game window scrolls.
//Scrolling happens at a regular interval so long as the game is being played.
public interface Scrollable {
     
    //Retrieve the distance the Scrollable moves (in pixels) when scrolled
    public int getScrollDist();
    
    //Sets the Entity's scroll distance to the argument amount
    public void setScrollDist(int newSpeed);
        
    //Move the Scrollable by its respective scroll distance
    public void scroll();

}
