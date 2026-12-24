package eclipse.ui;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.qol.common.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/** Recipe cards, the Recipes tab and the Build examples tab. */
class WikiRecipes{
    final EclipseWiki wiki;
    final ObjectMap<Block, Seq<BuildLayout>> examples = new ObjectMap<>();
    int buildIndex;
    int buildStep;
    boolean buildRates = true;
    @Nullable BuildDiagram diagram;
    /** An example asked for before its page opens (recipe menu); applied after the page resets. */
    int pendingBuild = -1;
    @Nullable Table caption;

    WikiRecipes(EclipseWiki wiki){
        this.wiki = wiki;
    }

    Seq<BuildLayout> examplesOf(Block b){
        if(!(b instanceof GenericCrafter) && !(b instanceof Separator)) return new Seq<>();
        Seq<BuildLayout> ex = examples.get(b);
        if(ex == null){
            ex = LayoutGen.examples(b);
            examples.put(b, ex);
        }
        return ex;
    }

    /** Shows this example (by index) when the machine's page opens next. */
    void showExample(int index){
        pendingBuild = index;
    }

    /** A page is opening: a new one starts at its first example, unless an example was asked for. */
    void opening(boolean newPage){
        if(newPage){
            buildIndex = 0;
            buildStep = 0;
        }
        if(pendingBuild >= 0){
            buildIndex = pendingBuild;
            buildStep = 0;
            pendingBuild = -1;
        }
    }

    Table recipeCard(RecipeCrafter rc, Recipe r, boolean buttons, float w){
        boolean built = examplesOf(rc).contains(l -> l.recipe == r);
        Item chainItem = r.outputs.length > 0 && !RecipeTree.raw(r.outputs[0].item) ? r.outputs[0].item : null;
        return WikiUI.recipeCard(Seq.with(r.inputs), Seq.with(r.liquidInputs), Seq.with(r.outputs), Seq.with(r.liquidOutputs), r.time / 60f, t -> {
            EclipseWidgets.tierTag(t, r.tier);
            if(r.heat > 0f) EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.heat", Strings.autoFixed(r.heat, 1)), heat);
            if(r.pressure > 0f) EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.pressure", (int)(r.pressure * 100)), cyan);
            if(r.erekir) EclipseWidgets.tag(t, Core.bundle.get("eclipse-wiki.tag.erekir"), subtle);
            if(r.catalyst != null) EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.catalyst", r.catalyst.localizedName, r.craftsPerCatalyst), subtle);
            if(r.outputs.length > 0 && r.outputs[0].item.name.startsWith("eclipse-hot-")) EclipseWidgets.tag(t, Core.bundle.get("eclipse-wiki.tag.comes-hot"), heat);
        }, !buttons ? null : bt -> {
            if(built) bt.button("@eclipse-wiki.see-built", chipStyle(), () -> {
                buildIndex = Math.max(0, examplesOf(rc).indexOf(l -> l.recipe == r));
                buildStep = 0;
                wiki.open(rc, "build", true);
            }).height(30f).padRight(4f).with(QolWidgets::oneLine);
            if(chainItem != null) bt.button("@eclipse-wiki.chain-button", chipStyle(), () -> wiki.open(chainItem, "chain", true)).height(30f).with(QolWidgets::oneLine);
        }, wiki::open, w);
    }

    void recipesPage(RecipeCrafter rc){
        float w = Math.min(wiki.pageWidth(), 1200f);
        for(Recipe r : rc.recipes) wiki.page.add(recipeCard(rc, r, true, w)).width(w).left().padBottom(6f).row();
        wiki.page.add("[lightgray]" + Core.bundle.get("eclipse-wiki.recipes.hint")).wrap().width(w).left().padTop(4f).row();
    }

    void buildPage(Block b){
        float w = wiki.pageWidth();
        Seq<BuildLayout> ex = examplesOf(b);
        if(ex.isEmpty()){
            wiki.page.add("[lightgray]" + Core.bundle.get("eclipse-build.none")).wrap().width(w).row();
            return;
        }
        buildIndex = Math.min(buildIndex, ex.size - 1);
        BuildLayout lay = ex.get(buildIndex);
        if(b instanceof RecipeCrafter rc && rc.recipes.size > 1) recipeChips(b, rc, ex);
        exampleButtons(b, ex, lay, w);

        boolean wide = w > 760f;
        float picW = wide ? w - 270f : w;
        diagram = new BuildDiagram(lay, picW);
        diagram.rates = buildRates;
        diagram.step = buildStep;
        Table side = sidePanel(lay);
        caption = new Table(card());
        fillCaption(lay);
        if(wide){
            wiki.page.table(row -> {
                row.top().left();
                row.add(diagram).top().left();
                row.add(side).width(254f).top().padLeft(14f);
            }).left().row();
            wiki.page.add(caption).width(diagram.getPrefWidth() / Scl.scl(1f) + 268f).left().padTop(6f).row();
        }else{
            WikiUI.wide(wiki.page, diagram, w).row();
            wiki.page.add(caption).growX().padTop(6f).row();
            wiki.page.add(side).growX().padTop(6f).row();
        }
    }

    /** One chip per recipe, picking that recipe's first example. */
    void recipeChips(Block b, RecipeCrafter rc, Seq<BuildLayout> ex){
        wiki.page.table(chips -> {
            chips.left();
            int n = 0, cols = chipColumns();
            for(Recipe r : rc.recipes){
                int first = ex.indexOf(l -> l.recipe == r);
                if(first < 0) continue;
                ImageButton bt = chips.button(new TextureRegionDrawable(r.output().uiIcon), Styles.clearNoneTogglei, 32f, () -> {
                    buildIndex = first;
                    buildStep = 0;
                    wiki.open(b, "build", false);
                }).size(44f).checked(x -> ex.get(buildIndex).recipe == r).get();
                WikiUI.hover(bt, r.output());
                if(++n % cols == 0) chips.row();
            }
        }).left().padBottom(4f).row();
    }

    /** How many 44-wide icon buttons go on a line of the page. */
    int chipColumns(){
        return Mathf.clamp((int)(wiki.pageWidth() / 44f), 1, 14);
    }

    /** This recipe's examples (minimal or full line), then the Rates and Steps toggles and Build this: on the same line if they fit. */
    void exampleButtons(Block b, Seq<BuildLayout> ex, BuildLayout lay, float w){
        Table kinds = new Table(), tools = new Table();
        for(int i = 0; i < ex.size; i++){
            BuildLayout l = ex.get(i);
            if(l.recipe != lay.recipe) continue;
            int index = i;
            kinds.button(l.title, chipStyle(), () -> {
                buildIndex = index;
                buildStep = 0;
                wiki.open(b, "build", false);
            }).checked(x -> buildIndex == index).height(34f).padRight(6f).with(QolWidgets::oneLine);
        }
        tools.button("@eclipse-build.rates", chipStyle(), () -> {
            buildRates = !buildRates;
            if(diagram != null) diagram.rates = buildRates;
        }).checked(x -> buildRates).height(34f).padRight(6f).with(QolWidgets::oneLine);
        tools.button("@eclipse-build.steps", chipStyle(), () -> {
            buildStep = buildStep == 0 ? 1 : 0;
            if(diagram != null) diagram.step = buildStep;
            fillCaption(lay);
        }).checked(x -> buildStep > 0).height(34f).padRight(6f).with(QolWidgets::oneLine);
        Cell<TextButton> bt = tools.button("@eclipse-build.build", Icon.copy, Styles.flatt, this::buildThis).disabled(x -> !state.isGame()).height(34f).with(QolWidgets::iconText);
        if(!mobile) bt.tooltip("@eclipse-build.build-key");

        if(kinds.getPrefWidth() + tools.getPrefWidth() <= Scl.scl(w)){
            wiki.page.table(row -> {
                row.add(kinds).left();
                row.add().growX();
                row.add(tools).right();
            }).width(w).left().padBottom(6f).row();
        }else{
            wiki.page.add(WikiUI.columns(kinds, w, ex.size)).left().padBottom(6f).row();
            wiki.page.add(tools).left().padBottom(6f).row();
        }
    }

    /** Beside the picture: the blocks it takes, and what the line does. */
    Table sidePanel(BuildLayout lay){
        Table side = new Table();
        side.top().left().defaults().left().growX();
        side.table(card(), box -> {
            box.left().defaults().left();
            box.add(Core.bundle.get("eclipse-build.need")).color(accent).padBottom(4f).row();
            for(PayloadStack e : lay.bill()) sideRow(box, e.item.uiIcon, e.item.localizedName, Color.white, "×" + e.amount);
        }).growX().padBottom(6f).row();
        side.table(card(), box -> {
            box.left().defaults().left();
            box.add(Core.bundle.get("eclipse-build.this-line")).color(accent).padBottom(4f).row();
            for(BuildLayout.Total tot : lay.totals) sideRow(box, null, tot.label, subtle, tot.value);
        }).growX();
        return side;
    }

    /** A line of the side panel: an optional icon, a name, and its value on the right (a long one, "0.66/s Hot Superalloy", wraps). */
    static void sideRow(Table box, @Nullable TextureRegion icon, String name, Color nameColor, String value){
        box.table(r -> {
            r.left();
            if(icon != null) r.image(icon).size(22f).padRight(6f);
            Cell<Label> n = r.add(name).color(nameColor).with(EclipseFonts.crisp(0.85f)).left();
            Cell<Label> v = r.add(value).color(cyan).with(EclipseFonts.crisp(0.85f)).right().padLeft(8f);
            if(icon != null) n.growX(); else v.wrap().growX().labelAlign(Align.right);
        }).growX().row();
    }

    void fillCaption(BuildLayout lay){
        if(caption == null) return;
        caption.clear();
        caption.left();
        if(buildStep == 0){
            caption.add(Core.bundle.get(mobile ? "eclipse-build.hover.mobile" : "eclipse-build.hover")).color(subtle).wrap().growX();
            return;
        }
        caption.add(Core.bundle.format("eclipse-build.step", buildStep, lay.steps.size)).color(accent).padRight(12f);
        caption.add(lay.steps.get(Math.min(buildStep, lay.steps.size) - 1)).wrap().growX();
        caption.button(Icon.left, Styles.clearNonei, () -> {
            buildStep = Math.max(1, buildStep - 1);
            if(diagram != null) diagram.step = buildStep;
            fillCaption(lay);
        }).size(40f).disabled(b -> buildStep <= 1);
        caption.button(buildStep < lay.steps.size ? Core.bundle.get("eclipse-build.next") : Core.bundle.get("eclipse-build.done"), Styles.flatt, () -> {
            buildStep = buildStep >= lay.steps.size ? 0 : buildStep + 1;
            if(diagram != null) diagram.step = buildStep;
            fillCaption(lay);
        }).height(40f).minWidth(90f);
    }

    /** Puts the example shown on the cursor as a schematic and closes the wiki. */
    void buildThis(){
        if(!state.isGame() || wiki.current == null || !(wiki.current.target instanceof Block b)) return;
        Seq<BuildLayout> ex = examplesOf(b);
        if(ex.isEmpty()) return;
        BuildLayout lay = ex.get(Math.min(buildIndex, ex.size - 1));
        control.input.useSchematic(lay.schematic());
        wiki.hide();
        StringBuilder parts = new StringBuilder();
        for(PayloadStack e : lay.bill()){
            if(parts.length() > 0) parts.append(", ");
            parts.append(e.amount).append(' ').append(e.item.localizedName);
        }
        ui.showInfoToast(Core.bundle.format(mobile ? "eclipse-build.built.mobile" : "eclipse-build.built", parts), 5f);
    }
}
