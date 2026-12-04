<sub>[ECLIPSE developer docs](README.md) › Content</sub>

# Turrets and combat

<img src="../src/eclipse/content/turrets/rivet/rivet.png" height="32" alt="Rivet">&nbsp;
<img src="../src/eclipse/content/turrets/sickle/sickle.png" height="48" alt="Sickle">&nbsp;
<img src="../src/eclipse/content/turrets/acidmortar/acid-mortar.png" height="48" alt="Acid Mortar">&nbsp;
<img src="../src/eclipse/content/turrets/jammer/jammer.png" height="48" alt="Jammer">&nbsp;
<img src="../src/eclipse/content/turrets/stardustlauncher/stardust-launcher.png" height="64" alt="Stardust Launcher">&nbsp;
<img src="../src/eclipse/content/turrets/bombard/bombard.png" height="64" alt="Bombard">&nbsp;
<img src="../src/eclipse/content/turrets/eventhorizon/event-horizon.png" height="64" alt="Event Horizon">

Turrets, the bullet code they share, the ammunition ECLIPSE adds to vanilla turrets, status effects, turret
statistics and walls.

**Code** `src/eclipse/content/turrets/` &nbsp;·&nbsp; **Base class** `BlockDefinition` &nbsp;·&nbsp; **Shared**
`TurretBullets`, `MineBulletType`, `InertBulletType`, `BulletHits`, `LimitedTurret`, `Jammer`, `Munitions`

**On this page:** [A turret definition](#a-turret-definition) · [Shared turret code](#shared-turret-code) ·
[Ammunition for vanilla turrets](#ammunition-for-vanilla-turrets) · [Status effects](#status-effects) ·
[Turret statistics](#turret-statistics) · [Turret modules](#turret-modules) · [Look and feel](#look-and-feel) ·
[Walls](#walls)

## A turret definition

A turret is a `BlockDefinition` in `src/eclipse/content/turrets/<name>/`. A class only that turret uses goes in the same
folder, and so do blocks that only serve it (the Casing Fabricator):

```
src/eclipse/content/turrets/rivet/
├── Rivet.java          the definition
├── SpinTurret.java     the turret class: fires faster the longer it keeps shooting
├── rivet.png
└── rivet-heat.png
```

Shortened from `Rivet.java`:

```java
public class Rivet extends BlockDefinition{
    public static Block rivet;

    public Rivet(){
        name = "Rivet";
        description = "A small gatling. It starts slow, but the longer it keeps firing, the faster it shoots...";
        wiki = """
            The first ECLIPSE turret, buildable in the copper age. ...
            """;
    }

    @Override
    public Block create(){
        return rivet = new SpinTurret("rivet"){{
            requirements(Category.turret, with(Items.copper, 45, Items.lead, 25, Items.graphite, 15, copperGear, 6));
            size = 1;
            range = 115f;
            reload = 30f;
            shootSound = Sounds.shootDuo;
            coolant = consumeCoolant(0.1f);
            ammo(
                Items.copper, rivetRound(...),
                Items.graphite, rivetRound(...),
                Items.silicon, rivetRound(...)
            );
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.duo;
    }

    @Override
    public Content menuAfter(){
        return Blocks.duo;
    }
}
```

> [!TIP]
> Put the real numbers in the wiki page: damage per second compared with a Duo, range, what each ammo does. Players
> compare turrets there, and the wiki's comparison table reads the rest from the game data.

## Shared turret code

| Class | Use it for |
|---|---|
| `TurretBullets` | `mine(splash, radius, speed)`: a mine that waits on the ground up to 30 s and goes off under the first ground unit. `blasted(bullet)`: blast compound ammo marks what it hits with vanilla's Blasted, as vanilla blast ammo does. |
| `MineBulletType` | The mine itself. It also goes off under a submerged submarine, and its blast reaches submerged subs, which other bullets pass through. |
| `InertBulletType` | A bullet that never collides and can't be hit, absorbed or reflected: a cloud, a fuse mark, a shockwave. It does its work in its own update, draw or despawn. |
| `BulletHits.hurt(bullet, unit, damage)` | Damage a bullet deals outside its own collision: shockwaves, pulls, chain jumps. |
| `LimitedTurret` | An item turret that keeps at most `maxActive` shots alive (the Apiary's drones, the Cloudbreaker's aerial mines). Only the turret's own shots count, not what they fire. |
| `Jammer` | The Jammer block: pulses every few seconds and jams enemy units in range. The status refreshes instead of stacking, bosses are jammed half as long, and it never touches buildings. |

> [!IMPORTANT]
> Damage a bullet deals outside its collision must go through `BulletHits.hurt(...)`, never `unit.damage(...)`. It
> reports the hit like a normal one, so kill credit and turret statistics count it.

## Ammunition for vanilla turrets

`Munitions.load()` adds ECLIPSE materials as ammo to vanilla turrets. Each adds an effect vanilla ammo lacks, rather
than more damage:

| Ammo | Turrets | Effect |
|---|---|---|
| Tungsten carbide, armour-piercing | Duo, Fuse, Salvo, Spectre | Ignores armour |
| Sulfur, caustic shells | Hail, Ripple | Splashes Etched, which halves armour so every other turret hits harder |
| Lead-acid cell, EMP shells | Hail, Ripple | Little damage, but everything in the blast is Jammed (weapons 40% slower) for 4 s |

`Munitions.turrets()` lists these turrets for the tests and the showcase.

## Status effects

`Munitions` also makes the two statuses several things share:

| Status | Effect | Applied by |
|---|---|---|
| Etched | Armour halved | Sulfur shells, the Acid Mortar |
| Jammed | Weapons 40% slower | The Jammer, EMP shells, the Leviathan's jamming pulse |

Their names and descriptions are in `bundle.properties` (`status.eclipse-etched.*`, `status.eclipse-jammed.*`),
because no single definition owns them. A status only one family uses is made in that family's `create()`, with its
texts from `text(...)`.

## Turret statistics

`TurretStats` adds DPS (over the last 5 s), kills and total damage bars to every turret's info panel, vanilla and
modded. The game reports each hit but not its damage, so every unit's health plus shield is noted at the start of each
update, and a hit's damage is how much that dropped. Fragments, mines and lightning a turret's shots release count for
that turret. Counted since the map loaded.

`TurretStats.init()` runs after `Augmentation.init()`, so the extra damage of turret modules is counted too.

## Turret modules

Military modules (damage, accuracy, projectile speed, cooling, rapid fire) work through `Augmentation`:

- each bullet an augmented turret fires is adjusted once, right after it is fired;
- only the turret's own shots are adjusted: fragments, split bullets and mines keep their spread and timing;
- accuracy and projectile speed only apply to moving projectiles, not beams and lasers.

See [Upgrade modules](upgrade-modules.md).

## Look and feel

Set `shootEffect`, `smokeEffect`, `ammoUseEffect`, `shootSound` and `heatColor` on the turret as in vanilla, and draw a
`<name>-heat.png` layer if it glows when firing.

Colours that mean the same thing everywhere are in `EclipsePal`:

| Colour | Means |
|---|---|
| `heatGlow` | Furnace flames, heater glows, heat turrets, fire |
| `electric` | Lightning, arcs, EMP |
| `jamming` | The Jammer, Jammed, EW pulses |

A colour only one turret uses stays in its file.

## Walls

Walls are `ContentFamily`s in `src/eclipse/content/walls/<family>/`, a wall and its large version in one file
(`compositewalls`, `superalloywalls`, `surgesuperalloywalls`).

<img src="../src/eclipse/content/walls/superalloywalls/superalloy-wall.png" height="32" alt="Superalloy Wall">&nbsp;
<img src="../src/eclipse/content/walls/superalloywalls/superalloy-wall-large.png" height="64" alt="Large Superalloy Wall">

---

<sub>[← Ores and minerals](ores-and-minerals.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Units and factions →](units-and-factions.md)</sub>
