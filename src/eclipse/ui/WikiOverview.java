package eclipse.ui;

import arc.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.logistics.flowmeter.*;
import eclipse.content.machines.*;
import eclipse.content.turrets.orbitalweaponsplatform.*;
import eclipse.logic.*;
import eclipse.qol.common.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import mindustry.ctype.*;
import mindustry.entities.abilities.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.units.*;
import mindustry.world.consumers.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/** The Overview tab of blocks and units, and what a block answers to logic. */
class WikiOverview{
    final EclipseWiki wiki;

    WikiOverview(EclipseWiki wiki){
        this.wiki = wiki;
    }

    void overview(UnlockableContent c){
        float w = wiki.textWidth();
        //opened with I over a stopped machine: why, and how to fix it
        if(wiki.stopped != null && c == wiki.stoppedBlock){
            MachineStatus.Kind k = wiki.stopped.kind;
            Table box = EclipseWidgets.callout(2, Core.bundle.format("eclipse-wiki.stopped", wiki.stopped.text().replace("[", "[[")), Core.bundle.get("eclipse-wiki.fix." + k.name()), w);
            wiki.page.add(box).width(w).left().padBottom(6f).row();
            String guide = fixGuide(k);
            if(guide != null) wiki.page.button(Core.bundle.format("eclipse-wiki.fix.guide",
                WikiTexts.guide(guide).title), Icon.book, tileStyle(), () -> wiki.open(guide, null, true))
                .height(40f).left().padBottom(8f).with(QolWidgets::iconText).row();
        }

        //what the mineral registry knows (generated), above the authored text
        String facts = WikiTexts.mineralFacts(c);
        if(facts != null) wiki.page.add(EclipseWidgets.callout(3, Core.bundle.get("eclipse-wiki.mineral"), facts, w)).width(w).left().padBottom(8f).row();

        String text = WikiTexts.text(c);
        if(text == null) text = c.description;
        if(text != null) WikiUI.text(wiki.page, text, w);
        //the short in-game description of a module tier, under its family's explanation
        if(c instanceof AugmentModule && c.description != null && !WikiTexts.hasOwnText(c)) wiki.page.add("[lightgray]" + c.description).wrap().width(w).padBottom(8f).row();

        if(c instanceof Block b) blockOverview(b, w);
        if(c instanceof Item || c instanceof Liquid) wiki.materials.materialOverview(c, w);
        if(c instanceof UnitType u) unitOverview(u, w);

        if(c.techNode != null && c.techNode.parent != null){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.research"));
            Table t = new Table().left();
            wiki.link(t, c.techNode.parent.content, null);
            wiki.page.add(t).left().row();
        }
        wiki.page.button("@eclipse-wiki.stats", Icon.info, tileStyle(), () -> ui.content.show(c)).height(44f).padTop(14f)
            .left().with(QolWidgets::iconText).row();
    }

    static @Nullable String fixGuide(MachineStatus.Kind k){
        return switch(k){
            case noHeat, lowHeat, heatShort -> "heat";
            case noPower, underpowered -> "power";
            case noCatalyst, pressurizing, venting -> "chemistry";
            case outputFull, missing -> "logistics";
            case noRecipe, autoWaiting, moved -> "industry";
            case unlearned -> "metallurgy";
            default -> null;
        };
    }

    void blockOverview(Block b, float w){
        if(b instanceof OreBlock ore && ore.itemDrop != null){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.yields"));
            wiki.row(wiki.page, ore.itemDrop, null);
            return;
        }
        if(b.requirements != null && b.requirements.length > 0){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.cost"));
            wiki.stacks(wiki.page, b.requirements);
        }
        if(b instanceof RecipeCrafter rc && rc.recipes.any()){
            float cw = Math.min(wiki.pageWidth(), 1200f);
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.main-recipe"));
            wiki.page.add(wiki.recipes.recipeCard(rc, rc.recipes.first(), true, cw)).width(cw).left().row();
            if(rc.recipes.size > 1) wiki.page.button(Core.bundle.format("eclipse-wiki.more-recipes", rc.recipes.size - 1), Icon.right,
                tileStyle(), () -> wiki.open(b, "recipes", true)).height(40f).left().padTop(4f).with(QolWidgets::iconText).row();
            return;
        }
        MachineIO job = MachineIO.of(b, null);
        if(job != null && !job.anyFuel && (job.in.any() || job.liqIn.any()) && (job.out.any() || job.liqOut.any())){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.recipe"));
            wiki.page.add(WikiUI.recipeCard(job.in, job.liqIn, job.out, job.liqOut, job.seconds, t -> {
                if(job.powerUse > 0f) EclipseWidgets.tag(t, Numbers.power(job.powerUse * 60f), cyan);
                if(job.heat > 0f) EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.heat", Strings.autoFixed(job.heat, 1)), heat);
                if(job.catalyst != null) EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.catalyst", job.catalyst.localizedName, job.catalystCrafts), subtle);
            }, wiki.recipes.examplesOf(b).any() ? bt -> bt.button("@eclipse-wiki.see-built", chipStyle(), () -> wiki.open(b, "build", true))
                .height(30f).with(QolWidgets::oneLine) : null, wiki::open, w)).width(w).left().row();
        }else{
            facts(b);
        }
        Table ammo = new Table();
        if(b instanceof ItemTurret it) for(Item i : it.ammoTypes.keys()) wiki.link(ammo, i, null);
        if(b instanceof LiquidTurret lt) for(Liquid l : lt.ammoTypes.keys()) wiki.link(ammo, l, null);
        if(ammo.hasChildren()){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.ammo"));
            wiki.page.add(WikiUI.columns(ammo, w, 3)).left().row();
        }
    }

    /** Needs and makes for blocks that aren't simple crafters (generators, drills, factories, heaters with fuel). */
    void facts(Block b){
        Table needs = new Table().left();
        float seconds = b instanceof GenericCrafter g ? g.craftTime / 60f : 0f;
        for(Consume cons : b.consumers){
            if(cons instanceof ConsumeItems ci){
                for(ItemStack s : ci.items) wiki.link(needs, s.item, Numbers.perCraft(s.amount, seconds));
            }else if(cons instanceof ConsumeLiquid cl){
                wiki.link(needs, cl.liquid, Numbers.rate(cl.amount * 60f));
            }else if(cons instanceof ConsumeLiquids cls){
                for(LiquidStack s : cls.liquids) wiki.link(needs, s.liquid, Numbers.rate(s.amount * 60f));
            }else if(cons instanceof ConsumeItemFilter f){
                Table any = new Table();
                for(Item i : content.items().select(f.filter)) wiki.link(any, i, null);
                needs.add(WikiUI.columns(any, wiki.textWidth(), 4)).left();
            }else if(cons instanceof ConsumeLiquidFilter f){
                Table any = new Table();
                for(Liquid l : content.liquids().select(f.filter)) wiki.link(any, l, null);
                needs.add(WikiUI.columns(any, wiki.textWidth(), 4)).left();
            }else{
                continue;
            }
            needs.row();
        }
        if(b.consPower != null && b.consPower.usage > 0f) needs.add("[lightgray]" + Core.bundle.format("eclipse-wiki.power-use",
            Numbers.shortNumber(b.consPower.usage * 60f))).left().row();
        if(b instanceof HeatCrafter hc && hc.heatRequirement > 0f) needs.add("[lightgray]" + Core.bundle.format("eclipse-wiki.heat-use",
            Strings.autoFixed(hc.heatRequirement, 1))).left().row();
        if(needs.hasChildren()){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.needs"));
            wiki.page.add(needs).left().row();
        }
        Table makes = new Table().left();
        if(b instanceof GenericCrafter g){
            if(g.outputItems != null) for(ItemStack s : g.outputItems){ wiki.link(makes, s.item, Numbers.perCraft(s.amount, seconds)); makes.row(); }
            if(g.outputLiquids != null) for(LiquidStack s : g.outputLiquids){ wiki.link(makes, s.liquid, Numbers.rate(s.amount * 60f)); makes.row(); }
        }
        if(b instanceof HeatProducer hp) makes.add("[lightgray]" + Core.bundle.format("eclipse-wiki.heat-out", Strings.autoFixed(hp.heatOutput, 1))).left().row();
        if(b instanceof PowerGenerator pg && pg.powerProduction > 0f) makes.add("[lightgray]" + Core.bundle.format("eclipse-wiki.power-out",
            Numbers.shortNumber(pg.powerProduction * 60f))).left().row();
        if(b instanceof Drill d) makes.add("[lightgray]" + Core.bundle.format("eclipse-wiki.drill", d.tier)).left().row();
        if(b instanceof UnitFactory f) for(UnitFactory.UnitPlan p : f.plans){ wiki.link(makes, p.unit, null); makes.row(); }
        if(b instanceof ModuleAssembler a) for(AugmentModule m : a.modules()){ wiki.link(makes, m, null); makes.row(); }
        if(makes.hasChildren()){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.makes"));
            wiki.page.add(makes).left().row();
        }
    }

    void unitOverview(UnitType u, float w){
        wiki.page.add("[lightgray]" + Core.bundle.format("eclipse-wiki.unit-stats", (int)u.health, Strings.autoFixed(u.armor, 1),
            Strings.autoFixed(u.speed * 60f / tilesize, 1),
            Core.bundle.get(u.flying ? "eclipse-wiki.air" : u.naval ? "eclipse-wiki.naval" : "eclipse-wiki.ground"))).wrap().width(w).left().padTop(4f).row();

        Seq<String> when = GuideChapters.schedule(u);
        if(when.any()){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.when"));
            for(String line : when) wiki.page.add("• " + line).wrap().width(w).left().row();
        }
        String counter = WikiTexts.counter(u);
        if(counter != null) wiki.page.add(EclipseWidgets.callout(1, Core.bundle.get("eclipse-wiki.counter"), counter, w)).width(w).left().padTop(8f).row();

        Seq<Ability> shown = Seq.with(u.abilities).select(a -> a.display);
        if(shown.any()){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.abilities"));
            for(Ability a : shown){
                wiki.page.table(card(), t -> {
                    t.left().defaults().left();
                    t.add(a.localized()).color(accent).row();
                    Table stats = new Table().left();
                    a.addStats(stats);
                    for(var cell : stats.getCells()) if(cell.get() instanceof Label l){
                        l.setWrap(true);
                        cell.width(w - 40f).left();
                    }
                    t.add(stats).left();
                }).width(w).left().padBottom(4f).row();
            }
        }

        Table built = new Table().left();
        for(Block b : content.blocks()){
            if(b instanceof UnitFactory f) for(UnitFactory.UnitPlan p : f.plans){
                if(p.unit != u) continue;
                wiki.link(built, b, Core.bundle.format("eclipse-wiki.seconds", Strings.autoFixed(p.time / 60f, 1)));
                built.row();
                Table cost = new Table().left();
                wiki.stacks(cost, p.requirements);
                built.add(cost).left().padLeft(24f).row();
            }
            if(b instanceof Reconstructor r) for(UnitType[] up : r.upgrades){
                if(up[1] != u) continue;
                built.table(row -> {
                    row.left();
                    wiki.link(row, up[0], null);
                    row.add(new SizedIcon(Icon.right)).size(16f).color(subtle).pad(0f, 6f, 0f, 6f);
                    wiki.link(row, b, null);
                }).left().row();
            }
        }
        EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.built-in"));
        if(built.hasChildren()){
            wiki.page.add(built).left().row();
        }else{
            wiki.page.add("[lightgray]" + Core.bundle.get("eclipse-wiki.enemy-only")).left().row();
        }
    }

    static boolean hasLogic(Block b){
        return !EclipseLogic.fields(b).isEmpty() || !EclipseLogic.settings(b).isEmpty() || b instanceof FlowMeter;
    }

    /** What a processor can read from and set on this block (generated from EclipseLogic, so it can't go out of date). */
    void logicFacts(Block b){
        Seq<EclipseLogic.Field> fields = EclipseLogic.fields(b);
        Seq<EclipseLogic.Setting> settings = EclipseLogic.settings(b);
        boolean config = b instanceof RecipeCrafter, shoot = b instanceof OrbitalPlatform, flow = b instanceof FlowMeter;
        EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.logic"));
        Table t = new Table().left();
        t.defaults().left().padBottom(2f);
        for(var f : fields) logicRow(t, "esensor result block " + f.name(), "eclipse-logic.field." + f.name());
        for(var s : settings) logicRow(t, "econtrol " + s.name() + " block " + (s == EclipseLogic.Setting.target ? "x y" : "value"), "eclipse-logic.setting." + s.name());
        if(config) logicRow(t, "sensor result block @config", "eclipse-logic.config");
        if(shoot) logicRow(t, "control shoot block x y 1", "eclipse-logic.shoot");
        if(flow) logicRow(t, "sensor result block @copper", "eclipse-logic.flow");
        wiki.page.add(t).left().row();
        wiki.page.add("[lightgray]" + Core.bundle.get("eclipse-wiki.logic.hint")).wrap().width(wiki.textWidth()).left().padBottom(8f).row();
    }

    void logicRow(Table t, String code, String key){
        float w = wiki.textWidth();
        t.add("[#8fd8ff]" + code).left().padRight(12f);
        if(wiki.narrow) t.row();
        t.add("[lightgray]" + Core.bundle.get(key)).wrap().width(wiki.narrow ? w : Math.max(w - 360f, 200f)).left().padBottom(wiki.narrow ? 8f : 2f).row();
    }

    /** The logic guide's generated part: what each status code means, and every block a processor can read. */
    void logicGuide(){
        EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.logic.codes"));
        Table codes = new Table().left();
        for(MachineStatus.Kind k : MachineStatus.Kind.values()){
            codes.add("[#8fd8ff]" + k.ordinal()).left().padRight(12f);
            codes.add("[lightgray]" + Core.bundle.get("eclipse-logic.status." + k.name())).wrap().width(wiki.textWidth() - 50f).left().row();
        }
        wiki.page.add(codes).left().row();
        EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.logic.blocks"));
        Table blocks = new Table();
        for(Block b : content.blocks()){
            if(!EclipseWiki.hasPage(b) || !b.isVisible() || EclipseLogic.fields(b).isEmpty()) continue;
            wiki.link(blocks, b, null);
        }
        wiki.page.add(WikiUI.columns(blocks, wiki.pageWidth(), 3)).left().padBottom(8f).row();
    }
}
