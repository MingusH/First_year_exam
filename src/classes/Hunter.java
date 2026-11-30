package classes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import itumulator.world.World;
import itumulator.world.Location;

//Klasse til at samle fællesmetoder for rovdyrene (ulv + bjørn)
public class Hunter extends Animal {

    int huntingRadius;
    
    public Hunter(int maxEnergy){
        super(maxEnergy);

    }

    public ArrayList<Location> getAreaFromPointAndRadius(World world, Location point, int radius){
        ArrayList<Location> area = new ArrayList<>();
        Location loc;

        for (int i = 0; i < world.getSize(); i++){
            for (int j = 0; j < world.getSize(); j++){
                
                loc = new Location(i, j);

                if (world.getDistance(loc, point) < radius){
                    area.add(loc);
                }
            }   
        }
        return area;
    }

    public ArrayList<Animal> findNearAnimals(World world, Location point, int radius){
        return new ArrayList<Animal>(world.getAll(Animal.class, getAreaFromPointAndRadius(world, point, radius)));
    }



}
