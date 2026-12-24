package eclipse.content.support;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import eclipse.world.*;
import eclipse.world.TunnelExcavation.*;
import eclipse.world.TunnelStability.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/** Carries the rock above dug tiles (see {@link TunnelStability}) and shows how much it carries with its lamps. */
public class SupportBlock extends Block{
    public static final Stat capacityStat = new Stat("eclipse-support-capacity", StatCat.function), reachStat = new Stat("eclipse-support-reach", StatCat.function);

    /** Tiles it carries at full load, and how far away they may be. */
    public int capacity = 16;
    public float reach = 5f;
    public TextureRegion lampRegion;

    /** The last plan shown while placing, so it is worked out once per place. */
    @Nullable Pillar planned;
    @Nullable TunnelStability plan;
    int plannedAt;

    public SupportBlock(String name){
        super(name);
        solid = true;
        //only buildings that update are found among the game's buildings
        update = true;
    }

    @Override
    public void load(){
        super.load();
        lampRegion = Core.atlas.find(name + "-lamp");
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(capacityStat, Core.bundle.format("stat.eclipse-support-tiles", capacity));
        stats.add(reachStat, reach, StatUnit.blocks);
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("eclipse-stress", (SupportBuild b) -> new Bar(
            () -> Core.bundle.format("bar.eclipse-stress", Mathf.round(b.stress() * 100f), b.carried()),
            () -> TunnelStability.color(b.stress()),
            () -> Mathf.clamp(b.stress())));
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation){
        boolean[] open = {true};
        tile.getLinkedTilesAs(this, t -> open[0] &= TunnelExcavation.isOpen(t.x, t.y));
        return open[0] && tile.getLinkedTilesAs(this, tempTiles).size == size * size;
    }

    Pillar pillar(Tile tile){
        return new Pillar(tile.pos(), tile.x, tile.y, size, capacity, reach);
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, reach * tilesize, valid ? Pal.accent : Pal.remove);
        Tile tile = world.tile(x, y);
        if(tile == null) return;
        if(!canPlaceOn(tile, player.team(), rotation)){
            drawPlaceText(Core.bundle.get("eclipse-tunnel.only-dug"), x, y, false);
            return;
        }
        if(planned == null || planned.pos != tile.pos() || plannedAt != TunnelExcavation.changes){
            planned = pillar(tile);
            plan = TunnelExcavation.planSupport(planned);
            plannedAt = TunnelExcavation.changes;
        }
        drawTiles(planned);
        drawPlaceText(Core.bundle.format("bar.eclipse-stress", Mathf.round(planned.stress() * 100f), planned.tiles.size), x, y, TunnelStability.color(planned.stress()), true);
        for(Pillar p : plan.pillars){
            Pillar now = p == planned ? null : TunnelExcavation.stability.pillar(p.pos);
            if(now == null || now.stress() == p.stress()) continue;
            Building b = world.build(p.pos);
            if(b != null) b.block.drawPlaceText(Mathf.round(p.stress() * 100f) + "%", b.tile.x, b.tile.y, TunnelStability.color(p.stress()), false);
        }
    }

    /** Marks the tiles a support carries. */
    static void drawTiles(Pillar p){
        Draw.color(TunnelStability.color(p.stress()), 0.3f);
        for(int i = 0; i < p.tiles.size; i++) Fill.square(Point2.x(p.tiles.get(i)) * tilesize, Point2.y(p.tiles.get(i)) * tilesize, tilesize / 2f - 0.5f);
        Draw.reset();
    }

    public class SupportBuild extends Building implements Support{
        @Override
        public Pillar pillar(){
            return SupportBlock.this.pillar(tile);
        }

        /** What it carries, as last worked out; null until then. */
        @Nullable Pillar load(){
            return TunnelExcavation.stability.pillar(pos());
        }

        public float stress(){
            Pillar p = load();
            return p == null ? 0f : p.stress();
        }

        public int carried(){
            Pillar p = load();
            return p == null ? 0 : p.tiles.size;
        }

        @Override
        public void onProximityAdded(){
            super.onProximityAdded();
            TunnelExcavation.changed();
        }

        @Override
        public void onRemoved(){
            super.onRemoved();
            TunnelExcavation.changed();
        }

        @Override
        public void draw(){
            super.draw();
            float stress = stress();
            int lit = TunnelStability.stage(stress);
            boolean off = stress > 1f && Time.time % 30f > 15f;
            for(int i = 0; i < 4; i++){
                Draw.color(i < lit && !off ? TunnelStability.color(stress) : Pal.darkestMetal);
                Draw.rect(lampRegion, x, y, -90f * i);
            }
            Draw.color();
        }

        @Override
        public void drawSelect(){
            super.drawSelect();
            Drawf.dashCircle(x, y, reach * tilesize, TunnelStability.color(stress()));
            Pillar p = load();
            if(p != null) drawTiles(p);
        }

        @Override
        public void drawLight(){
            super.drawLight();
            Drawf.light(x, y, 2f * tilesize + size * tilesize / 2f, TunnelStability.color(stress()), 0.4f);
        }
    }
}
