package com.arkcraft.network;

import com.arkcraft.Arkcraft;
import com.arkcraft.client.ClientBattleState;
import com.arkcraft.map.TDMap;
import com.arkcraft.map.TDTile;
import com.arkcraft.map.TilePos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class TDMapSyncS2CPacket {

    private final List<TDTileData> tiles;

    /* -------- 构造 -------- */

    // 服务端用
    public TDMapSyncS2CPacket(TDMap map) {
        this.tiles = new ArrayList<>();

        for (TDTile tile : map.allTiles()) {
            TDTileData data = new TDTileData();
            data.tileX = tile.pos.x();
            data.tileZ = tile.pos.z();
            data.center = tile.center;
            data.type = tile.type;
            data.deployable = tile.deployable;
            data.occupied = tile.occupied;

            tiles.add(data);
        }
    }

    // decode 用
    private TDMapSyncS2CPacket(List<TDTileData> tiles) {
        this.tiles = tiles;
    }

    /* -------- 编解码 -------- */

    public static void encode(TDMapSyncS2CPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.tiles.size());
        for (TDTileData data : msg.tiles) {
            TDTileData.encode(data, buf);
        }
    }

    public static TDMapSyncS2CPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<TDTileData> tiles = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            tiles.add(TDTileData.decode(buf));
        }

        return new TDMapSyncS2CPacket(tiles);
    }

    /* -------- 客户端处理 -------- */

    public static void handle(TDMapSyncS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Arkcraft.LOGGER.info("[DMapSyncS2CPacket] Received MapSyncS2CPacket!,Tile数量:{}", msg.tiles.size());
            TDMap map = new TDMap();

            for (TDTileData data : msg.tiles) {
                TDTile tile = new TDTile(
                        new TilePos(data.tileX, data.tileZ),
                        data.center,
                        data.center.getY()
                );
                tile.type = data.type;
                tile.deployable = data.deployable;
                tile.occupied = data.occupied;
                Arkcraft.LOGGER.info("地块类型{},可部署?{},占用?{},位置{}",tile.type,tile.deployable,tile.occupied,tile.center);
                map.addTile(tile);
            }

            ClientBattleState.enterBattle(map);
        });

        ctx.get().setPacketHandled(true);
    }
}
