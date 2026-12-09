package classes;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;

public class Bear extends Hunter {
    int energyGainBerry;
    int energyGainRabbit;
    int energyGainWolf;
    Location territory;
    int territorySize;
    boolean inTheMood;
    int moodLevel;


    public Bear(){
        this.territorySize = 7;
        super(60,  10, 50, 7);
        super.diet.addAll(Set.of(Berry.class, Rabbit.class, Wolf.class));
        this.inTheMood = false;
        this.moodLevel = 0;
    }
    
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
            
            if(inTheMood){
                lookForMate(world);
                eat(world);
            } else {
                super.hunt(world);
                eat(world);
                
                if (isHunting == false && world.getCurrentTime() <= 7) moveAround(world);
            }
            
        } else if (world.isNight()){
            isSleeping = true;
        }
        
        
    }
    
    @Override
    public void moveAround(World world) {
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
        // add fungi when it comes


        return new DisplayInformation(Color.WHITE, imageKey);
    }

    public boolean getMood(){
        return this.inTheMood;
    }

    public void inTheMoodCounter(){ //Opdater bjørnens inTheMood variabel
        
        if(this.moodLevel < 40){
            inTheMood = false;
            this.moodLevel++;
        }

        if(this.moodLevel >= 40){
            inTheMood = true;
        }
    }
    
    public void lookForMate(World world){
        List<Bear> allBears = new ArrayList<>(world.getAll(Bear.class, getAreaFromPointAndRadius(world, l, world.getSize()))); //Opretter en ArrayList med alle bjørne
        
        double nearestMateDistance = Double.MAX_VALUE;
        Bear nearestMate = null;
        for(Bear currentMate : allBears){
            if(currentMate.getMood() && nearestMateDistance > world.getDistance(currentMate.getLocation(),l) && currentMate != this){ //Finder den nærmeste bjørn som også er in the mood
                nearestMateDistance = world.getDistance(currentMate.getLocation(),l);
                nearestMate = currentMate;
            }
        }
        
        if(nearestMate != null){ //Går mod den nærmeste bjørn
            System.out.println(1);
            moveTo(world, nearestMate.getLocation());
            l = world.getLocation(this);
            tryToMate(world, nearestMate);
        }
        
        


    }

    public void tryToMate(World world, Bear nearestMate){
        Set<Location> neighbours = world.getSurroundingTiles();
        List<Location> list = new ArrayList<>(neighbours);

        Set<Location> freeNeighbours = world.getEmptySurroundingTiles();
        List<Location> freeList = new ArrayList<>(freeNeighbours);

        if(list.contains(nearestMate.getLocation()) && freeList.size() != 0){ //Tjekker om nearestMate er på surroundingTiles
            Random random = new Random();

            Bear bear = new Bear(); //Placerer en ny bjørn tilfældigt omkring denne bjørn
            world.setTile(freeList.get(random.nextInt(freeList.size())), bear);

            this.moodLevel = 0;
        }
    }

}
