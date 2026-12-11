package classes;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.awt.Color;

/*Klassen bruges ved instantiering af Grass i simulationen. Klassens primære act er at sprede sig over tid. Grass er non-blocking, så dyr kan være på samme lokation */

public class Grass implements NonBlocking, Actor, DynamicDisplayInformationProvider, Edible {

    private int nutrition;

    // --- KONSTRUKTØR ---
    public Grass(){
        nutrition = 5; //Hvad får man ud af at spise græs?
    }

    // --- ACT ---
    @Override
    public void act(World world) {
        grow(world);
    }

    /*  
        ==================================
            Klasse specifikke metoder      
        ================================== 
    */

    //Grass kan altid spises
    @Override
    public boolean canBeEaten() {
        return true;
    }

    @Override
    public int getNutrition() {
        return nutrition;
    }

    @Override
    public void getEaten(World world) {
        world.delete(this);
    }

    //Metoden bruges når græs skal spredes
    private void grow(World world){
        Random r = new Random();
        if (r.nextInt(6) == 1) {
            List<Location> empty_neighbors = new ArrayList<>(); 
            Set<Location> neighbors = world.getSurroundingTiles();

            for (Location l : neighbors) {
                if (!world.containsNonBlocking(l)) {
                    empty_neighbors.add(l);
                }
            }

            if (empty_neighbors.size() == 0) {
                return; // Afslutter act hvis der ikke er nogen ledige felter
            }

            Location randomLocation = empty_neighbors.get(r.nextInt(empty_neighbors.size()));

            world.setTile(randomLocation, new Grass());
        }
    }

    //Græs displayinformation
    @Override 
    public DisplayInformation getInformation(){
        return new DisplayInformation(Color.GREEN, "grass");
    }
}
