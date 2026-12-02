package classes;

import itumulator.world.World;

public interface Edible {
    boolean canBeEaten();
    int getNutrition();
    void getEaten(World world);
   
}
