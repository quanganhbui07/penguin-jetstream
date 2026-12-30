//Interface to be implemented by any Entities which affect the player upon collision
//Collideable means that the player's HP and/or Score values are modified
//when they collide with this Entity
public interface Collideable {
    
    //The amount that the player's score is modified (positive or negative) 
    //Ex: if colliding with this entity would increase the Player's score by 10 points,
    //     this method would return 10 
    public int getScoreEffect();
    //The amount that the player's HP is modified (positive or negative)
    //Ex: if colliding with this entity would reduce the Player's HP by 2 points,
    //     this method would return -2
    public int getHPEffect();
    
}
