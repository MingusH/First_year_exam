package classes;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;

public class Wolf extends Hunter {
    WolfPack pack;
    Location leaderLocation;
    double maxDistanceFromLeader;

    // --- KONSTRUKTØR ---
    public Wolf() {
        super(30, 10, 10, 15);
        this.maxDistanceFromLeader = 2.5;
        this.diet.add(Rabbit.class); //Tilføjer rabbit til diet
    }

    // --- ACT ---
    @Override
    public void act(World world) {
        super.act(world);

        // Stopper act hvis dyret er fjernet eller dødt
        if (energy <= 0 || isRemoved)
            return;

        if (world.isDay()) {

            //
            if (!(findNearEdibles(world, l, huntingRadius) == null))

            super.hunt(world);
            eat(world);
            moveAround(world);
            isSleeping = false;
        } else if (world.isNight()) {
            isSleeping = true;
        }

    }

    @Override
    public void moveAround(World world) {
        if (pack.getLeader() == this) { // Hvis denne ulv er packLeader
            super.moveAround(world);
            return;
        }

        // Hvis denne ulv ikke er packLeader
        leaderLocation = world.getLocation(pack.getLeader());

        if(world.getDistance(l, leaderLocation) >= this.maxDistanceFromLeader){
            moveTo(world, leaderLocation);
        } else { // hvis den er inden for godkendt radius
            
            Set<Location> neighbours = world.getEmptySurroundingTiles();
            List<Location> list = new ArrayList<>(neighbours);

            if (list.size() == 0) {
                return;
            }

            List<Location> inTerritory = new ArrayList<>();

            //Hvis lokationen er i indenfor leaderdistance, så tilføjes den til vores liste
            for (Location location : list) {
                if (world.getDistance(location, leaderLocation) <= this.maxDistanceFromLeader) {
                    inTerritory.add(location);
                }
            }

            Random random = new Random();

            if (inTerritory.size() > 0) {
                Location l = inTerritory.get(random.nextInt(inTerritory.size())); // Vælger et tilfældigt tomt felt omkring ulven
                world.move(this, l);
            }
        }
    }

    @Override
    public void die(World world) {
        this.pack.removeWolf(this);
        super.die(world);
    }

    public void setPack(WolfPack pack) {
        this.pack = pack;
    }

    @Override
    public DisplayInformation getInformation() {
        String imageKey = "wolf";
        if (age <= 40) {
            imageKey = imageKey + "-small";
        }
        if (isSleeping) {
            imageKey = imageKey + "-sleeping";
        }
        // add fungi when it comes

        return new DisplayInformation(Color.WHITE, imageKey);
    }
}