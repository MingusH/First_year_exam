package classes;

import java.util.ArrayList;
import java.util.Set;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import itumulator.world.Location;
import java.util.Random;
import java.awt.Color;

//Vores abstrakte nest-klasse bruges ved instantiering af et Nest sub-klasse-objekt.
//Klassen samler basale felter og metoder, som bruges for både burrow og WolfNest.

public abstract class Nest<animalType extends Animal> implements NonBlocking, Actor, DynamicDisplayInformationProvider {
    protected ArrayList<animalType> animals;
    protected ArrayList<animalType> currentAnimals;
    protected int maxSize;
    protected int timeEmpty;
    protected Class<animalType> animalClass;
    protected Boolean hasBred;


    // --- KONSTRUKTØR ---
    public Nest(int maxSize, Class<animalType> animalClass) {
        this.animals = new ArrayList<animalType>();
        this.currentAnimals = new ArrayList<animalType>();
        this.maxSize = maxSize;
        this.timeEmpty = 0;
        this.animalClass = animalClass;
        this.hasBred = false;
    }

    @Override
    public void act(World world) {
        int t = world.getCurrentTime();
        if (t > 7) checkForAnimal(world);
        if (t == 15) breedAnimal();
        if (t == 0 || (t <= 7 && !currentAnimals.isEmpty())) {
            ArrayList<Location> points = getReleasePoints(world);
            releaseAnimals(world, points);
        }
    }

    //Tjekker omkringliggende lokationer for animals og tilføjer dem til currentAnimals
    protected void checkForAnimal(World world) {
        Set<Location> set = world.getSurroundingTiles(world.getLocation(this));
        Object onTop = world.getTile(getLocation(world));
        if (animalClass.isInstance(onTop) && animals.contains(onTop)) {
            animalType animal = animalClass.cast(onTop);
            currentAnimals.add(animal);
            world.remove(animal);
            animal.isRemoved = true;
        }

        for (Location tile : set) {
            Object surrounding = world.getTile(tile);
            if (animalClass.isInstance(surrounding) && animals.contains(surrounding)) {
                animalType animal = animalClass.cast(surrounding);
                currentAnimals.add(animal);
                world.remove(animal);
                animal.isRemoved = true;
            }
        }
    }

    //Finder steder, hvor dyr kan sættes fri - kan kaldes i act når dyr skal ud om morgenen
    protected ArrayList<Location> getReleasePoints(World world){
            ArrayList<Location> points = new ArrayList<>();
            points.add(getLocation(world));
            return points;
    }

    //frigiv dyr (om morgenen)
    protected void releaseAnimals(World world, ArrayList<Location> pointsOfRelease) {
        Random r = new Random();
        ArrayList<animalType> stillInside = new ArrayList<>();

        for (animalType animal : currentAnimals) {
            Location spot = findFreeTile(world, pointsOfRelease, r);
            if (spot != null) {
                world.setTile(spot, animal);
            } else {
                stillInside.add(animal); // ingen plads? prøver igen næste step
            }
        }

        hasBred = false;
        currentAnimals.clear();
        currentAnimals.addAll(stillInside);
    }

    //Finder en tom tile i området
    protected Location findFreeTile(World world, ArrayList<Location> points, Random r) {
        for (int radius = 1; radius <= 3; radius++) {
            ArrayList<Location> free = new ArrayList<>();
            for (Location p : points) {
                for (Location l : world.getSurroundingTiles(p, radius)) {
                    if (world.isTileEmpty(l) && !free.contains(l)) free.add(l);
                }
            }
            if (!free.isEmpty()) return free.get(r.nextInt(free.size()));
        }
        return null;
    }

    //Returnerer animals i nest
    protected ArrayList<animalType> getBreedingPool(){
        return currentAnimals;
    }

    //Bruges til at formere dyr i nest
    protected void breedAnimal(){
        if (hasBred) return;

        int adults = 0;
        for (animalType a: getBreedingPool()){
            if (a.isAdult()){
                adults++;
            }
        }

    createAnimals(adults);
        hasBred = true;
    }

    protected void createAnimals(int adults){
        for (int i = 0; i < adults / 2 && !isFull(); i++) {
            animalType baby = createAnimal();
            addAnimal(baby); 
            currentAnimals.add(baby);
        }
    }

    protected Nest<animalType> createNest(World world, Location point){
        Nest<animalType> nest = newNest();
        world.setTile(point, nest);
        return nest;
    }

    //Tilføj dyr til nest
    protected void addAnimal(animalType animal){
        if (animals.size() < maxSize)
            animals.add(animal); 
    }

    protected void removeAnimal(animalType animal){
        animals.remove(animal);
    }

    //Tjekekr om Nest har nået sit max
    protected Boolean isFull(){
        return animals.size() >= maxSize;
    }

    protected Boolean isCurrentlyFull() {
        return currentAnimals.size() >= maxSize;
    }

    //returnerer en liste med animals i nest
    public ArrayList<animalType> getCurrentAnimals() {
        return currentAnimals;
    }

    //Returnerer objektets lokation
    protected Location getLocation(World world) {
        return world.getLocation(this);
    }

    protected abstract animalType createAnimal();

    protected abstract Nest<animalType> newNest();

    public DisplayInformation getInformation() {
    switch (animalClass.getSimpleName()) {
        case "Rabbit":
            return new DisplayInformation(Color.BLACK, "hole-small");
        case "Wolf":
            return new DisplayInformation(Color.BLACK, "hole");
        case "Bear":
            return new DisplayInformation(Color.RED);
        default:
            return new DisplayInformation(Color.RED);
        }
    }
}
