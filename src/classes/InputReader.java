package classes;


import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Constructor;
import java.util.Random;
import java.util.Scanner;

/*
    Klassen bruges til at instantiere inputReader. Den bruges når main køres, og aflæser den ønskede fil.
    Klassen tager højde for klasser og indsættelse af objekter i world. 
    InputReader opsætter Program med størrelse og delay, som kan ændres efter ønske.
    Klassen har metoden build() som netop bygger verden ud fra linje-oplysninger i fil.
*/

public class InputReader {

    //FELTER
    private File inputFile; // Vores input fil (Fra tema-ugen)
    private Program p;
    private World world;


    //KONSTRUKTØR
    public InputReader(File file) {
        this.inputFile = file; //Sætter fil til den tildelte input-fil

        try (Scanner s = new Scanner(file)){
            this.p = new Program(s.nextInt(), 800, 1000); //Sætter feltet p (Program) til size (fra fil) med display størrelse + delay
            this.world = p.getWorld(); //Sætter vores world til at hive programmet ud
        } catch (FileNotFoundException e){
            System.out.println("no such file: " + file.getName()); //Hvis der rejses en undtagelse, så printes dette
        }
    }

    //BUILD-KLASSE
    public void build(){  //Bygger vores verden ud fra filens oplysninger
        try (Scanner s = new Scanner(inputFile)){ 
            s.nextLine(); // Vi skal jo starte fra linje 2 => springer linje 1 over

            while (s.hasNext()){
                String[] line = s.nextLine().split(" ");
                int num = 0;
                boolean isFungi = false;
                String object = line[0]; //Finder det objekt vi ønsker oprettet
                if (line[1].equals("fungi")){
                    num++;
                    isFungi = true;
                }

                String amountStr = line[1 + num]; //Sætter antallet vi ønsker
                Location spawn = null;
                if(line.length >= 3 + num){
                   spawn = coordinateHandler(line[2 + num], world); //sætter spawn til at være den givne koordinat hvis givet
                }
                int amount = intervalHandler(amountStr); //Bruges hvis filen angiver interval

                String className = "classes." + object.substring(0, 1).toUpperCase() + object.substring(1); //Opretter en "sti" til oprettelse af de ønskede objekter 

                try {
                    Class myClass = Class.forName(className); // finder klassen ud fra navnet (className)
                    Constructor constructor; //sætter "constructor" til den offentlige konstruktør for myClass
                    if (object.equalsIgnoreCase("carcass")){
                        constructor = myClass.getConstructor(boolean.class); //Carcass har en konstruktør der tager size (int)
                    } else {
                        constructor = myClass.getConstructor(); //Alle andre klasser har en tom konstruktør
                    }
                    boolean isNonBlocking = NonBlocking.class.isAssignableFrom(myClass); //Tjekker om klassen implementerer nonblocking

                    if(object.equalsIgnoreCase("wolf")){ // Opretter wolfpack hvis object er en wolf
                        WolfPack pack = new WolfPack();


                        for (int i = 0; i < amount; i++){ //Opretter wolf i world (på en tile) amount-gange, ift. hvor

                            Wolf wolf = (Wolf) constructor.newInstance();
                            pack.addWolf(wolf);

                            if (spawn == null){
                                //placerer den første ulv tilfældigt
                                spawn = world.getRandomLocation(isNonBlocking);
                            }

                            world.setTile(spawn, wolf);
                            // placer ulv i nærheden
                            spawn = world.getRandomEmptySurroundingTile(spawn);
                        }
                    } else if (object.equalsIgnoreCase("carcass")){
                        for (int i = 0; i < amount; i++){ //Opretter objektet i world (på en tile) amount-gange, ift. hvor
                            if(spawn == null){ //Giver tilfældig location hvis koordinat ikke er givet i inputfilen
                                spawn = world.getRandomLocation(isNonBlocking); 
                            } 
                            world.setTile(spawn, constructor.newInstance(isFungi));
                            spawn = null;
                        }

                    } else { //Hvis object ikke er en ulv
                        for (int i = 0; i < amount; i++){ //Opretter objektet i world (på en tile) amount-gange, ift. hvor
                            if(spawn == null){ //Giver tilfældig location hvis koordinat ikke er givet i inputfilen
                                spawn = world.getRandomLocation(isNonBlocking); 
                            } 
                            world.setTile(spawn, constructor.newInstance());
                            spawn = null;
                        }
                    }
                    
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
                
            }
        } catch (FileNotFoundException e){
            System.out.println("File not found " + inputFile.getName());
        }
    }

    public int intervalHandler(String input){
        int amount;
        if(input.contains("-")){
            Random r = new Random();
            int min = Integer.parseInt(input.substring(0, input.indexOf("-"))); //Laver min værdien om til en integer
            int max = 1 + Integer.parseInt(input.substring(1 + input.indexOf("-"))); //Laver max værdien om til en integer

            amount = r.nextInt(min, max); //Finder en tilfældig integer i intervallet
        } else {
            amount = Integer.parseInt(input); //Laver amountString om til en integer
        }
        return amount;
    }

    public Location coordinateHandler(String coordString, World world){
        int x = Integer.parseInt(coordString.substring(1, coordString.indexOf(",")));
        int y = Integer.parseInt(coordString.substring(coordString.indexOf(",") + 1, coordString.indexOf(")")));
        
        
        Location l = new Location(x, y);

        if(world.isTileEmpty(l)){
            return l;
        } else {
            return world.getRandomEmptySurroundingTile(l);
        }
        
    }

    public Program getProgram(){
        return p;
    }

    public World getWorld(){
        return world;
    }

    public File getFile(){
        return inputFile;
    }
}