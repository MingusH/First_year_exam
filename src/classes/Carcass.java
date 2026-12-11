package classes;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;

/* Klassen bruges til instantiering af nye Carcasses, hvilket f.eks. sker når et dyr dør / bliver dræbt. Det implementerer edible, idet dyr fra hunter skal kunne spise et carcass */

public class Carcass implements Edible, DynamicDisplayInformationProvider, Actor{
    private int size;
    private int startSize;
    private int sporeDistance;
    private boolean isFungi;
    
    // --- KONSTRUKTØRER ---
    public Carcass(){
        this.size = 40;
        this.startSize = this.size;
        this.isFungi = false;
        this.sporeDistance = 10;
    }

    public Carcass(boolean isFungi){
        this.size = 40;
        this.startSize = this.size;
        this.isFungi = isFungi;
        this.sporeDistance = 10;
    }

    public Carcass(int size){
        this.size = size;
        this.startSize = this.size;
        this.isFungi = false;
        this.sporeDistance = 10;
    }

    public Carcass(int size, boolean isFungi){
        this.size = size;
        this.startSize = this.size;
        this.isFungi = isFungi;
        this.sporeDistance = 10;
    }

    // --- ACT ---    
    @Override
    public void act(World world){
        size--;
        if (isFungi && size > 0) {
            size--;
            if (world.getCurrentTime() == 10) spreadFungi(world);
        }
        if (!isFungi && size <= 0) world.delete(this);
        if (size < startSize * -1) world.delete(this);
    }

    // --- METODER ---

    //Bruges til at sprede fungi i carcass
    private void spreadFungi(World world){
        ArrayList<Carcass> carcasses = new ArrayList<>(getAllCarcass(world));
        for (Carcass carcass: carcasses){
            if (world.getDistance(world.getLocation(carcass), world.getLocation(this)) < sporeDistance && !carcass.isFungi){
                carcass.becomeFungi();
            }
        }
    }

    //Returnerer alle carcass i world
    private ArrayList<Carcass> getAllCarcass(World world){
        int size = world.getSize();
        ArrayList<Carcass> carcasses = new ArrayList<>();
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                if (world.getTile(new Location(i, j)) instanceof Carcass c) carcasses.add(c);
            }
        }
        return carcasses;
    }

    public void becomeFungi(){
        isFungi = true;
    }

    public boolean isFungi(){
        return isFungi;
    }
    

    @Override
    public boolean canBeEaten(){
        return true;
    }

    //Nutrition bliver sat alt efter dyret som døde
    @Override
    public int getNutrition(){
        return size;
    }

    //Objektet slettes blot når det spises
    @Override
    public void getEaten(World world){
        world.delete(this);
    }

    @Override
    public DisplayInformation getInformation(){
        if (size >= 0 && size < 20) return new DisplayInformation(Color.RED, "carcass-small");
        if (size < 0 && startSize >= 20 && isFungi) return new DisplayInformation(Color.GRAY, "fungi");
        if (size < 0 && startSize < 20 && isFungi) return new DisplayInformation(Color.GRAY, "fungi-small");
        return new DisplayInformation(Color.RED, "carcass");
    }
}
