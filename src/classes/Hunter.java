package classes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import itumulator.world.World;
import itumulator.world.Location;

//Vores hunter klasse, som tilføjer jagtevner til alle subklasser

abstract class Hunter extends Animal {

    protected int huntingRadius; // Sigteafstand til prey
    protected boolean isHunting;
    protected Set<Class<? extends Animal>> threats; // Definere hvad der er en threat


    // --- KONSTRUKTØR ---
    public Hunter(int maxEnergy, int energyLoss, int nutrition, int huntingRadius) {
        super(maxEnergy, energyLoss, nutrition);
        this.huntingRadius = huntingRadius; // Sætter huntingradius fra subklasse
        this.isHunting = false;
        this.threats = new HashSet<>();
    }

    /*
     * ==================================
     * HUNT SPECIFIKKE METODER
     * ==================================
     */

    // === GET AREA FROM POINT AND RADIUS ===
    protected ArrayList<Location> getAreaFromPointAndRadius(World world, Location point, int radius) {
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
    protected ArrayList<Edible> findNearEdibles(World world, Location point, int radius) {
        return new ArrayList<Edible>(world.getAll(Edible.class, getAreaFromPointAndRadius(world, point, radius)));
    }

    // === HUNT METODE ===
    protected void hunt(World world) {

        isHunting = true;

        // Min midlertidige liste for edibles i nærheden.
        ArrayList<Edible> nearEdibles = new ArrayList<>();

        // Gennemløb af area for edibles
        for (Edible food : findNearEdibles(world, l, huntingRadius)) {

            // Tjekker også lige:
            // - at huntern selv ikke indgår i listen
            // - At inDiet er sandt
            // - At den kan spises (ud fra klassernes opsætning)
            if (food != this && isInDiet(food) && food.canBeEaten()) {
                nearEdibles.add(food);
            }
        }

        if (nearEdibles.size() == 0) {// hvis listen er tom (ingen dyr)
            isHunting = false;

            return;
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
    protected boolean fight(World world) {
        //
        for (Location location : world.getSurroundingTiles(l)) {
            Object tile = world.getTile(location);

            //Bruger ovenstående isThreat til at vurdere ud fra set
            if (!(tile instanceof Animal opponent) || !isThreat(opponent)) {
                continue; // hvis objektet på den givne tile ikke er et animal eller en threat, så går vi videre til næste lokation.
            }

            //Midlertidige variabler for energi
            int myEnergyBefore = energy;
            int opponentEnergyBefore = opponent.getEnergy();

            //Opretter random for at afgøre fights med samme energi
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
            //Trækker energi niveauer fra hinanden:
            energy = energy - opponentEnergyBefore;
            opponent.energy = opponent.energy - myEnergyBefore;

            //Tjekker energiresultat og handler derefter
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