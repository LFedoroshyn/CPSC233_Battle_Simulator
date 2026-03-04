package mvh.world;

import mvh.Main;
import mvh.Menu;
import mvh.enums.Direction;
import mvh.enums.Symbol;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A World is a 2D grid of entities, null Spots are floor spots
 * @author Jonathan Hudson, Logan Fedoroshyn
 * @version 2
 */
public class World {

    /**
     * World starts ACTIVE, but will turn INACTIVE after a simulation ends with only one type of Entity still ALIVE
     */
    private enum State {
        ACTIVE, INACTIVE
    }

    /**
     * The World starts ACTIVE
     */
    private State state;
    /**
     * The storage of entities in World, floor is null, Dead entities can be moved on top of (deleting them essentially from the map)
     */
    private final Entity[][] world;
    /**
     * We track the order that entities were added (this is used to determine order of actions each turn)
     * Entities remain in this list (Even if DEAD) ,unlike the world Entity[][] where they can be moved on top of causing deletion.
     */
    private final ArrayList<Entity> entities;
    /**
     * We use a HashMap to track entity location in world {row, column}
     * We will update this every time an Entity is shifted in the world Entity[][]
     */
    private final HashMap<Entity, Integer[]> locations;

    /**
     * The local view of world will be 3x3 grid for attacking
     */
    private static final int ATTACK_WORLD_SIZE = 3;
    /**
     * The local view of world will be 5x5 grid for moving
     */
    private static final int MOVE_WORLD_SIZE = 5;

    /**
     * A new world of ROWSxCOLUMNS in size
     *
     * @param rows    The 1D of the 2D world (rows)
     * @param columns The 2D of the 2D world (columns)
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public World(int rows, int columns) {
        //initializes the variables world, entities and locations to empty datatypes
        world = new Entity[rows][columns];

        entities = new ArrayList<>();

        locations = new HashMap<>();

        state = State.ACTIVE;
    }

    /**
     * Is this simulation still considered ACTIVE
     *
     * @return True if the simulation still active, otherwise False
     */
    public boolean isActive() {
        return state == State.ACTIVE;
    }

    /**
     * End the simulation, (Set in INACTIVE)
     */
    public void endSimulation() {
        this.state = State.INACTIVE;
    }

    /**
     * Advance the simulation one step
     */
    public void advanceSimulation() {
        //Do not advance if simulation is done
        if (state == State.INACTIVE) {
            return;
        }
        //If not done go through all entities (this will be in order read and added from file)
        for (Entity entity : entities) {
            //If entity is something that is ALIVE, we want to give it a turn to ATTACK or MOVE
            if (entity.isAlive()) {
                //Get location of entity (only the world knows this, the entity does not itself)
                Integer[] location = locations.get(entity);
                //Pull out row,column
                int row = location[0];
                int column = location[1];
                //Determine if/where an entity wants to attack
                World attackWorld3X3 = getLocal(ATTACK_WORLD_SIZE, row, column);
                Direction attackWhere = entity.attackWhere(attackWorld3X3);
                //If I don't attack, then I must be moving
                if (attackWhere == null) {
                    //Figure out where entity wants to move
                    World moveWorld5x5 = getLocal(MOVE_WORLD_SIZE, row, column);
                    Direction moveWhere = entity.chooseMove(moveWorld5x5);
                    //Log moving
                    Menu.println(String.format("%s moving %s", entity.shortString(), moveWhere));
                    //If this move is valid, then move it
                    if (canMoveOnTopOf(row, column, moveWhere)) {
                        moveEntity(row, column, moveWhere);
                    } else {
                        //Otherwise, indicate an invalid attempt to move
                        Menu.println(String.format("%s  tried to move somewhere it could not!", entity.shortString()));
                    }
                } else {
                    //If we are here our earlier attack question was not null, and we are attacking a nearby entity
                    //Get the entity we are attacking
                    Entity attacked = getEntity(row, column, attackWhere);
                    Menu.println(String.format("%s attacking %s in direction %s", entity.shortString(), attackWhere, attacked.shortString()));
                    //Can we attack this entity
                    if (canBeAttacked(row, column, attackWhere)) {
                        //Determine damage using RNG
                        int damage = 1 + Main.random.nextInt(entity.weaponStrength());
                        int true_damage = Math.max(0, damage - attacked.armorStrength());
                        Menu.println(String.format("%s attacked %s for %d damage against %d defense for %d", entity.shortString(), attacked.shortString(), damage, attacked.armorStrength(), true_damage));
                        attacked.damage(true_damage);
                        if (!attacked.isAlive()) {
                            locations.remove(attacked);
                            Menu.println(String.format("%s died!", attacked.shortString()));
                        }
                    } else {
                        Menu.println(String.format("%s  tried to attack somewhere it could not!", entity.shortString()));
                    }
                }
            }
        }
        checkActive();
    }

    /**
     * Check if simulation has now ended (only one of two versus Entity types is alive
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public void checkActive() {
        boolean herosDead = true;
        boolean monstersDead = true;
        //if any hero or monster is alive, the above booleans get updated to false
        for (Entity entity : entities) {
            if (entity.isAlive()) { //checks every entity that is alive to see if any are hero's or monsters
                Integer[] location = locations.get(entity);
                int row = location[0];
                int column = location[1];
                if (isHero(row,column)) { //updating the hero boolean
                    herosDead = false;
                } else if (isMonster(row,column)) {//updating the monster boolean
                    monstersDead = false;
                }
            }
        }
        //updates state to inactive if either every hero or every monster is dead
        if (herosDead || monstersDead) {
            state = State.INACTIVE;

        }
    }

    /**
     * Move an existing entity
     *
     * @param row    The  row location of existing entity
     * @param column The  column location of existing entity
     * @param d      The direction to move the entity in
     */
    public void moveEntity(int row, int column, Direction d) {
        Entity entity = getEntity(row, column);
        int moveRow = row + d.getRowChange();
        int moveColumn = column + d.getColumnChange();
        this.world[moveRow][moveColumn] = entity;
        this.world[row][column] = null;
        this.locations.put(entity, new Integer[]{moveRow, moveColumn});
    }

    /**
     * Add a new entity
     *
     * @param row    The  row location of new entity
     * @param column The  column location of new entity
     * @param entity The entity to add
     */
    public void addEntity(int row, int column, Entity entity) {
        this.world[row][column] = entity;
        this.entities.add(entity);
        locations.put(entity, new Integer[]{row, column});
    }

    /**
     * Get entity at a location
     *
     * @param row    The row of the entity
     * @param column The column of the entity
     * @return The Entity at the given row, column
     */
    public Entity getEntity(int row, int column) {
        return this.world[row][column];
    }

    /**
     * Get entity at a location
     *
     * @param row    The row of the entity
     * @param column The column of the entity
     * @param d      The direction adjust look up towards
     * @return The Entity at the given row, column
     */
    public Entity getEntity(int row, int column, Direction d) {
        return getEntity(row + d.getRowChange(), column + d.getColumnChange());
    }

    /**
     * See if we can move to location
     *
     * @param row    The row to check
     * @param column The column to check
     * @return True if we can move to that location
     */
    public boolean canMoveOnTopOf(int row, int column) {
        Entity entity = getEntity(row, column);
        if (entity == null) {
            return true;
        }
        return entity.canMoveOnTopOf();
    }

    /**
     * See if we can move to location
     *
     * @param row    The row to check
     * @param column The column to check
     * @param d      The direction adjust look up towards
     * @return True if we can move to that location
     */
    public boolean canMoveOnTopOf(int row, int column, Direction d) {
        return canMoveOnTopOf(row + d.getRowChange(), column + d.getColumnChange());
    }

    /**
     * See if we can attack entity at a location
     *
     * @param row    The row to check
     * @param column The column to check
     * @return True if we can attack entity at that location
     */
    public boolean canBeAttacked(int row, int column) {
        Entity entity = getEntity(row, column);
        if (entity == null) {
            return false;
        }
        return entity.canBeAttacked();

    }

    /**
     * See if we can attack entity at a location
     *
     * @param row    The row to check
     * @param column The column to check
     * @param d      The direction adjust look up towards
     * @return True if we can attack entity at that location
     */
    public boolean canBeAttacked(int row, int column, Direction d) {
        return canBeAttacked(row + d.getRowChange(), column + d.getColumnChange());

    }

    /**
     * See if entity is hero at this location
     *
     * @param row    The row to check
     * @param column The column to check
     * @return True if entity is a hero at that location
     */
    public boolean isHero(int row, int column) {
        Entity entity = getEntity(row, column);
        if (entity == null) {
            return false;
        }
        return entity instanceof Hero;
    }


    /**
     * See if entity is monster at this location
     *
     * @param row    The row to check
     * @param column The column to check
     * @return True if entity is a monster at that location
     */
    public boolean isMonster(int row, int column) {
        Entity entity = getEntity(row, column);
        if (entity == null) {
            return false;
        }
        return entity instanceof Monster;
    }

    /**
     * Makes a local world that is centered on a given index in the main world. This allows other functions to move or attack according to sight in the subworlds
     *
     * @param size row and column size of the localWorld subarray
     * @param row row index of world where local subarray is centered around
     * @param column column index of world where local subarray is centered around
     * @return the local subview world object
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public World getLocal(int size, int row, int column){
        World localWorld = new World(size,size); //creates a new local world object
        int centerIndex = (size-1)/2; //calculates the index of the center of the new array (1 for size 3, 2 for size 5... etc)

        int rowDisplacement = row - centerIndex;
        int columnDisplacement = column - centerIndex;

        for(int i = 0; i < size;i++){
            for(int j = 0; j < size; j++){ //loops through every index in the new localWorld object
                //any index of local world that is inside the index of the main world becomes an entity in local world
                if(i+rowDisplacement<getRows() && i+rowDisplacement >= 0){
                    if(j+columnDisplacement<getColumns() && j+columnDisplacement >= 0){
                        Entity entity = getEntity(i+rowDisplacement,j+columnDisplacement);
                        if (!(entity==null)){
                            localWorld.addEntity(i,j,entity);
                        }
                    } else {
                        localWorld.addEntity(i,j,Wall.getWall()); //if the index if not found in the main world, then a wall entity fills the space in local world
                    }
                } else {
                    localWorld.addEntity(i,j,Wall.getWall());
                }
            }
        }
        return localWorld;
    }

    /**
     * Makes the world object into a printable string
     * @return the string format of the world
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public String worldString(){
        String mapString = "";
        for (int i = 0; i < getRows()+2; i++) {
            for (int j = 0; j < getColumns()+2;j++) { //loops through every index of world, plus index's for an extra layer of wall for printing
                if (i == 0 || j == 0 || i == getRows()+1 || j == getColumns()+1) {//when the index is 0, or the last index, walls are added to the string
                    mapString += Symbol.WALL.getSymbol();
                //because the strings uses index 0 to represent -1 in the world, the i and j index's subtract 1, so index 1 pulls index 0 from world.
                //Adds the symbol of the entity in the i,j position to the i+1,j+1 spot in the string to make room for the barrier walls
                } else if (world[i-1][j-1] == null){
                    mapString += Symbol.FLOOR.getSymbol();
                } else if (world[i-1][j-1].isDead()) {
                    mapString += Symbol.DEAD.getSymbol();
                } else if (world[i-1][j-1].isAlive()) {
                    mapString += world[i-1][j-1].getSymbol();
                }
            }//every row gets a new line
            mapString += "\n";
        }
        return mapString;
    }

    /**
     * makes a string of game data to print
     * @return the string format of the world concatenated to the table format of game data
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public String gameString(){
        String mapString = worldString(); //adds the worldString to the returned gameString
        String gameTable = "NAME   \tS\tH\tSTATE\tINFO\n"; //table header
        for (Entity entity : entities){
            gameTable = gameTable += entity.toString()+"\n"; //adds a \t separated table of entries to the string
        }
        return  mapString + gameTable;
    }

    @Override
    public String toString() {
        return gameString();
    }

    /**
     * The rows of the world
     * @return The rows of the world
     */
    public int getRows(){
        return world.length;
    }

    /**
     * The columns of the world
     * @return The columns of the world
     */
    public int getColumns(){
        return world[0].length;
    }

}
