package classes;

import java.util.ArrayList;


public class WolfPack {
    Wolf packLeader;
    ArrayList<Wolf> pack;
    WolfNest nest;

    public WolfPack(){
        pack = new ArrayList<>();
    }

    public void addWolf(Wolf wolf){
        this.pack.add(wolf);
        if (packLeader == null) { // Første ulv der tilføjes bliver leder
            packLeader = wolf;
        }
        wolf.setPack(this); //Sætter ulvens pack
    }

    public void removeWolf(Wolf wolf){
        pack.remove(wolf);
    }

    public Wolf getLeader(){
        return pack.get(0);
    }

    public ArrayList<Wolf> getPack(){
        return pack;
    }

    public void setNest(WolfNest nest){
        this.nest = nest;
    }

    public WolfNest getNest(){
        return nest;
    }
}
