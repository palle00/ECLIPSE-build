package eclipse.content.logistics.batchgate;

import arc.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import arc.util.io.*;
import eclipse.ui.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/**
 * Collects a configured batch of items from the back, then releases the whole batch through the front before
 * collecting again. Items wait inside while collecting; no production bonus. Config: Integer batch size, null resets.
 * The tray in the sprite fills with the batch, and the doors ("-door", split into its two halves) slide open to release it.
 */
public class BatchGate extends Block{
    public static final int[] sizes = {2, 5, 10, 20};
    public float itemsPerSecond = 30f;
    public TextureRegion doorRegion, leftDoor, rightDoor;

    public BatchGate(String name){
        super(name);
        update = true;
        solid = false;
        underBullets = true;
        rotate = true;
        configurable = true;
        saveConfig = true;
        hasItems = true;
        itemCapacity = sizes[sizes.length - 1];
        unloadable = false;
        group = BlockGroup.transportation;
        envEnabled = Env.any;
        config(Integer.class, (GateBuild b, Integer size) -> b.batch = Math.max(1, Math.min(size, itemCapacity)));
        configClear((GateBuild b) -> b.batch = 10);
    }

    @Override
    public void load(){
        super.load();
        doorRegion = Core.atlas.find(name + "-door");
        if(doorRegion.texture == null) return; //no pictures in the tests
        int half = doorRegion.height / 2;
        leftDoor = new TextureRegion(doorRegion, 0, 0, doorRegion.width, half);
        rightDoor = new TextureRegion(doorRegion, 0, half, doorRegion.width, half);
    }

    @Override
    protected TextureRegion[] icons(){
        return new TextureRegion[]{region, doorRegion};
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(Stat.itemsMoved, itemsPerSecond, StatUnit.itemsSecond);
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("eclipse-batch", (GateBuild e) -> new Bar(() -> Core.bundle.format("eclipse-batch-bar", e.items.total(), e.batch),
            () -> e.releasing ? Pal.accent : Pal.items, () -> e.items.total() / (float)e.batch));
    }

    public class GateBuild extends Building{
        public int batch = 10;
        /** True while emptying a completed batch. */
        public boolean releasing;
        float budget;
        /** How far the doors are open, 0 to 1. */
        float open;
        public int batchesReleased;

        @Override
        public boolean acceptItem(Building source, Item item){
            return !releasing && source.team == team && relativeTo(source) == (rotation + 2) % 4 && items.total() < batch;
        }

        @Override
        public void handleItem(Building source, Item item){
            super.handleItem(source, item);
            if(items.total() >= batch) releasing = true;
        }

        @Override
        public void draw(){
            super.draw();
            float angle = rotdeg();
            if(items.total() > 0){
                TextureRegion icon = items.first().fullIcon;
                int shown = Math.min(Mathf.ceil(4f * items.total() / batch), 4);
                for(int i = 0; i < shown; i++){
                    Tmp.v1.trns(angle, i / 2 * 2f - 1.6f, i % 2 * 2.2f - 1.1f);
                    Draw.rect(icon, x + Tmp.v1.x, y + Tmp.v1.y, 2.4f, 2.4f);
                }
            }
            float slide = tilesize / 4f + open * 1.25f;
            Tmp.v1.trns(angle, 0f, slide);
            Draw.rect(leftDoor, x + Tmp.v1.x, y + Tmp.v1.y, angle);
            Draw.rect(rightDoor, x - Tmp.v1.x, y - Tmp.v1.y, angle);
        }

        @Override
        public void updateTile(){
            open = Mathf.approachDelta(open, releasing ? 1f : 0f, 0.12f);
            budget = Math.min(budget + itemsPerSecond / 60f * delta(), Math.max(1f, itemsPerSecond / 60f * 2f));
            //the batch size may have been lowered below what is already inside
            if(!releasing && items.total() >= batch) releasing = true;
            if(!releasing) return;
            Building front = front();
            while(budget >= 1f && items.total() > 0 && front != null && front.team == team){
                Item item = items.first();
                if(!front.acceptItem(this, item)) break;
                items.remove(item, 1);
                front.handleItem(this, item);
                budget -= 1f;
            }
            if(items.total() == 0){
                releasing = false;
                batchesReleased++;
            }
        }

        @Override
        public void buildConfiguration(Table table){
            table.background(Styles.black6);
            for(int size : sizes){
                table.button(String.valueOf(size), Styles.flatTogglet, () -> configure(size)).size(44f, 36f).checked(b -> batch == size);
            }
        }

        @Override
        public void updateTableAlign(Table table){
            BlockMenu.place(this, table);
        }

        @Override
        public void onConfigureClosed(){
            super.onConfigureClosed();
            BlockMenu.restore();
        }

        @Override
        public Object config(){
            return batch;
        }

        @Override
        public byte version(){
            return 1;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.b(batch);
            write.bool(releasing);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 1){
                batch = read.b();
                releasing = read.bool();
            }
        }
    }
}
