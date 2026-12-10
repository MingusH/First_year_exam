package tests.kravtests;

import classes.Animal;
import classes.Bear;
import classes.Carcass;
import classes.InputReader;
import classes.Rabbit;
import classes.Wolf;
import classes.WolfPack;
import itumulator.world.Location;
import itumulator.world.World;
import java.io.File;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class KravTesterTema3 {

    /*
    KRAVTESTER TEMA 3 - JUnit Testing
    ================================
    Vi bruger denne klasse til at teste alle vores metoder og funktioner ud fra de krav givet i opgavebeskrivelsen.

    Disse tests er skrevet løbende, men også opdateret / ændret i takt med faktorisering af koden.

    Vh. Mingus, Carl & Rasmus
    ================================
    */

    /*
    =================
    TEMA 3 - Svamperiget
    =================
    */

    // Krav K3-1a: Ådsler kan placeres på kortet når input-filerne beskriver det, og placeringen er tilfældig.
    @Test
    void carcassesArePlacedFromInputFileAtRandomLocations() {
        // Interval (t3-1a: "Carcass 2-5") - antallet skal ligge i intervallet og variere mellem kørsler
        Set<Integer> amountsSeen = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            int amount = locationsOf(buildWorld("input/week-3/t3-1a.txt"), Carcass.class).size();
            assertTrue(amount >= 2 && amount <= 5, "Antal ådsler uden for interval: " + amount);
            amountsSeen.add(amount);
        }
        assertTrue(amountsSeen.size() > 1, "Antallet af ådsler i et interval bør være tilfældigt");

        // Ådsler med svamp (tf3-1a: "carcass fungi 5-8") placeres også ud fra filen
        for (int i = 0; i < 20; i++) {
            int amount = locationsOf(buildWorld("input/week-3/tf3-1a.txt"), Carcass.class).size();
            assertTrue(amount >= 5 && amount <= 8, "Antal ådsler med svamp uden for interval: " + amount);
        }

        // Placeringen skal være tilfældig: samme fil bygget flere gange giver forskellige placeringer
        Set<Set<Location>> placementsSeen = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            Set<Location> locations = locationsOf(buildWorld("input/week-3/t3-1a.txt"), Carcass.class);
            for (Location l : locations) {
                assertTrue(l.getX() >= 0 && l.getX() < 5 && l.getY() >= 0 && l.getY() < 5,
                        "Ådsel placeret uden for verden: " + l);
            }
            placementsSeen.add(locations);
        }
        assertTrue(placementsSeen.size() > 1, "Ådslerne bør placeres tilfældigt");
    }


    // Krav: Når et dyr dør, efterlader det et ådsel med samme størrelse som dyrets næringsværdi.
    @Test
    void deadAnimalLeavesCarcassWithSameSizeAsNutrition() {
        // Ulve skal være i en flok, ellers fejler Wolf.die()
        Wolf wolf = new Wolf();
        new WolfPack().addWolf(wolf);

        Animal[] animals = { new Rabbit(), wolf, new Bear() };

        for (Animal animal : animals) {
            World world = new World(5);
            Location l = new Location(2, 2);
            world.setTile(l, animal);
            int nutrition = animal.getNutrition();

            animal.die(world);

            assertFalse(world.contains(animal),
                    animal.getClass().getSimpleName() + " er stadig i verden efter den er død");
            assertTrue(world.getTile(l) instanceof Carcass,
                    animal.getClass().getSimpleName() + " efterlod ikke et ådsel");

            // Ådslets næringsværdi er dets størrelse
            Carcass carcass = (Carcass) world.getTile(l);
            assertEquals(nutrition, carcass.getNutrition(),
                    "Ådslet efter " + animal.getClass().getSimpleName() + " har forkert størrelse");
        }
    }


    // Krav: Et ådsel rådner væk og forsvinder fra kortet efter et stykke tid.
    @Test
    void carcassDisappearsAfterEnoughActs() {
        // Tester både et almindeligt ådsel og et med svamp
        Carcass[] carcasses = { new Carcass(20), new Carcass(20, true) };

        for (Carcass carcass : carcasses) {
            World world = new World(5);
            Location l = new Location(2, 2);
            world.setTile(l, carcass);

            int acts = 0;
            while (world.contains(carcass) && acts < 1000) {
                world.setCurrentLocation(l);
                carcass.act(world);
                acts++;
            }

            assertFalse(world.contains(carcass), "Ådslet forsvandt aldrig");
            assertTrue(acts > 1, "Ådslet forsvandt med det samme i stedet for at rådne langsomt");
            assertNull(world.getTile(l), "Feltet er ikke tomt efter ådslet er forsvundet");
        }
    }


    // Krav: Når et ådsel har rådnet til en negativ størrelse, bliver det til en svamp.
    @Test
    void carcassBecomesFungiAfterReachingNegativeSize() {
        // Stort og lille ådsel (giver hhv. "fungi" og "fungi-small"), både med og uden svamp fra start
        Carcass[] carcasses = { new Carcass(40), new Carcass(10), new Carcass(40, true), new Carcass(20, true) };

        for (Carcass carcass : carcasses) {
            World world = new World(5);
            Location l = new Location(2, 2);
            world.setTile(l, carcass);

            // Så længe størrelsen ikke er negativ, er det stadig et ådsel
            int acts = 0;
            while (carcass.getNutrition() >= 0 && acts < 1000) {
                assertFalse(carcass.getInformation().getImageKey().startsWith("fungi"),
                        "Ådslet blev til svamp før størrelsen var negativ (størrelse " + carcass.getNutrition() + ")");
                world.setCurrentLocation(l);
                carcass.act(world);
                acts++;
            }

            assertTrue(carcass.getNutrition() < 0, "Ådslets størrelse blev aldrig negativ");
            assertTrue(world.contains(carcass), "Ådslet forsvandt i stedet for at blive til svamp");
            assertTrue(carcass.getInformation().getImageKey().startsWith("fungi"),
                    "Ådslet blev ikke til svamp efter størrelsen blev negativ");
        }
    }


    // Krav: En svamp på kortet kan sprede sig til andre ådsler i nærheden.
    @Test
    void fungiSpreadsToNearbyCarcasses() {
        World world = new World(15);
        Location sourceLocation = new Location(0, 0);
        Location nearLocation = new Location(3, 3);   // afstand ~4.2 - inden for sporeDistance (10)
        Location farLocation = new Location(14, 14);  // afstand ~19.8 - uden for sporeDistance

        Carcass source = new Carcass(40, true);
        Carcass near = new Carcass(40);
        Carcass far = new Carcass(40);
        world.setTile(sourceLocation, source);
        world.setTile(nearLocation, near);
        world.setTile(farLocation, far);

        assertTrue(source.isFungi(), "Kilden har ikke svamp");
        assertFalse(near.isFungi(), "Ådslet havde svamp før svampen havde spredt sig");
        assertFalse(far.isFungi(), "Ådslet havde svamp før svampen havde spredt sig");

        // Svampen spreder sig når tiden er 10
        while (world.getCurrentTime() != 10) world.step();
        world.setCurrentLocation(sourceLocation);
        source.act(world);

        assertTrue(near.isFungi(), "Svampen spredte sig ikke til et ådsel i nærheden");
        assertFalse(far.isFungi(), "Svampen spredte sig til et ådsel uden for rækkevidde");
    }


    // === Hjælpemetoder ===

    private World buildWorld(String path) {
        InputReader ir = new InputReader(new File(path));
        ir.build();
        return ir.getWorld();
    }

    // Finder lokationerne for alle objekter af en given type der er placeret på kortet
    private Set<Location> locationsOf(World world, Class<?> type) {
        Set<Location> locations = new HashSet<>();
        for (Map.Entry<Object, Location> entry : world.getEntities().entrySet()) {
            if (type.isInstance(entry.getKey()) && entry.getValue() != null) {
                locations.add(entry.getValue());
            }
        }
        return locations;
    }
}
