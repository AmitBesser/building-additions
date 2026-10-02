package com.amit.buildingadditions.block.entity.custom;

import com.amit.buildingadditions.BuildingAdditions;
import com.amit.buildingadditions.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class ShieldBlockEntity extends BlockEntity {
    public ShieldBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.SHIELD_BLOCK_ENTITY.get(), worldPosition, blockState);
    }

    // Tells the server to send the data to the client when the chunk loads
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    // Tells the server to send the data to the client when the block is updated
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
