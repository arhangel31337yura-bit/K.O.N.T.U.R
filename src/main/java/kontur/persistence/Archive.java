package kontur.persistence;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class Archive extends SavedData {
    private int surveys;
    private static Archive read(CompoundTag tag) {
        if (tag.getInt("version") > 1) throw new IllegalStateException("Unsupported archive version");
        Archive archive = new Archive();
        archive.surveys = tag.getInt(tag.contains("version") ? "surveys" : "count");
        return archive;
    }
    public static Archive get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(Archive::read, Archive::new, "kontur");
    }
    public void record() { surveys++; setDirty(); }
    public int count() { return surveys; }
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("version", 1);
        tag.putInt("surveys", surveys);
        return tag;
    }
}
