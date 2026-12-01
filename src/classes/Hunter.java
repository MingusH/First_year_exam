package classes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import itumulator.world.World;
import itumulator.world.Location;

//Klasse til at samle fællesmetoder for rovdyrene (ulv + bjørn)
public class Hunter extends Animal {

    int huntingRadius;

    public Hunter(int maxEnergy) {
        super(maxEnergy);

    }

    public ArrayList<Location> getAreaFromPointAndRadius(World world, Location point, int radius) {
        ArrayList<Location> area = new ArrayList<>();
        Location loc;

<<<<<<< HEAD
        for (int i = 0; i < world.getSize(); i++){
            for (int j = 0; j < world.getSize(); j++){
=======
        for (int i = 0; i < world.getSize(); i++) {
            for (int j = 0; j < world.getSize(); j++) {
>>>>>>> 1a4aabd89a0c3a6db4222cddc6ae98debe42ff63

                loc = new Location(i, j);

                if (world.getDistance(loc, point) < radius) {
                    area.add(loc);
                }
            }
        }
        return area;
    }

    public ArrayList<Animal> findNearAnimals(World world, Location point, int radius) {
        return new ArrayList<Animal>(world.getAll(Animal.class, getAreaFromPointAndRadius(world, point, radius)));
    }

<<<<<<< HEAD
    
=======
    public void hunt(World world) {

        //Finder dyr omkring (ud fra radius)
        ArrayList<Animal> nearAnimals = findNearAnimals(world, l, huntingRadius);

        if (nearAnimals.size() == 0) {//hvis listen er tom (ingen dyr)
            return;
        }

        Animal nearestPrey = nearAnimals.get(0); //midlertidig variabel med nuværnede tætteste lokation

        double shortestDistance = world.getDistance(nearestPrey.getLocation(), l);

        for (Animal animal : nearAnimals) { //Gennemløber listen

            if (world.getDistance(animal.getLocation(), l) < shortestDistance) { //Hvis et dyr er tættere end nuværende nearestPrey, så:

                shortestDistance = world.getDistance(animal.getLocation(), l);
                nearestPrey = animal;

            }

        }

        moveTo(world, nearestPrey.getLocation());


    }
>>>>>>> 1a4aabd89a0c3a6db4222cddc6ae98debe42ff63

}
