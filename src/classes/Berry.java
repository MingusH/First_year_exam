package classes;

import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;

/*Klassen til at lave berries på map. Berries bruger fruitBearing, til dels at ændre
dets display-info, men også fortælle hvorvidt den kan spises*/

public class Berry implements Actor, DynamicDisplayInformationProvider, Edible {
    private Boolean fruitBearing;
    private int growSpeed;
    private int growthProcess;
    private int nutrition;
    
    // --- KONSTRUKTØR ---
    public Berry(){
        this.fruitBearing = true;
        this.growSpeed = 5;
        this.growthProcess = 0;
        this.nutrition = 5;
    }

    // --- ACT ---
    @Override
    public void act(World world) {
        if(!fruitBearing){
            this.growthProcess++;
        }

        if(this.growthProcess == this.growSpeed){
            this.growthProcess = 0;
            this.fruitBearing = true;
        }
    }
    
    // --- METODER ---

    //Hvordan håndteres eat på dette objekt
    @Override 
    public void getEaten(World world){
            this.fruitBearing = false;
    }

    //Fortæller at den kun kan spises, hvis der er bær på
    @Override
    public boolean canBeEaten(){
        return this.fruitBearing;
    }

    //Sætter nutrition
    @Override
    public int getNutrition() {
        return this.nutrition;
    }
    
    @Override
    public DisplayInformation getInformation(){
        if(!fruitBearing){
            return new DisplayInformation(Color.GREEN, "bush");
        } else {
            return new DisplayInformation(Color.GREEN, "bush-berries");
        }
        
    }


    
    
}