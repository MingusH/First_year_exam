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

    public Wolf() {
        super(30);
        this.food.add("Rabbit");
        this.energyGain = 10; // Af kød
        this.energyLoss = 5;
        this.maxDistanceFromLeader = 2.5;
        this.huntingRadius = 10;
    }

    @Override
    public void act(World world) {
        super.act(world);

        // Stopper act hvis dyret er fjernet eller dødt
        if (energy <= 0 || isRemoved)
            return;

        System.out.println("WOLF ACT");

        if (world.isDay()) {
            //moveAround(world);
            super.hunt(world);
            eat(world);
            System.out.println("WOLF HUNT");
            isSleeping = false;
        } else if (world.isNight()) {
            isSleeping = true;
        }

        try {
            l = world.getLocation(this);
        } catch (IllegalArgumentException e) {
            return;
        }

    }

    // OVERRIDE - Sørge for, at ulven bevæger sig i forhold til flokken:
    @Override 
    public void eat(World world) {
        Set<Location> surrondingTiles = world.getSurroundingTiles(l);
        
        for (Location tile : surrondingTiles)
            if (world.getTile(tile) instanceof Rabbit) { // Tjekker om der er en rabbit
                world.delete(world.getTile(tile)); //Sletter rabbit

                System.out.println("SLETTET RABBIT");
                
                gainNutrition(energyGain);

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
        if (Math.hypot(l.getX() - leaderLocation.getX(),
                l.getY() - leaderLocation.getY()) >= this.maxDistanceFromLeader) { // Hvis den er for langt væk fra pack leader
            moveTo(world, leaderLocation);

        } else { // hvis den er inden for godkendt radius
            Set<Location> neighbours = world.getEmptySurroundingTiles();
            List<Location> list = new ArrayList<>(neighbours);

            if (list.size() == 0) {
                return;
            }

            List<Location> inTerritory = new ArrayList<>();

            for (Location location : list) {
                if (Math.hypot(location.getX() - leaderLocation.getX(),
                        location.getY() - leaderLocation.getY()) <= this.maxDistanceFromLeader) { // Tjekker om locationen er for langt væk fra territory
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