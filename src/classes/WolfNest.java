package classes;

import itumulator.world.World;

//Vores klasse, som bruges til at instantiere en wolfnest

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
