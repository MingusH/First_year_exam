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


//Animal: Er superklasse for alle dyr i world - hunter nedarver direkte fra denne klasse. Ved implementering af nye dyr extends direkte fra Animal

public abstract class Animal implements Actor, DynamicDisplayInformationProvider, Edible {
    protected Boolean isSleeping;

    // Fælles-atributter for alle dyr
    protected int age; 
    protected Location l;

    protected int energy;
    protected int maxEnergy;
    protected int energyLoss;
    protected int nutrition; 

    protected boolean isRemoved; //Bruges når animal skal fjernes fra map, men ikke fra den overordnede world.

    protected Set<Class<? extends Edible>> diet; //Definerer hvad den givne type definerer som bytte/spiselige objekter

    protected Boolean isAdult;

    // Animal konstruktør - Alle subklasser skal give maxEnergy, energyLoss og nutrition
    public Animal(int maxEnergy, int energyLoss, int nutrition) {
        this.age = 0;

        this.isSleeping = false;
        this.isRemoved = true;
        this.diet = new HashSet<>();

        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy;
        this.nutrition = nutrition;
        this.energyLoss = energyLoss;
    }

    /*
     * ==================================
     * ACT METODE
     * ==================================
     */

    //Superklassens act bliver kaldt for alle subklasser, men subklasser vil ofte override og implementere klassespecifikke handlinger.
    public void act(World world) {

        age();

        if (energy <= 0) {
            die(world);
            return;
        }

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

    // Age-metode, som øger alderen og sørger for at energien falder (Samt max-energy)
    public void age() {
        age++;
        energy--;
        if (age % 20 == 0) { // pr. døgn
            maxEnergy = maxEnergy - energyLoss;
            energy = energy - energyLoss;
        }
        if (age > 20){
            isAdult = true;
        }
    }

    // Die-metode, som sletter dyr fra verden (og fjerner fra.map). Lokationen bliver erstattet med et Carcass, som bruger nutrition til størrelse/varighed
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

    // Fælles eat-metode, som bruges af alle Animals. Metoden tager selv højde for lokation, objekt i edible og fører efter tjekket videre til den private eat-metode.
    protected void eat(World world) {
        Location currentLocation = world.getLocation(this); //Finder aktuel lokation
        Object nonBlockingObject = world.getNonBlocking(currentLocation); //Ser om der er nonblocking element på lokation
        if (nonBlockingObject instanceof Edible edible) { //Tjekker om nonblocking implementerer edible
            eat(edible, world);
        }

        for (Location tile : world.getSurroundingTiles(currentLocation)) {
            Object object = world.getTile(tile);
            if (object instanceof Edible edible && !(object instanceof NonBlocking)) {
                eat(edible, world);
                break;
            }
        }

        
        
    }

    /* Privat eat-metode, som er 2. led i eat-funktionen. Den tjekker om det givne objekt er en del af diet, samt om det kan spises (automatisk tjek for alle dyr).

    Den bruger her nutritionValue, som bestemmer hvor meget energi der skaffes.
    */
    private void eat(Edible food, World world) {
        
        if (!isInDiet(food) || !food.canBeEaten()) {
            return;
        }

        int nutritionValue = food.getNutrition();
        food.getEaten(world);
        gainNutrition(nutritionValue);
    }

    //Returnerer boolean om hvorvidt noget er i diet
    protected boolean isInDiet(Edible food){
            boolean inDiet = false;
            for (Class<? extends Edible> type : diet) {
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


    // Bliver spist og fjerner dyret fra verdenen
    @Override
    public void getEaten(World world) {
        die(world);
    }

    //Fortæller hvorvidt objektet kan spises - kan overrides i subklasser ved ændring
    @Override
    public boolean canBeEaten() {
        return true;
    }

    //Peger på klassens felt - bruges til at fortælle hvor meget energi dyret udgiver
    @Override
    public int getNutrition() {
        return this.nutrition;
    }

    //Bruges til at sætte display-information - kan implementeres direkte i act afhængigt af tidspunkt for søvn.
    public boolean getSleep(){
        return isSleeping;
    }


    // Gør det muligt for dyr at rykke til specifikt felt, givet ud fra en lokation
    protected void moveTo(World world, Location to) {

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

    // Ryk til en tilfældig tom plads omkring nuværende lokation (kan bruges som standard for dyr der ikke jager / eller bevæger sig mod en Nest)
    protected void moveAround(World world) {
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        List<Location> list = new ArrayList<>(neighbours);
        Random random = new Random();

        if (list.size() > 0) {
            l = list.get(random.nextInt(list.size()));
            world.move(this, l);
        }
    }

    // Getters for animals:

    //Retunerer alder
    public int getAge() {
        return age;
    }

    //Returnerer energy
    public int getEnergy() {
        return energy;
    }

    //Returnerer maxEnergy
    public int getMaxEnergy() {
        return maxEnergy;
    }

    //Returnerer aktuel lokation - skal dog bruges varsomt - i tilfælde kan det give bedre mening at kalde world.getLocation for objektet (lokation opdateres kun hvert act)
    public Location getLocation() {
        return l;
    }

    //Returnerer sandhedsværdi om hvorvidt objektet er "Adult"
    public Boolean isAdult(){
        return age > 20;
    }

    // Displayinformation - skal overrides i subklasser
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(null);
    }

}
