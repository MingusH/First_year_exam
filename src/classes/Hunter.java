package classes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import itumulator.world.World;
import itumulator.world.Location;

/* Klassen er en abstrakt klasse, som nedarver fra Animal. Klassen formål er at samle fællesfelter og metoder, som skal bruges af hunters - wolf og bear.

For alle subklasser skal huntingRadius også gives.
*/

abstract class Hunter extends Animal {

    protected int huntingRadius; // Sigteafstand til prey
    protected boolean isHunting;
    protected Set<Class<? extends Animal>> threats; // Definere hvad der er en threat


    // --- KONSTRUKTØR ---
    public Hunter(int maxEnergy, int energyLoss, int nutrition, int huntingRadius) {
        super(maxEnergy, energyLoss, nutrition);
        this.huntingRadius = huntingRadius;
        this.isHunting = false;
        this.threats = new HashSet<>();
    }

    /*
     * ==================================
     * HUNT SPECIFIKKE METODER
     * ==================================
     */

    // === Få et givet areal fra et punkt og en radius ===
    protected ArrayList<Location> getAreaFromPointAndRadius(World world, Location point, int radius) {
        ArrayList<Location> area = new ArrayList<>();
        Location loc;

        for (int i = 0; i < world.getSize(); i++) {
            for (int j = 0; j < world.getSize(); j++) {

                loc = new Location(i, j); 
                if (world.getDistance(loc, point) < radius) {
                    area.add(loc); 
                }
            }
        }
        return area;
    }

    // === FIND NÆRLIGGENDE "EDIBLE" objekter I AREA === 
    //Metoden skal blot kræve world, aktuel point, og en radius (som udgangspunkt hunting radius.)
    protected ArrayList<Edible> findNearEdibles(World world, Location point, int radius) {
        return new ArrayList<Edible>(world.getAll(Edible.class, getAreaFromPointAndRadius(world, point, radius)));
    }

    // === HUNT METODE ===
    protected void hunt(World world) {

        isHunting = true;

        ArrayList<Edible> nearEdibles = new ArrayList<>();

        for (Edible food : findNearEdibles(world, l, huntingRadius)) {

            if (food != this && isInDiet(food) && food.canBeEaten()) {
                nearEdibles.add(food);
            }
        }

        if (nearEdibles.size() == 0) {
            isHunting = false;
            return;
        }

        Edible nearestEdible = nearEdibles.get(0);

        double shortestDistance = world.getDistance(world.getLocation(nearestEdible), l);

        for (Edible edible : nearEdibles) {

            if (world.getDistance(world.getLocation(edible), l) < shortestDistance) {
                shortestDistance = world.getDistance(world.getLocation(edible), l);
                nearestEdible = edible;
            }
        }

        moveTo(world, world.getLocation(nearestEdible));
    }

    /*
     * ==================================
     * Fight - Metode
     * ==================================
     */

    //Tjekker om argumentet (animal) er en threat
    protected boolean isThreat(Animal animal){
        for (Class<? extends Animal> type : threats){
            if (type.isInstance(animal)){
                return true;
            }
        }
        return false;
    }

    //Fight metode - retunerer boolean om hvorvidt hunter døde
    //Metoden bruges f.eks. når to ulve fra forskellige flokke mødes.
    //Metoden trækker energiniveauer fra hinanden og vurderer hvilket objekt skal slettes
    protected boolean fight(World world) {
        //
        for (Location location : world.getSurroundingTiles(l)) {
            Object tile = world.getTile(location);

            if (!(tile instanceof Animal opponent) || !isThreat(opponent)) {
                continue; // hvis objektet på den givne tile ikke er et animal eller en threat, så går vi videre til næste lokation.
            }

            int myEnergyBefore = energy;
            int opponentEnergyBefore = opponent.getEnergy();

            Random random = new Random();

            //Tjekker energi for begge
            if (myEnergyBefore == opponentEnergyBefore){
                if (random.nextBoolean()){ // 50/50 om hvilken der dør
                    die(world);
                    return true;
                } else {
                    opponent.die(world);
                    return false;
                }
            }

            energy = energy - opponentEnergyBefore;
            opponent.energy = opponent.energy - myEnergyBefore;

            if (energy <= 0) {
                die(world);
                if (opponent.energy <= 0) opponent.die(world);
                return true;
            }
            if (opponent.energy <= 0) {
                opponent.die(world);
                return false;
            }

            //Returnerer false, så den ikke fortsætter efter endt kamp
            return false;
        }

        //Givet at der ikke er nogen at kæmpe imod
        return false;
    }
}