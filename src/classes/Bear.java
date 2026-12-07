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
    double territorySize;
    boolean inTheMood;


    public Bear(){
        super(60,  10, 10, 15);
        super.diet.addAll(Set.of(Berry.class, Rabbit.class, Wolf.class));
        this.inTheMood = false;
        territorySize = 15;
    }
    
    @Override 
    public void act(World world) {
        super.age();

        if(energy <= 0){
            die(world);
            return;
        }

        inTheMoodCounter();

        try{
            l = world.getLocation(this);
        }catch(IllegalArgumentException e){
            return;
        }

        if(this.territory == null){
            this.territory = l;
        } 

        if(world.isDay()){ //Hvis det er morgen eller eftermiddag, så går kaninen rundt
            isSleeping = false;
            eat(world);

            if(inTheMood){
                lookForMate(world);
            } else {
                moveAround(world);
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
            if(Math.hypot(location.getX() - territory.getX(), location.getY() - territory.getY()) <= this.territorySize){ //Tjekker om locationen er for langt væk fra territory 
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
    public void eat(World world) {
        super.eat(world);

        Set<Location> neighbours = world.getSurroundingTiles(l);
        List<Location> list = new ArrayList<>(neighbours);

        for(Location location : list){
            
            switch (world.getTile(location)) {
                case Berry eatenBerry when eatenBerry.canBeEaten():
                    eatenBerry.getEaten(world); //Opdaterer berry bush til ikke at have bær
                    gainNutrition(energyGainBerry); //Tilføjer næring til energiniveau
                    
                    break;
                
                case Rabbit eatenRabbit:
                    eatenRabbit.getEaten(world); //Fjerner kaninen fra verdenen
                    gainNutrition(energyGainRabbit); //Tilføjer næring til energiniveau

                    break;

                case Wolf eatenWolf:
                    eatenWolf.getEaten(world); //Fjerner ulv fra verdenen
                    gainNutrition(energyGainWolf); //Tilføjer næring til energiniveau

                    break;
                case null:
                    break;

                default:
                    break;
            }
            
        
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
        if(this.age > 40 && !inTheMood && this.energy > 30){
            inTheMood = true;
            System.out.println(1);
        }
    }
    
    public void lookForMate(World world){
        List<Bear> allBears = new ArrayList<>(world.getAll(Bear.class, getAreaFromPointAndRadius(world, l, world.getSize()))); //Opretter en ArrayList med alle bjørne
        
        double nearestMateDistance = Double.MAX_VALUE;
        Bear nearestMate = null;
        for(Bear currentMate : allBears){
            if(currentMate.getMood() && nearestMateDistance > world.getDistance(currentMate.getLocation(),l)){ //Finder den nærmeste bjørn som også er in the mood
                nearestMateDistance = world.getDistance(currentMate.getLocation(),l);
                nearestMate = currentMate;
            }
        }
        
        if(nearestMate != null){ //Går mod den nærmeste bjørn
            moveTo(world, nearestMate.getLocation());
        }
        
        tryToMate(world, nearestMate);
        System.out.println(2);

    }

    public void tryToMate(World world, Bear nearestMate){
        Set<Location> neighbours = world.getSurroundingTiles();
        List<Location> list = new ArrayList<>(neighbours);

        if(list.contains(nearestMate.getLocation())){ //Tjekker om nearestMate er på surroundingTiles
            Set<Location> freeNeighbours = world.getSurroundingTiles();
            List<Location> freeList = new ArrayList<>(freeNeighbours);

            Random random = new Random();

            Bear bear = new Bear(); //Placerer en ny bjørn tilfældigt omkring denne bjørn
            world.setTile(freeList.get(random.nextInt(freeList.size())), bear);
            
        }
    }

}
