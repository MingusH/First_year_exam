package tests.kravtests;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.io.File;

import classes.InputReader;
import classes.Rabbit;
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

    // Krav K2-1a: Ulve kan placeres på kortet, når inputfilerne beskiver dette - Struktur genbrugt fra Tema 1 -test
    @Test
    void wolvesArePlacedFromInputFileAtRandomLocations() {
        //tjek af indlæsning af fast antal
        assertEquals(1, wolfLocations(buildWorld("input/week-2/t2-1ab.txt")).size());
        assertEquals(3, wolfLocations(buildWorld("input/week-2/t2-2a.txt")).size());
        assertEquals(6, wolfLocations(buildWorld("input/week-2/t2-3a.txt")).size());

        //Tjek af interval
        Set<Integer> amountsSeen = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            int amount = wolfLocations(buildWorld("input/week-2/t2-4b.txt")).size();
            assertTrue(amount >= 2 && amount <= 4,
                    "Antal ulve uden for intervallet: " + amount);
            amountsSeen.add(amount);
        }

        //tjekker at det varierer ved interval
        assertTrue(amountsSeen.size() > 1,
                "Antallet af ulve i intervallet bør variere");

        //tjek af tilfældige placeringer
        Set<Set<Location>> placementsSeen = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            World world = buildWorld("input/week-2/t2-1ab.txt");
            Set<Location> locations = wolfLocations(world);

            for (Location location : locations) {
                assertTrue(location.getX() >= 0 && location.getX() < world.getSize() && location.getY() >= 0 && location.getY() < world.getSize(), "Ulv placeret uden for verden: " + location);
            }

            placementsSeen.add(locations);
        }
        assertTrue(placementsSeen.size() > 1, "Ulvene bør placeres tilfældigt");
    }



    //Krav K2-1B: Ulve kan dø og fjernes fra verdenen

    @Test
    void wolfsCanDie(){
        World world = new World(5);
        Wolf wolf = new Wolf();
        WolfPack pack = new WolfPack();
        
        pack.addWolf(wolf);
        world.setTile(new Location(2, 2), wolf);
        
        //Tjekker at der er en ulv
        assertTrue(world.contains(wolf));

        //Ulven dør
        wolf.die(world);

        //Tjekker at den er væk
        assertFalse(world.contains(wolf));
        assertSame(0, pack.getPack().size()); //fjernet fra pack
    }

    //Krav K2-1C: Ulve jager andre dyr og spiser dem for at opnå energi
    @Test
    void wolfHuntsAndEatsRabbitAndGainEnergy() {
        World world = new World(5);
        Wolf wolf = new Wolf();
        Rabbit rabbit = new Rabbit();
        WolfPack pack = new WolfPack();
        pack.addWolf(wolf);

        //Indsætter wolf og rabbit, som er på diet
        world.setTile(new Location(2, 2), wolf);
        world.setTile(new Location(3, 2), rabbit);

        // Gør ulven sulten, så den kan få mere energi fra kaninen.
        for (int i = 0; i < 10; i++) {
            wolf.age();
        }
        int energyBeforeHunt = wolf.getEnergy();

        wolf.act(world);

        //Tjekker at rabbit er spist og wolf energy nu er større efter hunt + eat er kaldt
        assertFalse(world.contains(rabbit), "Kaninen burde være blevet spist");
        assertTrue(wolf.getEnergy() > energyBeforeHunt,
                "Ulvens energi burde stige efter at have spist kaninen");
    }

    // Krav K2-2a: Ulve er et flokdyr. De søger konstant mod andre ulve i flokken. Når inputfilen beskriver (på en enkelt linje) at der skal placeres flere ulve, bør disse automatisk være i samme flok.

    @Test
    void wolvesSharePack() {
        World world = buildWorld("input/week-2/t2-2a.txt");
        Set<Wolf> wolves = wolvesIn(world);

        assertEquals(3, wolves.size()); //TJekker at vi læser korrekt antal

        WolfPack pack = wolves.iterator().next().getPack();

        assertNotNull(pack); //Tjekker at pack ikke er tom
        assertEquals(3, pack.getPack().size()); //Tjekker at pack har 3 wolves
        assertTrue(pack.getPack().containsAll(wolves));
    }

    @Test
    void wolfMovesToPackLeaderIfAway() {
        //Opsætning af verden til test
        //Testes ved at vi placerer en ulv væk fra leder, og ser om den kommer tæt på.
        World world = new World(9);
        WolfPack pack = new WolfPack();
        Wolf leader = new Wolf();
        Wolf member = new Wolf();

        //Ulve tilføjes til pack
        pack.addWolf(leader);
        pack.addWolf(member);

        //Indsætning på map ud fra lokationer der ligger langt fra hinanden.
        Location leaderStart = new Location(1, 1);
        Location memberStart = new Location(7, 7);
        world.setTile(leaderStart, leader);
        world.setTile(memberStart, member);

        world.setDay(); //Sætter til dag, så de ikke sover

        world.setCurrentLocation(leaderStart);
        leader.act(world); //Sørger for, at leader er sat på kortet

        //Gemmer lokationer
        Location currentLeaderLocation = world.getLocation(leader);
        Location currentMemberLocation = world.getLocation(member);
        //Gemmer distance før member-act er kørt
        double distanceBefore = world.getDistance(currentMemberLocation, currentLeaderLocation);

        world.setCurrentLocation(currentMemberLocation);
        member.act(world); //Kalder act på member - skulle gerne søge mod leader

        double distanceAfter = world.getDistance(world.getLocation(member),world.getLocation(leader));

        //Tjekker om den er tættere på end bved begyndelsen
        assertTrue(distanceAfter < distanceBefore, "Flokulven burde bevæge sig tættere på lederen");
    }



    //Krav k2-3A: Ulve og deres flok, tilhører en ulvehule, det er også her de formerer sig. Ulve ’bygger’ selv deres huler. Møder en ulv en ulv fra en anden flok, kæmper de mod hinanden.

    @Test
    void wolfBuildsWolfNest() {
        World world = new World(5);
        Wolf wolf = new Wolf();
        WolfPack pack = new WolfPack();
        pack.addWolf(wolf);

        //Indsætter wolf i verden
        Location location = new Location(2, 2);
        world.setTile(location, wolf);

        //Tjekker om pack er oprettet
        assertNull(pack.getNest());

        world.setDay();
        for (int i = 0; i < 8; i++) {
            world.step();
        }

        world.setCurrentLocation(location);
        wolf.act(world);

        assertNotNull(pack.getNest());
        assertSame(pack.getNest(), world.getNonBlocking(location));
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

        //Tjekker at forventet også er aktuelt (at de får en unge)
        assertEquals(4, pack.getPack().size());
        assertEquals(4, nest.getCurrentAnimals().size());
    }

    @Test
    void wolvesFromDifferentPacksFightWhenMeet() {
        //Opsætter en verden med to ulve - hvoraf den ene er svagere
        World world = new World(5);
        Wolf strongerWolf = new Wolf();
        Wolf weakerWolf = new Wolf();
        WolfPack firstPack = new WolfPack();
        WolfPack secondPack = new WolfPack();

        //de kæmper kun, hvis de er i forskellige packs
        firstPack.addWolf(strongerWolf);
        secondPack.addWolf(weakerWolf);

        //Indsætter den stærke ulv
        Location strongerWolfLocation = new Location(2, 2);
        world.setTile(strongerWolfLocation, strongerWolf);
        world.setTile(new Location(3, 2), weakerWolf);

        // Gør kampens udfald forudsigeligt - jeg kalder age for at få den længere ned i energi
        for (int i = 0; i < 10; i++) {
            weakerWolf.age();
        }
        //Handler ud fra denne lokation
        world.setCurrentLocation(strongerWolfLocation); 
        strongerWolf.act(world); //Angriber den svage ulv

        //Tjekker at den stærke ulv er i live, men den svage er fjernet fra map
        assertTrue(world.contains(strongerWolf), "Den stærkere ulv burde overleve kampen");
        assertFalse(world.contains(weakerWolf), "den svagere ulv burde dø");
        assertFalse(secondPack.getPack().contains(weakerWolf), "Den døde ulv burde fjernes fra sin flok");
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


    //Tema 2 - Hjælpemetoder

    private World buildWorld(String path) {
    InputReader reader = new InputReader(new File(path));
    reader.build();
    return reader.getWorld();
    }

    private Set<Location> wolfLocations(World world) {
        Set<Location> locations = new HashSet<>();

        for (int x = 0; x < world.getSize(); x++) {
            for (int y = 0; y < world.getSize(); y++) {
                Location location = new Location(x, y);
                if (world.getTile(location) instanceof Wolf) {
                    locations.add(location);
                }
            }
        }

        return locations;
    }

    //Minder om wolfLocations, men retunerer et set af wolfs, som vi bruger til at finde aktuelle objekter på map
    private Set<Wolf> wolvesIn(World world) {
        Set<Wolf> wolves = new HashSet<>();

        //Finder de wolfs, som faktisk er på vores map
        for (int x = 0; x < world.getSize(); x++) { //kører gennem hele mappet
            for (int y = 0; y < world.getSize(); y++) {
                Object tile = world.getTile(new Location(x, y));
                if (tile instanceof Wolf wolf) {
                    wolves.add(wolf);
                }
            }
        }

        return wolves;
    }

}
