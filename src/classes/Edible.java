package classes;

import itumulator.world.World;

//Interface Edible bruges for alle klasser / objekter i simulationen som kan spises

public interface Edible {

    //Fortæller hvorvidt et objekt kan spises i sin aktuelle status
    boolean canBeEaten();

    //Giver den tildelte nutrition (afhænger af objekt)
    int getNutrition();
    
    //Bruges når noget spises - hvad sker der så?
    void getEaten(World world);
}
