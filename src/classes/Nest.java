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


public abstract class Nest<animalType extends Animal> implements NonBlocking, Actor, DynamicDisplayInformationProvider {
    protected ArrayList<animalType> animals;
    protected ArrayList<animalType> currentAnimals;
    protected int maxSize;
    protected int timeEmpty;
    protected Class<animalType> animalClass;
    protected Boolean hasBred;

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
        if (t > 7) checkForAnimal(world);   // nearby animals go inside at night
        if (t == 15) breedAnimal();        // breed once per night
        // morning: let them out. During the day, keep retrying for animals
        // that couldn't find a free tile on the previous step.
        if (t == 0 || (t <= 7 && !currentAnimals.isEmpty())) {
            ArrayList<Location> points = getReleasePoints(world);
            releaseAnimals(world, points);
        }
    }

    void checkForAnimal(World world) {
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

    public ArrayList<Location> getReleasePoints(World world){
            ArrayList<Location> points = new ArrayList<>();
            points.add(getLocation(world));
            return points;
    }

    void releaseAnimals(World world, ArrayList<Location> pointsOfRelease) {
        Random r = new Random();
        ArrayList<animalType> stillInside = new ArrayList<>();

        for (animalType animal : currentAnimals) {
            Location spot = findFreeTile(world, pointsOfRelease, r);
            if (spot != null) {
                world.setTile(spot, animal);
            } else {
                stillInside.add(animal); // no room: stay inside and retry next step
            }
        }

        hasBred = false;
        currentAnimals.clear();
        currentAnimals.addAll(stillInside);
    }

    // Finds a random empty tile around any of the release points,
    // widening the search radius if the closest tiles are taken.
    private Location findFreeTile(World world, ArrayList<Location> points, Random r) {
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

    public ArrayList<animalType> getBreedingPool(){
        return currentAnimals;
    }

    public void breedAnimal(){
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

    public void createAnimals(int adults){
        for (int i = 0; i < adults / 2 && !isFull(); i++) {
            animalType baby = createAnimal();
            addAnimal(baby);          // baby belongs to this nest
            currentAnimals.add(baby); // baby is inside, released in the morning
        }
    }

    public Nest<animalType> createNest(World world, Location point){
        Nest<animalType> nest = newNest();
        world.setTile(point, nest);
        return nest;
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

    Location getLocation(World world) {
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
