package eclipse.content.units.swarm;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import eclipse.content.materials.acids.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;

import static eclipse.content.materials.biochemistry.Biochemistry.*;
import static mindustry.Vars.*;
import static eclipse.content.units.UnitParts.*;

/**
 * The Swarm, an enemy faction (setup/FactionWaves sends it): many cheap self-repairing biological machines, acid and
 * spores, units that split or breed. At full health their regeneration grows an exoskeleton (ExoskeletonAbility);
 * Scrabba, a melee scorpion, is its late boss. Enemy-only: never researched or built; the database still shows them.
 */
public class Swarm extends UnitLine{
    public static UnitType mite, wasp, spitter, brood, behemoth, scrabba;
    /** The exoskeleton (see ExoskeletonAbility): while it holds, the unit takes 20% less damage. */
    public static StatusEffect exoskeleton;
    /** A freshly laid egg (the Behemoth's Mites): it can't move or attack and takes double damage until it hatches. */
    public static StatusEffect incubating;

    static final Color chitinOutline = Color.valueOf("23261f");
    static final Color acid = Color.valueOf("8f8a3a");
    static final Color eggRim = chitinOutline, eggShell = Color.valueOf("79cf38"),
        eggShine = Color.valueOf("c4ff6e"), eggSpots = Color.valueOf("437f26");

    public Swarm(){
        unit("mite", "Mite", "Swarm. Small self-repairing biological machine that spits acid at close range. Comes in large numbers.", """
            Swarm. A small self-repairing machine that spits acid at close range. Weak alone, but it comes in growing numbers on every Swarm wave, and Broods and Behemoths release more. Splash damage handles them best.
            """);
        counter("mite", "They come in numbers and repair themselves. Splash damage (Ripple, Acid Mortar, Tremor) clears them before they reach your walls; keep steady fire on them so their exoskeleton never grows.");
        unit("wasp", "Wasp", "Swarm. Fast flyer whose acid sting corrodes its target.", """
            Swarm. A fast flyer whose acid sting corrodes its target. The first come on wave 6, on Serpulo's sectors on wave 22: have anti-air by then.
            """);
        counter("wasp", "Fast flyers with an acid sting. Anti-air that hits several at once (Thunderhead, Cloudbreaker, Scatter) beats them.");
        unit("spitter", "Spitter", "Swarm. Lobs globs of acid that leave corrosive pools.", """
            Swarm. Lobs acid that leaves corrosive pools. Outrange it, or it will slowly eat through your front line.
            """);
        counter("spitter", "Lobs acid from behind the swarm and leaves corrosive pools. Out-range it with artillery, and keep walls a few tiles in front of your turrets.");
        unit("brood", "Brood", "Swarm. Sprays spores that slow its targets. When it dies it bursts into four Mites.", """
            Swarm. Sprays spores that slow its targets, and bursts into four Mites when it dies. Kill it before it reaches your walls.
            """);
        counter("brood", "Bursts into four Mites when it dies. Kill it away from your walls, with splash ready for what comes out.");
        unit("behemoth", "Behemoth",
            "Swarm boss. Regenerates quickly, keeps laying Mite eggs (they hatch after 3 seconds: kill them before they do) and bombards with acid.", """
            Swarm boss. It regenerates quickly, lays a Mite egg every 6 seconds while it advances and bombards with acid. It comes every 12 waves, from wave 30 in custom games and from wave 46 on Serpulo's sectors. The eggs hatch after 3 seconds; until then they cannot move or attack and take double damage, so splash turrets can wipe each clutch. Focus fire on it; long fights only give it more Mites.
            """);
        counter("behemoth", "Lays Mite eggs as it walks. Splash the eggs before they hatch (3 seconds), and focus fire on the Behemoth: long fights only give it more Mites. Sulfur shells (Etched) stop its exoskeleton growing back.");
        unit("scrabba", "Scrabba",
            "Swarm boss: a giant scorpion and a melee unit. Its claws crush everything in a 3x3 area in front of it, walls included; its stinger saps its target, healing Scrabba and leaving the target Sapped. Its exoskeleton holds up to 3000 damage.", """
            Swarm boss: a giant scorpion, every 20 waves from wave 50 (from wave 66 on Serpulo's sectors; on the Hive from wave 30 on its hardest sectors, up to 15 waves later on calm ones). The first melee unit: it walks up to your walls and its claws crush a 3x3 area in front of them, walls included, with double damage to buildings. Its stinger saps whatever it hits, healing Scrabba and leaving the target Sapped. Its exoskeleton holds up to 3000 damage and grows back at full health. Keep steady fire on it so the exoskeleton never returns, etch it with sulfur shells, and keep layered walls so it can't chew straight through.
            """);
        counter("scrabba", "A melee unit: it has to reach your walls. Hit it hard while it walks up, keep steady fire on it so its exoskeleton stays down, and etch it with sulfur shells. Several wall layers buy time against its claws; its stinger heals it, so focus fire.");

        text("exoskeleton", "Exoskeleton", "A hard outer layer grown at full health: it takes damage first, and while it holds the unit takes 20% less damage.", "");
        text("incubating", "Incubating", "A freshly laid egg: it cannot move or attack and takes double damage until it hatches.", "");
    }

    public static UnitType[] all(){
        return new UnitType[]{mite, wasp, spitter, brood, behemoth, scrabba};
    }

    static void drawEgg(float x, float y, float r){
        Draw.color(eggRim);
        Fill.circle(x, y, r + 1f);
        Draw.color(eggShell);
        Fill.circle(x, y, r);
        Draw.color(eggShine);
        Fill.circle(x - r * 0.3f, y + r * 0.3f, r * 0.35f);
        Draw.color(eggSpots, 0.5f + Mathf.absin(Time.time, 6f, 0.4f));
        Fill.circle(x + r * 0.35f, y - r * 0.2f, r * 0.18f);
        Fill.circle(x - r * 0.2f, y - r * 0.4f, r * 0.13f);
        Draw.reset();
    }

    /** Chitin a dead Swarm unit leaves: about one per 8 units of size. */
    static int chitinOf(Unit unit){
        return Math.max(1, Mathf.round(unit.hitSize / 8f));
    }

    @Override
    public void create(){
        //a Swarm unit killed near a core: its shell plates are gathered into the closest enemy core within 60 blocks
        Events.on(UnitDestroyEvent.class, e -> {
            if(net.client() || !Structs.contains(all(), e.unit.type)) return;
            Building core = state.teams.closestEnemyCore(e.unit.x, e.unit.y, e.unit.team);
            if(core == null || !core.within(e.unit, 60f * tilesize)) return;
            int add = Math.min(chitinOf(e.unit), core.getMaximumAccepted(chitin) - core.items.get(chitin));
            if(add > 0) core.items.add(chitin, add);
        });
        exoskeleton = new StatusEffect("exoskeleton"){{
            color = Color.valueOf("d8c48a");
            healthMultiplier = 1.25f; //damage taken / 1.25: 20% less
        }};
        incubating = new StatusEffect("incubating"){{
            color = Color.valueOf("e8d8a0");
            speedMultiplier = 0f;
            disarm = true;
            healthMultiplier = 0.5f; //takes double damage: a soft target until it hatches
        }

            @Override
            public void draw(Unit unit){
                float z = Draw.z();
                Draw.z(Layer.groundUnit + 1f);
                drawEgg(unit.x, unit.y, unit.hitSize * 0.85f);
                Draw.z(z);
            }
        };

        mite = swarmSpider("mite", 6, 14f, 2f, t -> {
            t.health = 70f;
            t.speed = 0.9f;
            t.hitSize = 9f; //the reaper's (same tier)
            t.abilities.add(regen(0.1f), new ExoskeletonAbility(30f, 0.1f));
            t.weapons.add(new Weapon(){{
                mirror = false;
                x = 0f;
                reload = 24f;
                shootCone = 30f;
                shootSound = Sounds.none;
                bullet = new LiquidBulletType(Acids.acidicWaste){{
                    damage = 7f;
                    speed = 2.5f;
                    lifetime = 20f;
                    puddleSize = 3f;
                    orbSize = 3f;
                }};
            }});
        });
        wasp = swarmFlyer("wasp", t -> {
            t.health = 140f;
            t.speed = 3.2f;
            t.hitSize = 9f;
            t.engineSize = 0f; //it flies on its wings
            t.accel = 0.12f;
            t.drag = 0.05f;
            t.abilities.add(regen(0.15f), new ExoskeletonAbility(50f, 0.15f));
            t.weapons.add(new Weapon(){{
                mirror = false;
                x = 0f;
                reload = 30f;
                shootSound = Sounds.shoot;
                bullet = new BasicBulletType(3.5f, 10f){{
                    lifetime = 35f;
                    width = 5f;
                    height = 9f;
                    status = StatusEffects.corroded;
                    statusDuration = 60f * 2f;
                    frontColor = Color.valueOf("c9d36a");
                    backColor = acid;
                }};
            }});
        });
        spitter = swarmSpider("spitter", 6, 20f, 3f, t -> {
            t.health = 320f;
            t.speed = 0.55f;
            t.armor = 2f;
            t.hitSize = 13f; //the bulwark's (same tier)
            t.abilities.add(regen(0.25f), new ExoskeletonAbility(120f, 0.25f));
            t.weapons.add(new Weapon(){{
                mirror = false;
                x = 0f;
                reload = 70f;
                shootSound = Sounds.shootArtillerySap;
                bullet = new ArtilleryBulletType(2.2f, 10f){{
                    splashDamage = 25f;
                    splashDamageRadius = 20f;
                    lifetime = 90f;
                    width = height = 10f;
                    frontColor = Color.valueOf("c9d36a");
                    backColor = acid;
                    status = StatusEffects.corroded;
                    statusDuration = 60f * 3f;
                    puddleLiquid = Acids.acidicWaste;
                    puddles = 4;
                    puddleRange = 10f;
                    puddleAmount = 20f;
                }};
            }});
        });
        brood = swarmSpider("brood", 8, 28f, 5f, t -> {
            t.health = 950f;
            t.speed = 0.45f;
            t.armor = 5f;
            t.hitSize = 18f;
            t.abilities.add(regen(0.5f), new ExoskeletonAbility(350f, 0.5f), new SpawnDeathAbility(mite, 4, 12f));
            t.weapons.add(new Weapon(){{
                mirror = false;
                x = 0f;
                reload = 40f;
                shoot.shots = 3;
                inaccuracy = 15f;
                shootSound = Sounds.shootSap;
                bullet = new BasicBulletType(2.5f, 14f){{
                    lifetime = 40f;
                    width = height = 8f;
                    status = StatusEffects.sporeSlowed;
                    statusDuration = 60f * 3f;
                    frontColor = Color.valueOf("b37aff");
                    backColor = Color.valueOf("7457ce");
                }};
            }});
        });
        behemoth = swarmSpider("behemoth", 8, 38f, 7f, t -> {
            t.health = 9000f;
            t.speed = 0.35f;
            t.armor = 10f;
            t.hitSize = 30f;
            //its Mites are laid as eggs that hatch after 3 s: splash can wipe a clutch before it hatches
            t.abilities.add(regen(2f), new ExoskeletonAbility(2500f, 2f), new EggSpawnAbility(mite, 60f * 6f, 0f, -8f));
            t.weapons.add(new Weapon(){{
                mirror = false;
                x = 0f;
                reload = 90f;
                shootSound = Sounds.shootArtillerySapBig;
                bullet = new ArtilleryBulletType(2.4f, 30f){{
                    splashDamage = 80f;
                    splashDamageRadius = 34f;
                    lifetime = 100f;
                    width = height = 16f;
                    frontColor = Color.valueOf("c9d36a");
                    backColor = acid;
                    status = StatusEffects.corroded;
                    statusDuration = 60f * 4f;
                    puddleLiquid = Acids.acidicWaste;
                    puddles = 8;
                    puddleRange = 18f;
                    puddleAmount = 30f;
                }};
            }});
        });

        scrabba = swarmSpider("scrabba", 8, 52f, 10f, t -> {
            t.health = 16000f;
            t.speed = 0.42f;
            t.armor = 14f;
            t.hitSize = 34f;
            t.rotateSpeed = 2.2f;
            t.abilities.add(regen(2.5f), new ExoskeletonAbility(3000f, 2.5f));
            t.weapons.add(new Weapon(){{
                //the palms of the 200 px sprite; the crush still lands 25 units ahead, on the block in front of the claw
                x = 15f;
                y = 16f;
                alternate = true;
                reload = 50f;
                shootCone = 45f;
                shootY = 9f; //(pressed against a wall: its centre)
                shootSound = Sounds.shootSmite;
                bullet = new ExplosionBulletType(160f, 13f){{ //radius 13 around a block: it and its 8 neighbours
                    killShooter = false;
                    splashDamagePierce = true; //every block in the area, not only the first one facing it
                    rangeOverride = 30f;
                    buildingDamageMultiplier = 2f;
                    //a fixed-size blast: Fx.dynamicExplosion takes its size from the rotation, which for a bullet's hit is its angle (0-360)
                    hitEffect = Fx.blastExplosion;
                    shootEffect = Fx.none;
                    smokeEffect = Fx.none;
                }};
            }}, new Weapon(){{
                mirror = false;
                x = 0f;
                y = -6f;
                rotate = true;
                rotateSpeed = 4f;
                reload = 45f;
                shootSound = Sounds.shootSap;
                bullet = new SapBulletType(){{
                    sapStrength = 0.6f;
                    length = 72f;
                    damage = 70f;
                    status = StatusEffects.sapped;
                    statusDuration = 60f * 4f;
                    color = Color.valueOf("c9d36a");
                    width = 0.6f;
                }};
            }});
        });
    }

    /**
     * A Swarm spider. It walks on long jointed hairy legs (legs, legLength in world units, legBaseOffset); without
     * allowLegStep it stays a ground unit, blocked by walls.
     */
    static UnitType swarmSpider(String name, int legs, float legLen, float legBase, Cons<UnitType> setup){
        UnitType t = new UnitType(name){{
            constructor = LegsUnit::create;
            legCount = legs;
            legLength = legLen;
            legBaseOffset = legBase;
            shieldColor = ExoskeletonAbility.chitin; //the exoskeleton's hit flash
            outlineColor = chitinOutline;
        }};
        setup.get(t);
        return t;
    }

    static UnitType swarmFlyer(String name, Cons<UnitType> setup){
        UnitType t = new UnitType(name){{
            constructor = UnitEntity::create;
            flying = true;
            circleTarget = true;
            shieldColor = ExoskeletonAbility.chitin;
            outlineColor = chitinOutline;
        }};
        setup.get(t);
        return t;
    }
}
