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

    // === GET AREA FROM POINT AND RADIUS ===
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

    // === FIND NÆRLIGGENDE "EDIBLE" objekter I AREA ===
    public ArrayList<Edible> findNearEdibles(World world, Location point, int radius) {
        return new ArrayList<Edible>(world.getAll(Edible.class, getAreaFromPointAndRadius(world, point, radius)));
    }

    // === HUNT METODE ===
    public void hunt(World world) {

        // Min midlertidige liste for edibles i nærheden.
        ArrayList<Edible> nearEdibles = new ArrayList<>();

        // Gennemløb af area for edibles
        for (Edible food : findNearEdibles(world, l, huntingRadius)) {

            // Midlertidig sandhedsværdi for hvorvidt vores food er i diet (for vores dyr)
            boolean inDiet = false;
            //gennemløber diet
            for (Class<? extends Edible> type : diet) {
                //Tjekker om den aktuelle food er i diet
                if (type.isInstance(food)) {
                    inDiet = true;
                    break;
                }
            }

            // Tjekker også lige:
            // - at huntern selv ikke indgår i listen
            // - At inDiet er sandt
            // - At den kan spises (ud fra klassernes opsætning)
            if (food != this && inDiet && food.canBeEaten()) {
                nearEdibles.add(food);
            }
        }

        if (nearEdibles.size() == 0) {// hvis listen er tom (ingen dyr)
            return;
        }

        // TESTER ARRAYLIST
        for (Edible e : nearEdibles) {
            System.out.println(e);
        }

        Edible nearestEdible = nearEdibles.get(0); // midlertidig variabel med nuværnede tætteste lokation

        double shortestDistance = world.getDistance(world.getLocation(nearestEdible), l);

        for (Edible edible : nearEdibles) { // Gennemløber listen

            if (world.getDistance(world.getLocation(edible), l) < shortestDistance) {
                shortestDistance = world.getDistance(world.getLocation(edible), l);
                nearestEdible = edible;
            }

        }

        moveTo(world, world.getLocation(nearestEdible));
    }

}
