package classes;

import java.util.ArrayList;
import java.util.Random;

import itumulator.world.World;
import itumulator.world.Location;

//Kaninernes hule

public class Burrow extends Nest<Rabbit> {
    
    private ArrayList<Burrow> tunnel;

    // --- KONSTRUKTØR ---
    public Burrow() {
        super(20, Rabbit.class);
        this.tunnel = new ArrayList<>();
        tunnel.add(this);
    }

    // --- ACT ---
    @Override
    public void act(World world) {
        super.act(world);
        //lav en ny, når tiden passer
        if (currentAnimals.size() >= maxSize - 5 && world.getCurrentTime() == 19) {
            Location randomLocation = world.getRandomLocation(true);
            if (randomLocation != null){
                Nest<Rabbit> nest = createNest(world, randomLocation);
                if (nest instanceof Burrow b) {
                    tunnel.add(b); b.connectTunnel(this.tunnel);
                }
            }
        }
    }


    // --- METODER ---
    @Override
    public void createAnimals(int adults) {
        if (adults < 2) return;
        int amount = new Random().nextInt(5) + 4;
        for (int i = 0; i < amount && !isFull(); i++){
            Rabbit baby = createAnimal();
            addAnimal(baby);
            currentAnimals.add(baby);
        }
    }

    protected  void connectTunnel(ArrayList<Burrow> tunnel) {
        this.tunnel = tunnel;
    }

    protected ArrayList<Burrow> getTunnel(){
        return tunnel;
    }

    //Brug når der skal frigives kaniner
    @Override 
    protected ArrayList<Location> getReleasePoints(World world){
        ArrayList<Location> points = new ArrayList<>();

        for (Burrow burrow: tunnel){
            points.add(world.getLocation(burrow));
        }

        return points;
    }

    @Override
    protected ArrayList<Rabbit> getBreedingPool() {
        ArrayList<Rabbit> pool = new ArrayList<>();
        for (Burrow b : tunnel) {
            pool.addAll(b.getCurrentAnimals());
        }
        return pool;
    }

    @Override 
    protected Burrow newNest(){
        return new Burrow();
    }

    @Override
    protected Rabbit createAnimal() {
        return new Rabbit();
    }
}
