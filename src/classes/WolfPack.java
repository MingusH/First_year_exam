package classes;

import java.util.ArrayList;

//Vores klasse til at lave en pack (for wolf)

public class WolfPack {
    protected Wolf packLeader;
    protected ArrayList<Wolf> pack;
    protected WolfNest nest;

    // --- KONSTRUKTØR ---
    public WolfPack(){
        pack = new ArrayList<>();
    }

    // --- METODER ---
    public void addWolf(Wolf wolf){
        this.pack.add(wolf);
        if (packLeader == null) { // Første ulv der tilføjes bliver leder
            packLeader = wolf;
        }
        wolf.setPack(this); //Sætter ulvens pack
    }

    protected void removeWolf(Wolf wolf){
        pack.remove(wolf);
    }

    protected Wolf getLeader(){
        return pack.get(0);
    }

    public ArrayList<Wolf> getPack(){
        return pack;
    }

    protected void setNest(WolfNest nest){
        this.nest = nest;
    }

    public WolfNest getNest(){
        return nest;
    }
}
