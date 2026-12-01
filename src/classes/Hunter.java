package classes;

import java.util.ArrayList;

import itumulator.world.World;
import itumulator.world.Location;

public class Hunter extends Animal {

    int huntingRadius; // Sigteafstand til prey

    public Hunter(int maxEnergy, int energyLoss, int nutrition, int huntingRadius) {
        super(maxEnergy, energyLoss, nutrition);
        this.huntingRadius = huntingRadius; // Sætter huntingradius fra subklasse
    }

    /*
     * ==================================
     * HUNT SPECIFIKKE METODER
     * ==================================
     */

    // Sætter område ift. location + radius
    public ArrayList<Location> getAreaFromPointAndRadius(World world, Location point, int radius) {
        ArrayList<Location> area = new ArrayList<>();
        Location loc;

        for (int i = 0; i < world.getSize(); i++) {
            for (int j = 0; j < world.getSize(); j++) {

                loc = new Location(i, j); // Sætter koordinater ud fra world størrelse

                if (world.getDistance(loc, point) < radius) {
                    area.add(loc); // tilføjer den givne lokation til area
                }
            }
        }
        return area;
    }

    public ArrayList<Animal> findNearAnimals(World world, Location point, int radius) {
        return new ArrayList<Animal>(world.getAll(Animal.class, getAreaFromPointAndRadius(world, point, radius)));
    }

    public void hunt(World world) {

        // Finder dyr omkring (ud fra radius)
        ArrayList<Animal> nearAnimals = findNearAnimals(world, l, huntingRadius);

        if (nearAnimals.size() == 0) {// hvis listen er tom (ingen dyr)
            return;
        }

        // TESTER ARRAYLIST
        for (Animal a : nearAnimals) {
            System.out.println(a);
        }

        Animal nearestPrey = nearAnimals.get(0); // midlertidig variabel med nuværnede tætteste lokation

        double shortestDistance = world.getDistance(nearestPrey.getLocation(), l);

        for (Animal animal : nearAnimals) { // Gennemløber listen

            if (world.getDistance(animal.getLocation(), l) < shortestDistance) {

                shortestDistance = world.getDistance(animal.getLocation(), l);
                nearestPrey = animal;

            }

        }

        moveTo(world, nearestPrey.getLocation());
    }

}
