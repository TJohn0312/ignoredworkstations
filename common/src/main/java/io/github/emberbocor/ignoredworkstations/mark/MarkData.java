package io.github.emberbocor.ignoredworkstations.mark;

import com.mojang.serialization.Codec;
import io.github.emberbocor.ignoredworkstations.IgnoredWorkstations;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Arrays;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class MarkData extends SavedData {
    private static final Codec<MarkData> CODEC = Codec.LONG_STREAM
            .fieldOf("positions")
            .codec()
            .xmap(
                    stream -> new MarkData(new LongOpenHashSet(stream.toArray())),
                    data -> Arrays.stream(data.positions.toLongArray())
            );

    private static final SavedDataType<MarkData> TYPE =
            new SavedDataType<>(Identifier.fromNamespaceAndPath(IgnoredWorkstations.MODID, "marks"), MarkData::new, CODEC, null);

    private final LongSet positions;

    private MarkData() {
        this(new LongOpenHashSet());
    }

    private MarkData(LongSet positions) {
        this.positions = positions;
    }

    static MarkData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    boolean isEmpty() {
        return positions.isEmpty();
    }

    boolean contains(long pos) {
        return positions.contains(pos);
    }

    void add(long pos) {
        if (positions.add(pos)) {
            setDirty();
        }
    }

    void remove(long pos) {
        if (positions.remove(pos)) {
            setDirty();
        }
    }
}

