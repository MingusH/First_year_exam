package classes;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import java.awt.Color;

public class Carcass implements Edible, DynamicDisplayInformationProvider, Actor{
    int size;
    int start_size;
    boolean isFungi;

    public Carcass(){
        this.size = 40;
        this.start_size = this.size;
        this.isFungi = false;
    }

    public Carcass(boolean isFungi){
        this.size = 40;
        this.start_size = this.size;
        this.isFungi = isFungi;
    }

    public Carcass(int size){
        this.size = size;
        this.start_size = this.size;
        this.isFungi = false;
    }

    public Carcass(int size, boolean isFungi){
        this.size = size;
        this.start_size = this.size;
        this.isFungi = isFungi;
    }

    @Override
    public void act(World world){
        size--;
        if (isFungi && size > 0) size--;
        if (size < start_size * -1) world.delete(this);
    }

    public void spreadFungi(){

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
        if (size >= 0 && size < 20) return new DisplayInformation(Color.RED, "carcass-small");
        if (size < 0 && start_size > 20) return new DisplayInformation(Color.GRAY, "fungi");
        if (size < 0 && start_size < 20) return new DisplayInformation(Color.GRAY, "fungi-small");
        return new DisplayInformation(Color.RED, "carcass");
    }
}
