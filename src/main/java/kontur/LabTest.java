package kontur;

import kontur.equipment.Station;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import kontur.persistence.Archive;
import kontur.simulation.Survey;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.gametest.*;

@GameTestHolder("kontur")
@PrefixGameTestTemplate(false)
public class LabTest {
    @GameTest(template="lab")
    public static void inventory(GameTestHelper h) {
        var level = h.getLevel();
        CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(),false,level.registryAccess());
        var tab = Kontur.LAB.get();
        h.assertTrue(tab.getDisplayItems().size()==5,"Expected five items");
        for (ItemLike item : new ItemLike[]{Kontur.STATION.get(),Kontur.FOCUS.get(),Kontur.ECHO.get(),
                Kontur.HUMAN_EGG.get(),Kontur.INFECTED_EGG.get()}) {
            var stack = new ItemStack(item);
            h.assertTrue(!stack.isEmpty() && tab.getDisplayItems().stream().anyMatch(s -> s.is(item.asItem())),
                "Missing tab item " + item);
            h.assertTrue(CreativeModeTabs.searchTab().contains(stack),"Missing search item " + item);
        }
        h.succeed();
    }

    @GameTest(template="lab", timeoutTicks=250)
    public static void survey(GameTestHelper h) {
        BlockPos at = new BlockPos(2,1,2);
        h.setBlock(at,Kontur.STATION.get());
        h.setBlock(at.east(),Kontur.FOCUS.get());
        h.setBlock(at.west(),Kontur.ECHO.get());
        h.assertTrue(h.spawn(Kontur.INFECTED.get(),1,1,1).infected(),"infected");
        h.assertTrue(!h.spawn(Kontur.HUMAN.get(),3,1,3).infected(),"researcher");
        var p = h.makeMockSurvivalPlayer();
        p.setShiftKeyDown(true);
        var pos = h.absolutePos(at);
        int start = Archive.get(h.getLevel()).count();
        h.getBlockState(at).use(h.getLevel(),p,InteractionHand.MAIN_HAND,
            new BlockHitResult(pos.getCenter(),Direction.UP,pos,false));
        h.assertTrue(h.getBlockState(at).getValue(Station.PHASE)==1,"start");
        h.runAfterDelay(210, () -> {
            h.assertTrue(h.getBlockState(at).getValue(Station.PHASE)==Survey.COMPLETE,"completion");
            h.assertTrue(Archive.get(h.getLevel()).count()==start+1,"archive");
            h.succeed();
        });
    }
}
