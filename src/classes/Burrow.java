package classes;

import java.util.ArrayList;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.util.ArrayList;
import itumulator.world.Location;
import java.util.Set;
import java.util.Random;
import java.awt.Button;
import java.awt.Color;

public class Burrow extends Nest<Rabbit> {
    
    private ArrayList<Burrow> tunnel;

    public Burrow() {
        super(5, Rabbit.class);
        this.tunnel = new ArrayList<>();
        tunnel.add(this);
    }

    @Override
    public void act(World world) {
        super.act(world);
        if (isCurrentlyFull() && world.getCurrentTime() == 19) {
            Nest<Rabbit> nest = createNest(world, world.getRandomLocation(true));
            if (nest instanceof Burrow b) b.connectTunnel(this.tunnel);
        }
    }

    

    void digBurrow(World world) {
        Location l = world.getRandomLocation(true);
        if (l == null){
            return;
        }

        world.setTile(l, new Burrow());
        if (world.getNonBlocking(l) instanceof Burrow b) {
            tunnel.add(b);
            b.connectTunnel(tunnel);
        }
    }

    public void connectTunnel(ArrayList<Burrow> tunnel) {
        this.tunnel = tunnel;
    }

    public ArrayList<Burrow> getTunnel(){
        return tunnel;
    }

    @Override 
    public ArrayList<Location> getReleasePoints(World world){
        ArrayList<Location> points = new ArrayList<>();

        for (Burrow burrow: tunnel){
            points.add(world.getLocation(burrow));
        }

        return points;
    }

    @Override
    public ArrayList<Rabbit> getBreedingPool() {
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
