package classes;

import java.util.ArrayList;
import java.util.Set;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import itumulator.world.Location;
import java.util.Set;
import java.util.Random;
import java.awt.Button;
import java.awt.Color;


public abstract class Nest<animalType extends Animal> implements NonBlocking, Actor, DynamicDisplayInformationProvider {
    protected ArrayList<animalType> animals;
    protected ArrayList<animalType> currentAnimals;
    protected int maxSize;
    protected int timeEmpty;
    protected Class<animalType> animalClass;

    public Nest(int maxSize, Class<animalType> animalClass) {
        this.animals = new ArrayList<animalType>();
        this.currentAnimals = new ArrayList<animalType>();
        this.maxSize = maxSize;
        this.timeEmpty = 0;
        this.animalClass = animalClass;
    }

    void checkForAnimal(World world) {
        Set<Location> set = world.getSurroundingTiles(world.getLocation(this));
        Object onTop = world.getTile(world.getLocation(this));
        if (animalClass.isInstance(onTop) && animals.contains(onTop)) {
            animalType animal = animalClass.cast(onTop);
            currentAnimals.add(animal);
            world.remove(animal);
        }

        for (Location tile : set) {
            Object surrounding = world.getTile(tile);
            if (animalClass.isInstance(surrounding) && animals.contains(surrounding)) {
                animalType animal = animalClass.cast(surrounding);
                currentAnimals.add(animal);
                world.remove(animal);
            }
        }
    }

    void releaseAnimals(World world, ArrayList<Location> pointsOfRelease) {
        Random r = new Random();
        int num;
        ArrayList<Location> neighbours = new ArrayList<>();

        for (animalType animal : currentAnimals) {

            Location randomPoint = pointsOfRelease.get(r.nextInt(pointsOfRelease.size()));

            neighbours = new ArrayList<>(world.getEmptySurroundingTiles(randomPoint));
            int size = neighbours.size();

            if (size > 0) {
                num = r.nextInt(size);
                world.setTile(neighbours.get(num), animal);
            }
        }

        currentAnimals.clear();
    }

    public void addAnimal(animalType animal){
        if (animals.size() < maxSize)
            animals.add(animal); 
    }

    public void removeAnimal(animalType animal){
        animals.remove(animal);
    }

    public Boolean isFull(){
        return animals.size() >= maxSize;
    }

    public Boolean isCurrentlyFull() {
        return currentAnimals.size() >= maxSize;
    }

    public ArrayList<animalType> getCurrentAnimals() {
        return currentAnimals;
    }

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
