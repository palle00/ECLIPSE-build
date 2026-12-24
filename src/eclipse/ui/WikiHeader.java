package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.qol.common.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;

import static eclipse.ui.EclipseStyles.*;
import static eclipse.qol.common.Numbers.*;
import static mindustry.Vars.*;

/** The header of a wiki page: icon, name, tags and the key numbers; in a game, a line on what the base has of it. */
class WikiHeader{
    final EclipseWiki wiki;

    WikiHeader(EclipseWiki wiki){
        this.wiki = wiki;
    }

    void buildHead(Object target){
        wiki.head.clear();
        wiki.head.background(null);
        wiki.head.top().left();
        if(EclipseWiki.browse.equals(target)) return;
        if(target instanceof String id){
            picture(EclipseWiki.guideIcon(id));
            wiki.head.table(n -> {
                n.top().left().defaults().left();
                title(n, WikiTexts.guide(id).title);
                n.table(tags -> {
                    tags.left();
                    EclipseWidgets.tag(tags, Core.bundle.get("eclipse-wiki.tag.guide"), muted);
                    EclipseWidgets.tag(tags, wiki.tabs.size == 1 ? Core.bundle.get("eclipse-wiki.tag.chapter") : Core.bundle.format("eclipse-wiki.tag.chapters", wiki.tabs.size), muted);
                }).left().padTop(4f);
            }).growX().top();
            pin(target);
            return;
        }
        UnlockableContent c = (UnlockableContent)target;
        Table facts = new Table().left();
        statsOf(facts, c);
        picture(new TextureRegionDrawable(c.uiIcon));
        Table tags = new Table().left();
        tagsOf(tags, c);
        wiki.head.table(n -> {
            n.top().left().defaults().left();
            title(n, c.localizedName);
            n.add(WikiUI.kindLine(c)).color(dim).row();
            if(!wiki.narrow) tagsAndFacts(n, tags, facts);
        }).growX().top();
        pin(target);
        if(wiki.narrow){
            //the picture and the pin leave them too little room beside
            wiki.head.row();
            wiki.head.table(n -> {
                n.left().defaults().left();
                tagsAndFacts(n, tags, facts);
            }).colspan(3).growX();
        }
        live(c);
    }

    /** The page's name; on a narrow screen a long one wraps in the room between the picture and the pin. */
    void title(Table n, String name){
        Cell<Label> l = n.add(name).color(Color.white).with(EclipseFonts.crisp(1.4f));
        if(wiki.narrow) l.wrap().width(wiki.pageWidth() - 200f);
        n.row();
    }

    static void tagsAndFacts(Table t, Table tags, Table facts){
        if(tags.hasChildren()) t.add(tags).padTop(4f).row();
        if(facts.hasChildren()) t.add(facts).padTop(8f);
    }

    /** The page's icon in a dark frame. */
    void picture(Drawable icon){
        wiki.head.table(box(well, steel, 2f, 8f), i -> i.add(new SizedIcon(icon)).size(mobile ? 48f : 64f)).top().padRight(16f);
    }

    /** Pin or unpin this page (P): pinned pages head the sidebar. */
    void pin(Object target){
        wiki.head.button("", chipStyle(), wiki::togglePin).update(b -> {
            boolean pinned = wiki.pinned(target);
            b.setText(Core.bundle.get(pinned ? "eclipse-wiki.pinned-on" : "eclipse-wiki.pin"));
            b.setChecked(pinned);
        }).height(36f).minWidth(110f).top().right().padLeft(10f);
    }

    /** In a game: how many of this block the base has and how many are stopped, or how much of this material it makes and uses. */
    void live(UnlockableContent c){
        if(!state.isGame() || player == null) return;
        String text;
        Runnable open;
        if(c instanceof Block b && !(b instanceof OreBlock)){
            Seq<Building> built = player.team().data().getBuildings(b);
            if(built.isEmpty()) return;
            int stopped = built.count(x -> MachineStatus.of(x).problem());
            text = Core.bundle.format("eclipse-wiki.live.built", built.size)
                + (stopped > 0 ? "   [#" + bad + "]" + Core.bundle.format("eclipse-wiki.live.stopped", stopped) : "");
            open = ProductionDialog::open;
        }else if(c instanceof Item || c instanceof Liquid){
            float made = ProductionStats.made.rate.get(c, 0f), used = ProductionStats.used.rate.get(c, 0f);
            if(made <= 0f && used <= 0f) return;
            text = Core.bundle.format("eclipse-wiki.live.rates", rate(made), rate(used));
            open = () -> ProductionDialog.openOn(c);
        }else{
            return;
        }
        wiki.head.row();
        wiki.head.table(edge(goldWell, accent, 3f, 2), l -> {
            l.left().margin(6f, 14f, 6f, 8f);
            l.add(text).color(light).wrap().growX();
            l.button("@eclipse-production", Icon.chartBar, chipStyle(), open).height(38f).padLeft(10f).with(QolWidgets::iconText);
        }).colspan(3).growX().padTop(12f);
    }

    void tagsOf(Table t, UnlockableContent c){
        if(c instanceof RecipeCrafter rc){
            boolean[] tierUsed = new boolean[6];
            float lo = Float.MAX_VALUE, hi = 0f;
            for(Recipe r : rc.recipes){
                tierUsed[r.tier] = true;
                if(r.heat > 0f){
                    lo = Math.min(lo, r.heat);
                    hi = Math.max(hi, r.heat);
                }
            }
            for(int i = 1; i < 6; i++) if(tierUsed[i]) EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.tier", RecipeCrafter.roman(i)), tierColor(i));
            if(hi > 0f) EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.heat", Strings.autoFixed(lo, 1) + (hi > lo ? "–" + Strings.autoFixed(hi, 1) : "")), heat);
            EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.recipes", rc.recipes.size), subtle);
        }else if(c instanceof HeatCrafter hc && hc.heatRequirement > 0f){
            EclipseWidgets.tag(t, Core.bundle.format("eclipse-wiki.tag.heat", Strings.autoFixed(hc.heatRequirement, 1)), heat);
        }
        if(c instanceof Item i && i.name.startsWith("eclipse-hot-")) EclipseWidgets.tag(t, Core.bundle.get("eclipse-wiki.tag.hot"), heat);
        if(c instanceof Item i && RecipeTree.raw(i)) EclipseWidgets.tag(t, Core.bundle.get("eclipse-wiki.tag.raw"), subtle);
        if(c instanceof UnitType u && GuideChapters.schedule(u).any()) EclipseWidgets.tag(t, Core.bundle.get("eclipse-wiki.tag.enemy"), bad);
        if(c.techNode != null) EclipseWidgets.tag(t, Core.bundle.get(c.unlockedNow() ? "eclipse-wiki.tag.researched" : "eclipse-wiki.tag.locked"),
            c.unlockedNow() ? good : dim);
    }

    void statsOf(Table t, UnlockableContent c){
        if(c instanceof Block b && !(b instanceof OreBlock)){
            String power = null;
            if(b instanceof RecipeCrafter rc){
                float lo = Float.MAX_VALUE, hi = 0f;
                for(Recipe r : rc.recipes){
                    lo = Math.min(lo, r.power() * 60f);
                    hi = Math.max(hi, r.power() * 60f);
                }
                power = shortNumber(lo) + (hi > lo ? "–" + shortNumber(hi) : "") + "/s";
            }else if(b instanceof PowerGenerator g && g.powerProduction > 0f){
                power = "+" + power(g.powerProduction * 60f);
            }else if(b.consPower != null && b.consPower.usage > 0f){
                power = power(b.consPower.usage * 60f);
            }
            if(power != null) stat(t, "eclipse-wiki.stat.power", power);
            if(b.requirements != null && b.requirements.length > 0) cost(t, b.requirements);
            stat(t, "eclipse-wiki.stat.health", String.valueOf(b.health));
            if(b.hasItems && b.itemCapacity > 0 && !(b instanceof Turret)) stat(t, "eclipse-wiki.stat.holds", Core.bundle.format("eclipse-wiki.stat.items", b.itemCapacity));
            if(b instanceof Turret tu) stat(t, "eclipse-wiki.stat.range", Strings.autoFixed(tu.range / tilesize, 1));
        }else if(c instanceof UnitType u){
            stat(t, "eclipse-wiki.stat.health", String.valueOf((int)u.health));
            stat(t, "eclipse-wiki.stat.armor", Strings.autoFixed(u.armor, 1));
            stat(t, "eclipse-wiki.stat.speed", Strings.autoFixed(u.speed * 60f / tilesize, 1));
        }else if(c instanceof Item || c instanceof Liquid){
            int made = 0, used = 0;
            for(Block b : content.blocks()){
                if(!b.isVisible()) continue;
                if(MaterialUse.makes(b, c)) made++;
                if(MaterialUse.uses(b, c)) used++;
            }
            stat(t, "eclipse-wiki.stat.made-by", String.valueOf(made));
            stat(t, "eclipse-wiki.stat.used-by", String.valueOf(used));
        }
    }

    /** Facts sit in a grid: four across on a wide page, two on a narrow one. */
    int factColumns(){
        return wiki.pageWidth() >= 900f * FontChoice.widthFactor() ? 4 : 2;
    }

    float factWidth(){
        return (factColumns() == 4 ? 180f : 156f) * FontChoice.widthFactor();
    }

    void stat(Table t, String key, String value){
        fact(t, key, f -> f.add(value).color(light).ellipsis(true).width(factWidth() - 16f));
    }

    /** The build cost: the first two materials with their amounts, and how many more. */
    void cost(Table t, ItemStack[] stacks){
        fact(t, "eclipse-wiki.stat.cost", f -> f.table(r -> {
            r.left();
            for(int i = 0; i < Math.min(2, stacks.length); i++){
                r.image(stacks[i].item.uiIcon).size(18f).padRight(3f);
                r.add(amount(stacks[i].amount)).color(light).padRight(8f);
            }
            if(stacks.length > 2) r.add("+" + (stacks.length - 2)).color(dim);
        }).left());
    }

    void fact(Table t, String key, Cons<Table> value){
        t.table(box(well, steel, 1f, 6f), f -> {
            f.left().defaults().left();
            f.add(Core.bundle.get(key)).color(dim).with(EclipseFonts.crisp(0.75f)).ellipsis(true).width(factWidth() - 16f).row();
            value.get(f);
        }).width(factWidth()).pad(0f, 0f, 2f, 2f);
        if(t.getChildren().size % factColumns() == 0) t.row();
    }
}
