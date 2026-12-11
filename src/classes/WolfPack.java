package classes;

import java.util.ArrayList;

//Klassen bruges til at instantiere en pack for wolfs i verdenen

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

    //Fjern en wolf fra pack
    protected void removeWolf(Wolf wolf){
        pack.remove(wolf);
    }

    //Returner den aktuelle leader (altid indeks 0 i arraylisten)
    protected Wolf getLeader(){
        return pack.get(0);
    }

    //Returner listen for pack
    public ArrayList<Wolf> getPack(){
        return pack;
    }

    //Tilknyt pack med bestemt nest
    protected void setNest(WolfNest nest){
        this.nest = nest;
    }

    //Returner aktuel nest for pack
    public WolfNest getNest(){
        return nest;
    }
}
