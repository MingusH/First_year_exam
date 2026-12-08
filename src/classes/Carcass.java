package classes;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import java.awt.Color;

public class Carcass implements Edible, DynamicDisplayInformationProvider, Actor{
    int size;

    public Carcass(int size){
        this.size = size;
    }

    @Override
    public void act(World world){
        size--;
        if (size <= 0) world.delete(this);
    }

    @Override
    public boolean canBeEaten(){
        return true;
    }

    @Override
    public int getNutrition(){
        return size;
    }

    @Override
    public void getEaten(World world){
        world.delete(this);
    }

    @Override
    public DisplayInformation getInformation(){
        if (size < 20) return new DisplayInformation(Color.RED, "carcass-small");
        return new DisplayInformation(Color.RED, "carcass");
    }
}
