package com.arkcraft.network;

import com.arkcraft.map.TileType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public class TDTileData {

    public int tileX;
    public int tileZ;

    public BlockPos center;
    public TileType type;

    public boolean deployable;
    public boolean occupied;

    /* -------- 序列化 -------- */

    public static void encode(TDTileData data, FriendlyByteBuf buf) {
        buf.writeInt(data.tileX);
        buf.writeInt(data.tileZ);

        buf.writeBlockPos(data.center);
        buf.writeEnum(data.type);

        buf.writeBoolean(data.deployable);
        buf.writeBoolean(data.occupied);
    }

    public static TDTileData decode(FriendlyByteBuf buf) {
        TDTileData data = new TDTileData();

        data.tileX = buf.readInt();
        data.tileZ = buf.readInt();

        data.center = buf.readBlockPos();
        data.type = buf.readEnum(TileType.class);

        data.deployable = buf.readBoolean();
        data.occupied = buf.readBoolean();

        return data;
    }
}
