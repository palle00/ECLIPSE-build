package eclipse.content.materials.petrochemicals;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Oil refining and the C1-C3 chemistry: fuels, olefins, methanol, sulfur and coke, and the flue gas they leave. */
public class Petrochemicals extends MaterialFamily{
    public static Item sulfur, petroleumCoke;
    public static Liquid methane, hydrogenSulfide, naphtha, hydrotreatedNaphtha, reformate, diesel, ethylene, propylene, acrylonitrile, methanol, flueGas, carbonDioxide;

    public Petrochemicals(){
        text("sulfur", "Sulfur",
            "Recovered from crude oil during distillation. Burned with oxygen to make sulfuric acid. Also caustic shells for Hail and Ripple that etch enemy armour.", """
            Sulfur is a byproduct of refining: the Distillation Column recovers some from crude oil, and the Claus process in the Chemical Reactor recovers much more from the column's hydrogen sulfide. Most of it goes into the Sulfuric Acid Plant.

            It is also caustic ammunition for Hail and Ripple: its shells etch enemy armor, so every other gun hits harder.
            """);
        text("petroleum-coke", "Petroleum Coke",
            "The heavy residue of crude oil, coked. Graphitized into graphite, and the anodes of aluminium cells.", """
            The residue left at the bottom of the Distillation Column, coked. Real graphite electrodes are graphitized petroleum coke: the Electric Furnace turns it into graphite (tier III), and the Electrolyzer burns it as the anodes of its aluminium cells.
            """);
        text("methane", "Methane",
            "A light fuel gas boiled off crude oil. Burned for power or industrial heat.", """
            A light fuel gas from the Distillation Column or the Anaerobic Digester. Burn it in turbines and industrial heaters, or crack it into graphite and hydrogen.
            """);
        text("hydrogen-sulfide", "Hydrogen Sulfide",
            "The sour gas in crude oil: toxic and flammable. The Claus process turns it into sulfur.", """
            Sour gas from the Distillation Column (and, later, from hydrotreating naphtha). The column vents it when nothing takes it, with a leak warning. Two Chemical Reactor recipes recover it as sulfur, the Claus process: the thermal stage burns a third of it into sulfur dioxide (and gives off heat), the catalytic stage reacts the rest with that sulfur dioxide over alumina into sulfur. One reactor of each, at the same speed, balance exactly. The Flare Stack burns it too, into sulfur dioxide.
            [scarlet]Toxic:[] vented hydrogen sulfide shows as a leak.
            """);
        text("naphtha", "Naphtha",
            "A light oil fraction. Cracked with steam and heat into ethylene.", """
            A light oil fraction from the Distillation Column. The Steam Cracker turns it into ethylene.
            """);
        text("hydrotreated-naphtha", "Hydrotreated Naphtha",
            "Naphtha with its sulfur taken out with hydrogen. Cracks into more ethylene, and burns as clean fuel.", """
            The Pressure Reactor hydrotreats naphtha with hydrogen over a molybdenum catalyst: the sulfur leaves as hydrogen sulfide (for the Claus process). The clean naphtha gives the Steam Cracker 20% more ethylene than plain naphtha, and the Biofuel Engine burns it like diesel. A place for spare hydrogen.
            """);
        text("reformate", "Reformate",
            "High-octane aromatic fuel reformed from naphtha over platinum. Gives 1.5x the power in the Biofuel Engine.", """
            The Pressure Reactor reforms naphtha over a platinum catalyst into reformate and a lot of hydrogen. Use hydrotreated naphtha: plain naphtha's sulfur poisons the platinum, which then lasts half as long. Reformate gives the Biofuel Engine 1.5x the power of diesel, and it is the steadier solvent for the Solvent Extraction Unit's gold step (it breaks down half as fast).
            """);
        text("diesel", "Diesel",
            "A middle distillate of crude oil. Fuel in ANFO explosives and the solvent carrier in fuel reprocessing.", """
            A middle distillate, out of the front of the Distillation Column. Mixed with ammonium nitrate it makes ANFO (blast compound) in the Chemical Reactor, and the Reprocessing Plant carries its extractant in it, as real PUREX plants use kerosene.
            """);
        text("ethylene", "Ethylene",
            "The most important building block of the polymer industry.", """
            Made from naphtha in the Steam Cracker. The building block of polyethylene and synthetic rubber.
            """);
        text("propylene", "Propylene",
            "A reactive gas made from methanol. Building block for epoxy, synthetic rubber and acrylonitrile.", """
            A reactive gas from methanol. It goes into epoxy, synthetic rubber and acrylonitrile.
            """);
        text("acrylonitrile", "Acrylonitrile",
            "Toxic monomer made from propylene, ammonia and oxygen. Spun and carbonized into carbon fiber.", """
            A toxic monomer from propylene, ammonia and oxygen. The Carbon Fiber Furnace spins and carbonizes it into carbon fiber.
            """);
        text("methanol", "Methanol",
            "Made from captured carbon dioxide and hydrogen. The starting point of the methanol route to plastics and fibers.", """
            Made from carbon dioxide and hydrogen. It starts the methanol route to plastics: the Pressure Reactor turns it into propylene.
            """);
        text("flue-gas", "Flue Gas",
            "Hot exhaust from burning methane and waste: nitrogen and carbon dioxide with traces of sulfur dioxide. Vented when not piped away, but worth processing in a scrubber or gas separator.", """
            Exhaust from methane, biofuel and waste burners. It is vented if not piped away, so it never blocks anything. Piped into an Absorption Tower it gives up its sulfur dioxide; into a Gas Separator, nitrogen and carbon dioxide.
            """);
        text("carbon-dioxide", "Carbon Dioxide",
            "Captured from flue gas by the gas separator. Combined with hydrogen into methanol.", """
            Captured from flue gas by the Gas Separator, or released by the fermenter. Turn it into methanol, or feed it to the Algae Photobioreactor.
            """);
    }

    @Override
    public void create(){
        sulfur = new Item("sulfur", Color.valueOf("e8d44d")){{
            flammability = 0.6f;
            explosiveness = 0.2f;
            cost = 1f;
        }};

        petroleumCoke = new Item("petroleum-coke", Color.valueOf("33333a")){{ cost = 0.7f; flammability = 0.8f; }};

        methane = new Liquid("methane", Color.valueOf("c4b3e6")){{
            gas = true;
            flammability = 1f;
            explosiveness = 0.6f;
            coolant = false;
        }};

        hydrotreatedNaphtha = new Liquid("hydrotreated-naphtha", Color.valueOf("ecc98a")){{
            flammability = 1.1f;
            explosiveness = 0.5f;
            viscosity = 0.6f;
            coolant = false;
        }};

        reformate = new Liquid("reformate", Color.valueOf("f0d070")){{
            flammability = 1.2f;
            explosiveness = 0.6f;
            viscosity = 0.55f;
            coolant = false;
        }};

        hydrogenSulfide = new Liquid("hydrogen-sulfide", Color.valueOf("a8b894")){{
            gas = true;
            flammability = 0.5f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        Chemistry.markToxic(hydrogenSulfide);

        naphtha = new Liquid("naphtha", Color.valueOf("d9a45a")){{
            flammability = 1.1f;
            explosiveness = 0.5f;
            viscosity = 0.65f;
            effect = StatusEffects.tarred;
            coolant = false;
        }};

        diesel = new Liquid("diesel", Color.valueOf("d8b25e")){{
            flammability = 1f;
            explosiveness = 0.4f;
            viscosity = 0.6f;
        }};

        ethylene = new Liquid("ethylene", Color.valueOf("aee3cf")){{
            gas = true;
            flammability = 1f;
            explosiveness = 0.8f;
            coolant = false;
        }};

        propylene = new Liquid("propylene", Color.valueOf("e6d3a8")){{
            gas = true;
            flammability = 1f;
            explosiveness = 0.8f;
            coolant = false;
        }};

        acrylonitrile = new Liquid("acrylonitrile", Color.valueOf("c9b8e8")){{
            flammability = 0.8f;
            explosiveness = 0.4f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        methanol = new Liquid("methanol", Color.valueOf("d6e4f0")){{
            flammability = 0.9f;
            explosiveness = 0.3f;
            coolant = false;
        }};

        flueGas = new Liquid("flue-gas", Color.valueOf("8a8580")){{
            gas = true;
            temperature = 0.7f;
            coolant = false;
        }};
        Chemistry.markWaste(flueGas);

        carbonDioxide = new Liquid("carbon-dioxide", Color.valueOf("c8ccd0")){{
            gas = true;
            coolant = false;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Items.coal, sulfur);
        r.after(Liquids.oil, methane);
        r.after(Liquids.oil, naphtha);
        r.after(naphtha, ethylene);
        r.after(methanol, propylene);
        r.after(propylene, acrylonitrile);
        r.after(carbonDioxide, methanol);
        r.after(methane, flueGas);
        r.after(flueGas, carbonDioxide);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.coal, sulfur);
        m.after(sulfur, petroleumCoke);
        m.after(Liquids.oil, methane);
        m.after(methane, hydrogenSulfide, naphtha, hydrotreatedNaphtha, reformate);
        m.after(naphtha, diesel);
        m.after(diesel, ethylene);
        m.after(methanol, propylene);
        m.after(propylene, acrylonitrile);
        m.after(carbonDioxide, methanol);
        m.after(ethylene, flueGas);
        m.after(flueGas, carbonDioxide);
    }
}
