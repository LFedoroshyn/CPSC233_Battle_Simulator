package mvh.world;

import mvh.enums.Direction;
import mvh.enums.WeaponType;

/**
 * A Monster is an Entity with a set ARMOR STRENGTH and a user provided WEAPON TYPE
 * @author Jonathan Hudson, Logan Fedoroshyn
 * @version 2.0
 */
public final class Monster extends Entity {

    /**
     * The set armor strength of a Monster
     */
    private static final int MONSTER_ARMOR_STRENGTH = 2;

    /**
     * The user provided weapon type
     */
    private final WeaponType weaponType;

    /**
     * A Monster has regular health and symbol as well as a weapon type
     *
     * @param health     Health of Monster
     * @param symbol     Symbol for map to show Monster
     * @param weaponType The weapon type of the Monster
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public Monster(int health, char symbol, WeaponType weaponType) {
        super(symbol,health); //initializes using parent constructor

        this.weaponType = weaponType;
    }

    /**
     * Gets Monster's weapon type
     * @return The Monster's weapon type
     */
    public WeaponType getWeaponType(){
        return this.weaponType;
    }

    /**
     * The weapon strength of monster is from their weapon type
     * @return The weapon strength of monster is from their weapon type
     */
    @Override
    public int weaponStrength() {
        return weaponType.getWeaponStrength();
    }

    /**
     * The armor strength of monster is from the stored constant
     * @return The armor strength of monster is from the stored constant
     */
    @Override
    public int armorStrength() {
        return MONSTER_ARMOR_STRENGTH;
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
    public String toString() {
        return super.toString() + "\t" + weaponType;
    }

    /**
     * scans the local view for a hero to attack
     * @param local The local view of the entity (immediate neighbors 3x3)
     * @return the direction of attack (or null if not attacking)
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public Direction attackWhere(World local){
        //loops through every index in the local world
        for (int i = local.getRows()-1;i>=0;i--){
            for (int j = local.getColumns()-1;j>=0;j--){
                if(local.isHero(i,j)) {
                    Entity hero = local.getEntity(i, j);
                    if(hero.isAlive()){
                        //if an alive hero is found, the direction of that hero is returned
                        return Direction.getDirection(i-1,j-1);
                    }
                }
            }
        }
        return null; //if no alive hero is found
    }

    /**
     * scans the local view for a hero to move towards
     * @param local The local view of the entity (5x5 view)
     * @return the direction of movement
     * @author Logan Fedoroshyn
     * @tutorial T04
     * @date 03/14/25
     */
    public Direction chooseMove(World local) {
        //loops through every index in the local world
        for (int i = local.getRows()-1;i>=0;i--){
            for (int j = local.getColumns()-1;j>=0;j--){
                if(local.isHero(i,j)) {
                    Entity hero = local.getEntity(i, j);
                    if(hero.isAlive()){
                        //if an alive hero is found, then one of the directions the monster can move towards it is returned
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
        //if the monster does not find a hero, OR if all three directions found couldn't be moved to then the monster will try and move SE
        Direction randomDirection = Direction.getRandomDirection();
        if(local.canMoveOnTopOf(2,2,Direction.SOUTHEAST)){
            return Direction.SOUTHEAST;
        } else if(local.canMoveOnTopOf(2,2,randomDirection)){//if it cant move SE, it will try random direction
            return randomDirection;
        } else {
            return Direction.STAY; //if it can't move in that random direction it will stay in place
        }

    }
}
