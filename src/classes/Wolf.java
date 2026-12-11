package classes;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;

/*
    Klassen bruges ved instantiering af objekt af typen Wolf. Wolf nedarver direkte fra hunter
    Wolf er automatisk en del af en pack ved oprettelse.
*/

public class Wolf extends Hunter {
    protected WolfPack pack;
    private Location leaderLocation;
    private double maxDistanceFromLeader;

    // --- KONSTRUKTØR ---
    public Wolf() {
        super(100, 10, 40, 6);
        this.maxDistanceFromLeader = 2.5;
        this.diet.add(Carcass.class);
        this.diet.add(Rabbit.class);
        this.threats.add(Wolf.class);
    }

    // --- ACT ---
    @Override
    public void act(World world) {
        super.act(world);
        int t = world.getCurrentTime();

        if (energy <= 0 || isRemoved) return;

        if (t <= 10) {
            
            isSleeping = false;
            super.hunt(world);
            eat(world);
            if(fight(world)) return;
            
            if (isHunting == false && t <= 7) moveAround(world);

        }
        
        if (t > 7 && t < 12) {
            // Kun lederen graver, og kun hvis flokken ikke allerede har en hule
            if (pack.getNest() == null && pack.getLeader() == this) createNewNest(world);
            if (isHunting == false && pack.getNest() != null) moveTo(world, world.getLocation(pack.getNest()));
        }

        if (t >= 12) isSleeping = true; 
    }

    //Laver en nest
    private void createNewNest(World world){
        WolfNest nest = new WolfNest();
        leaderLocation = world.getLocation(pack.getLeader());
        Object nonBlocking = world.getNonBlocking(leaderLocation);
        if (nonBlocking != null) world.delete(nonBlocking);
        world.setTile(leaderLocation, nest);
        for (Wolf wolf: pack.getPack()){
            nest.addAnimal(wolf);
        }
        pack.setNest(nest);
    }

    //Returnerer objektets pack
    public WolfPack getPack() {
    return pack;
    }

    //Override af moveAround, så wolf peger mod leader-location - sikre, at den ikke vandre tilfældigt langt væk
    @Override
    public void moveAround(World world) {
        if (pack.getLeader() == this) { // Hvis denne ulv er packLeader
            super.moveAround(world);
            return;
        }

        // Hvis denne ulv ikke er packLeader
        if (pack.getLeader().isRemoved == true) return;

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

    //Override af die, så objektet også fjernes fra pack
    @Override
    public void die(World world) {
        if (pack.getNest() != null) pack.getNest().removeAnimal(this);
        this.pack.removeWolf(this);
        super.die(world);
    }

    protected void setPack(WolfPack pack) {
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

    //bruges til at definere, om en given ulf er en threat - ved fight-metode i hunter
    @Override
    protected boolean isThreat(Animal animal){
        //Tjekker om Wolf er en del af samme pack
        if (animal instanceof Wolf otherWolf && otherWolf.pack == this.pack) {
            return false;
        }

        //Hvis ikke wolf er i pack, så kaldes isThreat i Hunter
        return super.isThreat(animal);
    }
}