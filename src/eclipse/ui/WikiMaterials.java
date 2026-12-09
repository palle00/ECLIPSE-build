package eclipse.ui;

import arc.*;
import arc.math.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.systems.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.units.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/** Material pages (how and where to get it, the Chain and Uses tabs) and what makes or uses a material. */
class WikiMaterials{
    final EclipseWiki wiki;

    static final Button.ButtonStyle stepStyle = new Button.ButtonStyle(){{
        up = card();
        over = box(raised, frameHover, 2f, 8f);
        down = over;
    }};

    WikiMaterials(EclipseWiki wiki){
        this.wiki = wiki;
    }

    void materialOverview(UnlockableContent mat, float w){
        if(mat instanceof AugmentModule m && m.recipe.length > 0){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.recipe"));
            wiki.stacks(wiki.page, m.recipe);
        }
        if(mat instanceof Item i && !(i instanceof AugmentModule) && !RecipeTree.raw(i) && RecipeTree.sourceOf(i) != null) howToGet(i, w);
        //where to get it: ores that drop it, then every recipe that makes it, as cards
        Table ores = new Table().left();
        for(Block b : content.blocks()) if(b instanceof OreBlock o && o.itemDrop == mat) wiki.link(ores, o, null);
        boolean header = false;
        if(ores.hasChildren()){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.where"));
            header = true;
            wiki.page.add(ores).left().row();
        }
        Table vanilla = new Table().left();
        for(Block b : content.blocks()){
            if(!b.isVisible() || !MaterialUse.makes(b, mat)) continue;
            if(!header){
                EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.where"));
                header = true;
            }
            if(b instanceof RecipeCrafter rc){
                for(Recipe r : rc.recipes){
                    if(!r.makes(mat)) continue;
                    Table t = new Table().left();
                    wiki.link(t, rc, null);
                    wiki.page.add(t).left().row();
                    wiki.page.add(wiki.recipes.recipeCard(rc, r, true, w)).width(w).left().padBottom(4f).row();
                }
            }else{
                vanilla.add(new Table(){{ wiki.link(this, b, null); }}).left();
            }
        }
        if(vanilla.hasChildren()) wiki.page.add(vanilla).left().row();
        if(mat instanceof Item i && i.name.startsWith("eclipse-hot-")){
            wiki.page.add(EclipseWidgets.callout(3, Core.bundle.get("eclipse-wiki.hot.title"), Core.bundle.get("eclipse-wiki.hot.text"), w)).width(w).left().padTop(6f).row();
        }
    }

    /** How to get it: the main line of its chain from the raw material, left to right (top to bottom when narrow), and a calculator. */
    void howToGet(Item item, float w){
        EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.how"));
        boolean down = w < 700f;
        Table path = new Table().left();
        Label takes = new Label("");
        takes.setWrap(true);
        Runnable fill = () -> {
            RecipeTree.Step root = RecipeTree.plan(item, wiki.treeRate);
            path(path, root, down);
            ObjectFloatMap<UnlockableContent> raw = RecipeTree.totals(root);
            Seq<UnlockableContent> keys = raw.keys().toSeq().sort(Structs.comparingFloat(c -> -raw.get(c, 0f)));
            takes.setText(Core.bundle.format("eclipse-wiki.how.takes", ProductionChains.machineCount(RecipeTree.machines(root)),
                Numbers.power(RecipeTree.power(root) * 60f), ProductionChains.list(keys, raw)));
        };
        fill.run();
        if(down){
            wiki.page.add(path).left().row();
        }else{
            ScrollPane pane = new ScrollPane(path, Styles.smallPane);
            pane.setScrollingDisabledY(true);
            wiki.page.add(pane).maxWidth(w).left().row();
        }
        wiki.page.table(box(goldWell, bronze, 1f, 10f), calc -> {
            calc.left();
            calc.table(top -> {
                top.left();
                top.add(Core.bundle.get("eclipse-wiki.how.want")).padRight(8f);
                top.field(Strings.autoFixed(wiki.treeRate, 2), TextField.TextFieldFilter.floatsOnly, text -> {
                    float v = Strings.parseFloat(text, -1f);
                    if(v <= 0f || v > 10000f) return;
                    wiki.treeRate = v;
                    fill.run();
                }).width(90f);
                top.add(Core.bundle.get("eclipse-wiki.how.per-second")).padLeft(6f);
                top.add().growX();
                top.button("@eclipse-wiki.how.full", chipStyle(), () -> wiki.open(item, "chain", true)).height(34f).padLeft(8f);
            }).growX().row();
            calc.add(takes).color(subtle).growX().padTop(6f);
        }).width(w).left().padTop(6f).padBottom(8f).row();
    }

    /** The steps from the raw material to this one, each after the machine that makes it. */
    void path(Table t, RecipeTree.Step root, boolean down){
        t.clear();
        t.left();
        Seq<RecipeTree.Step> line = new Seq<>();
        for(RecipeTree.Step s = root; s != null; s = mainInput(s)) line.add(s);
        line.reverse();
        for(int i = 0; i < line.size; i++){
            RecipeTree.Step s = line.get(i);
            if(s.source != null){
                machineLink(t, s, down);
                if(down) t.row();
            }
            step(t, s, i > 0 ? line.get(i - 1) : null);
            if(down) t.row();
        }
    }

    /** Of a step's inputs, the one with the longest chain behind it: the line the path follows. */
    static @Nullable RecipeTree.Step mainInput(RecipeTree.Step s){
        RecipeTree.Step best = null;
        int most = -1;
        for(RecipeTree.Step in : s.inputs){
            int d = depth(in);
            if(d > most){
                most = d;
                best = in;
            }
        }
        return best;
    }

    static int depth(RecipeTree.Step s){
        int d = 0;
        for(RecipeTree.Step in : s.inputs) d = Math.max(d, depth(in) + 1);
        return d;
    }

    /** A material at its rate: for a raw one, where to mine it; otherwise what else its machines take besides the step before. */
    void step(Table t, RecipeTree.Step s, @Nullable RecipeTree.Step from){
        String note;
        if(s.source == null){
            OreBlock ore = null;
            for(Block b : content.blocks()) if(b instanceof OreBlock o && o.itemDrop == s.item){
                ore = o;
                break;
            }
            note = ore != null ? Core.bundle.format("eclipse-wiki.how.mine", ore.localizedName) : Core.bundle.get("eclipse-wiki.tag.raw");
        }else{
            Seq<String> with = new Seq<>();
            for(RecipeTree.Step in : s.inputs) if(in != from) with.add(Numbers.rate(in.perSecond) + " " + in.item.localizedName);
            for(LiquidStack l : s.liquids) with.add(Numbers.rate(l.amount) + " " + l.liquid.localizedName);
            note = with.isEmpty() ? "" : Core.bundle.format("eclipse-wiki.how.with", with.toString(", "));
        }
        t.button(b -> {
            b.left().defaults().left();
            b.table(top -> {
                top.left();
                top.image(s.item.uiIcon).size(28f).padRight(8f);
                top.add(Numbers.rate(s.perSecond)).color(accent).padRight(6f);
                top.add(s.item.localizedName).color(light).ellipsis(true).width(130f);
            }).row();
            if(!note.isEmpty()) b.add(note).color(dim).with(EclipseFonts.crisp(0.8f)).wrap().width(200f).padTop(4f);
        }, stepStyle, () -> wiki.open(s.item)).width(230f).top().left();
    }

    /** Before a made step: the machine, how many of them the rate takes, and the recipe's tier. */
    void machineLink(Table t, RecipeTree.Step s, boolean down){
        Block b = s.source.io.block;
        Recipe r = s.source.io.recipe;
        String count = "×" + Mathf.ceil(s.machines - 0.0001f) + (r != null ? "  " + Core.bundle.format("eclipse-wiki.tag.tier", RecipeCrafter.roman(r.tier)) : "");
        t.table(l -> {
            l.left();
            l.image(down ? Icon.downOpen : Icon.rightOpen).size(16f).color(subtle).padRight(down ? 8f : 0f);
            if(!down) l.row();
            l.button(b.localizedName, Styles.flatt, () -> wiki.open(b)).height(32f);
            if(!down) l.row();
            l.add(count).color(dim).with(EclipseFonts.crisp(0.8f)).padLeft(down ? 6f : 0f);
        }).pad(down ? 4f : 0f, down ? 24f : 6f, down ? 4f : 0f, 6f).left();
    }

    boolean hasUses(UnlockableContent mat){
        for(Block b : content.blocks()){
            if(b.isVisible() && MaterialUse.uses(b, mat)) return true;
            if(mat instanceof Item i && b.requirements != null && b.isVisible() && MaterialUse.contains(b.requirements, i)) return true;
        }
        return false;
    }

    /** Building costs, then the recipes that take it in (as cards), then everything else that uses it. */
    void usesPage(UnlockableContent mat){
        if(mat instanceof Item i){
            Table builds = new Table().left();
            int n = 0;
            for(Block b : content.blocks()){
                if(b.requirements != null && b.isVisible() && MaterialUse.contains(b.requirements, i)){
                    ImageButton bt = builds.button(new TextureRegionDrawable(b.uiIcon), Styles.clearNonei, 32f, () -> wiki.open(b)).size(44f).get();
                    WikiUI.hover(bt, b);
                    if(++n % 14 == 0) builds.row();
                }
            }
            if(builds.hasChildren()){
                EclipseWidgets.header(wiki.page, Core.bundle.format("eclipse-wiki.build-cost-of-n", n));
                wiki.page.add(builds).left().row();
            }
        }
        float w = Math.min(wiki.pageWidth(), 1200f);
        ObjectSet<UnlockableContent> seen = new ObjectSet<>();
        for(Block b : content.blocks()){
            if(!(b instanceof RecipeCrafter rc) || !b.isVisible()) continue;
            for(Recipe r : rc.recipes){
                if(!r.needs(mat)) continue;
                if(seen.isEmpty()) EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.uses.recipes"));
                seen.add(rc);
                Table t = new Table().left();
                wiki.link(t, rc, null);
                wiki.page.add(t).left().row();
                wiki.page.add(wiki.recipes.recipeCard(rc, r, true, w)).width(w).left().padBottom(4f).row();
            }
        }
        boolean recipes = seen.any();
        //everything else: other machine inputs, ammunition, module recipes, unit costs
        Table usedBy = new Table().left();
        int n = 0;
        for(Block b : content.blocks()){
            if(MaterialUse.uses(b, mat) && seen.add(b)){
                wiki.link(usedBy, b, null);
                if(++n % 3 == 0) usedBy.row();
            }
            if(b instanceof UnitFactory f) for(UnitFactory.UnitPlan p : f.plans){
                if(mat instanceof Item i && MaterialUse.contains(p.requirements, i) && seen.add(p.unit)){
                    wiki.link(usedBy, p.unit, null);
                    if(++n % 3 == 0) usedBy.row();
                }
            }
        }
        for(Item item : content.items()){
            if(item instanceof AugmentModule m && mat instanceof Item i && MaterialUse.contains(m.recipe, i) && seen.add(m)){
                wiki.link(usedBy, m, null);
                if(++n % 3 == 0) usedBy.row();
            }
        }
        if(usedBy.hasChildren()){
            EclipseWidgets.header(wiki.page, Core.bundle.get(recipes ? "eclipse-wiki.uses.other" : "eclipse-wiki.used-by"));
            wiki.page.add(usedBy).left().row();
        }
    }

    /** The production calculator: the chain for a target rate (typed in), drawn as a flow, then raw totals, machines and power. */
    void chainPage(Item item){
        wiki.page.table(r -> {
            r.left();
            r.add(Core.bundle.get("eclipse-wiki.tree.rate") + " ").padRight(4f);
            r.field(Strings.autoFixed(wiki.treeRate, 2), TextField.TextFieldFilter.floatsOnly, text -> {
                float v = Strings.parseFloat(text, -1f);
                if(v <= 0f || v > 10000f) return;
                wiki.treeRate = v;
                Core.app.post(() -> wiki.open(item, "chain", false));
            }).width(110f);
            r.add(" /s");
        }).left().padBottom(6f).row();
        RecipeTree.Step root = RecipeTree.plan(item, wiki.treeRate);
        ChainGraph graph = new ChainGraph(root, wiki::open);
        ScrollPane pane = new ScrollPane(graph, Styles.smallPane);
        pane.setScrollingDisabledY(true);
        wiki.page.add(pane).width(wiki.textWidth()).left().row();

        Table host = new Table().left();
        host.left().defaults().left();
        EclipseWidgets.header(host, Core.bundle.get("eclipse-wiki.tree.raw"));
        Table raw = new Table().left();
        ObjectFloatMap<UnlockableContent> totals = RecipeTree.totals(root);
        Seq<UnlockableContent> keys = totals.keys().toSeq().sort(Structs.comparingFloat(c -> -totals.get(c, 0f)));
        int n = 0;
        for(UnlockableContent c : keys){
            wiki.link(raw, c, Numbers.rate(totals.get(c, 0f)));
            if(++n % 3 == 0) raw.row();
        }
        host.add(raw).left().row();
        EclipseWidgets.header(host, Core.bundle.get("eclipse-wiki.tree.machines"));
        Table machines = new Table().left();
        ObjectFloatMap<Block> counts = RecipeTree.machines(root);
        n = 0;
        for(Block b : counts.keys().toSeq().sort(Structs.comparingFloat(x -> -counts.get(x, 0f)))){
            wiki.link(machines, b, "×" + Strings.autoFixed(counts.get(b, 0f), 2));
            if(++n % 3 == 0) machines.row();
        }
        host.add(machines).left().row();
        EclipseWidgets.chainSummary(host, root);
        host.add("[lightgray]" + Core.bundle.get("eclipse-wiki.tree.hint")).wrap().width(wiki.textWidth()).left().padTop(6f).padBottom(8f).row();
        wiki.page.add(host).left().row();
    }
}
