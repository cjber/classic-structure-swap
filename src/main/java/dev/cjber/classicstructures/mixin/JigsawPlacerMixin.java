package dev.cjber.classicstructures.mixin;

import dev.cjber.classicstructures.GroundHeight;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Vanilla takes a building's height from the single road column its door faces, which buries the
 * building when that column falls in a cave opening.
 */
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer")
final class JigsawPlacerMixin {
  @Shadow @Final private ChunkGenerator chunkGenerator;

  @Unique private BlockPos classicstructures$road;
  @Unique private int classicstructures$roadGround;
  @Unique private StructurePoolElement classicstructures$candidate;

  @ModifyVariable(method = "tryPlacingChildren", at = @At("STORE"), ordinal = 1)
  private BlockPos classicstructures$rememberRoad(BlockPos road) {
    classicstructures$road = road;
    classicstructures$roadGround = Integer.MIN_VALUE;
    return road;
  }

  @ModifyVariable(method = "tryPlacingChildren", at = @At("STORE"), ordinal = 1)
  private StructurePoolElement classicstructures$rememberCandidate(StructurePoolElement element) {
    classicstructures$candidate = element;
    return element;
  }

//? if >=1.21.1 {
    @ModifyVariable(method = "tryPlacingChildren", at = @At("STORE"), ordinal = 9)
//?} else {
/*    @ModifyVariable(method = "tryPlacingChildren", at = @At("STORE"), ordinal = 8)
*///?}
    private int classicstructures$raiseToGround(
        int pieceHeight,
        PoolElementStructurePiece parent,
        MutableObject<VoxelShape> contextFree,
        int depth,
        boolean doExpansionHack,
        LevelHeightAccessor heightAccessor,
        RandomState randomState) {
      if (parent.getElement().getProjection() == StructureTemplatePool.Projection.RIGID
          || classicstructures$candidate.getProjection() != StructureTemplatePool.Projection.RIGID
          || !classicstructures$isClassic(classicstructures$candidate)) {
        return pieceHeight;
      }
      // Each height is a full noise column, and vanilla tries many buildings against one road.
      if (classicstructures$roadGround == Integer.MIN_VALUE) {
        classicstructures$roadGround =
            GroundHeight.around(
                classicstructures$road.getX(),
                classicstructures$road.getZ(),
                (x, z) ->
                    chunkGenerator.getFirstFreeHeight(
                        x, z, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState));
      }
      return Math.max(pieceHeight, classicstructures$roadGround);
    }

  @Unique
  private static boolean classicstructures$isClassic(StructurePoolElement element) {
    return element instanceof SinglePoolElement single
        && ((SinglePoolElementAccessor) single)
            .getTemplate()
            .left()
            .filter(id -> id.getNamespace().equals("classic_structures"))
            .isPresent();
  }
}
