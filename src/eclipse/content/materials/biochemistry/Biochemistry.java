package eclipse.content.materials.biochemistry;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.materials.biology.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Biochemistry: the enzyme's spent form, and chitin from the Swarm made into chitosan. */
public class Biochemistry extends MaterialFamily{
    public static Item spentEnzyme, chitin, chitosan;

    public Biochemistry(){
        text("spent-enzyme", "Spent Enzyme",
            "Enzyme extract worn out by the fermenter. Still protein: fertilizer, or the Plasma Torch.", """
            An enzyme extract that has catalysed its last batch in the Biochemical Fermenter stays in the fermenter as spent enzyme, for an unloader or a Catalyst Bank to take out. The Chemical Reactor hydrolyses it into fertilizer.
            """);
        text("chitin", "Chitin",
            "The exoskeleton of Swarm units, gathered when they die near your core.", """
            When a Swarm unit dies within 60 blocks of a core of yours, its shell plates are gathered into that core: the bigger the unit, the more chitin. The Chemical Reactor makes chitosan of it with sodium hydroxide, or fertilizer with sulfuric acid.
            """);
        text("chitosan", "Chitosan",
            "Chitin with its acetyl groups stripped: a flocculant that clumps dirt out of water.", """
            Chitin treated with sodium hydroxide in the Chemical Reactor. The Wastewater Treatment Plant uses it as a flocculant: with chitosan in it, it treats twice the wastewater per batch.
            """);
    }

    @Override
    public void create(){
        spentEnzyme = new Item("spent-enzyme", Color.valueOf("8a6a7a")){{ cost = 0.4f; }};
        chitin = new Item("chitin", Color.valueOf("c8a868")){{ cost = 0.6f; }};
        chitosan = new Item("chitosan", Color.valueOf("e8dcb8")){{ cost = 0.9f; }};
        Chemistry.markWaste(spentEnzyme);
    }

    @Override
    public void menu(Menu m){
        m.after(Biology.enzymeExtract, spentEnzyme, chitin, chitosan);
    }
}
