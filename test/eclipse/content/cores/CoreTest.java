package eclipse.content.cores;

import eclipse.content.cores.coreupgrades.*;
import eclipse.content.support.componentdepot.*;
import eclipse.test.*;
import mindustry.entities.units.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.type.weapons.*;
import mindustry.world.blocks.storage.CoreBlock.*;
import org.junit.jupiter.api.*;

import static eclipse.content.augments.productionaccelerator.ProductionAccelerator.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** The two ECLIPSE cores after the Nucleus, their core units, and keeping a core stocked. */
class CoreTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void eachCoreUpgradesTheOneBefore(){
        assertTrue(CoreUpgrades.coreBastion.canReplace(Blocks.coreNucleus), "Bastion can't replace the Nucleus");
        assertTrue(CoreUpgrades.coreCitadel.canReplace(CoreUpgrades.coreBastion), "Citadel can't replace Bastion");
        assertFalse(CoreUpgrades.coreBastion.canReplace(CoreUpgrades.coreCitadel), "Bastion can replace Citadel");
    }

    @Test
    void coresShareOneStoreAndRefuseUpgradeModules(){
        world(80, 80);
        CoreBuild bastion = (CoreBuild)place(CoreUpgrades.coreBastion, 20, 20);
        place(CoreUpgrades.coreCitadel, 20, 50);
        //a team's cores share one store: it grows by each core's own capacity
        assertTrue(bastion.storageCapacity >= CoreUpgrades.coreBastion.itemCapacity + CoreUpgrades.coreCitadel.itemCapacity, () -> "team storage only " + bastion.storageCapacity);
        assertFalse(bastion.acceptItem(bastion, productionAccelerator1), "the core takes upgrade modules");
        assertEquals(0, bastion.acceptStack(productionAccelerator1, 10, null), "the core takes a stack of upgrade modules");
        assertTrue(bastion.acceptItem(bastion, Items.copper), "the core refuses copper");
    }

    @Test
    void anEclipseCoreJoinsTheGridsAroundItButNotOnesOutOfReach(){
        world(80, 80);
        CoreBuild core = (CoreBuild)place(CoreUpgrades.coreBastion, 40, 40);
        Building node = place(Blocks.powerNode, 30, 40), battery = place(Blocks.battery, 40, 49), far = place(Blocks.powerNode, 18, 40);
        step(300);
        assertTrue(core.power.links.contains(node.pos()) && core.power.links.contains(battery.pos()), () -> "the core didn't link both: " + core.power.links);
        assertSame(node.power.graph, battery.power.graph, "the node and the battery aren't on one grid");
        assertNotSame(node.power.graph, far.power.graph, "a node out of reach was linked");
    }

    @Test
    void coreUnitsFireMoreHomingShotsAndRepairBlocks(){
        int gamma = volley(UnitTypes.gamma);
        assertEquals(gamma + 2, volley(CoreUpgrades.delta), "Delta's volley against Gamma's");
        assertEquals(gamma + 4, volley(CoreUpgrades.epsilon), "Epsilon's volley against Gamma's");
        for(UnitType u : new UnitType[]{CoreUpgrades.delta, CoreUpgrades.epsilon}){
            assertTrue(gun(u).bullet.homingPower >= 0.08f, () -> u.name + "'s bullets don't home");
            RepairBeamWeapon beam = (RepairBeamWeapon)u.weapons.find(w -> w instanceof RepairBeamWeapon);
            assertNotNull(beam, () -> u.name + " has no repair beam");
            assertTrue(beam.reload >= beam.healEffect.lifetime, () -> u.name + "'s repair flashes overlap and hide the block: one every " + beam.reload + " ticks");
        }
        assertTrue(gun(CoreUpgrades.epsilon).bullet.splashDamage > 0f, "Epsilon's bullets don't explode");
        assertEquals(0f, gun(CoreUpgrades.delta).bullet.splashDamage, "Delta's bullets explode");

        for(UnitType type : new UnitType[]{CoreUpgrades.delta, CoreUpgrades.epsilon}){
            world(30, 30);
            place(Blocks.coreShard, 4, 4);
            Building wall = place(Blocks.titaniumWall, 15, 15);
            wall.health = wall.maxHealth * 0.3f;
            float before = wall.health;
            Unit u = type.spawn(Team.sharded, 15 * 8f, 18 * 8f);
            u.controller(new AIController()); //stays put: no builder AI flying off to the core
            step(60 * 24);
            assertTrue(wall.health > before + 1f, () -> type.name + " didn't heal the wall");
        }
    }

    /** Bullets per volley over a unit's guns (each side of a mirrored pair is its own entry). */
    static int volley(UnitType type){
        int n = 0;
        for(Weapon w : type.weapons) if(!(w instanceof RepairBeamWeapon)) n += w.shoot.shots;
        return n;
    }

    static Weapon gun(UnitType type){
        return type.weapons.find(w -> !(w instanceof RepairBeamWeapon));
    }

    @Test
    void aComponentDepotKeepsTheCoreStockedWithComponentsOnly(){
        world(30, 30);
        Building core = place(Blocks.coreShard, 5, 5);
        core.items.clear();
        Building depot = place(ComponentDepotDefinition.componentDepot, 15, 15);
        itemSource(13, 15, copperGear);
        itemSource(17, 15, Items.copper);
        step(60 * 10);
        int gears = core.items.get(copperGear);
        assertTrue(gears > 0, "the depot didn't stock the core");
        assertTrue(gears <= 200, () -> "the depot overfilled the core: " + gears + " gears");
        assertEquals(0, depot.items.get(Items.copper), "the depot took copper");
    }
}
