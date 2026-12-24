<sub>[ECLIPSE developer docs](README.md) › Content</sub>

# Upgrade modules

| <img src="../src/eclipse/content/augments/productionaccelerator/production-accelerator-1.png" height="32" alt=""> | <img src="../src/eclipse/content/augments/productionaccelerator/production-accelerator-2.png" height="32" alt=""> | <img src="../src/eclipse/content/augments/productionaccelerator/production-accelerator-3.png" height="32" alt=""> | <img src="../src/eclipse/content/augments/productionaccelerator/production-accelerator-4.png" height="32" alt=""> | <img src="../src/eclipse/content/augments/productionaccelerator/production-accelerator-5.png" height="32" alt=""> | <img src="../src/eclipse/content/augments/augmentationcoupler/augmentation-coupler.png" height="32" alt=""> |
|:-:|:-:|:-:|:-:|:-:|:-:|
| I | II | III | IV | V | Coupler |

Upgrade modules are items the player manufactures and belts into an Augmentation Coupler next to any machine, vanilla
or ECLIPSE. Above: the five tiers of the Production Accelerator, and the coupler.

**Code** `src/eclipse/content/augments/` &nbsp;·&nbsp; **Base class** `ModuleFamily` &nbsp;·&nbsp; **Shared**
`AugmentModule`, `AugmentationCoupler`, `Augmentation`, `ModuleAssembler`, `ModuleRecycler`, `AugmentContent`

**On this page:** [How it works](#how-it-works) · [A module family](#a-module-family) ·
[What a module can do](#what-a-module-can-do) · [Which machines a module fits](#which-machines-a-module-fits) ·
[Stacking](#stacking) · [The coupler](#the-coupler)

## How it works

```mermaid
flowchart LR
    A["Module Assembler<br/>makes the module item"] --> B["Belt"]
    B --> C1["Coupler"]
    B --> C2["Coupler"]
    C1 --> G["Augmentation<br/>combines every module<br/>on the machine"]
    C2 --> G
    G --> E["Effects<br/>speed, power, yield,<br/>damage..."]
    E --> M["The machine"]
```

| Class | What it is |
|---|---|
| `AugmentModule` | A module: an `Item` with its effects, tier, category and which machines it fits. |
| `AugmentationCoupler` | The block that holds modules and applies them to one adjacent machine. |
| `Augmentation` | Combines every coupler's modules into one set of effects per machine. |
| `ModuleAssembler` | The blocks that make modules (Basic and Advanced Module Assembler, Aetherite Module Forge...). |
| `ModuleRecycler` | Takes modules apart again. |
| `DrawModuleWork` | The drawer of both: shows the chosen module taking shape on the machine, in step with the craft. |
| `AugmentContent` | The compatibility sets (`Fit`s) and the `module(...)` helper. |

## A module family

All tiers of one module go in one `ModuleFamily` file in `src/eclipse/content/augments/<family>/` and share one Codex
page. Shortened from `productionaccelerator/ProductionAccelerator.java`:

```java
public class ProductionAccelerator extends ModuleFamily{
    public static AugmentModule productionAccelerator1, productionAccelerator2;

    public ProductionAccelerator(){
        text("production-accelerator-1", "Production Accelerator I",
            "Makes the attached machine work 10% faster. The coupler draws extra power to drive it.");
        text("production-accelerator-2", "Production Accelerator II",
            "Makes the attached machine work 20% faster. The coupler draws extra power to drive it.");
        wiki = """
            Makes the machine work faster. The coupler draws extra power for it, ...
            """;
    }

    @Override
    public void create(){
        productionAccelerator1 = accelerator(1, 0.10f, 0.25f, 0.3f, 360f, with(Items.silicon, 20, Items.lead, 20, Items.graphite, 10));
        productionAccelerator2 = accelerator(2, 0.20f, 0.5f, 0.5f, 600f, with(microchip, 5, aluminium, 10, Items.silicon, 20));
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, productionAccelerator1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, productionAccelerator2);
    }

    static AugmentModule accelerator(int t, float bonus, float flatCost, float relativeCost, float time, ItemStack[] inputs){
        return new AugmentModule("production-accelerator-" + t, ModuleCategory.production){{
            tier = t;
            speedBonus = bonus;
            flatPowerCost = flatCost; //per tick, like consumePower()
            relativePowerCost = relativeCost;
            fit = producers;
            craftTime = time;
            recipe = inputs;
            cost = 1f + t;
        }};
    }
}
```

- Each tier's sprite is named after it: `production-accelerator-1.png` to `-5.png`. The case has the category's colour and
  one gold pin per tier. `art/drafts/augments/modules.py` draws them all.
- Tier I usually comes after the Basic Module Assembler in research, and tier II after the Advanced one.
- Modules are researched in the tech tree, not unlocked by producing them like other items (the assemblers only offer
  unlocked modules). The research cost comes from the module's recipe, the way a block's comes from its build cost.
- `AugmentContent.module(id, category, tier, flatCost, time, inputs, setup)` makes any module in one line, with `setup`
  setting its effect and `fit`.
- `AugmentContent.load()` runs after all module families and adds a component to every module's recipe.

> [!WARNING]
> Inside `new AugmentModule(...){{ ... }}` the module's fields are in scope by their plain names, so a parameter called
> `tier` would hide the field: `tier = tier;` assigns the parameter to itself. Name parameters differently from the
> fields they set (`int t`, then `tier = t;`), as above.

## What a module can do

Set any of these on an `AugmentModule`. Fractions are written as 0.2 for 20%.

| Field | Effect |
|---|---|
| `speedBonus` | Extra machine speed. Paid for with `flatPowerCost` (per tick) plus `relativePowerCost` times the machine's own power use, drawn by the coupler. |
| `speedPenalty` | Slows the machine. Penalties add up without diminishing returns. |
| `powerReduction` | Part of the machine's power draw refunded to its grid. |
| `yieldBonus` | Extra output per production cycle, through a fractional accumulator. |
| `inputSaving` | Part of the consumed inputs refunded to the machine each cycle. |
| `recycleFraction` | Part of the consumed inputs returned as scrap, which the coupler outputs. |
| `coolantUse` | Coolant needed per tick, in water-equivalents (colder coolants last longer). |
| `thermalSupply` | Heat for a heat-driven machine, as a fraction of what it needs. |
| `pressureBoost`, `catalystLife` | Faster pressurising; longer catalyst life. |
| `liquidYield`, `wasteRecovery` | More product liquid (waste excluded); acidic waste turned back into acid. |
| `thermalRecovery` | Waste heat turned into power. |
| `overchargeBonus` | A speed burst: the coupler charges for 15 s, then bursts for 5 s. |
| `capacitorCapacity` | An energy store that keeps the machine powered through shortages; fills from empty in 20 s of spare power. |
| `analyzer` | Shows the ore deposits around a drill (10 tiles). |
| `damageBonus`, `accuracy`, `projectileSpeed`, `coolingBonus` | Turret modules. |
| `unique`, `legendary` | Only one of the family works per machine. Legendary modules are always unique. |
| `exclusiveGroup` | Modules of different families in the same group can't both work on one machine; the first attached wins. |
| `fit` | Which machines it attaches to (see below). |
| `recipe`, `craftTime` | What the module assembler needs to make it, and how long it takes. |

`tier` is 1 to 5. `category` sets the colour the interface shows it in:

| `production` | `energy` | `industrial` | `mining` | `chemical` | `military` | `legendary` |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| `ff9a3c` | `5ab8ff` | `ffd84a` | `c47a3c` | `b37aff` | `ff5a5a` | `e8d8ff` |

## Which machines a module fits

A module's `fit` is an `AugmentModule.Fit`: a test on the block, and a key that names it in the module's stats
(`stat.eclipse-compat-<key>` in the bundle). `AugmentContent` has the common ones:

| Fit | Machines |
|---|---|
| `Fit.any` | Anything |
| `producers` | Crafters (vanilla and ECLIPSE), separators, drills and solid pumps |
| `itemProducers`, `itemConsumers` | Machines with item output, or item input, per cycle |
| `powered` | Machines with a normal power draw (not batteries) |
| `chemicalMachines` | Crafters that consume or produce liquids |
| `heatConsumers`, `hotMachines` | Heat-driven machines; heat producers, heat-driven machines and smelters |
| `pressurized`, `catalytic`, `wasteProducers` | Machines that use pressure, use a catalyst, or make acidic waste |
| `liquidProducers` | Crafters with a product liquid |
| `drills`, `turrets` | Drills; turrets |

Compatibility is read from the block itself (`MachineIO`, its consumers), so a new machine gets the right modules without
being listed anywhere.

## Stacking

`Augmentation` combines all modules on one machine, from every coupler next to it, into one `Effects`. The strongest
module of a kind counts fully and each further one half as much as the one before (`diminishing`, 0.5).

Three Production Accelerators on one machine:

| Module | Bonus | Weight | Counts for |
|---|--:|:-:|--:|
| Production Accelerator III | +35% | x1 | +35% |
| Production Accelerator II | +20% | x½ | +10% |
| Production Accelerator I | +10% | x¼ | +2.5% |
| **Total speed** | | | **+47.5%** |

Each kind of bonus also has a cap:

| Bonus | Cap | Bonus | Cap | Bonus | Cap |
|---|--:|---|--:|---|--:|
| Speed | +150% | Thermal supply | 75% | Thermal recovery | 50% |
| Power reduction | 50% | Pressure | +200% | Damage | +60% |
| Yield | 50% | Catalyst life | +200% | Accuracy | 100% |
| Input saving | 50% | Liquid yield | 50% | Projectile speed | +100% |
| Recycling | 30% | Waste recovery | 60% | Cooling | +300% |

- Speed penalties add up without diminishing.
- In an `exclusiveGroup`, only one family works per machine (the first attached). Unique and legendary modules work once
  per machine. Blocked modules show as conflicting on the coupler.
- The first coupler linked to a machine is its lead coupler (`Augmentation.isLead`) and recalculates the machine's
  effects every update. Links change only on events (a target chosen, a coupler or machine removed, a world loaded),
  never by scanning the map.

## The coupler

| Part | How it works |
|---|---|
| **Target** | Chosen automatically when exactly one machine is next to it; otherwise the player taps the machine while configuring the coupler. Stored as a relative offset, so it survives saving, schematics and multiplayer. |
| **Modules** | Inserted like any item, up to `slots`. Unloaders and players can take them out. |
| **Speed** | Through the game's own boost and slowdown. |
| **Power savings** | Refunded into the machine's grid. |
| **Yield, saving, recycling** | Applied when the machine finishes a production cycle, detected from its progress counter. |
| **`onlyCategory`** | Limits a coupler to one category (the Chemical Augmentation Interface). |
| **`wells`**, **`moduleSize`** | Where the coupler shows the modules it holds, in sprite pixels from its middle (y down), and how large. Each needs an open well in the coupler's sprite. |

`<coupler>-light.png` is a white mask of one well's collar, centred on the sprite. The coupler draws it round every
module in the colour of the module's category: bright while the module works, dim while it doesn't, red on a conflict.
`<coupler>-connector.png` is the plug on the right edge, turned towards the target.

Vanilla cores refuse modules (`CoreRules.patchVanillaCores()`): they are machine parts, not building materials. Cores
from other mods are left alone.

---

<sub>[← Planets](planets.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Logistics →](logistics.md)</sub>
