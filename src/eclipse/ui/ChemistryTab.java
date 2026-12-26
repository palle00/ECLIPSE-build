package eclipse.ui;

import arc.*;
import arc.input.*;
import arc.scene.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.defs.*;
import eclipse.qol.common.*;
import mindustry.game.EventType.*;
import mindustry.input.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.ui.fragments.*;
import mindustry.world.*;

import static mindustry.Vars.*;

/**
 * A Chemistry tab in the build menu, for the machines marked {@link Machine#chemistry}. The game's tabs are an enum a mod
 * can't add to, so to the game these machines stay in Crafting: this splits the Crafting tab's blocks over two buttons.
 * With either one open the menu's category is crafting, and only that tab's share of the block buttons is shown.
 * <p>
 * The menu throws its buttons away and makes new ones now and then, so the tab is added again whenever that happens. The
 * rest runs from the tab button's own update: after the menu has handled its keys, before anything is drawn.
 */
public class ChemistryTab{
    static final int columns = 4; //as the game's grid
    static final String tabPrefix = "category-", blockPrefix = "block-";

    static final ObjectSet<Block> machines = new ObjectSet<>();
    /** The build menu's fields, looked up once in install(). */
    static PrivateField menuTable, blockTable, blockPane, selectedBlocks, scrollPositions, keySequence, keySequenceDone;

    static Table attachedTo;
    static ImageButton craftingButton;
    /** Whether the Chemistry tab is the open one of the two, while the menu's category is crafting. */
    static boolean open;
    /** Every block button the menu last made for Crafting, both tabs' shares. */
    static final Seq<Element> buttons = new Seq<>();
    static Element firstShown;
    static boolean shownOpen;
    /** The block last selected on each of the two tabs. */
    static Block lastChemistry, lastCrafting;
    /** The scroll position of the tab that isn't open (the menu keeps the open one's). */
    static float otherScroll;
    static Category lastCategory;

    /** Throws if a game update renamed the build menu's fields this relies on, so the caller can turn it off. */
    public static void install(){
        menuTable = new PrivateField(PlacementFragment.class, "blockCatTable").ofType(Table.class);
        blockTable = new PrivateField(PlacementFragment.class, "blockTable").ofType(Table.class);
        blockPane = new PrivateField(PlacementFragment.class, "blockPane").ofType(ScrollPane.class);
        selectedBlocks = new PrivateField(PlacementFragment.class, "selectedBlocks").ofType(ObjectMap.class);
        scrollPositions = new PrivateField(PlacementFragment.class, "scrollPositions").ofType(ObjectFloatMap.class);
        keySequence = new PrivateField(PlacementFragment.class, "blockSelectSeq").ofType(int.class);
        keySequenceDone = new PrivateField(PlacementFragment.class, "blockSelectEnd").ofType(boolean.class);
        for(BlockDefinition def : Definitions.blocks) if(def instanceof Machine m && m.chemistry) machines.add(def.block);

        Events.on(ResetEvent.class, e -> lastChemistry = lastCrafting = null);
        Events.run(Trigger.update, () -> {
            PlacementFragment frag = ui.hudfrag.blockfrag;
            if(!state.isMenu() && menuTable.get(frag) != attachedTo) attach(frag);
        });
    }

    /** Adds the tab to a newly made build menu, once a chemistry machine is unlocked. */
    @SuppressWarnings("unchecked") //the button group of the game's tabs is untyped
    static void attach(PlacementFragment frag){
        attachedTo = menuTable.get(frag);
        lastCategory = frag.currentCategory;
        craftingButton = attachedTo.find(tabPrefix + Category.crafting.name());
        if(craftingButton == null || !machines.toSeq().contains(ChemistryTab::available)) return;

        Table tabs = (Table)craftingButton.parent;
        ImageButton tab = new ImageButton(new TextureRegionDrawable(Core.atlas.find("eclipse-tab-chemistry")), Styles.clearTogglei);
        tab.resizeImage(iconMed);
        tab.name = tabPrefix + "chemistry";
        tab.clicked(ChemistryTab::openTab);
        tab.update(() -> {
            update(frag);
            tab.setChecked(frag.currentCategory == Category.crafting && open);
        });
        craftingButton.clicked(() -> {
            setOpen(frag, false);
            holdLast();
        });
        craftingButton.update(() -> craftingButton.setChecked(frag.currentCategory == Category.crafting && !open));
        craftingButton.getButtonGroup().add(tab);

        //in the first slot the game left empty, else on a row of its own
        Cell<?> empty = tabs.getCells().find(c -> c.get() instanceof Image && c != tabs.getCells().first());
        if(empty != null){
            empty.setElement(tab);
        }else{
            tabs.row();
            tabs.add(tab);
            tabs.image(Styles.black6);
        }
    }

    /** As the game decides whether a block is in the build menu. */
    static boolean available(Block b){
        return b.isVisible() && b.unlockedNowHost() && b.placeablePlayer && b.environmentBuildable() && b.supportsEnv(state.rules.env);
    }

    static void openTab(){
        craftingButton.fireClick(); //the game makes Crafting's block buttons
        setOpen(ui.hudfrag.blockfrag, true);
        holdLast();
    }

    /** Switches between the two tabs, each with its own scroll position. */
    static void setOpen(PlacementFragment frag, boolean chemistry){
        if(open == chemistry) return;
        open = chemistry;
        ObjectFloatMap<Category> scroll = scrollPositions.get(frag);
        float now = scroll.get(Category.crafting, 0f);
        scroll.put(Category.crafting, otherScroll);
        if(frag.currentCategory == Category.crafting) ChemistryTab.blockPane.<ScrollPane>get(frag).setScrollYForce(otherScroll);
        otherScroll = now;
    }

    /** With a block in hand, takes the open tab's last one instead, as the game does when its tabs are switched. */
    static void holdLast(){
        collect(blockTable.get(ui.hudfrag.blockfrag));
        if(control.input.block != null) control.input.block = last();
    }

    static Block last(){
        Block b = open ? lastChemistry : lastCrafting;
        return b != null ? b : shown().map(ChemistryTab::blockOf).firstOpt();
    }

    static Seq<Element> shown(){
        return buttons.select(e -> machines.contains(blockOf(e)) == open);
    }

    static Block blockOf(Element button){
        return content.block(button.name.substring(blockPrefix.length()));
    }

    static void update(PlacementFragment frag){
        Table grid = blockTable.get(frag);
        if(frag.currentCategory == Category.crafting) collect(grid);
        if(!keysOff()) categoryKeys(frag);
        lastCategory = frag.currentCategory;
        if(frag.currentCategory != Category.crafting){
            setOpen(frag, false);
            return;
        }

        ObjectMap<Category, Block> selected = selectedBlocks.get(frag);
        Block held = control.input.block, picked = selected.get(Category.crafting);
        if(!keysOff() && held != null && held == picked){
            int step = arrowStep();
            if(step != 0) control.input.block = held = picked = step(shown().map(ChemistryTab::blockOf), last(), step);
        }
        //picked on the map, found by the search or chosen by number: its tab opens
        if(held != null && held.category == Category.crafting) setOpen(frag, machines.contains(held));
        if(picked != null){
            if(machines.contains(picked)) lastChemistry = picked;
            else lastCrafting = picked;
        }
        Block last = open ? lastChemistry : lastCrafting;
        if(last != null) selected.put(Category.crafting, last);

        if(collect(grid) || firstIn(grid) == firstShown && shownOpen != open) show(grid);
    }

    static Element firstIn(Table grid){
        return grid.getChildren().isEmpty() ? null : grid.getChildren().first();
    }

    /**
     * Takes over the block buttons if the menu has made new ones since {@link #show}: returns whether it has. Not the
     * results of a block search, which stay as they are.
     */
    static boolean collect(Table grid){
        Element first = firstIn(grid);
        if(first == firstShown || first == null || first.name == null || !first.name.startsWith(blockPrefix)) return false;
        buttons.set(grid.getChildren());
        return true;
    }

    /** Lays out the open tab's share of the block buttons as the game lays out a tab. */
    static void show(Table grid){
        Seq<Element> shown = shown();
        grid.clearChildren();
        for(int i = 0; i < shown.size; i++){
            if(i > 0 && i % columns == 0) grid.row();
            grid.add(shown.get(i)).size(46f);
        }
        for(int i = shown.size; i < columns; i++) grid.add().size(46f);
        firstShown = shown.firstOpt();
        shownOpen = open;
    }

    /** Whether the menu ignores its keys right now. */
    static boolean keysOff(){
        return ui.chatfrag.shown() || ui.consolefrag.shown() || Core.scene.hasKeyboard() || control.input.commandMode;
    }

    /** The menu's own keys for changing tabs, which it has just handled without knowing of this one: it comes last. */
    static void categoryKeys(PlacementFragment frag){
        Category now = frag.currentCategory;
        if(Core.input.keyTap(Binding.categoryNext)){
            if(open) tabs().first().fireClick();
            else if(now.ordinal() <= lastCategory.ordinal()) openTab();
        }else if(Core.input.keyTap(Binding.categoryPrev)){
            if(open) tabs().peek().fireClick();
            else if(now.ordinal() >= lastCategory.ordinal()) openTab();
        }else if(open && Core.input.keyTap(Binding.blockSelect07) && keySequence.getInt(ui.hudfrag.blockfrag) == 0 && !keySequenceDone.<Boolean>get(ui.hudfrag.blockfrag)){
            setOpen(frag, false); //Crafting's number
            holdLast();
        }
    }

    /** The game's own tab buttons, in the order shown. */
    static Seq<Element> tabs(){
        return craftingButton.parent.getChildren().select(e -> e.name != null && e.name.startsWith(tabPrefix) && !e.name.equals(tabPrefix + "chemistry"));
    }

    /** How far the arrow key just pressed moves through the grid: 1 along a row, {@link #columns} between rows. */
    static int arrowStep(){
        return Core.input.keyTap(Binding.blockSelectLeft) ? -1
            : Core.input.keyTap(Binding.blockSelectRight) ? 1
            : Core.input.keyTap(Binding.blockSelectUp) ? -columns
            : Core.input.keyTap(Binding.blockSelectDown) ? columns : 0;
    }

    /** The block a step away in the grid: left and right wrap through the whole list, up and down within the column. */
    static Block step(Seq<Block> blocks, Block from, int step){
        int i = blocks.indexOf(from);
        if(i < 0) return from;
        if(Math.abs(step) == 1) return blocks.get((i + step + blocks.size) % blocks.size);
        int to = i + step;
        if(to >= blocks.size) to = i % columns;
        if(to < 0){
            to = (blocks.size - 1) / columns * columns + i;
            if(to >= blocks.size) to -= columns;
        }
        return blocks.get(to);
    }
}
