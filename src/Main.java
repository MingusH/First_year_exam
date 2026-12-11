import classes.InputReader;
import itumulator.executable.Program;
import java.io.File;

//Klassen bruges til at køre simulationen ved at indtaste ønsket input-fil

public class Main {
    
    public static void main(String[] args) {
        //Nedenfor kan inputfil ændres efter ønske
        File inputFile = new File("input/week-1/t1-1a.txt");

        InputReader inputReader = new InputReader(inputFile);
        inputReader.build();

        Program p = inputReader.getProgram();
        p.show();

        for (int i = 0; i < 200; i++) {
            p.simulate();
        } // kører 300 runder, alts˚a kaldes 'act' 200 gange for alle placerede
    }
}