package classes;

import itumulator.world.World;

public class BearTerritory extends Nest<Bear>{

    public BearTerritory(){
        super(3, Bear.class);
    }

    @Override
    public void act(World world) {
        super.act(world);
    }

    @Override 
    protected BearTerritory newNest(){
        return new BearTerritory();
    }

    @Override
    protected Bear createAnimal(){
        return new Bear();
    }
}
