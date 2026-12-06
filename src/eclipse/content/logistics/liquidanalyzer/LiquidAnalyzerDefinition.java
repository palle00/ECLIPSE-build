package eclipse.content.logistics.liquidanalyzer;

import eclipse.content.logistics.flowmeter.*;
import eclipse.content.logistics.liquidoverflowvalve.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static mindustry.type.ItemStack.*;

public class LiquidAnalyzerDefinition extends BlockDefinition{
    public static Block liquidAnalyzer;

    public LiquidAnalyzerDefinition(){
        name = "Liquid Analyzer";
        description = "Place it in a pipe: liquid from the back goes straight on, and it measures which liquid passes and how much per second (averaged over 5 seconds).\nLogic: [accent]sensor r analyzer1 @water[] reads water per second, [accent]@totalLiquids[] all liquids per second, [accent]esensor r analyzer1 liquid[] the liquid.";
        wiki = """
            The Flow Meter for pipes. Put it into a pipe line, facing the way the liquid flows: liquid from the back goes straight out of the front, and the analyzer shows which liquid passed last and how much per second, averaged over the last 5 seconds. Its centre lights up in that liquid's colour while it flows.

            [accent]Reading it with a processor:[] link it to a logic processor. [accent]sensor r analyzer1 @sulfuric-acid[] (any liquid) gives that liquid per second, [accent]sensor r analyzer1 @totalLiquids[] everything per second, and [accent]esensor r analyzer1 liquid[] the liquid that passed last.

            !tip Automate the loops|An analyzer on an acid return line can tell a processor when the loop runs short, to switch on the plant that makes more; one on a flare's feed line shows how much gas is being thrown away.
            """;
    }

    @Override
    public Block create(){
        return liquidAnalyzer = new LiquidAnalyzer("liquid-analyzer"){{
            requirements(Category.liquid, with(Items.metaglass, 6, Items.lead, 4, Items.silicon, 4));
            health = 60;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return FlowMeterDefinition.flowMeter;
    }

    @Override
    public Content menuAfter(){
        return LiquidOverflowValve.liquidOverflowValve;
    }
}
