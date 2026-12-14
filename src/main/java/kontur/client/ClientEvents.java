package kontur.client;

import kontur.Kontur;
import kontur.npc.Researcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="kontur",value=Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent
    public static void inspect(PlayerInteractEvent.RightClickBlock e) {
        if (e.getLevel().isClientSide && e.getHand()==InteractionHand.MAIN_HAND && !e.getEntity().isShiftKeyDown()
            && e.getLevel().getBlockState(e.getPos()).is(Kontur.STATION.get())) {
            Minecraft.getInstance().setScreen(new Monitor(e.getPos()));
        }
    }

    @Mod.EventBusSubscriber(modid="kontur",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static class Renderers {
        @SubscribeEvent
        public static void register(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(Kontur.HUMAN.get(),PersonRenderer::new);
            e.registerEntityRenderer(Kontur.INFECTED.get(),PersonRenderer::new);
        }
    }

    static class PersonRenderer extends HumanoidMobRenderer<Researcher,HumanoidModel<Researcher>> {
        PersonRenderer(EntityRendererProvider.Context context) {
            super(context,new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),.45f);
        }
        public ResourceLocation getTextureLocation(Researcher r) {
            return new ResourceLocation("kontur","textures/entity/"+(r.infected()?"infected":"researcher")+".png");
        }
    }
}
