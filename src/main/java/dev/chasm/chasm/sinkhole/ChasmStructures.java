package dev.chasm.chasm.sinkhole;

import com.mojang.serialization.MapCodec;
import dev.chasm.chasm.Chasm;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;

/**
 * FR-4：天坑结构注册。
 * 1.21.1 中 Structure 与 StructureSet 是数据驱动注册表（datapack 注册），
 * 不能走 DeferredRegister——实例由 data/what_a_day/worldgen/structure/sinkhole.json
 * 与 structure_set/sinkhole.json 定义。这里只注册可代码注册的
 * StructureType（JSON 的 "type" 指向）与 StructurePieceType。
 */
public class ChasmStructures {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, Chasm.MODID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, Chasm.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<SinkholeStructure>> SINKHOLE_TYPE =
        STRUCTURE_TYPES.register("sinkhole", () -> new StructureType<>() {
            @Override
            public MapCodec<SinkholeStructure> codec() {
                return SinkholeStructure.CODEC;
            }
        });

    public static final DeferredHolder<StructurePieceType, StructurePieceType> SINKHOLE_PIECE =
        PIECE_TYPES.register("sinkhole_piece", () -> (ctx, tag) -> new SinkholePiece(ctx, tag));
}
