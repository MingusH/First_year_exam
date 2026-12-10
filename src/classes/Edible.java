package classes;

import itumulator.world.World;

//Vores interface til at implementere på alt der kan spises i simulationen

public interface Edible {
    boolean canBeEaten();
    int getNutrition();
    void getEaten(World world);
}
