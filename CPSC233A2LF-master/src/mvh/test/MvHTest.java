package mvh.test;

import mvh.Main;
import mvh.enums.Direction;
import mvh.enums.WeaponType;
import mvh.util.Reader;
import mvh.world.*;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MvHTest {

    /**
     * This test does not count for credit for A2
     */
    @Test
    void gameStringMH() {
        //This test mimics the example world.txt input
        //Should be good example of common output format to match for your gameString/worldString attempts for A2

        //Since IDs are a static class variable, for each unit test to act like World is new and entities are the first we've seen
        //We need to reset the ID counter to 1 so Monster is 1 and Hero is 2
        //If we didn't do this each gameString test our IDs would continue to increase through-out all the tests instead
        //of starting at 1 each time
        Entity.resetIDCounter();
        //Do a regular test
        //Make OO test framework
        Monster monster = new Monster(10, 'M', WeaponType.SWORD);
        Hero hero = new Hero(10, 'H', 3, 1);
        World world = new World(3, 3);
        world.addEntity(0, 0, monster);
        world.addEntity(2, 2, hero);
        //Expected is this String
        String expected = """
                #####
                #M..#
                #...#
                #..H#
                #####
                NAME   \tS\tH\tSTATE\tINFO
                Mons(1)\tM\t10\tALIVE\tSWORD
                Hero(2)\tH\t10\tALIVE\t3\t1
                """;
        //Get actual from world.gameString()
        String actual = world.gameString();
        //Now call function
        assertEquals(expected, actual);
    }

    /**
     * tests loadWorld with a 3x6 world, 2 heroes, and 2 monsters
     */
    @Test
    void loadWorldTest() {
        Entity.resetIDCounter();

        //expected
        Monster monster1 = new Monster(11,'T',WeaponType.CLUB);
        Monster monster2 = new Monster(8,'D',WeaponType.SWORD);
        Hero hero1 = new Hero(12,'J',2,3);
        Hero hero2 = new Hero(9,'L',4,1);
        World expected = new World(3,6);
        expected.addEntity(0,1,monster1);
        expected.addEntity(1,0,monster2);
        expected.addEntity(2,2,hero1);
        expected.addEntity(2,5,hero2);

        Entity.resetIDCounter();
        //actual
        World actual;
        //creating test file
        try {
            File testFile = new File("testFileMvH.txt");
            FileWriter writeTestFile = new FileWriter(testFile);
            writeTestFile.write("3\n6\n0,0\n0,1,MONSTER,T,11,C\n0,2\n0,3\n0,4\n0,5\n1,0,MONSTER,D,8,S\n1,1\n1,2\n1,3\n1,4\n1,5\n2,0\n2,1\n2,2,HERO,J,12,2,3\n2,3\n2,4\n2,5,HERO,L,9,4,1\n");
            writeTestFile.close();
            actual = Reader.loadWorld(testFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        assertEquals(expected.toString(),actual.toString());

    }

    /**
     * tests loadWorld() with an 11*4, 3 monsters and 1 (very strong) hero
     */
    @Test
    void loadWorldTest2() {
        Entity.resetIDCounter();

        //expected
        Monster monster1 = new Monster(12,'A',WeaponType.AXE);
        Monster monster2 = new Monster(6,'B',WeaponType.CLUB);
        Monster monster3 = new Monster(8,'C',WeaponType.SWORD);
        Hero hero = new Hero(20,'H',4,3);
        World expected = new World(11,4);
        expected.addEntity(1,1,monster1);
        expected.addEntity(2,0,monster2);
        expected.addEntity(2,1,monster3);
        expected.addEntity(7,2,hero);


        Entity.resetIDCounter();
        //actual
        World actual;
        //creating test file
        try {
            File testFile = new File("testFileMvH.txt");
            FileWriter writeTestFile = new FileWriter(testFile);
            writeTestFile.write("11\n4\n0,0\n0,1\n0,2\n0,3\n1,0\n1,1,MONSTER,A,12,A\n1,2\n1,3\n2,0,MONSTER,B,6,C\n2,1,MONSTER,C,8,S\n2,2\n2,3\n3,0\n3,1\n3,2\n3,3\n4,0\n4,1\n4,2\n4,3\n5,0\n5,1\n5,2\n5,3\n6,0\n6,1\n6,2\n6,3\n7,0\n7,1\n7,2,HERO,H,20,4,3\n7,3\n8,0\n8,1\n8,2\n8,3\n9,0\n9,1\n9,2\n9,3\n10,0\n10,1\n10,2\n10,3");
            writeTestFile.close();
            actual = Reader.loadWorld(testFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        assertEquals(expected.toString(),actual.toString());

    }

    @Test
    void gameStringTest(){
        Entity.resetIDCounter();
        //world creation
        Monster monster = new Monster(20,'%',WeaponType.SWORD);
        Hero hero1 = new Hero(12,'Z',2,3);
        Hero hero2 = new Hero(9,'X',5,2);
        World world = new World(5,8);
        world.addEntity(4,7,monster);
        world.addEntity(1,3,hero1);
        world.addEntity(0,1,hero2);

        String expected = """
                ##########
                #.X......#
                #...Z....#
                #........#
                #........#
                #.......%#
                ##########
                NAME   \tS\tH\tSTATE\tINFO
                Mons(1)\t%\t20\tALIVE\tSWORD
                Hero(2)\tZ\t12\tALIVE\t2\t3
                Hero(3)\tX\t9\tALIVE\t5\t2
                """;

        //actual
        String actual = world.gameString();
        //test
        assertEquals(expected,actual);
    }

    @Test
    void worldStringTest(){
        Entity.resetIDCounter();
        //world creation
        Monster monster = new Monster(10,'j',WeaponType.CLUB);
        Hero hero = new Hero(12,'?',2,1);

        World world = new World(6,6);
        world.addEntity(4,5,monster);
        world.addEntity(4,4,hero);

        String expected = """
                ########
                #......#
                #......#
                #......#
                #......#
                #....?j#
                #......#
                ########
                """;

        //actual
        String actual = world.worldString();
        //test
        assertEquals(expected,actual);

    }

    @Test
    void getLocalTest1() {
        Entity.resetIDCounter();

        Monster monster = new Monster(10,'j',WeaponType.CLUB);
        Hero hero = new Hero(12,'?',2,1);

        World world = new World(6,6);
        world.addEntity(4,5,monster);
        world.addEntity(3,4,hero);


        //actual
        World actual = world.getLocal(5,3,4);

        //test
        assertEquals(hero,actual.getEntity(2,2));
        assertEquals(monster,actual.getEntity(3,3));
        assertEquals(Wall.getWall(),actual.getEntity(1,4));

    }
    @Test
    void getLocalTest2() {
        Entity.resetIDCounter();
        //world creation
        Monster monster = new Monster(20,'%',WeaponType.SWORD);
        Hero hero1 = new Hero(12,'Z',2,3);
        Hero hero2 = new Hero(9,'X',5,2);
        World world = new World(5,8);
        world.addEntity(4,7,monster);
        world.addEntity(1,3,hero1);
        world.addEntity(0,1,hero2);


     /*
            .X......
            ...Z....
            ........
            ........
            .......% //testing get local around %
     */



        //actual
        World actual = world.getLocal(3,4,7);

        //test
        assertEquals(monster,actual.getEntity(1,1));
        assertEquals(Wall.getWall(),actual.getEntity(1,2));
        assertEquals(Wall.getWall(),actual.getEntity(2,1));


    }@Test
    void getLocalTest3() {
        Entity.resetIDCounter();
        //world creation
        Monster monster = new Monster(20,'%',WeaponType.SWORD);
        Hero hero1 = new Hero(12,'Z',2,3);
        Hero hero2 = new Hero(9,'X',5,2);
        World world = new World(5,8);
        world.addEntity(4,7,monster);
        world.addEntity(1,3,hero1);
        world.addEntity(0,1,hero2);


     /*
            .X......
            ...Z.... //testing get local around Z
            ........
            ........
            .......%
     */



        //actual
        World actual = world.getLocal(5,1,3);


        //test
        assertEquals(hero1,actual.getEntity(2,2));
        assertEquals(Wall.getWall(),actual.getEntity(0,2));
        assertEquals(hero2,actual.getEntity(1,0));
        assertNull(actual.getEntity(1, 2));


    }

    @Test
    void heroChooseMoveTest1() { //finds no monsters should move NW
        Main.random = new Random(54321);
        Hero hero = new Hero(2,'t',2,2);
        World localView = new World(5,5);
        localView.addEntity(2,2,hero);
        Direction expected = Direction.NORTHWEST;

        Direction actual = hero.chooseMove(localView);
        assertEquals(expected,actual);

    }
    @Test
    void heroChooseMoveTest2() { //finds a monster named southOgre should move south
        Main.random = new Random(54321);
        Hero hero = new Hero(2,'t',2,2);
        Monster southOgre = new Monster(5,'S',WeaponType.CLUB);

        World localView = new World(5,5);
        localView.addEntity(2,2,hero);
        localView.addEntity(4,2,southOgre);

        Direction expected = Direction.SOUTH;

        Direction actual = hero.chooseMove(localView);
        assertEquals(expected,actual);

    }
    @Test
    void monsterChooseMoveTest1() { //finds no hero, cant move SE, moves random
        for (int i=0;i<100;i++){ //tests 100 random direction results to make sure the monster doesn't move SE
            Main.random = new Random(i);
            Monster monster = new Monster(9,'x',WeaponType.SWORD);
            World localView = new World(5,5);
            localView.addEntity(2,2,monster);
            localView.addEntity(3,3,Wall.getWall());

            Direction actual = monster.chooseMove(localView);

            assertNotEquals(Direction.SOUTHEAST,actual);
        }



    }@Test
    void monsterChooseMoveTest2() { //finds 2 heroes, but moves to first found one which is fred
        Main.random = new Random(54321);
        Hero fredTheFrog = new Hero(20,'F',2,2);
        Hero lillianTheLlama = new Hero(8,'L',8,3);
        Monster monster = new Monster(35,'M',WeaponType.CLUB);

        World localView = new World(5,5);
        localView.addEntity(2,2,monster);
        localView.addEntity(4,4,fredTheFrog);
        localView.addEntity(1,1,lillianTheLlama);

        Direction expected = Direction.SOUTHEAST;

        Direction actual = monster.chooseMove(localView);
        assertEquals(expected,actual);

    }
    @Test
    void heroAttackTest1() { //one monster
        Main.random = new Random(54321);
        Hero hero = new Hero(2,'h',2,2);
        Monster monster = new Monster(4,'m',WeaponType.AXE);

        World localView = new World(3,3);
        localView.addEntity(1,1,hero);
        localView.addEntity(2,0,monster);

        Direction expected = Direction.SOUTHWEST;

        Direction actual = hero.attackWhere(localView);
        assertEquals(expected,actual);

    }
    @Test
    void heroAttackTest2() { //two monsters
        Main.random = new Random(54321);
        Hero hero = new Hero(2,'h',2,2);
        Monster monster = new Monster(4,'m',WeaponType.AXE);

        World localView = new World(3,3);
        localView.addEntity(1,1,hero);
        localView.addEntity(2,0,monster);
        localView.addEntity(0,1,monster);

        Direction expected = Direction.NORTH;

        Direction actual = hero.attackWhere(localView);
        assertEquals(expected,actual);

    }
    @Test
    void monsterAttackTest1() { //no hero to attack
        Main.random = new Random(54321);

        Monster monster = new Monster(4,'m',WeaponType.AXE);

        World localView = new World(3,3);

        localView.addEntity(1,1,monster);



        Direction actual = monster.attackWhere(localView);
        assertNull(actual);

    }@Test
    void monsterAttackTest2() { //two heros to attack
        Main.random = new Random(54321);
        Hero hero = new Hero(2,'h',2,2);
        Monster monster = new Monster(4,'m',WeaponType.AXE);

        World localView = new World(3,3);
        localView.addEntity(0,0,hero);
        localView.addEntity(1,2,hero);
        localView.addEntity(1,1,monster);

        Direction expected = Direction.EAST;

        Direction actual = monster.attackWhere(localView);
        assertEquals(expected,actual);

    }

}