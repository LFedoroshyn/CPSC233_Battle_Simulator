package mvh.world;

import mvh.enums.Direction;

/**
 * A Hero is an Entity with a user provide WEAPON STRENGTH and ARMOR STRENGTH
 * @author Jonathan Hudson, Logan Fedoroshyn
 * @version 2
 */
public final class Hero extends Entity{

    /**
     * The user provided weapon strength
     */
    private final int weaponStrength;

    /**
     * The user provided armor strength
     */
    private final int armorStrength;

    /**
     * A Hero has regular health and symbol as well as a weapon strength and armor strength
     * @param health Health of hero
     * @param symbol Symbol for map to show hero
     * @param weaponStrength The weapon strength of the hero
     * @param armorStrength The armor strength of the hero
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public Hero(int health, char symbol, int weaponStrength, int armorStrength) {
        super(symbol,health); //initializes using parent constructor

        this.weaponStrength = weaponStrength;
        this.armorStrength = armorStrength;
    }

    /**
     * The weapon strength of monster is from user value
     * @return The weapon strength of monster is from user value
     */
    @Override
    public int weaponStrength() {
        return weaponStrength;
    }

    /**
     * The armor strength of monster is from user value
     * @return The armor strength of monster is from user value
     */
    @Override
    public int armorStrength() {
        return armorStrength;
    }

    /**
     * Can only be moved on top of if dad
     * @return isDead()
     */
    @Override
    public boolean canMoveOnTopOf() {
        return isDead();
    }

    /**
     * Can only be attacked if alive
     * @return isAlive()
     */
    @Override
    public boolean canBeAttacked() {
        return isAlive();
    }

    @Override
    public String toString(){
        return super.toString()+"\t"+weaponStrength+"\t"+armorStrength;
    }

    /**
     * scans the local view for a monster to attack
     * @param local The local view of the entity (immediate neighbors 3x3)
     * @return the direction of attack (or null if not attacking)
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public Direction attackWhere(World local){
        //loops through every index in the local world
        for (int i = 0;i<local.getRows();i++){
            for (int j = 0;j<local.getColumns();j++){
                if(local.isMonster(i,j)) {
                    Entity monster = local.getEntity(i, j);
                    if(monster.isAlive()){
                        //if an alive monster is found, the direction of that monster is returned
                        return Direction.getDirection(i-1,j-1);
                    }
                }
            }
        }
        return null; //if no alive monster is found
    }
    /**
     * scans the local view for a monster to move towards
     * @param local The local view of the entity (5x5 view)
     * @return the direction of movement
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public Direction chooseMove(World local) {
        //loops through every index in the local world
        for (int i = 0;i<local.getRows();i++){
            for (int j = 0;j<local.getColumns();j++){
                if(local.isMonster(i,j)) {
                    Entity monster = local.getEntity(i, j);
                    if(monster.isAlive()){
                        //if an alive monster is found, then one of the directions the hero can move towards it is returned
                        Direction[] directions = Direction.getDirections(i-2,j-2);
                        for (Direction direction : directions){
                            if (local.canMoveOnTopOf(2,2,direction)){
                                return direction;
                            }
                        }
                    }
                }
            }
        }
        //if the hero does not find a monster, OR if all three directions found couldn't be moved to then the hero will try and move NW
        Direction randomDirection = Direction.getRandomDirection();
        if(local.canMoveOnTopOf(2,2,Direction.NORTHWEST)){
            return Direction.NORTHWEST;
        } else if(local.canMoveOnTopOf(2,2,randomDirection)){ //if it cant move NW, it will try random direction
            return randomDirection;
        } else {
            return Direction.STAY; //if it can't move in that random direction it will stay in place
        }

    }
}
