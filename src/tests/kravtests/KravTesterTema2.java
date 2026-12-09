package tests.kravtests;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import classes.Wolf;
import classes.WolfNest;
import classes.WolfPack;
import itumulator.world.Location;
import itumulator.world.World;

public class KravTesterTema2 {
    
    /*
    KRAVTESTER TEMA 2 - JUnit Testing
    ================================
    Vi bruger denne klasse til at teste alle vores metoder og funktioner ud fra de krav givet i opgavebeskrivelsen.

    Disse tests er skrevet løbende, men også opdateret / ændret i takt med faktorisering af koden.

    Vh. Mingus, Carl & Rasmus
    ================================
    */

    /*  
    =================
    TEMA 2 - Prædatorer, flokdyr, og territorier
    =================
    */ 

    //Krav k2-3A: Ulve og deres flok, tilhører en ulvehule, det er også her de formerer sig. Ulve ’bygger’ selv deres huler. Møder en ulv en ulv fra en anden flok, kæmper de mod hinanden.

    @Test 
    void wolfBuildWolfNest(){
        World world = new World(5);
        WolfPack pack = new WolfPack();
        Wolf wolf = new Wolf();

        world.setTile(new Location(1, 1), wolf);

        int wolfNestStartAmount = countBlocking(world, WolfNest.class);

        for (int i = 0 ; i < 21 ; i++){
            wolf.age(); //Kalder age() på wolf 21 gange (så den burde skulle grave)
        }

        int wolfNestEndAmount = countBlocking(world, Wolf.class);

        assertTrue(wolfNestEndAmount > wolfNestStartAmount, "There is no new nest found"); //Tjekker om der er en nest efter age() er kaldt.
    }

    @Test 
    void wolfPackLivesTogetherAndBreed(){

        World world = new World(5);
        WolfPack pack = new WolfPack();
        Wolf wolfLeader = new Wolf();
        Wolf wolf1 = new Wolf();
        Wolf wolf2 = new Wolf();

        pack.addWolf(wolfLeader);
        pack.addWolf(wolf1);
        pack.addWolf(wolf2);

        Location leaderLocation = new Location(1, 1);
        world.setTile(leaderLocation, wolfLeader);
        world.setTile(new Location(2, 1), wolf1);
        world.setTile(new Location(1, 2), wolf2);

        //age bliver kaldt på alle ulve
        for (int i = 0; i < 21; i++) {
            wolfLeader.age();
            wolf1.age();
            wolf2.age();
        }

        //Vi sætter til dag og rykker frem
        world.setDay();
        for (int i = 0; i < 8; i++) {
            world.step();
        }

        //Sætter ny lokation og handler derfra
        world.setCurrentLocation(new Location(1, 1));
        wolfLeader.act(world); // Lederen bygger hulen ved tid 8

        WolfNest nest = pack.getNest();
        assertNotNull(nest); //Tjekker at nest ikke bliver null

        nest.act(world); // Ulvene går ind i hulen
        assertEquals(3, nest.getCurrentAnimals().size());

        for (int i = 8; i < 15; i++) {
            world.step();
        }
        nest.act(world); // Formering sker ved tid 15

        //Tjekker at forventet også er aktuelt
        assertEquals(4, pack.getPack().size());
        assertEquals(4, nest.getCurrentAnimals().size());

    }
    

    /*
        =================
        HJÆLPEMETODER
        =================
    */

    //Finder antallet af et givent blocking-objekt på vores map:
    private <T> int countBlocking(World world, Class<T> type) {
        List<Location> locations = new ArrayList<>();

        for (int x = 0; x < world.getSize(); x++) {
            for (int y = 0; y < world.getSize(); y++) {
                locations.add(new Location(x, y));
            }
        }
        return world.getAll(type, locations).size();
    }

}
