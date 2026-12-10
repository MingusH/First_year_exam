package classes;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.simulator.Actor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Random;

import itumulator.executable.DisplayInformation;

import itumulator.world.World;
import itumulator.executable.DynamicDisplayInformationProvider;


//Animal: Er superklasse for alle dyr i world - hunter nedarver direkte fra denne klasse

public abstract class Animal implements Actor, DynamicDisplayInformationProvider, Edible {
    // Status for dyr
    protected Boolean isSleeping;

    // Atributter for dyr
    protected int age; // Alder for dyr
    protected Location l; // Dyret lokation (opdateres ved act)

    protected int energy; // Aktuelle energi
    protected int maxEnergy; // Maksimal energi
    protected int energyLoss; // Energi mistet ved age()
    protected int nutrition; // Mængde af næring som et andet dyr indtager når spist - defineres i dyrets
                             // egen class

    protected boolean isRemoved; // er dyret fjernet fra map? f.eks. når animal-objektet er i en hule.
    protected Set<Class<? extends Edible>> diet; // Definere hvad som et dyr kan spise
    protected Boolean isAdult;

    // Animal konstruktør
    public Animal(int maxEnergy, int energyLoss, int nutrition) {
        this.age = 0; // Alle dyr har en alder på 0 ved instanstiering

        this.isSleeping = false;
        this.isRemoved = true; // Som udgangspunkt ikke på world ved instansering - kræver lokation på map
        this.diet = new HashSet<>(); // Diet initialiseres til ny instans her for læsbarhed.

        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy; // Sætter automatisk energy på baggrund af maxEnergy
        this.nutrition = nutrition;
        this.energyLoss = energyLoss; // ved age()
    }

    /*
     * ==================================
     * ACT METODE
     * ==================================
     */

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

    /*
     * ==================================
     * FÆLLES METODER FOR ANIMALS
     * ==================================
     */

    // Age-metode, som eksekveres for hvert act-kald
    public void age() {
        age++;
        energy--;
        if (age % 20 == 0) { // pr. døgn
            maxEnergy = maxEnergy - energyLoss; // skal måske ændres?
            energy = energy - energyLoss;
        }
        if (age > 20){
            isAdult = true;
        }
    }

    // Die-metode, som sletter dyr fra verden
    public void die(World world) {
        try {
            l = world.getLocation(this);
            isRemoved = false;
        } catch (IllegalArgumentException e) {
            isRemoved = true;
        }
        
        world.delete(this);
        if (!isRemoved) world.setTile(l, new Carcass(nutrition));
    }

    // EAT METODE for alle dyr
    protected void eat(World world) {
        Location currentLocation = world.getLocation(this); //Finder aktuel lokation
        Object nonBlockingObject = world.getNonBlocking(currentLocation); //Ser om der er nonblocking element på lokation
        if (nonBlockingObject instanceof Edible edible) { //Tjekker om nonblocking implementerer edible
            eat(edible, world); //Hvis ja, så spises den
        }

        for (Location tile : world.getSurroundingTiles(currentLocation)) {
            Object object = world.getTile(tile);
            if (object instanceof Edible edible && !(object instanceof NonBlocking)) {
                eat(edible, world);
                break;
            }
        }

        
        
    }

    private void eat(Edible food, World world) {
        
        if (!isInDiet(food) || !food.canBeEaten()) {
            return;
        }

        int nutritionValue = food.getNutrition();
        food.getEaten(world);
        gainNutrition(nutritionValue);
    }

    protected boolean isInDiet(Edible food){
        // Midlertidig sandhedsværdi for hvorvidt vores food er i diet (for vores dyr)
            boolean inDiet = false;
            //gennemløber diet
            for (Class<? extends Edible> type : diet) {
                //Tjekker om den aktuelle food er i diet
                if (type.isInstance(food)) {
                    inDiet = true;
                    break;
                }
            }

            return inDiet; //returnerer værdien
    }

    // Tilføjer indtaget næring
    private void gainNutrition(int addedEnergy) {
        if (energy < maxEnergy) { // Ændrer energiniveau for at spise.
            if (this.maxEnergy - this.energy > addedEnergy) {
                this.energy = this.energy + addedEnergy;
            } else {
                this.energy = this.maxEnergy;
            }
        }
    }

    // === Edible methods ===

    // Bliver spist og fjerner dyret fra verdenen
    @Override
    public void getEaten(World world) {
        die(world);
    }

    @Override
    public boolean canBeEaten() {
        return true;
    }

    @Override
    public int getNutrition() {
        return this.nutrition;
    }

    public boolean getSleep(){
        return isSleeping;
    }

        // === Action methods ===

    // Gør det muligt for dyr at rykke til specifikt felt
    protected void moveTo(World world, Location to) {

        // Finder tiles
        ArrayList<Location> neighbours = new ArrayList<>(world.getEmptySurroundingTiles(l));

        // Finder korteste vej fra lokation til ønsket lokation "to"
        double shortestDistance = world.getDistance(to, l);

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

    // Ryk til en tilfældig tom plads omkring nuværend elokation
    protected void moveAround(World world) {
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        List<Location> list = new ArrayList<>(neighbours);
        Random random = new Random();

        if (list.size() > 0) {
            l = list.get(random.nextInt(list.size())); // Vælger et tilfældigt tomt felt omkring kaninen
            world.move(this, l);
        }
    }

    // Getters for animals:
    public int getAge() {
        return age;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public Location getLocation() {
        return l;
    }

    public Boolean isAdult(){
        return age > 20;
    }

    // Displayinformation - skal overrides i subklasser
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(null);
    }

}
