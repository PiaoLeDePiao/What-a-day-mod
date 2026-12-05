package dev.chasm.chasm.sinkhole;

import com.mojang.serialization.MapCodec;
import dev.chasm.chasm.Chasm;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

/** FR-4：天坑结构的注册（结构类型、结构、piece 类型、结构集）。 */
public class ChasmStructures {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, Chasm.MODID);
    public static final DeferredRegister<Structure> STRUCTURES =
        DeferredRegister.create(Registries.STRUCTURE, Chasm.MODID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, Chasm.MODID);
    public static final DeferredRegister<StructureSet> STRUCTURE_SETS =
        DeferredRegister.create(Registries.STRUCTURE_SET, Chasm.MODID);

    /**
     * 全部群系的 HolderSet：生物群系注册表是数据驱动、注册期拿不到，
     * 因此在 RegisterEvent(BIOME) 时填充，SinkholeStructure.biomes() 动态返回。
     * 修复：空 HolderSet 会被判定为"任何群系都不允许"，导致天坑不生成、/locate 找不到。
     */
    public static volatile HolderSet<Biome> ALL_BIOMES = null;

    public static final DeferredHolder<StructureType<?>, StructureType<SinkholeStructure>> SINKHOLE_TYPE =
        STRUCTURE_TYPES.register("sinkhole", () -> new StructureType<>() {

            @Override
            public MapCodec<SinkholeStructure> codec() {
                return SinkholeStructure.CODEC;
            }
        });

    public static final DeferredHolder<Structure, SinkholeStructure> SINKHOLE =
        STRUCTURES.register("sinkhole", () -> new SinkholeStructure(
            new Structure.StructureSettings(HolderSet.direct(), Map.of(),
                GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.NONE)));

    public static final DeferredHolder<StructurePieceType, StructurePieceType> SINKHOLE_PIECE =
        PIECE_TYPES.register("sinkhole_piece", () -> (ctx, tag) -> new SinkholePiece(ctx, tag));

    public static final DeferredHolder<StructureSet, StructureSet> SINKHOLE_SET =
        STRUCTURE_SETS.register("sinkhole", () -> new StructureSet(
            List.of(new StructureSet.StructureSelectionEntry(SINKHOLE, 1)),
            new RandomSpreadStructurePlacement(
                8,
                5,
                RandomSpreadType.LINEAR, 1526052012)));

    /** 生物群系注册完成后填充全部群系（服务端 datapack 加载时触发）。 */
    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey() == Registries.BIOME) {
            @SuppressWarnings("unchecked")
            Registry<Biome> registry = (Registry<Biome>) event.getRegistry();
            List<Holder<Biome>> holders = registry.holders().map(h -> (Holder<Biome>) h).toList();
            if (!holders.isEmpty())
                ALL_BIOMES = HolderSet.direct(holders);
        }
    }
}
