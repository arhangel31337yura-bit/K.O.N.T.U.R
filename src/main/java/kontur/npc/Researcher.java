package kontur.npc;

import kontur.Kontur;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class Researcher extends PathfinderMob {
    public Researcher(EntityType<? extends Researcher> type, Level level) {
        super(type,level);
        setPersistenceRequired();
    }
    public static AttributeSupplier stats() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.MOVEMENT_SPEED,.24).build();
    }
    public boolean infected() { return getType() == Kontur.INFECTED.get(); }
    protected void registerGoals() {
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(3,new WaterAvoidingRandomStrollGoal(this,.7));
        goalSelector.addGoal(4,new LookAtPlayerGoal(this,Player.class,6));
        goalSelector.addGoal(5,new RandomLookAroundGoal(this));
    }
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 40 != 0) return;
        for (BlockPos p : BlockPos.betweenClosed(blockPosition().offset(-4,-1,-4),blockPosition().offset(4,1,4))) {
            if (!level().hasChunkAt(p)) continue;
            var state = level().getBlockState(p);
            if (state.is(Kontur.ECHO.get())) {
                // Echo arrests movement of both groups for this observation interval.
                getNavigation().stop();
                getLookControl().setLookAt(p.getX()+.5,p.getY()+.5,p.getZ()+.5);
                return;
            }
            if (state.is(infected() ? Kontur.FOCUS.get() : Kontur.STATION.get())) {
                getNavigation().moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,.85);
                return;
            }
        }
    }
}
