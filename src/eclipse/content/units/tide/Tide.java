package eclipse.content.units.tide;

import arc.func.*;
import arc.graphics.*;
import eclipse.content.turrets.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;

import static eclipse.content.units.UnitParts.*;

/**
 * The Tide, an enemy faction (setup/FactionWaves sends it): amphibious boats that cross water and land (slow on land),
 * spraying water, oil, cryofluid or slag to set up status reactions for each other's guns and lightning, and laying
 * mines; the Lamprey leaps from water onto turrets and clamps on, freezing them (LatchAbility). Its submarines dive when
 * not attacking. Enemy-only: never researched or built; the database still shows them.
 */
public class Tide extends UnitLine{
    /** The amphibious boats. */
    public static UnitType skiff, slicker, frostwake, cinderwake, maelstrom, lamprey;
    /** The submarines; they only come from spawn points on water. */
    public static UnitType lurker, barracuda, abyss;
    /** Submerged (untargetable and unhittable, see SubmarineUnitType) and Sonar Contact (a Sonar has it). */
    public static StatusEffect submerged, sonarContact;
    /** A Lamprey clamped onto a building: it stays put and drains the building (see LatchAbility). */
    public static StatusEffect latched;

    public Tide(){
        unit("skiff", "Skiff",
            "Tide. A fast amphibious boat that sprays water (Wet: lightning and electric damage hit harder) and fires a light gun. Slow on land.", """
            Tide. The first boat of every Tide wave. Its water jet does little damage but leaves targets Wet, and Wet units take extra damage from electric attacks, including the Tide's own shock coils. Fast on water, slow on land: catch it on the shore.
            """);
        counter("skiff", "Fast on water, slow on land. Leaves targets Wet, so lightning and electric damage hit harder. Fight it on the shore.");
        unit("slicker", "Slicker", "Tide. Sprays oil (Tarred: slowed, and fire burns hotter) and fires incendiary rounds. Slow on land.", """
            Tide. Coats targets in oil (Tarred) and then sets them alight with incendiary rounds; burning and tarred together hurt far more. Keep fire-sensitive blocks away from the shore it lands on.
            """);
        counter("slicker", "Its oil sets targets alight. Keep turrets apart so a fire doesn't spread, and fight it on land where it is slow.");
        unit("frostwake", "Frostwake", "Tide. Sprays cryofluid (Freezing) and drops mines behind it. Slow on land.", """
            Tide. Freezes what it hits and leaves a trail of mines: ground units chasing it walk into them. Mines go off under ground units only.
            """);
        counter("frostwake", "Freezes targets and drops mines behind it. Keep your own ground units off its trail.");
        unit("cinderwake", "Cinderwake", "Tide. Heavy boat that sprays slag (Melting), drops mines and arcs lightning at close range. Slow on land.", """
            Tide. A late, armoured boat. Its slag jet melts armour away, its shock coil punishes anything left Wet by Skiffs, and it seeds mines behind it.
            """);
        counter("cinderwake", "Melts armour with slag and arcs lightning at Wet targets. Kill the Skiffs first so its shocks find fewer Wet targets.");
        unit("maelstrom", "Maelstrom", "Tide boss. Sprays water and cryofluid, drops mines and arcs lightning; regenerates. Slow on land.", """
            Tide boss, every 20 waves from wave 45 (from wave 60 on Serpulo's sectors). Two jets (water and cryofluid) soak and freeze everything in front of it, the shock coil turns Wet targets into easy kills, and mines trail behind it. It regenerates; on land it slows to a crawl, so fight it on the shore.
            """);
        counter("maelstrom", "Tide boss: two jets, mines and a shock coil, and it regenerates. Fight it on the shore, where it slows to a crawl.");
        unit("lamprey", "Lamprey",
            "Tide. A robotic eel. From the water it leaps onto your nearest turret, over walls, and clamps on: the turret is frozen and drained until the Lamprey is killed. Shoot it while it hangs there, or with anti-air while it is in the air.", """
            Tide unit from wave 15 (wave 30 on Serpulo's sectors). A robotic eel, fast in water, slow on land. From the water it leaps up to 10 blocks onto your nearest turret, clearing walls, and clamps on beside it: the turret freezes (no reload, no turning) and loses health until the Lamprey dies. In the air only anti-air can hit it. On land it clamps onto any building it reaches except walls. Keep turrets back from the shore or covered by other turrets, so a clamped Lamprey dies fast.
            """);
        counter("lamprey", "Leaps from the water onto your nearest turret and freezes it. Keep turrets back from the shore, or covered by other turrets that can shoot it off. Anti-air can hit it in the air.");
        unit("lurker", "Lurker",
            "Tide submarine. Dives when not attacking; while submerged nothing can target or hit it except mines, unless a Sonar has it. Surfaces to fire cavitation torpedoes, which run under water and cannot be shot down.", """
            Tide. The first submarine, from wave 10 on maps with a spawn point on water, from wave 6 on the Tide's own planet (later near its start sector). Under water it is invisible to your turrets: build a [accent]Sonar[] near the coast so they can see it, or lay mines in the water. It surfaces for a moment whenever it fires, and then anything can hit it.
            """);
        counter("lurker", "Can't be hit under water. A Sonar puts it on contact so your turrets can fire; mines go off under it anyway.");
        unit("barracuda", "Barracuda", "Tide submarine. Twin cavitation torpedoes and a deck gun; dives when not attacking.", """
            Tide. A heavier hunter-killer from wave 20 (wave 13 on the Tide's own planet), with twin torpedoes and a deck gun for whatever it surfaces next to. Same counters as the Lurker: Sonar to see it, mines to hit it under water.
            """);
        counter("barracuda", "Twin torpedoes and a deck gun; dives when it stops firing. Sonar and mines, as for the Lurker.");
        unit("abyss", "Abyss",
            "Tide boss: a nuclear submarine. Never has to surface; fires heavy torpedoes and launches long-range incendiary missiles from below.", """
            Tide boss, every 25 waves from wave 60 on maps with a water spawn. It never surfaces, so without a Sonar in range it simply cannot be fought: only mines reach it. Its missiles can be shot down by point defence, its torpedoes cannot.
            """);
        counter("abyss", "Never surfaces. Only a Sonar lets your turrets hit it; point defence can shoot down its missiles.");

        text("submerged", "Submerged", "Under water: nothing can target or hit it except mines, until a Sonar picks it up.", "");
        text("sonar-contact", "Sonar Contact", "A Sonar has found it: even submerged, it can be targeted and hit.", "");
        text("latched", "Latched", "Clamped onto a building: it stays put, the building is frozen and drained until the unit is killed.", "");
    }

    @Override
    public void create(){
        submerged = new StatusEffect("submerged"){{
            color = Color.valueOf("3e6fb0");
            speedMultiplier = 0.85f;
        }};
        sonarContact = new StatusEffect("sonar-contact"){{
            color = Color.valueOf("7fe0ff");
        }};
        latched = new StatusEffect("latched"){{
            color = Color.valueOf("8fd8ff");
            speedMultiplier = 0f;
            disarm = true; //all its damage goes into the building it holds
        }};

        TideBoatUnit.register();
        //the boats: their liquids set up reactions (wet + shock, tarred + fire, freezing) for each other
        skiff = tideBoat("skiff", t -> {
            t.health = 160f;
            t.speed = 1.5f;
            t.hitSize = 9f;
            t.weapons.add(spray(Liquids.water, 5f, 30f, 0f), new Weapon(){{
                x = 4f;
                reload = 20f;
                shootSound = Sounds.shoot;
                bullet = new BasicBulletType(2.6f, 9f){{
                    lifetime = 40f;
                    width = 6f;
                    height = 8f;
                }};
            }});
        });
        slicker = tideBoat("slicker", t -> {
            t.health = 420f;
            t.speed = 1.2f;
            t.armor = 2f;
            t.hitSize = 12f;
            t.weapons.add(spray(Liquids.oil, 7f, 34f, 0f), new Weapon(){{
                x = 5.6f;
                reload = 40f;
                shootSound = Sounds.shootFlame;
                bullet = new BasicBulletType(2.4f, 12f){{
                    lifetime = 45f;
                    width = 7f;
                    height = 9f;
                    status = StatusEffects.burning;
                    statusDuration = 60f * 3f;
                    makeFire = true;
                    frontColor = Color.valueOf("ffd29a");
                    backColor = EclipsePal.heatGlow;
                }};
            }});
        });
        frostwake = tideBoat("frostwake", t -> {
            t.health = 900f;
            t.speed = 1f;
            t.armor = 4f;
            t.hitSize = 15f;
            t.weapons.add(spray(Liquids.cryofluid, 9f, 36f, 0f), mineDropper(180f, 60f, 28f));
            t.weapons.get(1).y = -8.4f; //the mine rack 34 px behind the centre of its 123 px hull
        });
        cinderwake = tideBoat("cinderwake", t -> {
            t.health = 3000f;
            t.speed = 0.8f;
            t.armor = 8f;
            t.hitSize = 20f;
            t.weapons.add(spray(Liquids.slag, 14f, 40f, 0f), mineDropper(150f, 80f, 30f), shock(14f, 12, 90f));
            t.weapons.get(1).y = -8.4f; //the mine rack 34 px behind the centre of its 157 px hull
        });
        maelstrom = tideBoat("maelstrom", t -> {
            t.health = 14000f;
            t.speed = 0.6f;
            t.armor = 12f;
            t.hitSize = 34f;
            t.abilities.add(regen(1f));
            t.weapons.add(spray(Liquids.water, 18f, 44f, -12.4f), spray(Liquids.cryofluid, 18f, 44f, 12.4f), mineDropper(90f, 120f, 34f), shock(24f, 16, 60f));
            t.weapons.get(2).y = -16.3f; //the mine racks at the stern of its 236 px hull
        });

        lamprey = tideBoat("lamprey", t -> {
            t.health = 520f;
            t.speed = 1.7f;
            t.armor = 3f;
            t.hitSize = 10f;
            t.abilities.add(new LatchAbility());
            t.weapons.add(shock(8f, 6, 45f));
        });

        //the submarines: they dive when not attacking (only mines and sonar reach them then)
        lurker = sub("lurker", false, t -> {
            t.health = 300f;
            t.speed = 1.1f;
            t.hitSize = 10f;
            t.weapons.add(torpedoes(45f, 90f, 0f, 160f));
            t.weapons.get(0).y = 8.4f; //the torpedo tube at the bow of its 81 px hull
        });
        barracuda = sub("barracuda", false, t -> {
            t.health = 1600f;
            t.speed = 0.9f;
            t.armor = 5f;
            t.hitSize = 16f;
            t.weapons.add(torpedoes(70f, 70f, 5.8f, 200f), new Weapon(){{
                y = 4.35f;
                rotate = true;
                mirror = false;
                x = 0f;
                reload = 25f;
                shootSound = Sounds.shootDuo;
                bullet = new BasicBulletType(3f, 14f){{
                    lifetime = 50f;
                    width = 7f;
                    height = 9f;
                }};
            }});
            t.weapons.get(0).y = 14f; //the torpedo tubes at the bow of its 139 px hull
        });
        abyss = sub("abyss", true, t -> {
            t.health = 18000f;
            t.speed = 0.6f;
            t.armor = 14f;
            t.hitSize = 36f;
            t.weapons.add(torpedoes(120f, 60f, 16f, 220f), new Weapon(){{
                mirror = false;
                x = 0f;
                y = 9.6f;
                reload = 60f * 6f;
                shootCone = 180f;
                inaccuracy = 4f;
                shootSound = Sounds.shootMissile;
                bullet = new MissileBulletType(3.6f, 80f){{
                    lifetime = 140f;
                    width = 10f;
                    height = 16f;
                    homingPower = 0.08f;
                    splashDamage = 500f;
                    splashDamageRadius = 56f;
                    status = StatusEffects.burning;
                    statusDuration = 60f * 4f;
                    hitEffect = Fx.massiveExplosion;
                    hitShake = 4f;
                    frontColor = Color.valueOf("fff1d6");
                    backColor = Color.valueOf("ff795e");
                    trailColor = backColor;
                }};
            }});
        });
    }

    /** A Tide boat: a hovering ground unit, so it crosses water and land (slow on land; see {@link AmphibiousAbility}). */
    static UnitType tideBoat(String name, Cons<UnitType> setup){
        UnitType t = new UnitType(name){{
            constructor = TideBoatUnit::new;
            hovering = true; //no drowning, no floor effects, and the game's hover path cost: over water and land alike
            canDrown = false;
            omniMovement = false;
            rotateSpeed = 3f;
            outlineColor = Pal.darkOutline;
            abilities.add(new AmphibiousAbility());
        }};
        setup.get(t);
        return t;
    }

    /** A Tide submarine: dives when not attacking; a nuclear one never surfaces. */
    static UnitType sub(String name, boolean nuclear, Cons<UnitType> setup){
        UnitType t = new SubmarineUnitType(name){{
            rotateSpeed = 2.5f;
            abilities.add(new DiveAbility(nuclear));
        }};
        setup.get(t);
        return t;
    }

    /** Cavitation torpedoes: they run under the surface (nothing can shoot them down) and only through water. */
    static Weapon torpedoes(float dmg, float reloadTicks, float offsetX, float travel){
        //parameter names differ from Weapon/BulletType fields: in {{ }} an inherited field would shadow them
        return new Weapon(){{
            mirror = offsetX != 0f;
            x = offsetX;
            reload = reloadTicks;
            shootCone = 20f;
            shootSound = Sounds.shootMissileSmall;
            bullet = new TorpedoBulletType(2.4f, dmg){{
                lifetime = travel / 2.4f;
                splashDamage = dmg * 0.4f;
                splashDamageRadius = 16f;
                frontColor = Color.valueOf("d8f4ff");
                backColor = Color.valueOf("3e6fb0");
            }};
        }};
    }

    /** A liquid jet in front of the boat; the liquid's status (wet, tarred, freezing, melting) sets up reactions. */
    static Weapon spray(Liquid liquid, float dmg, float travel, float offsetX){
        return new Weapon(){{
            mirror = false;
            x = offsetX;
            reload = 6f;
            shootCone = 30f;
            inaccuracy = 6f;
            shootSound = Sounds.none;
            bullet = new LiquidBulletType(liquid){{
                damage = dmg;
                speed = 3f;
                lifetime = travel / 3f;
                puddleSize = 4f;
                orbSize = 3f;
                knockback = 0.6f;
            }};
        }};
    }

    /** Drops a mine behind the boat every so often: a trap for ground units following it. */
    static Weapon mineDropper(float reloadTicks, float splash, float radius){
        return new Weapon(){{
            mirror = false;
            x = 0f;
            y = -6f;
            reload = reloadTicks;
            shootCone = 360f;
            ignoreRotation = true;
            shootSound = Sounds.none;
            bullet = TurretBullets.mine(splash, radius, 0f);
        }};
    }

    /** An electric arc: extra damage on wet targets (vanilla's wet + shocked reaction). */
    static Weapon shock(float dmg, int length, float reloadTicks){
        return new Weapon(){{
            mirror = false;
            x = 0f;
            reload = reloadTicks;
            shootCone = 40f;
            shootSound = Sounds.shootArc;
            bullet = new LightningBulletType(){{
                damage = dmg;
                lightningLength = length;
                lightningColor = EclipsePal.electric;
                status = StatusEffects.shocked;
            }};
        }};
    }
}
