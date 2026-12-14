package kontur;

import kontur.equipment.Station;
import kontur.npc.Researcher;
import kontur.persistence.Archive;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod("kontur")
public final class Kontur {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS,"kontur");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS,"kontur");
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,"kontur");
    public static final RegistryObject<Station> STATION = BLOCKS.register("station",Station::new);
    public static final RegistryObject<Block> FOCUS = BLOCKS.register("focus", () ->
        new Block(Block.Properties.of().strength(1).lightLevel(s -> 4)));
    public static final RegistryObject<Block> ECHO = BLOCKS.register("echo", () ->
        new Block(Block.Properties.of().strength(2).lightLevel(s -> 8)));
    public static final RegistryObject<EntityType<Researcher>> HUMAN = person("researcher");
    public static final RegistryObject<EntityType<Researcher>> INFECTED = person("infected");

    public static final RegistryObject<Item> HUMAN_EGG = ITEMS.register("researcher_spawn_egg",
        () -> new ForgeSpawnEggItem(HUMAN,0xdad7c4,0x354941,new Item.Properties()));
    public static final RegistryObject<Item> INFECTED_EGG = ITEMS.register("infected_spawn_egg",
        () -> new ForgeSpawnEggItem(INFECTED,0x61372a,0xdb8643,new Item.Properties()));
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"kontur");
    public static final RegistryObject<CreativeModeTab> LAB = TABS.register("lab", () ->
        CreativeModeTab.builder().title(Component.translatable("itemGroup.kontur.lab"))
            .icon(() -> new ItemStack(STATION.get()))
            .displayItems((params, out) -> {
                out.accept(STATION.get());
                out.accept(FOCUS.get());
                out.accept(ECHO.get());
                out.accept(HUMAN_EGG.get());
                out.accept(INFECTED_EGG.get());
            }).build());

    private static RegistryObject<EntityType<Researcher>> person(String name) {
        return TYPES.register(name, () -> EntityType.Builder.<Researcher>of(Researcher::new,MobCategory.MISC)
            .sized(.6f,1.85f).build("kontur:"+name));
    }
    public Kontur() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.getEntries().forEach(b -> ITEMS.register(b.getId().getPath(), () -> new BlockItem(b.get(),new Item.Properties())));
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
        MinecraftForge.EVENT_BUS.addListener(this::commands);
    }
    private void attributes(EntityAttributeCreationEvent e) {
        e.put(HUMAN.get(),Researcher.stats());
        e.put(INFECTED.get(),Researcher.stats());
    }
    private void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("kontur").requires(s -> s.hasPermission(2))
            .then(Commands.literal("status").executes(c -> {
                int count = Archive.get(c.getSource().getLevel()).count();
                c.getSource().sendSuccess(() -> Component.literal("О-41  /  Завершено измерений: "+count),false);
                return 1;
            })));
    }
}
