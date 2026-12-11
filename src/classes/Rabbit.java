package classes;

import java.awt.Color;
import java.util.ArrayList;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;

//Klassen bruges ved instantiering af Rabbit. Nedarver fra animal og spiser græs, som eneste energikilde

public class Rabbit extends Animal {

    private Burrow burrow; // Den hule som kaninen er tilknyttet

    // --- KONSTRUKTØR ---
    public Rabbit() {
        super(30, 5, 20);
        diet.add(Grass.class);
    }

    /*
     * ==================================
     * ACT METODE
     * ==================================
     */

    @Override
    public void act(World world) {
        // Kalder animal act() og tjekker fælles ting
        super.act(world);

        // Stopper act hvis dyret er fjernet eller dødt
        if (energy <= 0 || isRemoved)
            return;

        if (world.getCurrentTime() >= 0 && world.getCurrentTime() <= 7) { // Hvis "dag" så eksekvér følgende:
            isSleeping = false; // Sover ikke
            occupyBurrow(world);
            eat(world); // Kalder superklassens eat
            moveAround(world);
        } else if (world.getCurrentTime() > 7 && world.getCurrentTime() < 12) {
            eat(world);
            if (this.burrow != null) {
                moveTo(world, burrow.getLocation(world));
            } else { // continues to move around and eat after 7 even if no burrow
                occupyBurrow(world);
                moveAround(world);
            }
        }

        if (world.getCurrentTime() >= 12) { // Tjekker om det er nat
            isSleeping = true;
        }
    }

    /*
     * ==================================
     * SPECIFIKKE METODER FOR RABBIT
     * ==================================
     */

    @Override // Overrider superklassen die() - rabbit skal fjernes fra burrow
    public void die(World world) {
        if (burrow != null) {
            burrow.removeAnimal(this);
        }
        super.die(world);
    }

    // Retunerer Burrow

    public Burrow getBurrow(World world) {
        return burrow;
    }

    // Tager en plads i en burrow - hvis rabbit endnu ikke har en plads i en
    public void occupyBurrow(World world) {
        if (this.burrow != null) {
            return;
        }

        ArrayList<Location> list = new ArrayList<>(world.getEmptySurroundingTiles(world.getLocation(this)));
        for (Location tile : list) {
            if (world.getTile(tile) instanceof Burrow b && !b.isFull()) { // Tilføjer hvis ikke fyldt

                burrow = b;
                b.addAnimal(this);
                break; // bryder løkken
            }
        }
    }

    // Ændring af displayinformation
    @Override
    public DisplayInformation getInformation() {
        String imageKey = "rabbit";
        if (age <= 20) {
            imageKey = imageKey + "-small";
        }
        if (isSleeping) {
            imageKey = imageKey + "-sleeping";
        }
        // add fungi when it comes

        return new DisplayInformation(Color.WHITE, imageKey);
    }
}
