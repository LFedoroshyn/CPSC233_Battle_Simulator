package mvh.util;
import mvh.enums.WeaponType;
import mvh.world.Hero;
import mvh.world.Monster;
import mvh.world.World;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Class to assist reading in world file
 * @author Jonathan Hudson, Logan Fedoroshyn
 * @version 2
 */
public final class Reader {

    /**
     * Reads the CSV txt file and attempts to translate it into a new world object
     *
     * @param fileWorld the txt file being read
     * @return the new world object
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public static World loadWorld(File fileWorld){
        final int ROW = 0;
        final int COLUMN = 1;
        final int TYPE = 2;
        final int SYMBOL = 3;
        final int HEALTH = 4;
        final int WEAPONCHAR = 5;
        final int ATTACK = 5;
        final int ARMOUR = 6;
        try { //this shouldn't be needed due to the file being checked previously, but is required to compile
            Scanner scanner = new Scanner(fileWorld);
            //gets the top 2 lines of the file and sets rows and columns equal to those numbers
            int rows = scanner.nextInt();
            int columns = scanner.nextInt();
            //creates a new world of size row*columns
            World world = new World(rows,columns);

            while (scanner.hasNextLine()) { //while there are unread lines in the file

                String line = scanner.nextLine();
                String[] lineArray = line.split(","); //splits the line into an array divided by the commas

                if (lineArray.length > 2) { //indicates an entity, rather than floor
                    //declaring variables from split line array
                    int row = Integer.parseInt(lineArray[ROW]);
                    int column = Integer.parseInt(lineArray[COLUMN]);
                    String type = lineArray[TYPE];
                    char symbol = lineArray[SYMBOL].charAt(0);
                    int health = Integer.parseInt(lineArray[HEALTH]);

                    if (type.equals("MONSTER")){ //gets monster exclusive data and adds the monster entity to the world
                        char weaponChar = lineArray[WEAPONCHAR].charAt(0);
                        WeaponType weaponType = WeaponType.getWeaponType(weaponChar);
                    Monster monster = new Monster(health,symbol,weaponType);
                        world.addEntity(row,column,monster);
                    } else if (type.equals("HERO")){ //gets hero exclusive data and adds the hero entity to the world
                        int attack = Integer.parseInt(lineArray[ATTACK]);
                        int armour = Integer.parseInt(lineArray[ARMOUR]);
                        Hero hero = new Hero(health,symbol,attack,armour);
                        world.addEntity(row,column,hero);
                    }
                }
            }
            return world;

        } catch (FileNotFoundException e) {
            System.out.println("File error occurred.");
        }
        return null;
    }
}
