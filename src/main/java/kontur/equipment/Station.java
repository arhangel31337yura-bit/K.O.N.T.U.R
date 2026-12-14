package kontur.equipment;

import kontur.Kontur;
import kontur.persistence.Archive;
import kontur.simulation.Survey;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class Station extends Block {
    public static final IntegerProperty PHASE = IntegerProperty.create("phase", 0, Survey.LOST);
    public Station() {
        super(Properties.of().strength(3).noOcclusion().lightLevel(s -> Survey.running(s.getValue(PHASE)) ? 6 : 0));
        registerDefaultState(defaultBlockState().setValue(PHASE, 0));
    }
    protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        builder.add(PHASE);
    }
    public static boolean signal(Level level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockPos neighbor = pos.relative(d);
            if (level.hasChunkAt(neighbor) && level.getBlockState(neighbor).is(Kontur.FOCUS.get())) return true;
        }
        return false;
    }
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level instanceof ServerLevel server && player.isShiftKeyDown() && player.mayBuild()) {
            int phase = state.getValue(PHASE);
            if (!Survey.running(phase)) update(server,pos,state,Survey.start(phase,signal(level,pos)));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int phase = state.getValue(PHASE);
        if (Survey.running(phase)) update(level,pos,state,Survey.advance(phase,signal(level,pos)));
    }
    private void update(ServerLevel level, BlockPos pos, BlockState state, int phase) {
        level.setBlockAndUpdate(pos,state.setValue(PHASE,phase));
        if (Survey.running(phase)) level.scheduleTick(pos,this,20);
        if (phase == Survey.COMPLETE) Archive.get(level).record();
    }
}
