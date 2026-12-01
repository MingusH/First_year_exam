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
    private Boolean rabbitBirthed;

    public Burrow() {
        super(4, Rabbit.class);
        this.tunnel = new ArrayList<>();
        tunnel.add(this);
        this.rabbitBirthed = false;
    }

    @Override
    public void act(World world) {
        if (world.getCurrentTime() > 7) {
            checkForAnimal(world);
        }

        if (world.getCurrentTime() == 0) {
            releaseRabbits(world);
            for (Burrow burrow: tunnel){
                burrow.setBirthed(false);
            } 
        }

        if (world.getCurrentTime() == 15 && !rabbitBirthed) {
            for (int i = 0; i < breedRabbits(); i++) {
                birthRabbit();
            }
            for (Burrow burrow : tunnel) {
                burrow.setBirthed(true);
            }
        }

        if (isCurrentlyFull() && world.getCurrentTime() == 19) {
            digBurrow(world);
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

    int breedRabbits() {
        int count = 0;
        for (Burrow burrow : tunnel) {
            for (Rabbit rabbit : burrow.getCurrentAnimals()) {
                if (rabbit.getAge() >= 20) {
                    count++;
                }
            }
        }
        return count / 2;
    }

    void birthRabbit() {
        currentAnimals.add(new Rabbit());
    }


    void releaseRabbits(World world){
        ArrayList<Location> points = new ArrayList<>();

        for (Burrow burrow: tunnel){
            points.add(world.getLocation(burrow));
        }

        super.releaseAnimals(world, points);
    }

    Location getLocation(World world) {
        return world.getLocation(this);
    }

    public void connectTunnel(ArrayList<Burrow> tunnel) {
        this.tunnel = tunnel;
    }

    public void setBirthed(Boolean bool) {
        this.rabbitBirthed = bool;
    }

}
