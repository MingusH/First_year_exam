package classes;

import itumulator.world.Location;
import itumulator.simulator.Actor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Random;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.World;

public abstract class Animal implements Actor, DynamicDisplayInformationProvider, Edible {
    // Status for dyr
    protected Boolean isSleeping;

    // Atributter for dyr
    protected int age; // Alder for dyr
    protected int maxEnergy; // Maksimal energi
    protected int energy; // Energi ved start
    protected int energyGainGrass; //Når grass bliver spist
    protected int energyGain; // Når eat() kaldes
    protected int energyLoss; // Energi mistet ved age()
    protected int nutrition; // Mængde af næring som et andet dyr indtager når spist - defineres i dyrets egen class
    protected boolean isRemoved; // er dyret fjernet fra map? f.eks. når det er i en hule.
    protected Location l; // Dyret lokation (opdateres ved act)
    protected Set<Class<? extends Edible>> diet; //Definere hvad som et dyr kan spise
    
    //Animal konstruktør
    public Animal(int maxEnergy) {
        this.age = 0; // Alle dyr har en alder på 0 ved instanstiering
        this.isSleeping = false;
        this.isRemoved = true;
        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy; // Sætter automatisk energy på baggrund af maxEnergy
    }

    // FÆLLES ACT METODE, SOM SKAL KALDES MED SUPER.ACT()
    public void act(World world) {

        // Kalder age for hvert act
        age();

        // Tjekker om dyret har mistet al energi - og derved dør
        if (energy <= 0) {
            die(world);
            return;
        }

        // Opdaterer lokationen for dyret ved hvert act
        try {
            l = world.getLocation(this);
            isRemoved = false;
        } catch (IllegalArgumentException e) {
            isRemoved = true;
        }
    }

    // FÆLLES METODER FOR ANIMALS

    // Age-metode, som eksekveres for hvert act-kald
    public void age() {
        age++;
        energy--;
        if (age % 20 == 0) {
            maxEnergy = maxEnergy - energyLoss;
            energy = energy - energyLoss;
        }
    }

    // Die-metode, som sletter dyr fra verden
    public void die(World world) {
        world.delete(this);
    }

    //Eat funktion - GRASS
    public void eat(World world) {
        if (world.getNonBlocking(l) instanceof Grass) { // Tjekker om der er grass den kan spise.
            Object eatenGrass = world.getNonBlocking(l);
            world.delete(eatenGrass); //Sletter græs på lokationen l fra verdenen
                gainNutrition(energyGainGrass);
        }

        
        
    }

    //Tilføjer indtaget næring
    public void gainNutrition(int addedEnergy){
        if(energy < maxEnergy){ //Ændrer energiniveau for at spise.
            if(this.maxEnergy - this.energy > addedEnergy){
                this.energy = this.energy + addedEnergy;
            } else {
                this.energy = this.maxEnergy;
            } 
        }
    } 
    
    // === Edible methods ===
    
    //Bliver spist og fjerner dyret fra verdenen
    @Override 
    public void getEaten(World world){
        die(world);
    }

    @Override
    public boolean canBeEaten(){
        return this.canBeEaten();
    }

    @Override
    public int getNutrition(){
        return this.nutrition;
    }
    

    //Move to - nyt felt
    public void moveTo(World world, Location to) {

        ArrayList<Location> neighbours = new ArrayList<>(world.getEmptySurroundingTiles(l)); // Finder tomme pladser omkring nuverende lokation

        double shortestDistance = world.getDistance(to, l); //Finder den lige afstand fra dyrest lokaltion (l) til målet (to)
        Location closestLocation = l;
        for (Location loc : neighbours) {
            double distance = world.getDistance(to, loc);
            if (distance < shortestDistance) {
                shortestDistance = distance;
                closestLocation = loc;
            }
        }

        if (!closestLocation.equals(l)) {
            world.move(this, closestLocation);
        }
    }

    //Ryk til en tilfældig tom plads omkring nuværend elokation
    public void moveAround(World world) {
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        List<Location> list = new ArrayList<>(neighbours);
        Random random = new Random();

        if (list.size() > 0) {
            l = list.get(random.nextInt(list.size())); // Vælger et tilfældigt tomt felt omkring kaninen
            world.move(this, l);
        }
    }


    //retunér nuværende alder
    public int getAge() {
        return age;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public Location getLocation(){
        return l;
    }

    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(null);
    }

}
