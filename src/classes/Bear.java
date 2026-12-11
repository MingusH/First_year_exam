package classes;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;

/*Klassen bear bruges til at instantiere bjørne i programmet. Bear nedarver direkte fra hunter, som nedarver fra Animal. Ved instantiering skal der gives maxEnergy, energyLoss, nutrition og en huntingradius, som fortæller hvor langt den kan se på mappet.*/

public class Bear extends Hunter {
    private Location territory;
    private int territorySize;
    private boolean inTheMood;
    private int moodLevel;

    // --- KONSTRUKTØR ---
    public Bear(){
        super(60,  10, 50, 7);
        super.diet.addAll(Set.of(Berry.class, Rabbit.class, Wolf.class, Carcass.class));
        this.territorySize = 7;
        this.inTheMood = false;
        this.moodLevel = 0;
    }
    
    // --- ACT ---
    @Override 
    public void act(World world) {
        super.act(world);

        // Stopper act hvis dyret er fjernet eller dødt
        if (energy <= 0 || isRemoved) return;

        inTheMoodCounter();

        if(this.territory == null){
            this.territory = l;
        } 

        if(world.isDay()){ //Daglige handlinger for bjørnen
            isSleeping = false;
            
            if(inTheMood && lookForMate(world)){
                eat(world);
            } else {
                if(nearestEdibleInTerritory(world, l, huntingRadius) != null){
                    moveTo(world, nearestEdibleInTerritory(world, l, huntingRadius));
                    eat(world);
                } else {
                    moveAround(world);
                }
            }
            
        } else if (world.isNight()){
            isSleeping = true;
        }
        
        
    }
    

    // --- Metoder ---

    //moveAround er overridet for at prioritere bevægelse i teritoriet.
    @Override
    protected void moveAround(World world) {
        if(world.getDistance(l, territory) <= territorySize){
            Set<Location> neighbours = world.getEmptySurroundingTiles();
            List<Location> list = new ArrayList<>(neighbours);
            
            if(list.size()==0){
                return;
            }

            List<Location> inTerritory = new ArrayList<>();

            for(Location location : list ){
                if(world.getDistance(location, territory) <= this.territorySize){ //Tjekker om locationen er for langt væk fra territory 
                    inTerritory.add(location);
                }
            }

            Random random = new Random();
            
            if(inTerritory.size()>0){
                Location l = inTerritory.get(random.nextInt(inTerritory.size())); // Vælger et tilfældigt tomt felt omkring bjørnen
                world.move(this,l);
            }
        } else {
            moveTo(world, territory);
        }
    }

    //Fortæller hvorvidt bjørnen ønsker at formere sig
    public boolean getMood(){
        return this.inTheMood;
    }

    //Opdaterer løbende counter, og sætter inthemood når over eller lig 40
    private void inTheMoodCounter(){ //Opdater bjørnens inTheMood variabel
        
        if(this.moodLevel < 40){
            this.moodLevel++;
        }

        if(this.moodLevel >= 40){
            inTheMood = true;
        }
    }
    
    // --- MATING SYSTEM ---

    //Bruges for at vilidere hvorvidt bjørne skal kæmpe mod hinanden eller formere sig, hvis værdierne er sandee
    private boolean lookForMate(World world){
        List<Bear> allBears = new ArrayList<>(world.getAll(Bear.class, getAreaFromPointAndRadius(world, l, world.getSize())));
        
        double nearestMateDistance = Double.MAX_VALUE;
        Bear nearestMate = null;
        for(Bear currentMate : allBears){
            if(currentMate.getMood() && nearestMateDistance > world.getDistance(currentMate.getLocation(),l) && currentMate != this){
                nearestMateDistance = world.getDistance(currentMate.getLocation(),l);
                nearestMate = currentMate;
            }
        }
        
        if(nearestMate != null){ //Går mod den nærmeste bjørn
            moveTo(world, nearestMate.getLocation());
            l = world.getLocation(this);
            tryToMate(world, nearestMate);
            return true;
        } else {
            return false;
        }
        
    }

    private void tryToMate(World world, Bear nearestMate){
        Set<Location> neighbours = world.getSurroundingTiles();
        List<Location> list = new ArrayList<>(neighbours);

        Set<Location> freeNeighbours = world.getEmptySurroundingTiles();
        List<Location> freeList = new ArrayList<>(freeNeighbours);

        if(list.contains(nearestMate.getLocation()) && freeList.size() != 0){ //Tjekker om nearestMate er på surroundingTiles
            Random random = new Random();

            Bear bear = new Bear(); //Placerer en ny bjørn tilfældigt omkring denne bjørn
            world.setTile(freeList.get(random.nextInt(freeList.size())), bear);
            
            this.moodLevel = 0;
            this.inTheMood = false;

            nearestMate.moodLevel = 0;
            nearestMate.inTheMood = false;
        }
    }


    // --- JAGT SYSTEM ---
    //Finder den nærmeste edible som er indenfor bjørnens territory (ud fra hunter metode / felter)
    private Location nearestEdibleInTerritory (World world, Location point, int radius){
        ArrayList<Edible> nearEdibles = new ArrayList<>(findNearEdibles(world, point, radius));

        Location nearestEdibleLocation = null;
        double nearestEdibleDistance = Double.MAX_VALUE;
        for(Edible currentEdible : nearEdibles){
            if(world.getDistance(point, world.getLocation(currentEdible)) < nearestEdibleDistance && world.getDistance(territory, world.getLocation(currentEdible)) <= territorySize && currentEdible != this && isInDiet(currentEdible) && currentEdible.canBeEaten()) {
                nearestEdibleDistance = world.getDistance(point, world.getLocation(currentEdible));
                nearestEdibleLocation = world.getLocation(currentEdible);
                
            }
        }
        return nearestEdibleLocation;


    }

    @Override 
    public DisplayInformation getInformation(){
        String imageKey = "bear";
        if (age <= 40){
            imageKey = imageKey + "-small";
        } 
        if (isSleeping){
            imageKey = imageKey + "-sleeping";
        }


        return new DisplayInformation(Color.WHITE, imageKey);
    }
}
