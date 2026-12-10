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

public class WolfNest extends Nest<Wolf> {
    
    // --- KONSTRUKTØR ---
    public WolfNest(){
        super(6, Wolf.class);
    }

    // --- ACT ---
    @Override 
    public void act(World world){
        super.act(world);

    }

    // --- METODER ---
    @Override 
    protected WolfNest newNest(){
        return new WolfNest();
    }

    @Override 
    protected Wolf createAnimal(){
        Wolf baby = new Wolf();
        currentAnimals.get(0).pack.addWolf(baby);
        return baby;
    }
}
