package me.cortex.voxy.client.core.backend.blaze3d;

//? if MC_26_3
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
//? if MC_26_4
import com.mojang.blaze3d.pipeline.RenderPipeline;
//? else
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//? endif
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
//? else
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
//? endif
import com.mojang.blaze3d.systems.RenderSystem;
//? if MC_26_3
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//? else
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
//? endif
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
//? if MC_26_3
//? if MC_26_4
import com.mojang.blaze3d.vertex.VertexFormat;
//? else
import com.mojang.renderpearl.api.vertex.VertexFormat;
//? endif
//? else
import com.mojang.blaze3d.vertex.VertexFormat;
//? endif
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import me.cortex.voxy.common.Logger;
import me.cortex.voxy.common.world.WorldSection;
import me.cortex.voxy.common.world.WorldEngine;
import me.cortex.voxy.common.world.other.Mapper;
import me.cortex.voxy.client.config.VoxyConfig;
import me.cortex.voxy.client.core.model.ModelBakerySubsystem;
import me.cortex.voxy.client.core.model.bakery.IAtlasTextureReader;
import me.cortex.voxy.client.core.rendering.building.BuiltSection;
import me.cortex.voxy.client.core.rendering.building.RenderGenerationService;
import me.cortex.voxy.client.core.util.IrisUtil;
import me.cortex.voxy.commonImpl.VoxyCommon;
import me.cortex.voxy.commonImpl.WorldIdentifier;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
//? if MC_26_4
import net.minecraft.client.renderer.RenderPassLayouts;
//? endif
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.PriorityQueue;
import java.util.Set;
import java.nio.ByteOrder;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Vulkan-safe Voxy render path implemented through Blaze3D. It keeps per-section
 * GPU meshes so the configured Voxy render distance can be populated incrementally
 * without a long render-thread stall.
 */
public final class VoxyBlaze3DProbeRenderer {
    private static final VertexFormat LOD_CORNER_FORMAT = VertexFormat.builder(0)
            .addAttribute("Corner", GpuFormat.RG32_FLOAT).build();
    private static final VertexFormat LOD_INSTANCE_FORMAT = VertexFormat.builder(1)
            .addAttribute("QuadData", GpuFormat.RG32_UINT).build();
    private static final BindGroupLayout LOD_TABLE_LAYOUT = BindGroupLayout.builder()
            .withUniform("VoxySection", UniformType.UNIFORM_BUFFER)
            .withUniform("VoxyLighting", UniformType.UNIFORM_BUFFER)
            .withUniform("VoxyModelFaces", UniformType.TEXEL_BUFFER, GpuFormat.RGBA32_UINT)
            .withUniform("VoxyModelInfo", UniformType.TEXEL_BUFFER, GpuFormat.RGBA32_UINT)
            .withUniform("VoxyColours", UniformType.TEXEL_BUFFER, GpuFormat.R32_UINT)
            .withUniform("VoxyCoverage", UniformType.UNIFORM_BUFFER)
            .withUniform("VoxyOcclusionOrigins", UniformType.TEXEL_BUFFER, GpuFormat.RGBA32_FLOAT)
//? if MC_26_3
            .withUniform("VoxyVisibility", UniformType.COMBINED_IMAGE_SAMPLER)
            .withUniform("VoxySodiumMask", UniformType.COMBINED_IMAGE_SAMPLER).build();
//? else
            .withSampler("VoxyVisibility")
            .withSampler("VoxySodiumMask").build();
//? endif
    private static Blaze3dSodiumCoverage sodiumColumns = Blaze3dSodiumCoverage.empty();
    private static final Blaze3dSodiumMask sodiumMask = new Blaze3dSodiumMask();
    private static final Blaze3dSodiumVisibility sodiumVisibility = new Blaze3dSodiumVisibility();
    private static int lastSodiumCulledMeshes;
    private static final Blaze3dOcclusion gpuOcclusion = new Blaze3dOcclusion();
    private static boolean lodOcclusionEnabled;
    private static final Blaze3dGpuProfiler gpuProfiler = new Blaze3dGpuProfiler();
    private static int lastOccluderMeshes;
    private static GpuBufferSlice lodLightingUniform;
    private static final int MARKER_VERTEX_COUNT = 36;
    private static final int MARKER_BUFFER_SIZE = MARKER_VERTEX_COUNT * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize();
    private static final int LOG_INTERVAL_FRAMES = 600;
    private static final int SECTION_EDGE = 32;
    private static final int LOD_INITIAL_REFRESH_INTERVAL_FRAMES = 1;
    private static final int LOD_STEADY_REFRESH_INTERVAL_FRAMES = 1;
    private static final int LOD_VALIDATIONS_PER_FRAME = 32;
    private static final int LOD_IDLE_VALIDATIONS_PER_FRAME = 8;
    private static final long LOD_VALIDATION_BUDGET_NANOS = 1_000_000L;
    private static final long LOD_MEMORY_RETRY_FRAMES = 60L;
    private static final double ZOOM_RETAIN_DISTANCE = 512.0;
    private static final int MAX_ASYNC_MESHES = 32;
    private static final long LOD_UPLOAD_BUDGET_NANOS = 2_000_000L;
    private static final long LOD_UPLOAD_BUDGET_BYTES = 8L * 1024L * 1024L;
    private static final int LOD_SELECTION_NODES_PER_FRAME = 512;
    private static final int LOD_SELECTION_PUBLISH_INTERVAL_FRAMES = 8;
    private static final int LOD_HIERARCHY_RECHECKS_PER_FRAME = 128;
    private static final long LOD_SELECTION_BUDGET_NANOS = 4_000_000L;
    private static final double LOD_SELECTION_MOVEMENT_BLOCKS = 8.0;
    private static final float LOD_SELECTION_MATRIX_EPSILON = 0.001f;
    // Voxy's native shader deliberately ignores the far plane so configured LoD distance, not
    // Minecraft's projection distance, decides how far the hierarchy may render.
    private static final int VOXY_FRUSTUM_PLANE_MASK = FrustumIntersection.PLANE_MASK_NX
            | FrustumIntersection.PLANE_MASK_PX
            | FrustumIntersection.PLANE_MASK_NY
            | FrustumIntersection.PLANE_MASK_PY
            | FrustumIntersection.PLANE_MASK_NZ;
    private static final int MAX_LOD_QUAD_COUNT_PER_SECTION = 65536;
    private static final int LOD_VERTICES_PER_QUAD = 4;
    private static final int LOD_INDICES_PER_QUAD = 6;
    private static final int LOD_INDEX_BUFFER_SIZE = LOD_INDICES_PER_QUAD * Integer.BYTES;
    private static final float LOD_FAR_CLIP_BLOCKS = 16.0f * 3000.0f;
    private static final int PROJECTION_UNIFORM_BYTES = 16 * Float.BYTES;
    private static final int COMPOSITE_VERTEX_COUNT = 4;
    private static final int COMPOSITE_VERTEX_BUFFER_SIZE = COMPOSITE_VERTEX_COUNT * DefaultVertexFormat.POSITION.getVertexSize();
    private static final String LOD_GEOMETRY_BUDGET_PROPERTY = "voxy.blaze3d.geometryBudgetMiB";
    private static final String LOD_STAGING_BUDGET_PROPERTY = "voxy.blaze3d.stagingBudgetMiB";
    private static final float LOD_BUDGET_SUBDIVISION_BACKOFF = 1.41421356f;
    private static final float MAX_LOD_BUDGET_SUBDIVISION_SCALE = 64.0f;
    private static final int MATERIAL_LOG_LIMIT = 12;
    private static final long PERFORMANCE_LOG_INTERVAL_NANOS = 1_000_000_000L;
    private static final long PERFORMANCE_SLOW_FRAME_NANOS = 50_000_000L;
    private static final float LOD_MARKER_SIZE = 12.0f;
    private static final float[] NO_CORNER_OCCLUSION = {1.0f, 1.0f, 1.0f, 1.0f};
    private static final Identifier DIRT_SPRITE = Identifier.fromNamespaceAndPath("minecraft", "block/dirt");
    private static final float[][] UNIT_CUBE_FACE_POSITIONS = {
            {0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1},
            {0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 0},
            {0, 0, 0, 0, 0, 1, 0, 1, 1, 0, 1, 0},
            {1, 0, 1, 1, 0, 0, 1, 1, 0, 1, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 0},
            {0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1, 1}
    };
    private static final RenderPipeline MARKER_PIPELINE = createTexturedMarkerPipeline();
    // Minecraft 26.2 uses reverse-Z depth: larger values are closer to the camera.
    private static final Blaze3dDiscardPipelines LOD_PIPELINE = createTexturedTerrainPipeline(
            "blaze3d_lod_probe_terrain", CompareOp.GREATER_THAN, true, false);
    private static final Blaze3dDiscardPipelines LOD_WATER_PIPELINE = createTexturedTerrainPipeline(
            "blaze3d_lod_probe_water", CompareOp.GREATER_THAN, true, false);
    private static final Blaze3dDiscardPipelines LOD_OVERLAY_PIPELINE = createTexturedTerrainPipeline(
            "blaze3d_lod_probe_terrain_overlay", CompareOp.ALWAYS_PASS, false, false);
    private static final Blaze3dDiscardPipelines LOD_WATER_OVERLAY_PIPELINE = createTexturedTerrainPipeline(
            "blaze3d_lod_probe_water_overlay", CompareOp.ALWAYS_PASS, false, true);
    private static final Blaze3dDiscardPipelines LOD_COMPOSITE_PIPELINE = createCompositePipeline(
            "blaze3d_lod_composite", true, false);
    private static final Blaze3dDiscardPipelines LOD_TRANSLUCENT_COMPOSITE_PIPELINE = createCompositePipeline(
            "blaze3d_lod_translucent_composite", false, true);
    private static final Blaze3dDiscardPipelines LOD_DEPTH_SEED_PIPELINE = Blaze3dAuxiliaryPipelines.SODIUM_DEPTH_VARIANTS;

    private static RenderPipeline createTexturedMarkerPipeline() {
        return RenderPipeline.builder()
                .withLocation(Identifier.fromNamespaceAndPath("voxy", "blaze3d_lod_probe_marker"))
//? if MC_26_3
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
//? else
                .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
//? endif
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexShader("core/position_tex_color")
                .withFragmentShader("core/position_tex_color")
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
//? if MC_26_3
                .withColorTargetState(ColorTargetState.DEFAULT)
//? endif
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN, false))
                .withCull(true)
                .build();
    }

    private static Blaze3dDiscardPipelines createTexturedTerrainPipeline(String name, CompareOp depthTest, boolean writeDepth, boolean translucent) {
        RenderPipeline.Builder builder = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("voxy", name))
//? if MC_26_3
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
//? else
            .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
//? endif
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
            .withBindGroupLayout(LOD_TABLE_LAYOUT)
            .withVertexShader(Identifier.fromNamespaceAndPath("voxy", "core/blaze3d_lod_terrain"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("voxy", "core/blaze3d_lod_terrain"))
            .withVertexBinding(0, LOD_CORNER_FORMAT)
            .withVertexBinding(1, LOD_INSTANCE_FORMAT)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
//? if MC_26_3
            .withColorTargetState(ColorTargetState.DEFAULT)
//? endif
            .withDepthStencilState(new DepthStencilState(depthTest, writeDepth))
            .withCull(false);
        if (translucent) {
            builder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
        }
        return Blaze3dDiscardPipelines.build(builder);
    }

    private static Blaze3dDiscardPipelines createCompositePipeline(String name, boolean writeDepth, boolean translucent) {
        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withLocation(Identifier.fromNamespaceAndPath("voxy", name))
//? if MC_26_3
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
//? else
                .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
//? endif
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1_SAMPLER2)
                .withVertexShader(Identifier.fromNamespaceAndPath("voxy", "core/blaze3d_lod_composite"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("voxy", "core/blaze3d_lod_composite"))
                .withVertexBinding(0, DefaultVertexFormat.POSITION)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
//? if MC_26_3
                .withColorTargetState(ColorTargetState.DEFAULT)
//? endif
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN, writeDepth))
                .withCull(false);
        if (translucent) {
            builder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
        }
        return Blaze3dDiscardPipelines.build(builder);
    }

    private static GpuBuffer markerVertexBuffer;
    private static GpuBuffer lodIndexBuffer;
    private static GpuBuffer lodCornerBuffer;
    private static GpuBuffer lodProjectionBuffer;
    private static GpuBuffer compositeVertexBuffer;
    private static GpuTexture lodColorTexture;
    private static GpuTextureView lodColorTextureView;
    private static GpuTexture lodDepthTexture;
    private static GpuTextureView lodDepthTextureView;
    private static GpuTexture lodOpaqueDepthTexture;
    private static GpuTextureView lodOpaqueDepthTextureView;
    private static GpuTexture sodiumCoverageDepthTexture;
    private static GpuTextureView sodiumCoverageDepthTextureView;
    private static final Map<Long, LodSectionMesh> lodMeshes = new HashMap<>();
    private static final Map<Long, Long> lodMeshFingerprints = new HashMap<>();
    private static final Map<Long, Long> lodMeshLastUsedFrames = new HashMap<>();
    private static final Set<Long> zoomRetainedKeys = new HashSet<>();
    // Render-thread owned. Each native vertex allocation belongs to exactly one of this cache
    // or preparedLodMeshes; GPU eviction deliberately does not invalidate this CPU copy.
    private static final Map<Long, CachedLodMesh> cachedLodMeshes = new LinkedHashMap<>(256, 0.75f, true);
    private static long cachedLodMeshBytes;
    private static long lodMeshCacheBudgetBytes;
    private static long lodMeshCacheHits;
    private static boolean zoomRetentionActive;
    private static List<LodSectionCoordinate> preZoomSelection = List.of();
    private static double preZoomCameraX, preZoomCameraY, preZoomCameraZ;
    private static float preZoomSubdivision;
    private static int preZoomMinimumLevel;
    private static final Map<Long, BudgetDeferredMesh> budgetDeferredMeshes = new HashMap<>();
    private static final ConcurrentHashMap<Long, PendingLodMesh> pendingMeshFingerprints = new ConcurrentHashMap<>();
    private static final ConcurrentLinkedDeque<PreparedLodMesh> preparedLodMeshes = new ConcurrentLinkedDeque<>();
    private static final AtomicLong preparedLodMeshBytes = new AtomicLong();
    private static volatile Set<Long> watchedLodKeys = Set.of();
    private static final Set<Long> dirtyLodKeys = ConcurrentHashMap.newKeySet();
    private static WorldEngine.ISectionChangeCallback lodChangeListener;
    private static WorldEngine mesherWorld;
    private static WorldEngine pendingMesherWorld;
    private static volatile Blaze3dModelStore blazeModelStore;
    private static ModelBakerySubsystem modelBakery;
    private static RenderGenerationService renderGenerationService;
    private static boolean atlasReadbackPending;
    private static volatile long mesherGeneration;
    private static final Map<Integer, BlockRenderDefinition> blockRenderDefinitions = new HashMap<>();
    private static final Map<Integer, Biome> voxyBiomes = new HashMap<>();
    private static final Map<TintKey, Integer> tintColors = new HashMap<>();
    // Sodium collects these on the render thread before its translucent pass.  The OpenGL path
    // rasterizes the same sections into a depth mask; Blaze3D currently consumes them while meshing.
    private static final Set<Long> visibleVanillaSections = new HashSet<>();
    private static long visibleVanillaMaskRevision;
    private static boolean failed;
    private static boolean initialized;
    private static long frameCount;
    private static long lastLodRefreshFrame = Long.MIN_VALUE;
    private static boolean loggedMissingLodSection;
    private static LodRenderGrid lodRenderGrid;
    private static List<LodSectionCoordinate> selectedLodSections = List.of();
    private static Set<Long> selectedLodSectionKeys = Set.of();
    private static List<LodSectionCoordinate> transitionBuildSections = List.of();
    private static final Map<Long, Integer> transitionPendingChildren = new HashMap<>();
    private static final Set<Long> transitionParentKeys = new HashSet<>();
    private static final Set<Long> bypassedIntermediateKeys = new HashSet<>();
    private static final Set<Long> transitionCoverageReadyKeys = new HashSet<>();
    private static final Set<Long> unavailableLodSections = new HashSet<>();
    private static double buildPriorityCameraX, buildPriorityCameraZ;
    private static double buildRingWidth = 256.0;
    private static final Blaze3dLodStreaming.CoarseningCoverage coarseningCoverage =
            new Blaze3dLodStreaming.CoarseningCoverage();
    private static final List<LodSectionMesh> visibleLodMeshes = new ArrayList<>();
    private static final List<LodSectionMesh> visibleWaterMeshes = new ArrayList<>();
    private static final ArrayDeque<Long> transitionRevealQueue = new ArrayDeque<>();
    private static final Set<Long> transitionRevealKeys = new HashSet<>();
    private static long lastTransitionRevealFrame = Long.MIN_VALUE;
    private static long lastFrameUploadBytes;
    private static int lastFrameUploadCount;
    private static long lastFrameUploadNanos;
    private static long lastFrameBufferCreateNanos;
    private static final FrustumIntersection currentDrawFrustum = new FrustumIntersection();
    private static boolean currentDrawFrustumValid;
    private static double currentDrawCameraX;
    private static double currentDrawCameraY;
    private static double currentDrawCameraZ;
    private static int nextLodSectionRefresh;
    private static int nextLodSectionValidation;
    private static int nextLodHierarchyRecheck;
    private static LodSelectionTask pendingLodSelection;
    private static boolean lodSelectionTransitionPending;
    private static long lastLodSelectionFrame = Long.MIN_VALUE;
    private static double lastLodSelectionX = Double.NaN;
    private static double lastLodSelectionY = Double.NaN;
    private static double lastLodSelectionZ = Double.NaN;
    private static float lastSubdivisionSize = Float.NaN;
    private static int lodBudgetRootLimit = Integer.MAX_VALUE;
    private static float lodBudgetSubdivisionScale = 1.0f;
    private static boolean lodBudgetBackoffPending;
    private static int lastLodSelectionMinimumLevel = Integer.MIN_VALUE;
    private static int lastVanillaRenderDistance = -1;
    private static int lastLodSelectionViewportWidth = -1;
    private static int lastLodSelectionViewportHeight = -1;
    private static Matrix4f lastLodSelectionViewProjection;
    private static Matrix4f publishedLodViewProjection;
    private static double publishedLodCameraX, publishedLodCameraY, publishedLodCameraZ;
    private static VanillaRenderBoundary activeVanillaBoundary;
    private static volatile int sodiumRenderDistanceChunks = -1;
    private static volatile int vanillaTransitionChunks = 1;
    private static float sourceFogStart;
    private static float sourceFogEnd;
    private static float capturedVanillaFogStart = Float.NaN;
    private static float capturedVanillaFogEnd = Float.NaN;
    private static float lodFogStart;
    private static float lodFogEnd;
    private static boolean activeDenseFog;
    private static VanillaBoundaryKey lastVanillaBoundaryKey;
    private static int loggedMaterialDefinitions;
    private static boolean lodGridInvalidated = true;
    private static boolean renderLodAboveTerrain;
    private static volatile boolean testCubeVisible;
    private static volatile boolean performanceProfiling;
    private static long lastPerformanceLogNanos;
    private static long profiledSelectionNanos;
    private static long profiledMeshBuildNanos;
    // These counters are intentionally independent of the performance profiler. They make an
    // empty LoD frame diagnosable without changing the renderer's scheduling behaviour.
    private static long lodMeshBuildAttempts;
    private static long lodMeshUploads;
    private static long lodMeshUnchanged;
    private static long lodMeshMissingSections;
    private static long lodMeshEmpty;
    private static long lodGeometryBytes;
    private static long lodGeometryBudgetBytes = 512L * 1024L * 1024L;
    private static long lodDeviceGeometryLimit;
    private static long lodAllocationGeometryLimit = Long.MAX_VALUE;
    private static long lodUploadRetryFrame;
    private static long lodAllocationFailures;
    private static volatile long lodStagingBudgetBytes = readStagingBudgetBytes();
    private static long peakLodGeometryBytes;
    private static long lodGeometryBudgetRejections;
    private static long lodCacheEvictions;
    private static boolean lodGeometryBudgetExhausted;
    private static boolean loggedLodGeometryBudgetExhaustion;
    private static int lastOpaqueDrawCalls;
    private static int lastOpaqueVertices;
    private static int lastWaterDrawCalls;
    private static int lastWaterVertices;
    private static int lastSelectionFrustumCulledNodes;
    private static int lastSelectionScreenTestedNodes;
    private static long lodBranchHandoffs;
    private static long lodSelectionRuns;
    private static long lodTopologyChanges;
    private static long lodPriorityOnlyChanges;
    private static long lodHierarchyAvailabilityRefreshes;
    private static String lastSelectionReason = "none";
    // Screen-space selection may refine further, but it may never stop at a numerically greater
    // (coarser) level than this. L0 is finest and MAX_LOD_LAYER is coarsest.
    private static volatile int minimumLodLevel = WorldEngine.MAX_LOD_LAYER;
    private static volatile Blaze3dBenchmark benchmark;
    private static Blaze3dFingerprintCache fingerprintCache;
    private static Object benchmarkLevel;
    private static final boolean BENCHMARK_ENABLED = Boolean.parseBoolean(
            System.getProperty("voxy.blaze3d.benchmark", "true"));
    private static final String[] BENCHMARK_BANDS = {"0-128", "128-512", "512-1024", "1024-2048", "2048+"};
    private static final boolean[][] benchmarkFirstDraw = new boolean[5][5];

    /** Called even when no terrain renders, so startup waits and world exit remain observable. */
    public static void updateBenchmarkSession() {
        Minecraft client = Minecraft.getInstance();
        Object level = BENCHMARK_ENABLED && VoxyConfig.CONFIG.isBlaze3dRenderingEnabled() ? client.level : null;
        if (level != benchmarkLevel) {
            if (benchmark != null) benchmark.endSession(level == null ? "world-left-or-renderer-disabled" : "dimension-changed");
            benchmark = null;
            benchmarkLevel = level;
            for (boolean[] levels : benchmarkFirstDraw) java.util.Arrays.fill(levels, false);
            if (level != null) {
                try {
                    String directory = System.getProperty("voxy.blaze3d.benchmarkDir");
                    Path path = directory == null || directory.isBlank()
                            ? client.gameDirectory.toPath().resolve("logs/voxy-benchmarks") : Path.of(directory);
                    benchmark = new Blaze3dBenchmark(path,
                            "build=" + VoxyCommon.BUILD_ID + " buildNumber=" + VoxyCommon.BUILD_NUMBER
                                    + " dimension=" + client.level.dimension() + " java=" + System.getProperty("java.version")
                                    + " os=" + System.getProperty("os.name") + " arch=" + System.getProperty("os.arch")
                                    + " processors=" + Runtime.getRuntime().availableProcessors()
                                    + " workers=" + VoxyConfig.CONFIG.serviceThreads
                                    + " distanceBlocks=" + VoxyConfig.CONFIG.sectionRenderDistance * 512.0f
                                    + " subdivision=" + VoxyConfig.CONFIG.subDivisionSize + " minLod=" + minimumLodLevel
                                    + " uploadsPerFrame=" + getLodUploadsPerFrame()
                                    + " selectionBudgetNs=" + LOD_SELECTION_BUDGET_NANOS
                                    + " validationBudgetNs=" + LOD_VALIDATION_BUDGET_NANOS
                                    + " uploadBudgetNs=" + LOD_UPLOAD_BUDGET_NANOS + " uploadBudgetBytes=" + LOD_UPLOAD_BUDGET_BYTES
                                    + " maxPending=" + MAX_ASYNC_MESHES + " bytesPerQuad=" + Blaze3dSectionMesh.QUAD_STRIDE
                                    + " sectionHeaderBytes=" + Blaze3dQuadEncoder.SECTION_BYTES,
                            message -> Logger.warn(message));
                    benchmark.event("SESSION_START", "initialized=" + initialized + " frame=" + frameCount);
                    if (initialized) recordBenchmarkDevice();
                    Logger.info("Automatic Blaze3D benchmark: " + benchmark.path());
                } catch (RuntimeException exception) {
                    Logger.warn("Automatic Blaze3D benchmark could not start: " + exception);
                }
            }
        }
        if (benchmark != null && !benchmark.active()) benchmark = null;
        if (benchmark == null && renderGenerationService != null) renderGenerationService.setBuildObserver(null);
        if (benchmark != null && benchmark.snapshotDue()) {
            try {
                recordBenchmarkSnapshot(benchmark);
            } catch (RuntimeException exception) {
                benchmark.event("ERROR", "snapshot exception=" + exception);
                benchmark.endSession("snapshot-failed");
                benchmark = null;
                Logger.warn("Blaze3D benchmark snapshot failed: " + exception);
            }
        }
    }

    private static void benchmarkStage(Blaze3dBenchmark.Stage stage, long start) {
        Blaze3dBenchmark session = benchmark;
        if (session != null) session.stage(stage, profileElapsed(start));
    }

    private static void benchmarkCount(Blaze3dBenchmark.Counter counter) {
        Blaze3dBenchmark session = benchmark;
        if (session != null) session.count(counter);
    }

    private static void benchmarkEvent(String event, String detail) {
        Blaze3dBenchmark session = benchmark;
        if (session != null) session.event(event, detail);
    }

    private static void recordBenchmarkDevice() {
        var deviceInfo = RenderSystem.getDevice().getDeviceInfo();
        benchmarkEvent("DEVICE", "backend=" + deviceInfo.backendName() + " device=" + deviceInfo.name()
                + " vendor=" + deviceInfo.vendorName() + " drawIndirect=" + deviceInfo.features().drawIndirect()
                + " multiDrawIndirect=" + deviceInfo.features().multiDrawIndirect()
                + " persistentMapping=" + deviceInfo.features().persistentMapping()
                + " sampleMaskDiscard=" + Blaze3dDiscardPipelines.needsSampleMask());
    }

    private static void benchmarkFinished(long key, String outcome, long bytes) {
        Blaze3dBenchmark session = benchmark;
        if (session != null) session.finished(session.request(key), outcome, bytes);
    }

    private static WorldSection benchmarkAcquire(WorldEngine world, long key) {
        long started = profileNow();
        try {
            return world.acquireIfExists(key);
        } finally {
            benchmarkStage(Blaze3dBenchmark.Stage.WORLD_ACQUIRE, started);
            benchmarkCount(Blaze3dBenchmark.Counter.WORLD_ACQUIRES);
        }
    }

    private static int benchmarkBand(long key) {
        double distance = horizontalSectionDistance(new LodSectionCoordinate(key,
                WorldEngine.getX(key), WorldEngine.getY(key), WorldEngine.getZ(key)), currentDrawCameraX, currentDrawCameraZ);
        return distance < 128 ? 0 : distance < 512 ? 1 : distance < 1024 ? 2 : distance < 2048 ? 3 : 4;
    }

    private static void recordBenchmarkSnapshot(Blaze3dBenchmark session) {
        long started = System.nanoTime();
        session.event("STATE", "frame=" + frameCount + " initialized=" + initialized + " failed=" + failed
                + " atlasReadbackPending=" + atlasReadbackPending + " mesherReady=" + (renderGenerationService != null)
                + " " + (fingerprintCache == null ? "fingerprintCache=inactive" : fingerprintCache.summary())
                + " camera=" + currentDrawCameraX + "," + currentDrawCameraY + "," + currentDrawCameraZ
                + " cameraValid=" + currentDrawFrustumValid
                + " viewport=" + lastLodSelectionViewportWidth + "x" + lastLodSelectionViewportHeight
                + " subdivision=" + VoxyConfig.CONFIG.subDivisionSize + " minLod=" + minimumLodLevel
                + " workers=" + VoxyConfig.CONFIG.serviceThreads + " uploadsPerFrame=" + getLodUploadsPerFrame()
                + " distanceBlocks=" + VoxyConfig.CONFIG.sectionRenderDistance * 512.0f
                + " " + getLodDebugSummary()
                + " " + (blazeModelStore == null ? "textures=uninitialized" : blazeModelStore.benchmarkSummary()));
        int[][][] counts = new int[7][5][5];
        long[][] oldestPending = new long[5][5];
        Long2IntOpenHashMap sodiumDescendants = new Long2IntOpenHashMap();
        for (long sodium : visibleVanillaSections) {
            for (int level = 0; level <= WorldEngine.MAX_LOD_LAYER; level++) {
                long key = WorldEngine.getWorldSectionId(level, SectionPos.x(sodium) >> (level + 1),
                        SectionPos.y(sodium) >> (level + 1), SectionPos.z(sodium) >> (level + 1));
                sodiumDescendants.addTo(key, 1);
            }
        }
        for (long key : selectedLodSectionKeys) {
            int band = benchmarkBand(key), level = WorldEngine.getLevel(key);
            counts[0][band][level]++;
            if (lodMeshFingerprints.containsKey(key)) counts[1][band][level]++;
        }
        for (long key : lodMeshes.keySet()) {
            int band = benchmarkBand(key), level = WorldEngine.getLevel(key);
            counts[2][band][level]++;
            if (isActiveRenderMesh(key)) counts[3][band][level]++;
        }
        for (LodSectionMesh mesh : visibleLodMeshes) {
            long key = mesh.coordinate().key();
            int band = benchmarkBand(key), level = WorldEngine.getLevel(key);
            counts[4][band][level]++;
            if (sodiumDescendants.get(key) > 0) counts[5][band][level]++;
            if (!benchmarkFirstDraw[band][level]) {
                benchmarkFirstDraw[band][level] = true;
                session.event("FIRST_OBSERVED_DRAW_CANDIDATE", "band=" + BENCHMARK_BANDS[band] + " level=" + level + " frame=" + frameCount);
            }
        }
        long now = System.nanoTime();
        for (Blaze3dBenchmark.Request request : session.pending()) {
            int band = benchmarkBand(request.key), level = request.level;
            counts[6][band][level]++;
            oldestPending[band][level] = Math.max(oldestPending[band][level], now - request.started);
        }
        for (int band = 0; band < 5; band++) {
            StringBuilder row = new StringBuilder("band=").append(BENCHMARK_BANDS[band]).append(" order=L0,L1,L2,L3,L4");
            String[] labels = {"selected", "readyIncludingEmpty", "resident", "activeResident", "drawCandidates", "drawWithSodiumOverlap", "pending"};
            for (int metric = 0; metric < labels.length; metric++) row.append(' ').append(labels[metric]).append('=')
                    .append(java.util.Arrays.toString(counts[metric][band]));
            row.append(" oldestPendingNs=").append(java.util.Arrays.toString(oldestPending[band]));
            session.event("DISTANCE", row.toString());
        }
        int cameraSectionX = (int) Math.floor(currentDrawCameraX / 16.0);
        int cameraSectionY = (int) Math.floor(currentDrawCameraY / 16.0);
        int cameraSectionZ = (int) Math.floor(currentDrawCameraZ / 16.0);
        for (int level = 0; level <= WorldEngine.MAX_LOD_LAYER; level++) {
            long key = WorldEngine.getWorldSectionId(level, cameraSectionX >> (level + 1),
                    cameraSectionY >> (level + 1), cameraSectionZ >> (level + 1));
            LodSectionMesh mesh = lodMeshes.get(key);
            Blaze3dBenchmark.Request request = session.request(key);
            session.event("CAMERA_BRANCH", "level=" + level + " key=" + key
                    + " selected=" + selectedLodSectionKeys.contains(key) + " resident=" + (mesh != null)
                    + " ready=" + lodMeshFingerprints.containsKey(key) + " transitionParent=" + transitionParentKeys.contains(key)
                    + " pendingChildren=" + transitionPendingChildren.getOrDefault(key, 0)
                    + " hiddenByAncestor=" + isCoveredByCoarserMesh(new LodSectionCoordinate(key, WorldEngine.getX(key), WorldEngine.getY(key), WorldEngine.getZ(key)))
                    + " bypassed=" + bypassedIntermediateKeys.contains(key) + " unavailable=" + unavailableLodSections.contains(key)
                    + " budgetDeferred=" + budgetDeferredMeshes.containsKey(key)
                    + " sodiumVisibleDescendants=" + sodiumDescendants.get(key)
                    + " cameraSodiumSectionVisible=" + visibleVanillaSections.contains(SectionPos.asLong(cameraSectionX, cameraSectionY, cameraSectionZ))
                    + " pendingNs=" + (request == null ? 0 : now - request.started)
                    + " bytes=" + (mesh == null ? 0 : geometryBytes(mesh)));
        }
        long overhead = System.nanoTime() - started;
        session.stage(Blaze3dBenchmark.Stage.SNAPSHOT, overhead);
        session.event("SNAPSHOT_COST", "ns=" + overhead + " " + session.counterSummary());
    }

    private VoxyBlaze3DProbeRenderer() {
    }

    public static boolean toggleTestCube() {
        testCubeVisible = !testCubeVisible;
        Logger.info("Blaze3D test cube " + (testCubeVisible ? "enabled" : "disabled") + ".");
        return testCubeVisible;
    }

    public static boolean togglePerformanceProfiler() {
        performanceProfiling = !performanceProfiling;
        lastPerformanceLogNanos = 0;
        Logger.info("Blaze3D Voxy performance profiler " + (performanceProfiling ? "enabled" : "disabled") + ".");
        return performanceProfiling;
    }

    public static int setMinimumLodLevel(int requestedLevel) {
        int clampedLevel = Math.max(0, Math.min(WorldEngine.MAX_LOD_LAYER, requestedLevel));
        minimumLodLevel = clampedLevel;
        lodBudgetRootLimit = Integer.MAX_VALUE;
        lodBudgetSubdivisionScale = 1.0f;
        lodBudgetBackoffPending = false;
        budgetDeferredMeshes.clear();
        updateGeometryBudgetState();
        // Re-run the complete hierarchy even when the value is unchanged. Existing parents and
        // cached geometry remain drawable until the branch-safe transition publishes the result.
        pendingLodSelection = null;
        lastLodRefreshFrame = Long.MIN_VALUE;
        lastLodSelectionFrame = Long.MIN_VALUE;
        lastLodSelectionViewProjection = null;
        nextLodHierarchyRecheck = 0;
        Logger.info("Blaze3D minimum terrain detail changed to L" + clampedLevel
                + " (one voxel per " + voxelSize(clampedLevel) + " world blocks);"
                + " scheduling a full screen-space hierarchy refresh.");
        return clampedLevel;
    }

    public static int getLodUploadsPerFrame() {
        return Math.max(1, Math.min(32, VoxyConfig.CONFIG.blaze3dLodUploadsPerFrame));
    }

    public static int setLodUploadsPerFrame(int chunks) {
        VoxyConfig.CONFIG.blaze3dLodUploadsPerFrame = Math.max(1, Math.min(32, chunks));
        VoxyConfig.CONFIG.save();
        return getLodUploadsPerFrame();
    }

    public static String getLodDebugSummary() {
        String selectionState = pendingLodSelection == null
                ? "idle"
                : "pending=" + pendingLodSelection.pending().size() + ", processed=" + pendingLodSelection.processedNodes;
        return "LoD state: build=" + VoxyCommon.BUILD_ID
                + ", mode=" + lodModeDescription()
                + ", selected=" + selectedLodSections.size() + "[" + formatLevelHistogram(selectedLodSections) + "]"
                + ", ready=" + countReadySelectedSections() + "/" + selectedLodSections.size()
                + ", transitionScan=" + nextLodSectionRefresh + "/" + transitionBuildSections.size()
                + ", blockedParents=" + transitionPendingChildren.size()
                + ", branchHandoffs=" + lodBranchHandoffs
                + ", pendingHandoffs=" + transitionRevealQueue.size()
                + ", frameUploads=" + lastFrameUploadCount + "/" + formatBytes(lastFrameUploadBytes)
                + ", uploadLimit=" + getLodUploadsPerFrame()
                + ", uploadMillis=" + formatMillis(lastFrameUploadNanos)
                + ", bufferCreateMillis=" + formatMillis(lastFrameBufferCreateNanos)
                + ", quadBytes=" + Blaze3dSectionMesh.QUAD_STRIDE
                + ", sectionHeaderBytes=" + Blaze3dQuadEncoder.SECTION_BYTES
                + ", sodiumCulledMeshes=" + lastSodiumCulledMeshes
                + ", " + gpuOcclusion.summary() + " occluderMeshes=" + lastOccluderMeshes
                + ", bypassedIntermediate=" + bypassedIntermediateKeys.size()
                + ", coarseningFallbacks=" + coarseningCoverage.size()
                + ", innerRingBlocks=" + Math.round(buildRingWidth)
                + ", selectionRuns=" + lodSelectionRuns
                + ", topologyChanges=" + lodTopologyChanges
                + ", priorityOnly=" + lodPriorityOnlyChanges
                + ", hierarchyRefreshes=" + lodHierarchyAvailabilityRefreshes
                + ", lastReason=" + lastSelectionReason
                + ", residentMeshes=" + lodMeshes.size()
                + ", activeMeshes=" + countActiveResidentMeshes()
                + ", buildChecks=" + lodMeshBuildAttempts
                + ", serviceQueue=" + (renderGenerationService == null ? 0 : renderGenerationService.getTaskCount())
                + ", asyncPending=" + pendingMeshFingerprints.size()
                + ", uploadReady=" + preparedLodMeshes.size()
                + ", uploads=" + lodMeshUploads
                + ", unchanged=" + lodMeshUnchanged
                + ", missing=" + lodMeshMissingSections
                + ", empty=" + lodMeshEmpty
                + ", geometry=" + formatBytes(lodGeometryBytes) + "/" + formatBytes(lodGeometryBudgetBytes)
                + ", staging=" + formatBytes(preparedLodMeshBytes.get()) + "/" + formatBytes(lodStagingBudgetBytes)
                + ", geometryPeak=" + formatBytes(peakLodGeometryBytes)
                + ", budgetRejects=" + lodGeometryBudgetRejections
                + ", allocationFailures=" + lodAllocationFailures
                + ", uploadRetryFrames=" + Math.max(0L, lodUploadRetryFrame - frameCount)
                + ", dirtySections=" + dirtyLodKeys.size()
                + ", zoomRetained=" + zoomRetainedKeys.size()
                + ", ramCache=" + formatBytes(cachedLodMeshBytes) + "/" + formatBytes(lodMeshCacheBudgetBytes)
                + ", ramCacheHits=" + lodMeshCacheHits
                + ", rootLimit=" + (lodBudgetRootLimit == Integer.MAX_VALUE ? "auto" : lodBudgetRootLimit)
                + ", cacheEvictions=" + lodCacheEvictions
                + ", budgetDeferred=" + budgetDeferredMeshes.size()
                + ", budgetQualityScale=" + Math.round(lodBudgetSubdivisionScale * 100.0f) / 100.0f
                + ", opaqueDraw=" + lastOpaqueDrawCalls + "/" + lastOpaqueVertices
                + ", waterDraw=" + lastWaterDrawCalls + "/" + lastWaterVertices
                + ", frustumCulled=" + lastSelectionFrustumCulledNodes
                + ", screenTested=" + lastSelectionScreenTestedNodes
                + ", vanillaVisible=" + visibleVanillaSections.size()
                + ", sodiumDistance=" + sodiumRenderDistanceChunks
                + ", vanillaTransition=" + vanillaTransitionChunks + " chunks"
                + "[" + Math.max(0, sodiumRenderDistanceChunks - vanillaTransitionChunks) * 16
                + ".." + Math.max(1, sodiumRenderDistanceChunks) * 16 + " blocks]"
                + ", vanillaFog=" + Math.round(sourceFogStart) + ".." + Math.round(sourceFogEnd)
                + (VoxyConfig.CONFIG.getFogMode().hasFog
                ? ", voxyFog=" + Math.round(lodFogStart) + ".." + Math.round(lodFogEnd)
                : ", voxyFog=off")
                + (activeDenseFog ? ", environmentalFog=dense" : "")
                + ", depthComposition=offscreen-reproject"
                + ", vanillaMaskRevision=" + visibleVanillaMaskRevision
                + ", selection=" + selectionState
                + ", overlay=" + renderLodAboveTerrain + ".";
    }

    public static void beginVisibleVanillaSectionCollection() {
        beginVisibleVanillaSectionCollection(false);
    }

    public static void beginVisibleVanillaSectionCollection(boolean outOfGraph) {
        sodiumVisibility.begin(outOfGraph);
    }

    public static void recordVisibleVanillaSection(int sectionX, int sectionY, int sectionZ) {
        sodiumVisibility.record(SectionPos.asLong(sectionX, sectionY, sectionZ));
    }

    public static void forgetVisibleVanillaChunk(int chunkX, int chunkZ) {
        sodiumVisibility.forget(section -> SectionPos.x(section) == chunkX && SectionPos.z(section) == chunkZ);
    }

    /**
     * Renders opaque LoD terrain before Sodium starts its translucent terrain pass. This puts
     * the distant seabed in the depth buffer before Vanilla blends its water over the scene.
     */
    public static void renderOpaque(ChunkRenderMatrices matrices, GpuTextureView colorTarget, GpuTextureView depthTarget,
                                    CameraTransform camera, FogParameters fogParameters) {
        updateBenchmarkSession();
        if (failed || IrisUtil.irisShadowActive()) {
            return;
        }

        try {
            if (benchmark != null) benchmark.beginFrame(frameCount + 1, camera.x, camera.y, camera.z);
            long frameStart = profileNow();
            profiledSelectionNanos = 0;
            profiledMeshBuildNanos = 0;
            RenderSystem.assertOnRenderThread();
            initialize();
            updateCurrentDrawFrustum(matrices, camera);
            long maskStart = profileNow();
            commitVisibleVanillaSectionMask();
            long maskNanos = profileElapsed(maskStart);
            benchmarkStage(Blaze3dBenchmark.Stage.MASK, maskStart);

            long targetsStart = profileNow();
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            ensureOffscreenTargets(colorTarget);
            ensureSodiumCoverageDepth(depthTarget);
            // Snapshot Sodium solid/cutout coverage before Voxy writes to the shared depth target.
            // Reuse this snapshot for water; Voxy's own opaque terrain is not Sodium coverage.
            encoder.copyTextureToTexture(depthTarget.texture(), sodiumCoverageDepthTexture,
                    0, 0, 0, 0, 0, depthTarget.getWidth(0), depthTarget.getHeight(0));
            encoder.clearColorAndDepthTextures(lodColorTexture, new Vector4f(0.0f), lodDepthTexture, 0.0);
            uploadLodProjection(encoder, matrices.projection());
            sodiumMask.update(encoder, sodiumColumns, vanillaTransitionChunks * 16.0f);
            gpuProfiler.beginFrame(frameCount + 1, benchmark != null, detail -> benchmarkEvent("GPU", detail));
            gpuProfiler.begin(encoder, Blaze3dGpuProfiler.Stage.SODIUM_DEPTH);
            seedSodiumDepth(encoder, matrices);
            gpuProfiler.end(encoder, Blaze3dGpuProfiler.Stage.SODIUM_DEPTH);
            if (testCubeVisible) {
                uploadMarker(encoder, camera);
            }
            benchmarkStage(Blaze3dBenchmark.Stage.TARGETS, targetsStart);
            long refreshStart = profileNow();
            refreshLodMeshes(encoder, matrices, camera, colorTarget.getWidth(0), colorTarget.getHeight(0));
            long refreshNanos = profileElapsed(refreshStart);
            benchmarkStage(Blaze3dBenchmark.Stage.REFRESH, refreshStart);
            long drawStart = profileNow();
            long cullStart = profileNow();
            updateVisibleLodMeshes();
            Matrix4f occlusionView = createLodProjection(matrices.projection()).mul(new Matrix4f(matrices.modelView())
                    .translate((float) -camera.x, (float) -camera.y, (float) -camera.z));
            boolean useOcclusion = !renderLodAboveTerrain && visibleLodMeshes.size() > 512;
            gpuOcclusion.prepare(colorTarget.getWidth(0), colorTarget.getHeight(0), useOcclusion);
            lodOcclusionEnabled = false;
            lastOpaqueDrawCalls = 0;
            lastOpaqueVertices = 0;
            lastOccluderMeshes = 0;
            if (useOcclusion) {
                int opaqueOccluders = 0;
                while (lastOccluderMeshes < visibleLodMeshes.size() && opaqueOccluders < 256) {
                    if (visibleLodMeshes.get(lastOccluderMeshes++).opaqueQuadCount() != 0) opaqueOccluders++;
                }
            }
            if (useOcclusion) {
                for (LodSectionMesh mesh : visibleLodMeshes) {
                    float scale = 1 << WorldEngine.getLevel(mesh.coordinate().key());
                    float size = SECTION_EDGE * scale;
                    gpuOcclusion.candidate(mesh.coordinate().x() * size, mesh.coordinate().y() * size,
                            mesh.coordinate().z() * size, scale, mesh.aabb(), mesh.opaqueQuadCount(), mesh.waterQuadCount());
                }
            }
            uploadLodLighting(encoder);
            benchmarkStage(Blaze3dBenchmark.Stage.CULL, cullStart);
            if (useOcclusion) {
                gpuProfiler.begin(encoder, Blaze3dGpuProfiler.Stage.OCCLUDERS);
                try (RenderPass pass = encoder.createRenderPass(() -> "Voxy near terrain occluders",
//? if MC_26_4
                        RenderPassLayouts.COLOR_DEPTH,
//? endif
                    lodColorTextureView, Optional.empty(), lodDepthTextureView, OptionalDouble.empty())) {
                    preparePass(pass, matrices, camera, fogParameters, true);
                    drawOpaqueLods(pass, 0, lastOccluderMeshes);
                }
                gpuProfiler.end(encoder, Blaze3dGpuProfiler.Stage.OCCLUDERS);
                gpuProfiler.begin(encoder, Blaze3dGpuProfiler.Stage.HIZ);
                gpuOcclusion.capture(encoder, lodDepthTextureView, compositeVertexBuffer, occlusionView);
                gpuProfiler.end(encoder, Blaze3dGpuProfiler.Stage.HIZ);
                lodOcclusionEnabled = true;
                uploadLodLighting(encoder);
            }
            gpuProfiler.begin(encoder, Blaze3dGpuProfiler.Stage.OPAQUE);
            try (RenderPass pass = encoder.createRenderPass(
                    () -> "Voxy Blaze3D offscreen opaque",
//? if MC_26_4
                    RenderPassLayouts.COLOR_DEPTH,
//? endif
                    lodColorTextureView,
                    Optional.empty(),
                    lodDepthTextureView,
                    OptionalDouble.empty())) {
                preparePass(pass, matrices, camera, null, false);
                if (testCubeVisible && markerVertexBuffer != null) {
                    TextureAtlas blockAtlas = getBlockAtlas();
//? if MC_26_3
//? if MC_26_4
                    pass.setPipeline(RenderSystem.getCompiledPipeline(MARKER_PIPELINE, pass.activeSubpass()));
//? else
                    pass.setPipeline(RenderSystem.getCompiledPipeline(MARKER_PIPELINE));
//? endif
//? if MC_26_4
                    var texture = blockAtlas.getTexture();
                    pass.setUniform("Sampler0", texture.textureView(), texture.sampler());
//? else
                    pass.setUniform("Sampler0", blockAtlas.getTextureView(), blockAtlas.getSampler());
//? endif
//? else
                    pass.setPipeline(MARKER_PIPELINE);
                    pass.bindTexture("Sampler0", blockAtlas.getTextureView(), blockAtlas.getSampler());
//? endif
                    pass.setVertexBuffer(0, markerVertexBuffer.slice());
                    pass.draw(MARKER_VERTEX_COUNT, 1, 0, 0);
                }
                preparePass(pass, matrices, camera, fogParameters, true);
                if (!renderLodAboveTerrain) {
                    drawOpaqueLods(pass, lastOccluderMeshes, visibleLodMeshes.size());
                }
            }
            gpuProfiler.end(encoder, Blaze3dGpuProfiler.Stage.OPAQUE);
            encoder.copyTextureToTexture(
                    lodDepthTexture, lodOpaqueDepthTexture,
                    0, 0, 0, 0, 0,
                    lodDepthTexture.getWidth(0), lodDepthTexture.getHeight(0));
            gpuProfiler.begin(encoder, Blaze3dGpuProfiler.Stage.OPAQUE_COMPOSITE);
            compositeOffscreen(encoder, matrices, colorTarget, depthTarget, false);
            gpuProfiler.end(encoder, Blaze3dGpuProfiler.Stage.OPAQUE_COMPOSITE);
            long drawNanos = profileElapsed(drawStart);
            benchmarkStage(Blaze3dBenchmark.Stage.DRAW, drawStart);
            benchmarkStage(Blaze3dBenchmark.Stage.OPAQUE, frameStart);
            if (benchmark != null) benchmark.geometry(lastFrameUploadCount, lastFrameUploadBytes, lastOpaqueDrawCalls);

            frameCount++;
            logPerformanceSample("opaque", profileElapsed(frameStart), maskNanos, refreshNanos, drawNanos, 0L);
            if (frameCount == 1 || frameCount % LOG_INTERVAL_FRAMES == 0) {
                Logger.info("Blaze3D probe frame " + frameCount
                        + " opaque pass submitted before Vanilla translucent terrain; color=" + colorTarget.getWidth(0) + "x" + colorTarget.getHeight(0)
                        + ", depth=" + depthTarget.getWidth(0) + "x" + depthTarget.getHeight(0)
                        + ", " + getLodDebugSummary());
            }
        } catch (RuntimeException exception) {
            failed = true;
            benchmarkEvent("ERROR", "opaque frame=" + (frameCount + 1) + " exception=" + exception);
            Logger.error("Blaze3D probe opaque pass failed on frame " + (frameCount + 1)
                    + "; disabling the Blaze3D LoD renderer for this session.", exception);
        }
    }

    /**
     * Renders LoD water after Sodium has drawn Vanilla water. It has no depth write, preserving
     * foreground water while its alpha blends over the opaque LoD terrain submitted earlier.
     */
    public static void renderWater(ChunkRenderMatrices matrices, GpuTextureView colorTarget, GpuTextureView depthTarget,
                                   CameraTransform camera, FogParameters fogParameters) {
        if (failed || IrisUtil.irisShadowActive() || !initialized || lodMeshes.isEmpty()) {
            return;
        }

        try {
            long waterStart = profileNow();
            RenderSystem.assertOnRenderThread();
            updateCurrentDrawFrustum(matrices, camera);
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            ensureOffscreenTargets(colorTarget);
            uploadLodLighting(encoder);
            gpuProfiler.begin(encoder, Blaze3dGpuProfiler.Stage.WATER);
            encoder.clearColorTexture(lodColorTexture, new Vector4f(0.0f));
            encoder.copyTextureToTexture(lodOpaqueDepthTexture, lodDepthTexture,
                    0, 0, 0, 0, 0, lodDepthTexture.getWidth(0), lodDepthTexture.getHeight(0));
            try (RenderPass pass = encoder.createRenderPass(
                    () -> "Voxy Blaze3D offscreen translucent",
//? if MC_26_4
                    RenderPassLayouts.COLOR_DEPTH,
//? endif
                    lodColorTextureView,
                    Optional.empty(),
                    lodDepthTextureView,
                    OptionalDouble.empty())) {
                preparePass(pass, matrices, camera, fogParameters, true);
                if (renderLodAboveTerrain) {
                    lastOpaqueDrawCalls = 0;
                    lastOpaqueVertices = 0;
                    drawOpaqueLods(pass, 0, visibleLodMeshes.size());
                }
                drawWaterLods(pass, camera);
            }
            gpuProfiler.end(encoder, Blaze3dGpuProfiler.Stage.WATER);
            gpuProfiler.begin(encoder, Blaze3dGpuProfiler.Stage.WATER_COMPOSITE);
            compositeOffscreen(encoder, matrices, colorTarget, depthTarget, true);
            gpuProfiler.end(encoder, Blaze3dGpuProfiler.Stage.WATER_COMPOSITE);
            benchmarkStage(Blaze3dBenchmark.Stage.WATER, waterStart);
            if (benchmark != null) benchmark.waterDraws(lastWaterDrawCalls);
            logPerformanceSample("water", profileElapsed(waterStart), 0L, 0L, 0L, profileElapsed(waterStart));
        } catch (RuntimeException exception) {
            failed = true;
            benchmarkEvent("ERROR", "water frame=" + frameCount + " exception=" + exception);
            Logger.error("Blaze3D probe water pass failed on frame " + frameCount
                    + "; disabling the Blaze3D LoD renderer for this session.", exception);
        }
    }

    private static void preparePass(RenderPass pass, ChunkRenderMatrices matrices, CameraTransform camera,
                                    FogParameters fogParameters, boolean applyLodParameters) {
        RenderSystem.bindDefaultUniforms(pass);
        pass.setUniform("Projection", lodProjectionBuffer.slice());
        Matrix4f cameraRelativeModelView = new Matrix4f(matrices.modelView())
                .translate((float) -camera.x, (float) -camera.y, (float) -camera.z);
        if (applyLodParameters) {
            updateFogRange(fogParameters);
            float fogStart = VoxyConfig.CONFIG.getFogMode().hasFog ? lodFogStart : 0.0f;
            float fogEnd = VoxyConfig.CONFIG.getFogMode().hasFog ? lodFogEnd : 0.0f;
            pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(
                    cameraRelativeModelView, new Vector4f(1.0f), new Vector3f(0.0f, fogStart, fogEnd),
                    new Matrix4f()));
        } else {
            pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(cameraRelativeModelView));
        }
    }

    private static void compositeOffscreen(CommandEncoder encoder, ChunkRenderMatrices matrices,
                                           GpuTextureView colorTarget, GpuTextureView depthTarget,
                                           boolean translucent) {
        Matrix4f inverseLodProjection = createLodProjection(matrices.projection()).invert();
        Matrix4f viewRotation = new Matrix4f(matrices.modelView());
        boolean zeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
        float transitionEnd = getSodiumRenderDistanceBlocks();
        float transitionStart = Math.max(0.0f, transitionEnd - vanillaTransitionChunks * 16.0f);
        try (RenderPass pass = encoder.createRenderPass(
                () -> translucent ? "Voxy Blaze3D translucent composite" : "Voxy Blaze3D opaque composite",
//? if MC_26_4
                RenderPassLayouts.COLOR_DEPTH,
//? endif
                colorTarget,
                Optional.empty(),
                depthTarget,
                OptionalDouble.empty())) {
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(
                    inverseLodProjection,
                    new Vector4f(viewRotation.m10(), viewRotation.m11(), viewRotation.m12(), 1.0f),
                    new Vector3f(zeroToOne ? 1.0f : 0.0f, transitionStart, transitionEnd),
                    new Matrix4f(matrices.projection())));
//? if MC_26_3
//? if MC_26_4
            pass.setPipeline(RenderSystem.getCompiledPipeline((translucent ? LOD_TRANSLUCENT_COMPOSITE_PIPELINE : LOD_COMPOSITE_PIPELINE).get(), pass.activeSubpass()));
//? else
            pass.setPipeline(RenderSystem.getCompiledPipeline((translucent ? LOD_TRANSLUCENT_COMPOSITE_PIPELINE : LOD_COMPOSITE_PIPELINE).get()));
//? endif
            pass.setUniform("Sampler0", lodColorTextureView,
//? else
            pass.setPipeline((translucent ? LOD_TRANSLUCENT_COMPOSITE_PIPELINE : LOD_COMPOSITE_PIPELINE).get());
            pass.bindTexture("Sampler0", lodColorTextureView,
//? endif
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
//? if MC_26_3
            pass.setUniform("Sampler1", lodDepthTextureView,
//? else
            pass.bindTexture("Sampler1", lodDepthTextureView,
//? endif
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
//? if MC_26_3
            pass.setUniform("Sampler2", sodiumCoverageDepthTextureView,
//? else
            pass.bindTexture("Sampler2", sodiumCoverageDepthTextureView,
//? endif
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.setVertexBuffer(0, compositeVertexBuffer.slice());
            pass.draw(COMPOSITE_VERTEX_COUNT, 1, 0, 0);
        }
    }

    private static void seedSodiumDepth(CommandEncoder encoder, ChunkRenderMatrices matrices) {
        if (renderLodAboveTerrain) return;
//? if MC_26_4
        try (RenderPass pass = encoder.createRenderPass(() -> "Voxy Sodium depth prefill",
                RenderPassLayouts.COLOR_DEPTH, lodColorTextureView,
//? else
        try (RenderPass pass = encoder.createRenderPass(() -> "Voxy Sodium depth prefill", lodColorTextureView,
//? endif
                Optional.empty(), lodDepthTextureView, OptionalDouble.empty())) {
            RenderSystem.bindDefaultUniforms(pass);
//? if MC_26_3
//? if MC_26_4
            pass.setPipeline(RenderSystem.getCompiledPipeline(LOD_DEPTH_SEED_PIPELINE.get(), pass.activeSubpass()));
//? else
            pass.setPipeline(RenderSystem.getCompiledPipeline(LOD_DEPTH_SEED_PIPELINE.get()));
//? endif
//? else
            pass.setPipeline(LOD_DEPTH_SEED_PIPELINE.get());
//? endif
            pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(
                    new Matrix4f(matrices.projection()).invert(), new Vector4f(1),
                    new Vector3f(RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1 : 0, 0, 0),
                    createLodProjection(matrices.projection())));
//? if MC_26_3
            pass.setUniform("Sampler0", sodiumCoverageDepthTextureView,
//? else
            pass.bindTexture("Sampler0", sodiumCoverageDepthTextureView,
//? endif
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.setVertexBuffer(0, compositeVertexBuffer.slice());
            pass.draw(COMPOSITE_VERTEX_COUNT, 1, 0, 0);
        }
    }

    private static void ensureSodiumCoverageDepth(GpuTextureView depthTarget) {
        if (sodiumCoverageDepthTexture != null
                && sodiumCoverageDepthTexture.getWidth(0) == depthTarget.getWidth(0)
                && sodiumCoverageDepthTexture.getHeight(0) == depthTarget.getHeight(0)
                && sodiumCoverageDepthTexture.getFormat() == depthTarget.texture().getFormat()) return;
        if (sodiumCoverageDepthTextureView != null) sodiumCoverageDepthTextureView.close();
        if (sodiumCoverageDepthTexture != null) sodiumCoverageDepthTexture.close();
        sodiumCoverageDepthTexture = RenderSystem.getDevice().createTexture(
                "Voxy Sodium opaque coverage", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                depthTarget.texture().getFormat(), depthTarget.getWidth(0), depthTarget.getHeight(0), 1, 1);
        sodiumCoverageDepthTextureView = RenderSystem.getDevice().createTextureView(sodiumCoverageDepthTexture);
    }

    private static void ensureOffscreenTargets(GpuTextureView colorTarget) {
        int width = colorTarget.getWidth(0);
        int height = colorTarget.getHeight(0);
        GpuFormat colorFormat = colorTarget.texture().getFormat();
        if (lodColorTexture != null
                && !lodColorTexture.isClosed()
                && lodColorTexture.getWidth(0) == width
                && lodColorTexture.getHeight(0) == height
                && lodColorTexture.getFormat() == colorFormat) {
            return;
        }

        releaseOffscreenTargets();
        int usage = GpuTexture.USAGE_COPY_DST
                | GpuTexture.USAGE_COPY_SRC
                | GpuTexture.USAGE_TEXTURE_BINDING
                | GpuTexture.USAGE_RENDER_ATTACHMENT;
        lodColorTexture = RenderSystem.getDevice().createTexture(
                "Voxy Blaze3D offscreen color", usage, colorFormat, width, height, 1, 1);
        lodColorTextureView = RenderSystem.getDevice().createTextureView(lodColorTexture);
        lodDepthTexture = RenderSystem.getDevice().createTexture(
                "Voxy Blaze3D offscreen depth", usage, GpuFormat.D32_FLOAT, width, height, 1, 1);
        lodDepthTextureView = RenderSystem.getDevice().createTextureView(lodDepthTexture);
        lodOpaqueDepthTexture = RenderSystem.getDevice().createTexture(
                "Voxy Blaze3D opaque depth for global fog", usage, GpuFormat.D32_FLOAT, width, height, 1, 1);
        lodOpaqueDepthTextureView = RenderSystem.getDevice().createTextureView(lodOpaqueDepthTexture);
        Logger.info("Blaze3D LoD offscreen targets allocated: " + width + "x" + height
                + ", color=" + colorFormat + ", depth=" + GpuFormat.D32_FLOAT + ".");
    }

    private static void releaseOffscreenTargets() {
        if (lodColorTextureView != null) lodColorTextureView.close();
        if (lodDepthTextureView != null) lodDepthTextureView.close();
        if (lodOpaqueDepthTextureView != null) lodOpaqueDepthTextureView.close();
        if (lodColorTexture != null) lodColorTexture.close();
        if (lodDepthTexture != null) lodDepthTexture.close();
        if (lodOpaqueDepthTexture != null) lodOpaqueDepthTexture.close();
        lodColorTextureView = null;
        lodDepthTextureView = null;
        lodOpaqueDepthTextureView = null;
        lodColorTexture = null;
        lodDepthTexture = null;
        lodOpaqueDepthTexture = null;
    }

    private static void updateFogRange(FogParameters fogParameters) {
        sourceFogStart = 0.0f;
        sourceFogEnd = 0.0f;
        lodFogStart = 0.0f;
        lodFogEnd = 0.0f;
        activeDenseFog = false;
        if (fogParameters == null) {
            return;
        }

        float renderStart = fogParameters.renderStart();
        float renderEnd = fogParameters.renderEnd();
        if (Float.isFinite(capturedVanillaFogStart)
                && Float.isFinite(capturedVanillaFogEnd)
                && capturedVanillaFogEnd > capturedVanillaFogStart) {
            renderStart = capturedVanillaFogStart;
            renderEnd = capturedVanillaFogEnd;
        }
        sourceFogStart = renderStart;
        sourceFogEnd = renderEnd;
        float environmentalStart = fogParameters.environmentalStart();
        float environmentalEnd = fogParameters.environmentalEnd();
        boolean forceVeryCloseFog = Float.isFinite(environmentalEnd) && environmentalEnd < 10.0f;
        activeDenseFog = (VoxyConfig.CONFIG.getFogMode().hasFog || forceVeryCloseFog)
                && Float.isFinite(environmentalEnd)
                && environmentalEnd > environmentalStart
                && (!Float.isFinite(renderEnd) || environmentalEnd < Math.min(renderEnd * 0.25f, 128.0f));
        if (activeDenseFog) {
            lodFogStart = environmentalStart;
            lodFogEnd = environmentalEnd;
        } else {
            // Match the 1.21.11 compositor: apply the terrain ramp to Voxy geometry only.
            // Minecraft/Sodium keep their own fog, while the sky and clouds stay untouched.
            lodFogStart = renderStart;
            lodFogEnd = getTerrainFogEndBlocks(lodFogStart);
        }
    }

    private static float getSodiumRenderDistanceBlocks() {
        int chunks = sodiumRenderDistanceChunks > 0
                ? sodiumRenderDistanceChunks
                : Minecraft.getInstance().options.renderDistance().get();
        return Math.max(16.0f, chunks * 16.0f);
    }

    private static float getVoxyRenderDistanceBlocks() {
        return Math.min(LOD_FAR_CLIP_BLOCKS,
                Math.max(16.0f, VoxyConfig.CONFIG.sectionRenderDistance * 512.0f));
    }

    public static float getTerrainFogEndBlocks(float fogStart) {
        return Math.max(fogStart + 1.0f, getVoxyRenderDistanceBlocks());
    }

    public static boolean canApplyTerrainFog() {
        return !failed;
    }

    public static void setSodiumRenderDistanceChunks(int renderDistanceChunks) {
        sodiumRenderDistanceChunks = Math.max(1, renderDistanceChunks);
    }

    public static void captureVanillaRenderFogRange(float renderStart, float renderEnd) {
        capturedVanillaFogStart = renderStart;
        capturedVanillaFogEnd = renderEnd;
    }

    public static int setVanillaTransitionChunks(int requestedChunks) {
        vanillaTransitionChunks = clamp(requestedChunks, 0, 4);
        Logger.info("Blaze3D Sodium/Voxy transition width changed to " + vanillaTransitionChunks + " chunks.");
        return vanillaTransitionChunks;
    }

    private static Matrix4f createViewProjection(ChunkRenderMatrices matrices) {
        return createLodProjection(matrices.projection()).mul(matrices.modelView());
    }

    /**
     * Voxy's native renderer preserves Minecraft's FOV and injected projection effects, but
     * replaces its clip planes. The configured Voxy distance can reach 32,768 blocks while
     * Minecraft's terrain projection is normally only a few hundred blocks deep.
     */
    private static Matrix4f createLodProjection(Matrix4fc baseProjection) {
        Matrix4fc rawMinecraftProjection = Minecraft.getInstance().gameRenderer.gameRenderState()
                .levelRenderState.cameraRenderState.projectionMatrix;
        Matrix4f extraProjection = new Matrix4f(rawMinecraftProjection).invert().mul(baseProjection);

        float near = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16 <= 32 ? 8.0f : 16.0f;
        float far = LOD_FAR_CLIP_BLOCKS;
        // Minecraft 26.2's standard terrain path uses reverse-Z. This pipeline deliberately uses
        // GREATER_THAN as well, so swap the clip distances before applying the same formula as the
        // native renderer.
        float temporary = near;
        near = far;
        far = temporary;
        boolean zeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
        Matrix4f extendedMinecraftProjection = new Matrix4f(rawMinecraftProjection)
                .m22((zeroToOne ? far : far + near) / (near - far))
                .m32((zeroToOne ? far : far + far) * near / (near - far));
        return extraProjection.mulLocal(extendedMinecraftProjection);
    }

    private static void uploadLodProjection(CommandEncoder encoder, Matrix4fc baseProjection) {
        Matrix4f projection = createLodProjection(baseProjection);
        ByteBuffer data = MemoryUtil.memAlloc(PROJECTION_UNIFORM_BYTES);
        try {
            projection.get(data);
            data.position(0);
            data.limit(PROJECTION_UNIFORM_BYTES);
            if (lodProjectionBuffer == null || lodProjectionBuffer.isClosed()) {
                lodProjectionBuffer = RenderSystem.getDevice().createBuffer(
                        () -> "Voxy Blaze3D extended projection",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST,
                        data);
            } else {
                encoder.writeToBuffer(lodProjectionBuffer.slice(), data);
            }
        } finally {
            MemoryUtil.memFree(data);
        }
    }

    private static void updateCurrentDrawFrustum(ChunkRenderMatrices matrices, CameraTransform camera) {
        currentDrawFrustum.set(createViewProjection(matrices), false);
        currentDrawCameraX = camera.x;
        currentDrawCameraY = camera.y;
        currentDrawCameraZ = camera.z;
        currentDrawFrustumValid = true;
    }

    private static boolean isInsideCurrentDrawFrustum(LodSectionCoordinate coordinate) {
        return !currentDrawFrustumValid || !isOutsideVoxyFrustum(coordinate, currentDrawFrustum,
                currentDrawCameraX, currentDrawCameraY, currentDrawCameraZ);
    }

    private static boolean isActiveRenderMesh(long sectionKey) {
        return selectedLodSectionKeys.contains(sectionKey) || transitionParentKeys.contains(sectionKey)
                || coarseningCoverage.retains(sectionKey);
    }

    private static void updateVisibleLodMeshes() {
        visibleLodMeshes.clear();
        visibleWaterMeshes.clear();
        lastSodiumCulledMeshes = 0;
        // More available VRAM should enlarge the dormant cache without increasing every
        // frame's culling work. Visit active keys only and avoid allocating a union set.
        for (long key : selectedLodSectionKeys) addVisibleLodMesh(key);
        for (long key : transitionParentKeys) {
            if (!selectedLodSectionKeys.contains(key)) addVisibleLodMesh(key);
        }
        for (long key : coarseningCoverage.retainedKeys()) {
            if (!selectedLodSectionKeys.contains(key) && !transitionParentKeys.contains(key)) addVisibleLodMesh(key);
        }
        // Near opaque surfaces populate depth first, allowing hardware early-Z to reject terrain behind them.
        visibleLodMeshes.sort(Comparator.comparingDouble(mesh -> distanceSquaredToCamera(mesh.coordinate(),
                currentDrawCameraX, currentDrawCameraY, currentDrawCameraZ)));
    }

    private static void addVisibleLodMesh(long key) {
        LodSectionMesh mesh = lodMeshes.get(key);
        if (mesh != null && isInsideCurrentDrawFrustum(mesh.coordinate())
                && !isCoveredByCoarserMesh(mesh.coordinate())) {
            int size = SECTION_EDGE << WorldEngine.getLevel(key);
            double x = (double) mesh.coordinate().x() * size, z = (double) mesh.coordinate().z() * size;
            if (sodiumColumns.covers(x, z, x + size, z + size, vanillaTransitionChunks > 0)) {
                lastSodiumCulledMeshes++;
                return;
            }
            visibleLodMeshes.add(mesh);
            if (mesh.waterQuadCount() != 0) visibleWaterMeshes.add(mesh);
        }
    }

    private static void uploadLodLighting(CommandEncoder encoder) {
        CardinalLighting lighting = Minecraft.getInstance().level.cardinalLighting();
        ByteBuffer data = encoder.transientMemory().allocateCpu(32, Float.BYTES).order(ByteOrder.nativeOrder());
        data.putFloat(quantizeShade(lighting.up())).putFloat(quantizeShade(lighting.down()))
                .putFloat(quantizeShade(lighting.north())).putFloat(quantizeShade(lighting.east()));
        data.putFloat((float) currentDrawCameraX).putFloat((float) currentDrawCameraY)
                .putFloat((float) currentDrawCameraZ).putFloat(lodOcclusionEnabled && !gpuOcclusion.hasIndirect() ? 1 : 0).flip();
        lodLightingUniform = encoder.transientMemory().uploadGpu(data,
                RenderSystem.getDevice().getDeviceInfo().limits().minUniformOffsetAlignment(), GpuBuffer.USAGE_UNIFORM);
    }

    private static float quantizeShade(float shade) {
        return Math.clamp(Math.round(shade * 255.0f), 0, 255) / 255.0f;
    }

    private static void bindLodTables(RenderPass pass) {
        blazeModelStore.bindModelTables(pass);
        pass.setUniform("VoxyLighting", lodLightingUniform);
        sodiumMask.bind(pass);
        gpuOcclusion.bind(pass);
    }

    private static void drawOpaqueLods(RenderPass pass, int first, int end) {
        if (blazeModelStore == null) {
            return;
        }
//? if MC_26_3
//? if MC_26_4
        pass.setPipeline(RenderSystem.getCompiledPipeline((renderLodAboveTerrain ? LOD_OVERLAY_PIPELINE : LOD_PIPELINE).get(), pass.activeSubpass()));
//? else
        pass.setPipeline(RenderSystem.getCompiledPipeline((renderLodAboveTerrain ? LOD_OVERLAY_PIPELINE : LOD_PIPELINE).get()));
//? endif
//? else
        pass.setPipeline((renderLodAboveTerrain ? LOD_OVERLAY_PIPELINE : LOD_PIPELINE).get());
//? endif
        bindLodTables(pass);
        pass.setUniform("Fog", RenderSystem.getShaderFog());
//? if MC_26_3
        pass.setUniform("Sampler0", blazeModelStore.atlasView(), blazeModelStore.atlasSampler());
        pass.setUniform("Sampler2", Minecraft.getInstance().gameRenderer.levelLightmap(),
//? else
        pass.bindTexture("Sampler0", blazeModelStore.atlasView(), blazeModelStore.atlasSampler());
        pass.bindTexture("Sampler2", Minecraft.getInstance().gameRenderer.levelLightmap(),
//? endif
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        pass.setIndexBuffer(lodIndexBuffer, IndexType.INT);
        pass.setVertexBuffer(0, lodCornerBuffer.slice());
        for (int index = first; index < end; index++) {
            LodSectionMesh mesh = visibleLodMeshes.get(index);
            if (mesh.opaqueQuadCount() != 0) {
                pass.setUniform("VoxySection", mesh.sectionUniform());
                pass.setVertexBuffer(1, mesh.opaqueInstances());
                drawLodMesh(pass, mesh, false);
                lastOpaqueDrawCalls++;
                lastOpaqueVertices += mesh.opaqueQuadCount() * LOD_VERTICES_PER_QUAD;
            }
        }
    }

    private static void drawLodMesh(RenderPass pass, LodSectionMesh mesh, boolean water) {
        GpuBufferSlice command = null;
        if (lodOcclusionEnabled) {
            float scale = 1 << WorldEngine.getLevel(mesh.coordinate().key());
            float size = SECTION_EDGE * scale;
            command = gpuOcclusion.command(mesh.coordinate().x() * size, mesh.coordinate().y() * size,
                    mesh.coordinate().z() * size, scale, water);
        }
        if (command != null) {
            pass.drawIndexedIndirect(command, 1);
        } else {
            pass.drawIndexed(LOD_INDICES_PER_QUAD, water ? mesh.waterQuadCount() : mesh.opaqueQuadCount(), 0, 0, 0);
        }
    }

    private static void drawWaterLods(RenderPass pass, CameraTransform camera) {
        lastWaterDrawCalls = 0;
        lastWaterVertices = 0;
        if (visibleWaterMeshes.isEmpty()) {
            return;
        }
        visibleWaterMeshes.sort(Comparator.comparingDouble((LodSectionMesh mesh) ->
                distanceSquaredToCamera(mesh.coordinate(), camera)).reversed());

        if (blazeModelStore == null) {
            return;
        }
//? if MC_26_3
//? if MC_26_4
        pass.setPipeline(RenderSystem.getCompiledPipeline((renderLodAboveTerrain ? LOD_WATER_OVERLAY_PIPELINE : LOD_WATER_PIPELINE).get(), pass.activeSubpass()));
//? else
        pass.setPipeline(RenderSystem.getCompiledPipeline((renderLodAboveTerrain ? LOD_WATER_OVERLAY_PIPELINE : LOD_WATER_PIPELINE).get()));
//? endif
//? else
        pass.setPipeline((renderLodAboveTerrain ? LOD_WATER_OVERLAY_PIPELINE : LOD_WATER_PIPELINE).get());
//? endif
        bindLodTables(pass);
        pass.setUniform("Fog", RenderSystem.getShaderFog());
//? if MC_26_3
        pass.setUniform("Sampler0", blazeModelStore.atlasView(), blazeModelStore.atlasSampler());
        pass.setUniform("Sampler2", Minecraft.getInstance().gameRenderer.levelLightmap(),
//? else
        pass.bindTexture("Sampler0", blazeModelStore.atlasView(), blazeModelStore.atlasSampler());
        pass.bindTexture("Sampler2", Minecraft.getInstance().gameRenderer.levelLightmap(),
//? endif
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        pass.setIndexBuffer(lodIndexBuffer, IndexType.INT);
        pass.setVertexBuffer(0, lodCornerBuffer.slice());
        for (LodSectionMesh mesh : visibleWaterMeshes) {
            pass.setUniform("VoxySection", mesh.sectionUniform());
            pass.setVertexBuffer(1, mesh.waterInstances());
            drawLodMesh(pass, mesh, true);
            lastWaterDrawCalls++;
            lastWaterVertices += mesh.waterQuadCount() * LOD_VERTICES_PER_QUAD;
        }
    }

    private static long profileNow() {
        return performanceProfiling || benchmark != null ? System.nanoTime() : 0L;
    }

    private static long profileElapsed(long start) {
        return start == 0L ? 0L : System.nanoTime() - start;
    }

    private static void logPerformanceSample(String stage,
                                             long totalNanos,
                                             long maskNanos,
                                             long refreshNanos,
                                             long drawNanos,
                                             long waterNanos) {
        if (!performanceProfiling || totalNanos < PERFORMANCE_SLOW_FRAME_NANOS) {
            return;
        }
        long now = System.nanoTime();
        if (now - lastPerformanceLogNanos < PERFORMANCE_LOG_INTERVAL_NANOS) {
            return;
        }
        lastPerformanceLogNanos = now;
        Logger.warn("Blaze3D profiler slow " + stage + " pass: total=" + formatMillis(totalNanos)
                + ", mask=" + formatMillis(maskNanos)
                + ", selection=" + formatMillis(profiledSelectionNanos)
                + ", meshUpload=" + formatMillis(profiledMeshBuildNanos)
                + ", refresh=" + formatMillis(refreshNanos)
                + ", draw=" + formatMillis(drawNanos)
                + ", water=" + formatMillis(waterNanos)
                + ", meshes=" + lodMeshes.size()
                + ", selected=" + selectedLodSections.size()
                + ", visibleVanillaSections=" + visibleVanillaSections.size() + ".");
    }

    private static String formatMillis(long nanos) {
        return String.format(java.util.Locale.ROOT, "%.1fms", nanos / 1_000_000.0);
    }

    private static String formatBytes(long bytes) {
        return String.format(java.util.Locale.ROOT, "%.1fMiB", bytes / (1024.0 * 1024.0));
    }

    public static void shutdown() {
        if (benchmark != null) benchmark.endSession("renderer-shutdown");
        benchmark = null;
        benchmarkLevel = null;
        shutdownAsyncMesher();
        releaseBuffer(markerVertexBuffer, "marker");
        markerVertexBuffer = null;
        releaseBuffer(compositeVertexBuffer, "composite");
        compositeVertexBuffer = null;
        releaseBuffer(lodIndexBuffer, "shared LoD index");
        lodIndexBuffer = null;
        releaseBuffer(lodCornerBuffer, "shared LoD corners");
        lodCornerBuffer = null;
        releaseBuffer(lodProjectionBuffer, "extended projection");
        lodProjectionBuffer = null;
        lodLightingUniform = null; // Frame transient memory owns the underlying allocation.
        sodiumMask.close();
        gpuOcclusion.close();
        gpuProfiler.close();
        lastOccluderMeshes = 0;
        lodOcclusionEnabled = false;
        sodiumColumns = Blaze3dSodiumCoverage.empty();
        releaseOffscreenTargets();
        if (sodiumCoverageDepthTextureView != null) sodiumCoverageDepthTextureView.close();
        if (sodiumCoverageDepthTexture != null) sodiumCoverageDepthTexture.close();
        sodiumCoverageDepthTextureView = null;
        sodiumCoverageDepthTexture = null;
        clearLodMeshes();
        lodMeshFingerprints.clear();
        blockRenderDefinitions.clear();
        voxyBiomes.clear();
        tintColors.clear();
        visibleVanillaSections.clear();
        sodiumVisibility.clear();
        visibleVanillaMaskRevision = 0;
        initialized = false;
        failed = false;
        lodDeviceGeometryLimit = 0L;
        lodAllocationGeometryLimit = Long.MAX_VALUE;
        lodUploadRetryFrame = 0L;
        lodAllocationFailures = 0L;
        frameCount = 0;
        lastLodRefreshFrame = Long.MIN_VALUE;
        loggedMissingLodSection = false;
        lodRenderGrid = null;
        selectedLodSections = List.of();
        selectedLodSectionKeys = Set.of();
        transitionBuildSections = List.of();
        transitionPendingChildren.clear();
        transitionParentKeys.clear();
        bypassedIntermediateKeys.clear();
        clearTransitionReveals();
        transitionCoverageReadyKeys.clear();
        currentDrawFrustumValid = false;
        nextLodSectionRefresh = 0;
        nextLodSectionValidation = 0;
        nextLodHierarchyRecheck = 0;
        pendingLodSelection = null;
        lodSelectionTransitionPending = false;
        lastLodSelectionFrame = Long.MIN_VALUE;
        lastLodSelectionX = Double.NaN;
        lastLodSelectionY = Double.NaN;
        lastLodSelectionZ = Double.NaN;
        lastSubdivisionSize = Float.NaN;
        lodBudgetRootLimit = Integer.MAX_VALUE;
        lodBudgetSubdivisionScale = 1.0f;
        lodBudgetBackoffPending = false;
        lastLodSelectionMinimumLevel = Integer.MIN_VALUE;
        lastVanillaRenderDistance = -1;
        lastLodSelectionViewportWidth = -1;
        lastLodSelectionViewportHeight = -1;
        lastLodSelectionViewProjection = null;
        activeVanillaBoundary = null;
        lodFogStart = 0.0f;
        lodFogEnd = 0.0f;
        activeDenseFog = false;
        capturedVanillaFogStart = Float.NaN;
        capturedVanillaFogEnd = Float.NaN;
        lastVanillaBoundaryKey = null;
        loggedMaterialDefinitions = 0;
        lodGridInvalidated = true;
        renderLodAboveTerrain = false;
        resetLodDiagnostics();
    }

    private static void initialize() {
        if (initialized) {
            return;
        }

        initializeLodIndexBuffer();
        initializeCompositeVertexBuffer();
        var deviceInfo = RenderSystem.getDevice().getDeviceInfo();
        if (benchmark != null) recordBenchmarkDevice();
        Logger.info("Initializing Blaze3D probe: build=" + VoxyCommon.BUILD_ID
                + ", buildNumber=" + VoxyCommon.BUILD_NUMBER
                + ", backend=" + deviceInfo.backendName()
                + ", device=" + deviceInfo.name()
                + ", vendor=" + deviceInfo.vendorName()
                + ", drawIndirect=" + deviceInfo.features().drawIndirect()
                + ", multiDrawIndirect=" + deviceInfo.features().multiDrawIndirect()
                + ", persistentMapping=" + deviceInfo.features().persistentMapping());
        Logger.info("Blaze3D LoD features: selector=exact-aabb-screen-area+five-plane-frustum, "
                + "occlusion=offscreen-depth-reproject, traversal=incremental-cpu, handoff=per-octree-branch, draws=instanced-quads, "
                + "lighting=live-lightmap+directional, fog=voxy-environmental, vanilla-mask=section-visibility, "
                + "opaque-order=after-sodium-cutout, farClip=" + Math.round(LOD_FAR_CLIP_BLOCKS)
                + ", sodiumDistance=" + sodiumRenderDistanceChunks + " chunks.");
        Logger.info("Blaze3D LoD geometry: bytesPerQuad=" + LOD_INSTANCE_FORMAT.getVertexSize()
                + ", expansion=gpu"
                + ", sharedIndexBuffer=" + formatBytes(LOD_INDEX_BUFFER_SIZE)
                + ", retainedBudget=" + formatBytes(lodGeometryBudgetBytes)
                + ", stagingBudget=" + formatBytes(lodStagingBudgetBytes)
                + " (overrides: -D" + LOD_GEOMETRY_BUDGET_PROPERTY + "=<MiB>, -D"
                + LOD_STAGING_BUDGET_PROPERTY + "=<MiB>).");
        initialized = true;
    }

    private static void initializeCompositeVertexBuffer() {
        if (compositeVertexBuffer != null && !compositeVertexBuffer.isClosed()) {
            return;
        }
        try (ByteBufferBuilder byteBuffer = ByteBufferBuilder.exactlySized(COMPOSITE_VERTEX_BUFFER_SIZE)) {
            BufferBuilder builder = new BufferBuilder(byteBuffer, PrimitiveTopology.TRIANGLE_STRIP, DefaultVertexFormat.POSITION);
            builder.addVertex(-1.0f, -1.0f, 0.0f);
            builder.addVertex(1.0f, -1.0f, 0.0f);
            builder.addVertex(-1.0f, 1.0f, 0.0f);
            builder.addVertex(1.0f, 1.0f, 0.0f);
            try (MeshData mesh = builder.buildOrThrow()) {
                compositeVertexBuffer = RenderSystem.getDevice().createBuffer(
                        () -> "Voxy Blaze3D composite vertices",
                        GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
                        mesh.vertexBuffer());
            }
        }
    }

    private static void initializeLodIndexBuffer() {
        if (LOD_INSTANCE_FORMAT.getVertexSize() != Blaze3dSectionMesh.QUAD_STRIDE) {
            throw new IllegalStateException("Blaze3D quad instance layout mismatch");
        }
        if (lodCornerBuffer == null || lodCornerBuffer.isClosed()) {
            ByteBuffer corners = MemoryUtil.memAlloc(4 * 2 * Float.BYTES);
            try {
                corners.putFloat(0).putFloat(0).putFloat(0).putFloat(1)
                        .putFloat(1).putFloat(0).putFloat(1).putFloat(1).flip();
                lodCornerBuffer = RenderSystem.getDevice().createBuffer(
                        () -> "Voxy Blaze3D shared quad corners",
                        GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, corners);
            } finally {
                MemoryUtil.memFree(corners);
            }
        }
        if (lodIndexBuffer != null && !lodIndexBuffer.isClosed()) return;
        ByteBuffer indices = MemoryUtil.memAlloc(LOD_INDEX_BUFFER_SIZE);
        try {
            indices.putInt(1).putInt(2).putInt(0).putInt(1).putInt(3).putInt(2);
            indices.flip();
            lodIndexBuffer = RenderSystem.getDevice().createBuffer(
                    () -> "Voxy Blaze3D shared LoD index buffer",
                    GpuBuffer.USAGE_INDEX | GpuBuffer.USAGE_COPY_DST,
                    indices);
        } finally {
            MemoryUtil.memFree(indices);
        }
    }

    private static void commitVisibleVanillaSectionMask() {
        if (!sodiumVisibility.commitInto(visibleVanillaSections)) return;
        Set<Long> columns = new HashSet<>();
        for (long section : visibleVanillaSections) columns.add(Blaze3dSodiumCoverage.key(SectionPos.x(section), SectionPos.z(section)));
        sodiumColumns = Blaze3dSodiumCoverage.of(columns);
        visibleVanillaMaskRevision++;
        // Draw-time coverage changes immediately without rebuilding otherwise reusable Voxy geometry.
    }

    private static void uploadMarker(CommandEncoder encoder, CameraTransform camera) {
        try (ByteBufferBuilder byteBuffer = ByteBufferBuilder.exactlySized(MARKER_BUFFER_SIZE)) {
            BufferBuilder builder = new BufferBuilder(byteBuffer, PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
            addMarker(builder, camera, getBlockAtlas().getSprite(DIRT_SPRITE));

            try (MeshData mesh = builder.buildOrThrow()) {
                markerVertexBuffer = uploadMesh(markerVertexBuffer, encoder, "Voxy Blaze3D probe vertices", mesh);
            }
        }
    }

    private static void refreshLodMeshes(CommandEncoder encoder, ChunkRenderMatrices matrices, CameraTransform camera, int viewportWidth, int viewportHeight) {
        WorldEngine world = WorldIdentifier.ofEngineNullable(Minecraft.getInstance().level);
        if (world == null) {
            shutdownAsyncMesher();
            if (!loggedMissingLodSection) {
                loggedMissingLodSection = true;
                Logger.info("Blaze3D LoD probe is waiting for Voxy world data.");
            }
            clearLodMeshes();
            lodRenderGrid = null;
            selectedLodSections = List.of();
            selectedLodSectionKeys = Set.of();
            transitionBuildSections = List.of();
            transitionPendingChildren.clear();
            transitionParentKeys.clear();
            bypassedIntermediateKeys.clear();
            clearTransitionReveals();
            transitionCoverageReadyKeys.clear();
            lodSelectionTransitionPending = false;
            lastLodSelectionViewProjection = null;
            nextLodSectionValidation = 0;
            return;
        }

        loggedMissingLodSection = false;
        updateZoomRetention(matrices, camera);
        updateDynamicMemoryBudgets();
        ensureAsyncMesher(world, encoder);
        long meshUploadStart = profileNow();
        drainPreparedLodMeshes();
        profiledMeshBuildNanos += profileElapsed(meshUploadStart);
        LodGridKey requestedGrid = createGridKey(camera);
        if (lodGridInvalidated || lodRenderGrid == null || !lodRenderGrid.key().equals(requestedGrid)) {
            long gridStart = profileNow();
            boolean discardAllMeshes = lodGridInvalidated || lodRenderGrid == null
                    || lodRenderGrid.key().lodLevel() != requestedGrid.lodLevel()
                    || lodRenderGrid.key().minY() != requestedGrid.minY()
                    || lodRenderGrid.key().maxY() != requestedGrid.maxY();
            if (discardAllMeshes) {
                clearLodMeshes();
                lodMeshFingerprints.clear();
                resetLodDiagnostics();
            }
            lodRenderGrid = new LodRenderGrid(requestedGrid, findStoredSections(world, requestedGrid));
            pendingLodSelection = null;
            lastLodSelectionFrame = Long.MIN_VALUE;
            lastLodSelectionViewProjection = null;
            nextLodHierarchyRecheck = 0;
            lodGridInvalidated = false;
            lastLodRefreshFrame = Long.MIN_VALUE;
            boolean rootCoverageExtended = false;
            if (discardAllMeshes || selectedLodSections.isEmpty()) {
                // Only bootstrap a new world with its stored roots. Recentring the same compatible
                // grid must preserve the refined hierarchy; publishing all L4 roots here caused
                // periodic 16x16x16-to-one-voxel quality resets while travelling.
                selectedLodSections = budgetedRoots(camera);
                selectedLodSectionKeys = sectionKeys(selectedLodSections);
                watchedLodKeys = Set.copyOf(selectedLodSectionKeys);
                dirtyLodKeys.retainAll(watchedLodKeys);
                transitionBuildSections = orderLodBuildsByRing(selectedLodSections);
                transitionPendingChildren.clear();
                transitionParentKeys.clear();
                bypassedIntermediateKeys.clear();
                clearTransitionReveals();
                transitionCoverageReadyKeys.clear();
                nextLodSectionRefresh = 0;
                nextLodSectionValidation = 0;
                lodSelectionTransitionPending = !selectedLodSections.isEmpty();
            } else {
                List<LodSectionCoordinate> coveredSelection = withMissingRootCoverage(
                        selectedLodSections, budgetedRoots(camera));
                if (coveredSelection != selectedLodSections) {
                    // Selection is deliberately incremental, but entering a new L4 cell while
                    // travelling must not leave an uncovered ring until that traversal completes.
                    // Add only roots with no selected descendant; refined branches are preserved.
                    Set<Long> refinedParents = captureRefinedDrawAncestors(null);
                    retainCoarseningCoverage(coveredSelection);
                    selectedLodSections = coveredSelection;
                    selectedLodSectionKeys = sectionKeys(coveredSelection);
                    prepareLodTransition(coveredSelection, refinedParents);
                    nextLodSectionRefresh = 0;
                    nextLodSectionValidation = 0;
                    lodSelectionTransitionPending = true;
                    rootCoverageExtended = true;
                }
            }
            Logger.info("Blaze3D LoD grid rebuilt: level=" + requestedGrid.lodLevel()
                    + ", center=" + requestedGrid.centerX() + "," + requestedGrid.centerZ()
                    + ", radius=" + requestedGrid.radius() + " sections"
                    + ", vertical=" + requestedGrid.minY() + ".." + requestedGrid.maxY()
                    + ", storedSections=" + lodRenderGrid.sections().size()
                    + ", hierarchy=" + (discardAllMeshes ? "bootstrap"
                    : rootCoverageExtended ? "preserved+root-coverage" : "preserved")
                    + ", selectedSections=" + selectedLodSections.size()
                    + ", distance=" + Math.round(VoxyConfig.CONFIG.sectionRenderDistance * 512.0f) + " blocks.");
            benchmarkStage(Blaze3dBenchmark.Stage.GRID_SCAN, gridStart);
            benchmarkEvent("GRID", "ns=" + profileElapsed(gridStart) + " roots=" + lodRenderGrid.sections().size()
                    + " discard=" + discardAllMeshes + " selected=" + selectedLodSections.size());
        }

        int configuredSodiumDistance = sodiumRenderDistanceChunks > 0
                ? sodiumRenderDistanceChunks
                : Minecraft.getInstance().options.renderDistance().get();
        int vanillaRenderDistance = configuredSodiumDistance * 16;
        activeVanillaBoundary = VanillaRenderBoundary.create(camera, vanillaRenderDistance);
        long selectionStart = profileNow();
        updateLodSelection(world, matrices, camera, viewportWidth, viewportHeight, activeVanillaBoundary);
        profiledSelectionNanos += profileElapsed(selectionStart);
        benchmarkStage(Blaze3dBenchmark.Stage.SELECTION, selectionStart);

        if (renderGenerationService != null && frameCount >= lodUploadRetryFrame) {
            long validationStart = profileNow();
            refreshChangedLodSections();
            benchmarkStage(Blaze3dBenchmark.Stage.VALIDATION, validationStart);
        }
        drainTransitionReveals();

        boolean initialPopulation = lodSelectionTransitionPending;
        int refreshInterval = initialPopulation ? LOD_INITIAL_REFRESH_INTERVAL_FRAMES : LOD_STEADY_REFRESH_INTERVAL_FRAMES;
        if (lastLodRefreshFrame != Long.MIN_VALUE && frameCount - lastLodRefreshFrame < refreshInterval) {
            return;
        }
        lastLodRefreshFrame = frameCount;

        if (selectedLodSections.isEmpty()) {
            return;
        }
        if (renderGenerationService == null || frameCount < lodUploadRetryFrame) {
            return;
        }
        if (initialPopulation) {
            long schedulingStart = profileNow();
            long deadline = System.nanoTime() + LOD_VALIDATION_BUDGET_NANOS;
            int inspected = 0;
            while (nextLodSectionRefresh < transitionBuildSections.size()
                    && inspected++ < LOD_SELECTION_NODES_PER_FRAME && System.nanoTime() < deadline
                    && pendingMeshFingerprints.size() < MAX_ASYNC_MESHES
                    && hasStagingCapacity()) {
                LodSectionCoordinate section = transitionBuildSections.get(nextLodSectionRefresh);
                nextLodSectionRefresh++;
                if (transitionCoverageReadyKeys.contains(section.key()) || !isActiveRenderMesh(section.key())) continue;
                scheduleLodSection(section);
            }
            benchmarkStage(Blaze3dBenchmark.Stage.SCHEDULING, schedulingStart);
            if (pendingMeshFingerprints.size() >= MAX_ASYNC_MESHES) benchmarkCount(Blaze3dBenchmark.Counter.PENDING_LIMIT);
            if (!hasStagingCapacity()) benchmarkCount(Blaze3dBenchmark.Counter.STAGING_LIMIT);
        }
        if (initialPopulation && nextLodSectionRefresh == transitionBuildSections.size()) {
            // A stalled model, upload or memory retry in one branch must not stop retries in
            // every other branch. Sweep the ordered frontier again on the next frame.
            nextLodSectionRefresh = 0;
            if (!pendingMeshFingerprints.isEmpty() || !preparedLodMeshes.isEmpty()
                    || !transitionRevealQueue.isEmpty()) {
                return;
            }
            int incompleteSection = findIncompleteSelectedSection();
            if (incompleteSection != -1) {
                // Retry unavailable leaves; confirmed nodes are skipped by their fingerprint.
                nextLodSectionRefresh = 0;
                return;
            }
            if (lodSelectionTransitionPending) {
                retainMeshesInGrid(selectedLodSections);
                lodSelectionTransitionPending = false;
                nextLodSectionValidation = 0;
            }
            Logger.info("Blaze3D LoD grid population complete: meshes=" + lodMeshes.size()
                    + "/" + selectedLodSections.size()
                    + ", levels=" + formatLevelHistogram(selectedLodSections)
                    + ", branchHandoffs=" + lodBranchHandoffs
                    + ", mode=" + lodModeDescription() + ".");
        }
    }

    private static void ensureAsyncMesher(WorldEngine world, CommandEncoder encoder) {
        if (mesherWorld == world && renderGenerationService != null && modelBakery != null && blazeModelStore != null) {
            long modelStart = profileNow();
            modelBakery.tick(0L);
            benchmarkStage(Blaze3dBenchmark.Stage.MODEL_PUMP, modelStart);
            long textureStart = profileNow();
            blazeModelStore.uploadPendingTextures(encoder);
            benchmarkStage(Blaze3dBenchmark.Stage.TEXTURES, textureStart);
            return;
        }
        if (mesherWorld != null && mesherWorld != world) {
            shutdownAsyncMesher();
        }
        if (atlasReadbackPending && pendingMesherWorld == world) {
            return;
        }
        if (atlasReadbackPending) {
            // Invalidate the old callback. It owns and will release its world reference.
            mesherGeneration++;
            atlasReadbackPending = false;
            pendingMesherWorld = null;
        }

        long generation = ++mesherGeneration;
        benchmarkEvent("ATLAS_REQUEST", "generation=" + generation);
        atlasReadbackPending = true;
        pendingMesherWorld = world;
        world.acquireRef();

//? if MC_26_4
        GpuTexture atlas = getBlockAtlas().getTexture().texture();
//? else
        GpuTexture atlas = getBlockAtlas().getTexture();
//? endif
        int width = atlas.getWidth(0);
        int height = atlas.getHeight(0);
        long byteCount = (long) width * height * atlas.getFormat().blockSize();
        GpuBuffer readback = RenderSystem.getDevice().createBuffer(
                () -> "Voxy Blaze3D block atlas readback",
                GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST,
                byteCount);
        try {
            CommandEncoder readbackEncoder = RenderSystem.getDevice().createCommandEncoder();
//? if MC_26_4
            readbackEncoder.copyTextureToBuffer(atlas, readback, 0L, 0);
            RenderSystem.queueFencedTask(() -> completeAtlasReadback(world, generation, readback, width, height));
            readbackEncoder.submit();
//? else
            readbackEncoder.copyTextureToBuffer(atlas, readback, 0L,
                    () -> completeAtlasReadback(world, generation, readback, width, height), 0);
            readbackEncoder.submit();
//? endif
        } catch (RuntimeException exception) {
            readback.close();
            if (generation == mesherGeneration) {
                atlasReadbackPending = false;
                pendingMesherWorld = null;
            }
            world.releaseRef();
            throw exception;
        }
    }

    private static void completeAtlasReadback(WorldEngine world, long generation, GpuBuffer readback,
                                              int width, int height) {
        benchmarkEvent("ATLAS_CALLBACK", "generation=" + generation + " width=" + width + " height=" + height);
        int[] pixels = new int[width * height];
        RuntimeException readbackFailure = null;
        try (var mapped = readback.map(true, false)) {
            mapped.data().duplicate().order(ByteOrder.nativeOrder()).asIntBuffer().get(pixels);
        } catch (RuntimeException exception) {
            readbackFailure = exception;
        } finally {
            readback.close();
        }

        if (readbackFailure != null) {
            RuntimeException failure = readbackFailure;
            Runnable fail = () -> {
                if (generation == mesherGeneration) {
                    atlasReadbackPending = false;
                    pendingMesherWorld = null;
                    failed = true;
                }
                world.releaseRef();
                Logger.error("Failed to read Minecraft's block atlas for the Blaze3D Cortex model bakery.", failure);
            };
            if (RenderSystem.isOnRenderThread()) fail.run();
            else Minecraft.getInstance().execute(fail);
            return;
        }

        Runnable finish = () -> finishAsyncMesherBootstrap(world, generation, pixels, width, height);
        if (RenderSystem.isOnRenderThread()) {
            finish.run();
        } else {
            Minecraft.getInstance().execute(finish);
        }
    }

    private static void finishAsyncMesherBootstrap(WorldEngine world, long generation, int[] pixels,
                                                    int width, int height) {
        RenderSystem.assertOnRenderThread();
        if (generation != mesherGeneration || pendingMesherWorld != world) {
            world.releaseRef();
            return;
        }
        if (WorldIdentifier.ofEngineNullable(Minecraft.getInstance().level) != world) {
            atlasReadbackPending = false;
            pendingMesherWorld = null;
            world.releaseRef();
            return;
        }

        atlasReadbackPending = false;
        pendingMesherWorld = null;
        Blaze3dModelStore store = null;
        ModelBakerySubsystem bakery = null;
        RenderGenerationService generationService = null;
        try {
            var instance = VoxyCommon.getInstance();
            if (instance == null) {
                throw new IllegalStateException("Voxy instance disappeared during Blaze3D mesher startup");
            }
            // Native OpenGL may already have initialized the global reader before the player
            // changes renderer mid-session. Use the captured atlas only while this bakery is
            // constructed, then restore Native's reader instead of leaving the singleton empty.
            IAtlasTextureReader previousAtlasReader = IAtlasTextureReader.replaceInstance(
                    new CapturedAtlasTextureReader(pixels, width, height));
            try {
                store = new Blaze3dModelStore();
                bakery = new ModelBakerySubsystem(world.getMapper(), store);
            } finally {
                IAtlasTextureReader.replaceInstance(previousAtlasReader);
            }

            for (Mapper.BiomeEntry biome : world.getMapper().getBiomeEntries()) {
                bakery.addBiome(biome);
            }
            world.getMapper().setBiomeCallback(bakery::addBiome);

            generationService = new RenderGenerationService(
                    world, bakery, instance.getServiceManager(), false);
            Blaze3dBenchmark session = benchmark;
            if (session != null) generationService.setBuildObserver(session::buildAttempt);
            Blaze3dModelStore completedStore = store;
            generationService.setResultConsumer(section -> acceptBuiltSection(
                    section, generation, completedStore));

            blazeModelStore = store;
            modelBakery = bakery;
            renderGenerationService = generationService;
            mesherWorld = world;
            world.acquireRef();
            try {
                fingerprintCache = new Blaze3dFingerprintCache(32768, 64,
                        key -> computeNeighborhoodFingerprint(world, key, session),
                        exception -> Logger.warn("Blaze3D revision lookup failed: " + exception), world::releaseRef);
            } catch (RuntimeException | Error exception) {
                world.releaseRef();
                throw exception;
            }
            Blaze3dFingerprintCache revisions = fingerprintCache;
            Set<Long> changed = dirtyLodKeys;
            lodChangeListener = (section, flags, neighborMask) -> {
                if (generation != mesherGeneration) return;
                // Mesh fingerprints include diagonals (fluid corners), not just the six faces.
                Set<Long> watched = watchedLodKeys;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        for (int dx = -1; dx <= 1; dx++) {
                            long key = WorldEngine.getWorldSectionId(section.lvl,
                                    section.x + dx, section.y + dy, section.z + dz);
                            revisions.invalidate(key);
                            if (watched.contains(key)) changed.add(key);
                        }
                    }
                }
            };
            world.addChangeListener(lodChangeListener);
            benchmarkEvent("MESHER_READY", "generation=" + generation);
            Logger.info("Blaze3D LoD mesher now uses Cortex RenderDataFactory on Voxy service threads; "
                    + "configured shared workers=" + VoxyConfig.CONFIG.serviceThreads
                    + "; Blaze3D retains only atlas and vertex-buffer uploads on the render thread.");
        } catch (RuntimeException exception) {
            if (lodChangeListener != null) world.removeChangeListener(lodChangeListener);
            lodChangeListener = null;
            if (fingerprintCache != null) { fingerprintCache.close(); fingerprintCache = null; }
            if (generationService != null) generationService.shutdown();
            renderGenerationService = null;
            modelBakery = null;
            blazeModelStore = null;
            mesherWorld = null;
            world.getMapper().setBiomeCallback(null);
            if (bakery != null) {
                bakery.shutdown();
            } else if (store != null) {
                store.free();
            }
            world.releaseRef();
            failed = true;
            Logger.error("Failed to initialize the Blaze3D Cortex mesh service.", exception);
        }
    }

    private static void acceptBuiltSection(BuiltSection section, long generation,
                                           Blaze3dModelStore store) {
        PendingLodMesh pending = pendingMeshFingerprints.get(section.position);
        if (generation != mesherGeneration || pending == null || store != blazeModelStore) {
            section.free();
            return;
        }
        long fingerprint = pending.fingerprint;
        long reservedBytes = 0L;
        boolean published = false;
        Blaze3dSectionMesh mesh = null;
        Blaze3dBenchmark session = benchmark;
        Blaze3dBenchmark.Request request = session == null ? null : session.request(section.position);
        String rejected = "pack-failed";
        try {
            long totalQuads = section.isEmpty() ? 0L : section.geometryBuffer.size / Long.BYTES;
            int translucentQuads = section.isEmpty() ? 0 : section.offsets[1] - section.offsets[0];
            if (translucentQuads > MAX_LOD_QUAD_COUNT_PER_SECTION
                    || totalQuads - translucentQuads > MAX_LOD_QUAD_COUNT_PER_SECTION) {
                throw new IllegalStateException("Cortex section exceeds the Blaze3D quad safety limit: "
                        + WorldEngine.pprintPos(section.position));
            }
            long bytes = Blaze3dQuadEncoder.bytes(Math.toIntExact(totalQuads));
            // Reserve before packing so simultaneous workers cannot overrun CPU staging.
            if (!reserveStagingBytes(bytes)) {
                if (session != null) session.count(Blaze3dBenchmark.Counter.STAGING_LIMIT);
                rejected = "staging-limit";
                return;
            }
            reservedBytes = bytes;
            long packStart = session == null ? 0L : System.nanoTime();
            mesh = Blaze3dSectionMesh.pack(section, store);
            if (session != null) session.prepared(request, System.nanoTime() - packStart);
            PreparedLodMesh prepared = new PreparedLodMesh(
                    fingerprint, mesh.requiredTextureVersion(), bytes, mesh, session, request, pending);
            preparedLodMeshes.add(prepared);
            published = true;
            if (generation != mesherGeneration || store != blazeModelStore
                    || pendingMeshFingerprints.get(section.position) != pending) {
                if (preparedLodMeshes.remove(prepared)) {
                    preparedLodMeshBytes.addAndGet(-bytes);
                    mesh.close();
                }
                pendingMeshFingerprints.remove(section.position, pending);
                if (session != null) session.finished(request, "generation-changed", bytes);
            }
        } catch (RuntimeException | OutOfMemoryError exception) {
            if (session != null) {
                session.count(Blaze3dBenchmark.Counter.PACK_FAILED);
                session.event("ERROR", "pack key=" + section.position + " exception=" + exception);
            }
            Logger.error("Failed to pack Cortex LoD geometry for Blaze3D at "
                    + WorldEngine.pprintPos(section.position) + ".", exception);
        } finally {
            if (!published) {
                if (mesh != null) mesh.close();
                preparedLodMeshBytes.addAndGet(-reservedBytes);
                pendingMeshFingerprints.remove(section.position, pending);
                if (session != null) session.finished(request, rejected, reservedBytes);
            }
            section.free();
        }
    }

    private static boolean reserveStagingBytes(long bytes) {
        long retained;
        do {
            retained = preparedLodMeshBytes.get();
            if (bytes > lodStagingBudgetBytes - retained) return false;
        } while (!preparedLodMeshBytes.compareAndSet(retained, retained + bytes));
        return true;
    }

    private static void drainPreparedLodMeshes() {
        lastFrameUploadBytes = 0L;
        lastFrameUploadCount = 0;
        lastFrameUploadNanos = 0L;
        lastFrameBufferCreateNanos = 0L;
        if (frameCount < lodUploadRetryFrame) return;
        long uploadStart = System.nanoTime();
        int uploadLimit = getLodUploadsPerFrame();
        Blaze3dLodStreaming.UploadBudget uploadBudget = new Blaze3dLodStreaming.UploadBudget(
                uploadLimit, LOD_UPLOAD_BUDGET_BYTES, LOD_UPLOAD_BUDGET_NANOS, uploadStart);
        int uploaded = 0;
        int inspected = 0;
        int readyAtStart = preparedLodMeshes.size();
        // Worker completion order is not spatial priority. Reorder a bounded snapshot on the
        // render thread, keeping concurrently completed results for the next frame.
        List<PreparedLodMesh> ready = new ArrayList<>(readyAtStart);
        for (int index = 0; index < readyAtStart; index++) {
            PreparedLodMesh mesh = preparedLodMeshes.poll();
            if (mesh == null) break;
            ready.add(mesh);
        }
        ready.sort(Comparator.comparingInt((PreparedLodMesh prepared) -> {
            long key = prepared.mesh().position();
            return buildPriority(new LodSectionCoordinate(key, WorldEngine.getX(key), WorldEngine.getY(key), WorldEngine.getZ(key)));
        }).thenComparingInt(prepared -> -WorldEngine.getLevel(prepared.mesh().position())));
        for (int index = ready.size() - 1; index >= 0; index--) preparedLodMeshes.addFirst(ready.get(index));
        PreparedLodMesh prepared;
        while (uploaded < uploadLimit
                && inspected++ < readyAtStart
                && (prepared = preparedLodMeshes.poll()) != null) {
            if (!isActiveRenderMesh(prepared.mesh().position())) {
                benchmarkCount(Blaze3dBenchmark.Counter.INACTIVE);
                prepared.finished("inactive-cached", prepared.geometryBytes());
                cachePreparedLodMesh(prepared);
                preparedLodMeshBytes.addAndGet(-prepared.geometryBytes());
                pendingMeshFingerprints.remove(prepared.mesh().position(), prepared.pending());
                continue;
            }
            if (blazeModelStore == null || !blazeModelStore.isTextureVersionUploaded(prepared.textureVersion())) {
                benchmarkCount(Blaze3dBenchmark.Counter.TEXTURE_WAIT);
                preparedLodMeshes.add(prepared);
                continue;
            }
            if (!uploadBudget.canUpload(prepared.geometryBytes(), System.nanoTime())) {
                benchmarkCount(Blaze3dBenchmark.Counter.UPLOAD_LIMIT);
                preparedLodMeshes.addFirst(prepared);
                break;
            }
            Long currentFingerprint = fingerprintCache == null ? null : fingerprintCache.request(prepared.mesh().position());
            if (currentFingerprint == null) {
                benchmarkCount(Blaze3dBenchmark.Counter.FINGERPRINT_WAIT);
                preparedLodMeshes.add(prepared);
                continue;
            }
            boolean applied;
            try {
                applied = applyPreparedLodMesh(currentFingerprint, prepared);
            } finally {
                prepared.finished("apply-aborted", prepared.geometryBytes());
                cachePreparedLodMesh(prepared);
                preparedLodMeshBytes.addAndGet(-prepared.geometryBytes());
                pendingMeshFingerprints.remove(prepared.mesh().position(), prepared.pending());
            }
            uploadBudget.record(prepared.geometryBytes());
            uploaded++;
            if (applied) {
                lastFrameUploadCount++;
                lastFrameUploadBytes += prepared.geometryBytes();
            }
            if (frameCount < lodUploadRetryFrame) break;
        }
        lastFrameUploadNanos = System.nanoTime() - uploadStart;
        if (uploaded >= uploadLimit && !preparedLodMeshes.isEmpty()) benchmarkCount(Blaze3dBenchmark.Counter.UPLOAD_LIMIT);
        benchmarkStage(Blaze3dBenchmark.Stage.UPLOAD_DRAIN, uploadStart);
    }

    private static boolean applyPreparedLodMesh(long currentFingerprint, PreparedLodMesh prepared) {
        long fingerprint = prepared.fingerprint();
        Blaze3dSectionMesh mesh = prepared.mesh();
        long key = mesh.position();
        if (!selectedLodSectionKeys.contains(key) && !transitionParentKeys.contains(key)) {
            benchmarkCount(Blaze3dBenchmark.Counter.INACTIVE);
            prepared.finished("inactive", mesh.geometryBytes());
            return false;
        }
        if (currentFingerprint != fingerprint) {
            benchmarkCount(Blaze3dBenchmark.Counter.STALE);
            prepared.finished("stale", mesh.geometryBytes());
            return false;
        }

        LodSectionCoordinate coordinate = new LodSectionCoordinate(
                key, WorldEngine.getX(key), WorldEngine.getY(key), WorldEngine.getZ(key));
        if (mesh.isEmpty()) {
            lodMeshEmpty++;
            budgetDeferredMeshes.remove(key);
            updateGeometryBudgetState();
            removeLodMesh(key);
            lodMeshFingerprints.put(key, fingerprint);
            coarseningCoverage.ready(key);
            if (lodSelectionTransitionPending) markTransitionCoverageReady(key);
            prepared.finished("confirmed-empty", 0);
            return true;
        }

        long requestedGeometryBytes = geometryBytes(mesh.opaqueQuadCount(), mesh.translucentQuadCount());
        if (!hasGeometryCapacity(key, requestedGeometryBytes)) {
            evictInactiveCachedGeometry(requestedGeometryBytes, key);
        }
        if (!hasGeometryCapacity(key, requestedGeometryBytes)) {
            budgetDeferredMeshes.put(key, new BudgetDeferredMesh(fingerprint, requestedGeometryBytes,
                    frameCount + LOD_MEMORY_RETRY_FRAMES));
            updateGeometryBudgetState();
            lodGeometryBudgetRejections++;
            if (!loggedLodGeometryBudgetExhaustion) {
                loggedLodGeometryBudgetExhaustion = true;
                Logger.warn("Blaze3D LoD geometry budget reached at " + formatBytes(lodGeometryBytes)
                        + "/" + formatBytes(lodGeometryBudgetBytes)
                        + "; keeping coarser parent coverage instead of allocating another "
                        + formatBytes(requestedGeometryBytes) + " for " + WorldEngine.pprintPos(key) + ".");
            }
            requestCoarserLodSelectionForBudget();
            benchmarkCount(Blaze3dBenchmark.Counter.MEMORY_REJECTED);
            prepared.finished("geometry-budget", requestedGeometryBytes);
            return false;
        }

        budgetDeferredMeshes.remove(key);
        updateGeometryBudgetState();

        GpuBuffer instances = null;
        long allocationStart = System.nanoTime();
        try {
            instances = RenderSystem.getDevice().createBuffer(
                    () -> "Voxy Blaze3D Cortex quad instances " + WorldEngine.pprintPos(key),
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, mesh.instances().duplicate());
        } catch (RuntimeException | OutOfMemoryError exception) {
            releaseLodMeshBuffer(instances, key);
            lodAllocationFailures++;
            lodAllocationGeometryLimit = Math.max(64L * 1024L * 1024L,
                    Math.min(lodAllocationGeometryLimit, lodGeometryBudgetBytes * 3L / 4L));
            lodGeometryBudgetBytes = Math.min(lodGeometryBudgetBytes, lodAllocationGeometryLimit);
            lodUploadRetryFrame = frameCount + LOD_MEMORY_RETRY_FRAMES;
            budgetDeferredMeshes.put(key, new BudgetDeferredMesh(fingerprint, requestedGeometryBytes,
                    lodUploadRetryFrame));
            evictInactiveCachedGeometry(0L, key);
            requestCoarserLodSelectionForBudget();
            Logger.error("Blaze3D mesh allocation failed; retaining previous coverage and retrying with "
                    + formatBytes(lodGeometryBudgetBytes) + " geometry budget.", exception);
            benchmarkCount(Blaze3dBenchmark.Counter.ALLOCATION_FAILED);
            prepared.finished("allocation-failed", requestedGeometryBytes);
            return false;
        } finally {
            lastFrameBufferCreateNanos += System.nanoTime() - allocationStart;
            benchmarkStage(Blaze3dBenchmark.Stage.BUFFER_CREATE, allocationStart);
        }
        // Both generations coexist until replaceLodMesh closes the previous buffers.
        peakLodGeometryBytes = Math.max(peakLodGeometryBytes, lodGeometryBytes + requestedGeometryBytes);
        replaceLodMesh(coordinate, instances, mesh.opaqueQuadCount(), mesh.translucentQuadCount(), mesh.aabb());
        lodMeshUploads++;
        lodMeshFingerprints.put(key, fingerprint);
        coarseningCoverage.ready(key);
        if (lodSelectionTransitionPending) markTransitionCoverageReady(key);
        prepared.finished("uploaded", requestedGeometryBytes);
        return true;
    }

    private static boolean scheduleLodSection(LodSectionCoordinate coordinate) {
        if (!selectedLodSectionKeys.contains(coordinate.key())
                && Blaze3dLodStreaming.skipIntermediate(WorldEngine.getLevel(coordinate.key()),
                WorldEngine.MAX_LOD_LAYER, false,
                lodMeshFingerprints.containsKey(coordinate.key()), transitionCoverageReadyKeys.contains(coordinate.key()))) {
            bypassedIntermediateKeys.add(coordinate.key());
            benchmarkCount(Blaze3dBenchmark.Counter.BYPASSED);
            return true;
        }
        bypassedIntermediateKeys.remove(coordinate.key());
        if (pendingMeshFingerprints.containsKey(coordinate.key())) {
            benchmarkCount(Blaze3dBenchmark.Counter.ALREADY_PENDING);
            return true;
        }
        if (pendingMeshFingerprints.size() >= MAX_ASYNC_MESHES) {
            benchmarkCount(Blaze3dBenchmark.Counter.PENDING_LIMIT);
            return true;
        }
        if (!hasStagingCapacity()) {
            benchmarkCount(Blaze3dBenchmark.Counter.STAGING_LIMIT);
            return true;
        }
        lodMeshBuildAttempts++;
        int lodLevel = WorldEngine.getLevel(coordinate.key());
        Long readyFingerprint = fingerprintCache == null ? null : fingerprintCache.request(coordinate.key());
        if (readyFingerprint == null) {
            benchmarkCount(Blaze3dBenchmark.Counter.FINGERPRINT_WAIT);
            return false;
        }
        long fingerprint = readyFingerprint;
        if (fingerprint == Long.MIN_VALUE) {
            lodMeshMissingSections++;
            budgetDeferredMeshes.remove(coordinate.key());
            updateGeometryBudgetState();
            // Temporarily unavailable world data is not an empty mesh. Keep any previously
            // confirmed geometry until a new result can replace it, including during imports.
            removeCachedLodMesh(coordinate.key());
            unavailableLodSections.add(coordinate.key());
            benchmarkCount(Blaze3dBenchmark.Counter.MISSING);
            return true;
        }
        unavailableLodSections.remove(coordinate.key());
        if (Long.valueOf(fingerprint).equals(lodMeshFingerprints.get(coordinate.key()))) {
            lodMeshUnchanged++;
            benchmarkCount(Blaze3dBenchmark.Counter.UNCHANGED);
            if (lodSelectionTransitionPending) markTransitionCoverageReady(coordinate.key());
            return true;
        }
        BudgetDeferredMesh deferred = budgetDeferredMeshes.get(coordinate.key());
        if (deferred != null) {
            if (deferred.fingerprint() != fingerprint) {
                budgetDeferredMeshes.remove(coordinate.key());
                updateGeometryBudgetState();
            } else {
                if (frameCount < deferred.retryFrame()) return true;
                evictInactiveCachedGeometry(deferred.geometryBytes(), coordinate.key());
                if (!hasGeometryCapacity(coordinate.key(), deferred.geometryBytes())) {
                    budgetDeferredMeshes.put(coordinate.key(), new BudgetDeferredMesh(fingerprint,
                            deferred.geometryBytes(), frameCount + LOD_MEMORY_RETRY_FRAMES));
                    requestCoarserLodSelectionForBudget();
                    return true;
                }
                budgetDeferredMeshes.remove(coordinate.key());
                updateGeometryBudgetState();
            }
        }
        CachedLodMesh cached = cachedLodMeshes.get(coordinate.key());
        if (cached != null && cached.prepared().fingerprint() != fingerprint) {
            removeCachedLodMesh(coordinate.key());
            cached = null;
        }
        PendingLodMesh pending = new PendingLodMesh(fingerprint);
        if (pendingMeshFingerprints.putIfAbsent(coordinate.key(), pending) == null) {
            if (cached != null) {
                PreparedLodMesh prepared = cached.prepared();
                if (!reserveStagingBytes(prepared.geometryBytes())) {
                    pendingMeshFingerprints.remove(coordinate.key(), pending);
                    return true;
                }
                // Transfer ownership without copying or packing the geometry again.
                cachedLodMeshes.remove(coordinate.key());
                cachedLodMeshBytes -= prepared.geometryBytes();
                Blaze3dBenchmark session = benchmark;
                Blaze3dBenchmark.Request request = session == null ? null : session.requested(coordinate.key(),
                        lodLevel, buildRing(coordinate),
                        horizontalSectionDistance(coordinate, currentDrawCameraX, currentDrawCameraZ), true);
                preparedLodMeshes.add(new PreparedLodMesh(prepared.fingerprint(), prepared.textureVersion(),
                        prepared.geometryBytes(), prepared.mesh(), session, request, pending));
                lodMeshCacheHits++;
            } else {
                if (benchmark != null) benchmark.requested(coordinate.key(), lodLevel, buildRing(coordinate),
                        horizontalSectionDistance(coordinate, currentDrawCameraX, currentDrawCameraZ), false);
                renderGenerationService.enqueueTask(coordinate.key(), buildPriority(coordinate));
            }
        }
        return true;
    }

    private static void cachePreparedLodMesh(PreparedLodMesh prepared) {
        long key = prepared.mesh().position();
        removeCachedLodMesh(key);
        if (prepared.mesh().isEmpty() || prepared.geometryBytes() > lodMeshCacheBudgetBytes) {
            prepared.mesh().close();
            return;
        }
        cachedLodMeshes.put(key, new CachedLodMesh(new PreparedLodMesh(prepared.fingerprint(),
                prepared.textureVersion(), prepared.geometryBytes(), prepared.mesh(), null, null, null)));
        cachedLodMeshBytes += prepared.geometryBytes();
        // Access-order LRU: cache hits keep useful geometry warm without a full spatial
        // scan of a multi-gigabyte cache for every uploaded section. GPU coverage is independent.
        var oldest = cachedLodMeshes.entrySet().iterator();
        while (cachedLodMeshBytes > lodMeshCacheBudgetBytes && oldest.hasNext()) {
            CachedLodMesh evicted = oldest.next().getValue();
            oldest.remove();
            cachedLodMeshBytes -= evicted.prepared().geometryBytes();
            evicted.prepared().mesh().close();
        }
    }

    private static void removeCachedLodMesh(long key) {
        CachedLodMesh cached = cachedLodMeshes.remove(key);
        if (cached != null) {
            cachedLodMeshBytes -= cached.prepared().geometryBytes();
            cached.prepared().mesh().close();
        }
    }

    private static void clearCachedLodMeshes() {
        for (CachedLodMesh cached : cachedLodMeshes.values()) cached.prepared().mesh().close();
        cachedLodMeshes.clear();
        cachedLodMeshBytes = 0L;
    }

    private record CachedLodMesh(PreparedLodMesh prepared) {
    }

    private static void refreshChangedLodSections() {
        if (watchedLodKeys.isEmpty() && !selectedLodSectionKeys.isEmpty()) {
            watchedLodKeys = Set.copyOf(selectedLodSectionKeys);
        }
        long deadline = System.nanoTime() + LOD_VALIDATION_BUDGET_NANOS;
        int inspected = 0;
        var dirty = dirtyLodKeys.iterator();
        while (dirty.hasNext() && inspected++ < LOD_VALIDATIONS_PER_FRAME / 2
                && System.nanoTime() < deadline && pendingMeshFingerprints.size() < MAX_ASYNC_MESHES
                && hasStagingCapacity()) {
            long key = dirty.next();
            if (pendingMeshFingerprints.containsKey(key)) continue;
            // Remove before fingerprinting: a concurrent edit must be able to enqueue again.
            dirty.remove();
            if (isActiveRenderMesh(key)) {
                if (!scheduleLodSection(new LodSectionCoordinate(key,
                        WorldEngine.getX(key), WorldEngine.getY(key), WorldEngine.getZ(key)))) dirtyLodKeys.add(key);
            }
        }
        // Dirty notifications remain the primary path. Idle checks reuse cached fingerprints;
        // cache misses and invalidated neighbourhoods are read by the revision worker.
        for (int count = 0; count < LOD_IDLE_VALIDATIONS_PER_FRAME && !selectedLodSections.isEmpty()
                && System.nanoTime() < deadline && pendingMeshFingerprints.size() < MAX_ASYNC_MESHES
                && hasStagingCapacity(); count++) {
            nextLodSectionValidation %= selectedLodSections.size();
            LodSectionCoordinate section = selectedLodSections.get(nextLodSectionValidation);
            // Initial construction keeps parent/frontier priority; existing sections still update.
            if (!lodSelectionTransitionPending || lodMeshFingerprints.containsKey(section.key())) {
                scheduleLodSection(section);
            }
            nextLodSectionValidation = (nextLodSectionValidation + 1) % selectedLodSections.size();
        }
    }

    private static void shutdownAsyncMesher() {
        clearCachedLodMeshes();
        zoomRetainedKeys.clear();
        preZoomSelection = List.of();
        zoomRetentionActive = false;
        watchedLodKeys = Set.of();
        if (mesherWorld != null && lodChangeListener != null) {
            mesherWorld.removeChangeListener(lodChangeListener);
        }
        lodChangeListener = null;
        if (fingerprintCache != null) {
            fingerprintCache.close();
            fingerprintCache = null;
        }
        dirtyLodKeys.clear();
        if (mesherWorld == null && pendingMesherWorld == null && renderGenerationService == null
                && modelBakery == null && blazeModelStore == null && pendingMeshFingerprints.isEmpty()
                && preparedLodMeshes.isEmpty()) {
            return;
        }
        mesherGeneration++;
        atlasReadbackPending = false;
        pendingMesherWorld = null;
        if (renderGenerationService != null) {
            renderGenerationService.shutdown();
            renderGenerationService = null;
        }
        if (mesherWorld != null) {
            mesherWorld.getMapper().setBiomeCallback(null);
        }
        if (modelBakery != null) {
            modelBakery.shutdown();
            modelBakery = null;
            blazeModelStore = null; // ModelBakerySubsystem owns and freed it.
        } else if (blazeModelStore != null) {
            blazeModelStore.free();
            blazeModelStore = null;
        }
        PreparedLodMesh prepared;
        while ((prepared = preparedLodMeshes.poll()) != null) {
            preparedLodMeshBytes.addAndGet(-prepared.geometryBytes());
            prepared.mesh().close();
        }
        preparedLodMeshBytes.set(0L);
        if (benchmark != null) {
            for (long key : pendingMeshFingerprints.keySet()) benchmarkFinished(key, "mesher-reset", 0);
        }
        pendingMeshFingerprints.clear();
        budgetDeferredMeshes.clear();
        updateGeometryBudgetState();
        if (mesherWorld != null) {
            mesherWorld.releaseRef();
            mesherWorld = null;
        }
    }

    // Object identity also protects a successor whose world fingerprint happens to be equal.
    private static final class PendingLodMesh {
        final long fingerprint;
        PendingLodMesh(long fingerprint) { this.fingerprint = fingerprint; }
    }

    private record PreparedLodMesh(long fingerprint, long textureVersion, long geometryBytes, Blaze3dSectionMesh mesh,
                                   Blaze3dBenchmark session, Blaze3dBenchmark.Request request, PendingLodMesh pending) {
        void finished(String outcome, long bytes) {
            if (this.session != null) this.session.finished(this.request, outcome, bytes);
        }
    }

    private record BudgetDeferredMesh(long fingerprint, long geometryBytes, long retryFrame) {
    }

    private static final class CapturedAtlasTextureReader extends IAtlasTextureReader {
        private final int[] pixels;
        private final int width;
        private final int height;

        private CapturedAtlasTextureReader(int[] pixels, int width, int height) {
            this.pixels = pixels;
            this.width = width;
            this.height = height;
        }

        @Override
        public int[] read(GpuTexture atlas, int requestedWidth, int requestedHeight) {
            if (requestedWidth != this.width || requestedHeight != this.height) {
                throw new IllegalStateException("Block atlas changed size during readback: "
                        + requestedWidth + "x" + requestedHeight + " != " + this.width + "x" + this.height);
            }
            return this.pixels;
        }
    }

    private static LodGridKey createGridKey(CameraTransform camera) {
        int lodLevel = WorldEngine.MAX_LOD_LAYER;
        int sectionSize = sectionSize(lodLevel);
        int centerX = Math.floorDiv((int) Math.floor(camera.x), sectionSize);
        int centerZ = Math.floorDiv((int) Math.floor(camera.z), sectionSize);
        int minY = Minecraft.getInstance().level.getMinSectionY() >> (lodLevel + 1);
        int maxY = (Minecraft.getInstance().level.getMaxSectionY() - 1) >> (lodLevel + 1);
        int radius = Math.max(1, (int) Math.ceil((VoxyConfig.CONFIG.sectionRenderDistance + 1.0f) * 512.0f / sectionSize));
        return new LodGridKey(lodLevel, centerX, centerZ, minY, maxY, radius);
    }

    private static void updateZoomRetention(ChunkRenderMatrices matrices, CameraTransform camera) {
        // Compare projection magnification with the configured FOV, so a deliberately small
        // normal FOV is not mistaken for a temporary zoom. Hysteresis tolerates FOV animation.
        double normalScale = 1.0 / Math.tan(Math.toRadians(Minecraft.getInstance().options.fov().get()) * 0.5);
        double magnification = Math.abs(matrices.projection().m11()) / normalScale;
        boolean zooming = magnification > (zoomRetentionActive ? 1.10 : 1.25);
        if (zooming && !zoomRetentionActive) {
            preZoomSelection = selectedLodSections;
            preZoomCameraX = camera.x;
            preZoomCameraY = camera.y;
            preZoomCameraZ = camera.z;
            preZoomSubdivision = VoxyConfig.CONFIG.subDivisionSize;
            preZoomMinimumLevel = minimumLodLevel;
            zoomRetainedKeys.clear();
            for (LodSectionMesh mesh : lodMeshes.values()) {
                if (isActiveRenderMesh(mesh.coordinate().key()) && isNearZoomCamera(mesh.coordinate(), camera)) {
                    zoomRetainedKeys.add(mesh.coordinate().key());
                }
            }
            // Do not finish an obsolete normal-FOV traversal after zoom has already started.
            pendingLodSelection = null;
            lastLodSelectionFrame = Long.MIN_VALUE;
        }
        zoomRetainedKeys.removeIf(key -> {
            LodSectionMesh mesh = lodMeshes.get(key);
            return mesh == null || !isNearZoomCamera(mesh.coordinate(), camera);
        });
        if (!zooming && zoomRetentionActive) {
            pendingLodSelection = null;
            lastLodSelectionFrame = Long.MIN_VALUE;
            lodBudgetBackoffPending = false;
            budgetDeferredMeshes.clear();
            updateGeometryBudgetState();
            double dx = camera.x - preZoomCameraX;
            double dy = camera.y - preZoomCameraY;
            double dz = camera.z - preZoomCameraZ;
            if (!preZoomSelection.isEmpty() && dx * dx + dy * dy + dz * dz < 64.0
                    && preZoomSubdivision == VoxyConfig.CONFIG.subDivisionSize
                    && preZoomMinimumLevel == minimumLodLevel) {
                // Publish the previous hierarchy immediately; the normal-FOV traversal can
                // update it afterwards. Nearby meshes do not wait for meshing or GPU uploads.
                Set<Long> refinedParents = captureRefinedDrawAncestors(null);
                retainCoarseningCoverage(preZoomSelection);
                selectedLodSections = preZoomSelection;
                selectedLodSectionKeys = sectionKeys(selectedLodSections);
                prepareLodTransition(selectedLodSections, refinedParents);
                lodSelectionTransitionPending = true;
                nextLodSectionRefresh = 0;
                nextLodSectionValidation = 0;
                lastLodRefreshFrame = Long.MIN_VALUE;
            }
            preZoomSelection = List.of();
            // Keep pins until the replacement normal-FOV selection has been published.
        }
        zoomRetentionActive = zooming;
    }

    private static boolean isNearZoomCamera(LodSectionCoordinate coordinate, CameraTransform camera) {
        int size = sectionSize(WorldEngine.getLevel(coordinate.key()));
        double x = coordinate.x() * (double) size;
        double y = coordinate.y() * (double) size;
        double z = coordinate.z() * (double) size;
        double dx = Math.max(Math.max(x - camera.x, camera.x - x - size), 0.0);
        double dy = Math.max(Math.max(y - camera.y, camera.y - y - size), 0.0);
        double dz = Math.max(Math.max(z - camera.z, camera.z - z - size), 0.0);
        return dx * dx + dy * dy + dz * dz <= ZOOM_RETAIN_DISTANCE * ZOOM_RETAIN_DISTANCE;
    }

    private static void updateLodSelection(WorldEngine world,
                                           ChunkRenderMatrices matrices,
                                           CameraTransform camera,
                                           int viewportWidth,
                                           int viewportHeight,
                                           VanillaRenderBoundary vanillaBoundary) {
        int vanillaRenderDistance = vanillaBoundary.radius();
        Matrix4f viewProjection = createViewProjection(matrices);
        if (pendingLodSelection != null) {
            double dx = camera.x - publishedLodCameraX;
            double dy = camera.y - publishedLodCameraY;
            double dz = camera.z - publishedLodCameraZ;
            if (!lodBudgetBackoffPending && publishedLodViewProjection != null
                    && dx * dx + dy * dy + dz * dz < 64.0
                    && selectionViewDirectionDot(viewProjection, publishedLodViewProjection) > 0.985
                    && selectionViewDirectionDot(viewProjection, pendingLodSelection.viewProjection()) < 0.96) {
                // The camera returned before traversal finished: discard the obsolete view.
                pendingLodSelection = null;
                lastLodSelectionFrame = Long.MIN_VALUE;
            } else {
                advanceLodSelection(pendingLodSelection);
                return;
            }
        }

        boolean retainLocalDetail = !lodBudgetBackoffPending
                && lastSubdivisionSize == VoxyConfig.CONFIG.subDivisionSize
                && lastLodSelectionMinimumLevel == minimumLodLevel;
        long hierarchyStart = profileNow();
        boolean hierarchyAvailable = lastLodSelectionFrame != Long.MIN_VALUE
                && pollHierarchyAvailability(world, viewProjection, camera,
                viewportWidth, viewportHeight, vanillaBoundary);
        benchmarkStage(Blaze3dBenchmark.Stage.HIERARCHY, hierarchyStart);
        String invalidationReason = hierarchyAvailable ? "hierarchy-available" : "initial";
        if (lastLodSelectionFrame != Long.MIN_VALUE) {
            double dx = camera.x - lastLodSelectionX;
            double dy = camera.y - lastLodSelectionY;
            double dz = camera.z - lastLodSelectionZ;
            boolean cameraMoved = dx * dx + dy * dy + dz * dz >= LOD_SELECTION_MOVEMENT_BLOCKS * LOD_SELECTION_MOVEMENT_BLOCKS;
            boolean viewChanged = lastLodSelectionViewProjection == null
                    || viewParametersChanged(lastLodSelectionViewProjection, viewProjection);
            boolean viewportChanged = lastLodSelectionViewportWidth != viewportWidth
                    || lastLodSelectionViewportHeight != viewportHeight;
            boolean vanillaBoundaryChanged = lastVanillaRenderDistance != vanillaRenderDistance
                    || lastVanillaBoundaryKey == null
                    || !lastVanillaBoundaryKey.equals(vanillaBoundary.key());
            boolean subdivisionChanged = lastSubdivisionSize != VoxyConfig.CONFIG.subDivisionSize;
            boolean settingsChanged = subdivisionChanged
                    || lastLodSelectionMinimumLevel != minimumLodLevel;
            if (!cameraMoved && !viewChanged && !viewportChanged && !vanillaBoundaryChanged
                    && !settingsChanged && !hierarchyAvailable) {
                return;
            }
            List<String> reasons = new ArrayList<>(7);
            if (cameraMoved) reasons.add("position");
            if (viewChanged) reasons.add("view");
            if (viewportChanged) reasons.add("viewport");
            if (vanillaBoundaryChanged) reasons.add("vanilla-boundary");
            if (settingsChanged) reasons.add("settings");
            if (hierarchyAvailable) reasons.add("hierarchy-available");
            invalidationReason = String.join("+", reasons);
            if (subdivisionChanged) {
                lodBudgetRootLimit = Integer.MAX_VALUE;
                lodBudgetSubdivisionScale = 1.0f;
                lodBudgetBackoffPending = false;
                budgetDeferredMeshes.clear();
                updateGeometryBudgetState();
            }
        }
        lastLodSelectionFrame = frameCount;
        lastLodSelectionX = camera.x;
        lastLodSelectionY = camera.y;
        lastLodSelectionZ = camera.z;
        lastSubdivisionSize = VoxyConfig.CONFIG.subDivisionSize;
        lastLodSelectionMinimumLevel = minimumLodLevel;
        lastVanillaRenderDistance = vanillaRenderDistance;
        lastLodSelectionViewportWidth = viewportWidth;
        lastLodSelectionViewportHeight = viewportHeight;
        lastLodSelectionViewProjection = new Matrix4f(viewProjection);
        lastVanillaBoundaryKey = vanillaBoundary.key();

        LodSelectionTask selection = new LodSelectionTask(world, viewProjection, camera.x, camera.y, camera.z,
                viewportWidth, viewportHeight, vanillaBoundary,
                VoxyConfig.CONFIG.subDivisionSize * lodBudgetSubdivisionScale
                        * VoxyConfig.CONFIG.subDivisionSize * lodBudgetSubdivisionScale,
                new ArrayList<>(), frameCount, invalidationReason);
        if (retainLocalDetail) selection.retainedRefinements = captureRefinedDrawAncestors(camera);
        for (LodSectionCoordinate previous : selectedLodSections) {
            int level = WorldEngine.getLevel(previous.key());
            for (int ancestorLevel = level; ancestorLevel <= WorldEngine.MAX_LOD_LAYER; ancestorLevel++) {
                int shift = ancestorLevel - level;
                long ancestor = WorldEngine.getWorldSectionId(ancestorLevel,
                        Math.floorDiv(previous.x(), 1 << shift), Math.floorDiv(previous.y(), 1 << shift),
                        Math.floorDiv(previous.z(), 1 << shift));
                selection.previousDescendants.computeIfAbsent(ancestor, ignored -> new ArrayList<>()).add(previous);
            }
        }
        enqueueSelectionNodes(selection, budgetedRoots(camera));
        pendingLodSelection = selection;
        advanceLodSelection(pendingLodSelection);
    }

    private static double selectionViewDirectionDot(Matrix4f first, Matrix4f second) {
        double dot = first.m02() * second.m02() + first.m12() * second.m12() + first.m22() * second.m22();
        double lengthSquaredFirst = first.m02() * first.m02() + first.m12() * first.m12() + first.m22() * first.m22();
        double lengthSquaredSecond = second.m02() * second.m02() + second.m12() * second.m12() + second.m22() * second.m22();
        return dot / Math.sqrt(Math.max(1.0e-20, lengthSquaredFirst * lengthSquaredSecond));
    }

    private static List<LodSectionCoordinate> budgetedRoots(CameraTransform camera) {
        List<LodSectionCoordinate> roots = lodRenderGrid.sections();
        if (roots.size() <= lodBudgetRootLimit) return roots;
        return roots.stream().sorted(Comparator.comparingDouble(root ->
                distanceSquaredToCamera(root, camera.x, camera.y, camera.z)))
                .limit(lodBudgetRootLimit).toList();
    }

    private static void advanceLodSelection(LodSelectionTask selection) {
        long deadline = System.nanoTime() + LOD_SELECTION_BUDGET_NANOS;
        int processedThisFrame = 0;
        while (!selection.pending().isEmpty()
                && processedThisFrame < LOD_SELECTION_NODES_PER_FRAME
                && System.nanoTime() < deadline) {
            selectLodSection(selection, selection.pending().remove());
            processedThisFrame++;
            selection.processedNodes++;
        }

        boolean complete = selection.pending().isEmpty();
        int completedRing = complete ? WorldEngine.MAX_LOD_LAYER
                : lodRing(selection.pending().peek(), selection.cameraX(), selection.cameraZ(), selection.ringWidth) - 1;
        if (!complete && completedRing <= selection.publishedRing
                && frameCount - selection.lastPublishedFrame < LOD_SELECTION_PUBLISH_INTERVAL_FRAMES) return;
        selection.lastPublishedFrame = frameCount;
        selection.publishedRing = completedRing;
        List<LodSectionCoordinate> frontier = new ArrayList<>(selection.selected());
        if (!complete) {
            // Publish completed rings immediately, or a bounded partial frontier while a large
            // ring is still traversing. Preserve previous detail in unfinished branches.
            for (LodSectionCoordinate waiting : selection.pending()) {
                List<LodSectionCoordinate> previous = selection.previousDescendants.get(waiting.key());
                if (previous == null || previous.isEmpty()) frontier.add(waiting);
                else frontier.addAll(previous);
            }
        }
        frontier.sort(Comparator
                .comparingInt((LodSectionCoordinate node) -> lodRing(node, selection.cameraX(), selection.cameraZ(), selection.ringWidth))
                .thenComparingDouble(node -> distanceSquaredToCamera(node, selection.cameraX(), selection.cameraY(), selection.cameraZ())));
        List<LodSectionCoordinate> selected = List.copyOf(frontier);
        lastSelectionFrustumCulledNodes = selection.frustumCulledNodes;
        lastSelectionScreenTestedNodes = selection.screenTestedNodes;
        lastSelectionReason = selection.invalidationReason()
                + (complete ? "" : completedRing < 0 ? "+frontier" : "+ring-" + completedRing);
        publishedLodViewProjection = new Matrix4f(selection.viewProjection());
        publishedLodCameraX = selection.cameraX();
        publishedLodCameraY = selection.cameraY();
        publishedLodCameraZ = selection.cameraZ();
        lodSelectionRuns++;
        if (complete) {
            pendingLodSelection = null;
            lodBudgetBackoffPending = false;
        }
        // Timestamp the hierarchy that remained visible while this incremental selection ran.
        markActiveMeshesUsed();
        Set<Long> selectedKeys = sectionKeys(selected);
        boolean topologyChanged = !selectedKeys.equals(selectedLodSectionKeys);
        boolean priorityChanged = !selected.equals(selectedLodSections);
        benchmarkEvent("SELECTION_PUBLISHED", "frame=" + frameCount + " startedFrame=" + selection.startedFrame()
                + " reason=" + lastSelectionReason + " complete=" + complete + " processed=" + selection.processedNodes
                + " pending=" + selection.pending().size() + " selected=" + selected.size() + " topologyChanged=" + topologyChanged);
        if (topologyChanged) {
            lodTopologyChanges++;
            Set<Long> refinedParents = captureRefinedDrawAncestors(null);
            retainCoarseningCoverage(selected);
            selectedLodSections = selected;
            selectedLodSectionKeys = selectedKeys;
            prepareLodTransition(selected, refinedParents);
            nextLodSectionRefresh = 0;
            nextLodSectionValidation = 0;
            lastLodRefreshFrame = Long.MIN_VALUE;
            lodSelectionTransitionPending = !selectedLodSections.isEmpty();
            if (!lodSelectionTransitionPending) {
                retainMeshesInGrid(selectedLodSections);
            }
            Logger.info("Blaze3D dynamic LoD selection changed: sections=" + selectedLodSections.size()
                    + ", levels=" + formatLevelHistogram(selectedLodSections)
                    + ", nodes=" + selection.processedNodes
                    + ", frames=" + (frameCount - selection.startedFrame() + 1)
                    + ", reason=" + selection.invalidationReason()
                    + ", camera=" + Math.round(selection.cameraX()) + "," + Math.round(selection.cameraY()) + "," + Math.round(selection.cameraZ())
                    + ", viewport=" + selection.viewportWidth() + "x" + selection.viewportHeight()
                    + ", frustumCulled=" + selection.frustumCulledNodes
                    + ", screenTested=" + selection.screenTestedNodes
                    + ", vanillaVisible=" + visibleVanillaSections.size()
                    + ", sodiumDistance=" + Math.round(selection.vanillaBoundary().radius() / 16.0f)
                    + ", buildQueue=" + transitionBuildSections.size()
                    + ", ready=" + countReadySelectedSections()
                    + ", blockedParents=" + transitionPendingChildren.size()
                    + ", mode=" + lodModeDescription()
                    + ", subdivision=" + Math.round(Math.sqrt(selection.subdivisionArea())) + " px.");
        } else if (priorityChanged) {
            // Camera motion can reorder the same leaves. Update future validation priority without
            // restarting a transition whose geometry is already complete or in flight.
            selectedLodSections = selected;
            if (lodSelectionTransitionPending) {
                transitionBuildSections = orderLodBuildsByRing(transitionBuildSections);
                nextLodSectionRefresh = 0;
            }
            lodPriorityOnlyChanges++;
        }
        markActiveMeshesUsed();
        evictMeshesOutsideRenderGrid();
        if (!zoomRetentionActive) zoomRetainedKeys.clear();
        nextLodHierarchyRecheck = 0;
        if (complete && !topologyChanged && lodGeometryBudgetExhausted) {
            requestCoarserLodSelectionForBudget();
        }
    }

    private static boolean pollHierarchyAvailability(WorldEngine world,
                                                      Matrix4f viewProjection,
                                                      CameraTransform camera,
                                                      int viewportWidth,
                                                      int viewportHeight,
                                                      VanillaRenderBoundary vanillaBoundary) {
        if (selectedLodSections.isEmpty()) {
            return false;
        }

        LodSelectionTask probe = new LodSelectionTask(world, viewProjection,
                camera.x, camera.y, camera.z, viewportWidth, viewportHeight, vanillaBoundary,
                VoxyConfig.CONFIG.subDivisionSize * lodBudgetSubdivisionScale
                        * VoxyConfig.CONFIG.subDivisionSize * lodBudgetSubdivisionScale,
                new ArrayList<>(), frameCount, "hierarchy-probe");
        int sectionCount = selectedLodSections.size();
        int checks = Math.min(sectionCount, LOD_HIERARCHY_RECHECKS_PER_FRAME);
        long deadline = System.nanoTime() + 500_000L;
        for (int checked = 0; checked < checks && System.nanoTime() < deadline; checked++) {
            if (nextLodHierarchyRecheck >= sectionCount) {
                nextLodHierarchyRecheck = 0;
            }
            LodSectionCoordinate coordinate = selectedLodSections.get(nextLodHierarchyRecheck++);
            int lodLevel = WorldEngine.getLevel(coordinate.key());
            boolean minimumRequiresSubdivision = lodBudgetSubdivisionScale < MAX_LOD_BUDGET_SUBDIVISION_SCALE
                    && ((lodBudgetSubdivisionScale <= 1.0f && lodLevel > minimumLodLevel)
                    || lodLevel > lodRing(coordinate, camera.x, camera.z, probe.ringWidth));
            if (lodLevel == 0
                    || (!minimumRequiresSubdivision
                    && (isOutsideVoxyFrustum(coordinate, probe.frustum(),
                    probe.cameraX(), probe.cameraY(), probe.cameraZ())
                    || !shouldSubdivide(coordinate, probe)))
                    || !hasAvailableChildHierarchy(world, coordinate)) {
                continue;
            }
            lodHierarchyAvailabilityRefreshes++;
            return true;
        }
        return false;
    }

    private static boolean hasAvailableChildHierarchy(WorldEngine world, LodSectionCoordinate coordinate) {
        WorldSection section = benchmarkAcquire(world, coordinate.key());
        if (section == null) {
            return false;
        }
        byte children;
        try {
            children = section.getNonEmptyChildren();
        } finally {
            section.release();
        }
        if (children == 0) {
            return false;
        }

        int childLevel = WorldEngine.getLevel(coordinate.key()) - 1;
        for (int childY = 0; childY < 2; childY++) {
            for (int childZ = 0; childZ < 2; childZ++) {
                for (int childX = 0; childX < 2; childX++) {
                    int childIndex = WorldSection.getChildIndex(childX, childY, childZ);
                    if ((children & 1 << childIndex) == 0) {
                        continue;
                    }
                    long childKey = WorldEngine.getWorldSectionId(childLevel,
                            coordinate.x() * 2 + childX,
                            coordinate.y() * 2 + childY,
                            coordinate.z() * 2 + childZ);
                    WorldSection child = benchmarkAcquire(world, childKey);
                    if (child == null) {
                        return false;
                    }
                    child.release();
                }
            }
        }
        return true;
    }

    private static void selectLodSection(LodSelectionTask selection, LodSectionCoordinate coordinate) {
        WorldEngine world = selection.world();
        int lodLevel = WorldEngine.getLevel(coordinate.key());
        WorldSection section = benchmarkAcquire(world, coordinate.key());
        if (section == null) {
            return;
        }

        // Memory pressure takes precedence over a forced quality level. At the terminal backoff
        // even camera-plane intersections must stop refining or they can never converge.
        if (lodBudgetSubdivisionScale >= MAX_LOD_BUDGET_SUBDIVISION_SCALE) {
            selection.selected().add(coordinate);
            section.release();
            return;
        }
        int distanceLevel = lodRing(coordinate, selection.cameraX(), selection.cameraZ(), selection.ringWidth);
        boolean minimumRequiresSubdivision = (lodBudgetSubdivisionScale <= 1.0f && lodLevel > minimumLodLevel)
                || lodLevel > distanceLevel;
        boolean retainSubdivision = selection.retainedRefinements.contains(coordinate.key());
        byte children;
        try {
            if (!minimumRequiresSubdivision && !retainSubdivision && isOutsideVoxyFrustum(coordinate, selection.frustum(),
                    selection.cameraX(), selection.cameraY(), selection.cameraZ())) {
                // The native GPU traversal can discover a newly visible branch in the same frame.
                // Our CPU traversal is incremental, so retain this node as coarse omnidirectional
                // coverage. When the camera turns it is immediately drawable while a new selection
                // refines the branch from this LoD toward its screen-space target.
                selection.frustumCulledNodes++;
                selection.selected().add(coordinate);
                return;
            }
            if (lodLevel == 0) {
                selection.selected().add(coordinate);
                return;
            }
            children = section.getNonEmptyChildren();
        } finally {
            section.release();
        }

        if (children == 0 || (!minimumRequiresSubdivision && !retainSubdivision && !shouldSubdivide(coordinate, selection))) {
            selection.selected().add(coordinate);
            return;
        }

        List<LodSectionCoordinate> childSections = new ArrayList<>(8);
        boolean hasMissingChild = false;
        int childLevel = lodLevel - 1;
        for (int childY = 0; childY < 2; childY++) {
            for (int childZ = 0; childZ < 2; childZ++) {
                for (int childX = 0; childX < 2; childX++) {
                    int childIndex = WorldSection.getChildIndex(childX, childY, childZ);
                    if ((children & 1 << childIndex) == 0) {
                        continue;
                    }
                    int childSectionX = coordinate.x() * 2 + childX;
                    int childSectionY = coordinate.y() * 2 + childY;
                    int childSectionZ = coordinate.z() * 2 + childZ;
                    long childKey = WorldEngine.getWorldSectionId(childLevel, childSectionX, childSectionY, childSectionZ);
                    WorldSection child = benchmarkAcquire(world, childKey);
                    if (child == null) {
                        hasMissingChild = true;
                        continue;
                    }
                    child.release();
                    childSections.add(new LodSectionCoordinate(childKey, childSectionX, childSectionY, childSectionZ));
                }
            }
        }
        if (hasMissingChild || childSections.isEmpty()) {
            // A parent is valid coverage until all of its advertised children are available.
            // Removing it creates the persistent sky holes seen during asynchronous imports.
            selection.selected().add(coordinate);
            return;
        }
        enqueueSelectionNodes(selection, childSections);
    }

    private static double lodRingWidth(float subdivisionArea) {
        return Math.max(32.0, Math.min(512.0, 256.0 * 64.0 / Math.sqrt(subdivisionArea)));
    }

    private static double horizontalSectionDistance(LodSectionCoordinate coordinate, double cameraX, double cameraZ) {
        int size = sectionSize(WorldEngine.getLevel(coordinate.key()));
        double x = coordinate.x() * (double) size;
        double z = coordinate.z() * (double) size;
        double dx = Math.max(Math.max(x - cameraX, cameraX - x - size), 0.0);
        double dz = Math.max(Math.max(z - cameraZ, cameraZ - z - size), 0.0);
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static int lodRing(LodSectionCoordinate coordinate, double cameraX, double cameraZ, double width) {
        double distance = horizontalSectionDistance(coordinate, cameraX, cameraZ);
        return Blaze3dLodStreaming.selectionRing(distance, width, WorldEngine.MAX_LOD_LAYER);
    }

    private static void enqueueSelectionNodes(LodSelectionTask selection,
                                              List<LodSectionCoordinate> coordinates) {
        // One global frontier: never finish an entire distant root before visiting a nearer
        // branch in another root. Visibility only breaks ties within the same distance ring.
        selection.pending().addAll(coordinates);
    }

    private static boolean shouldSubdivide(LodSectionCoordinate coordinate, LodSelectionTask selection) {
        int sectionSize = sectionSize(WorldEngine.getLevel(coordinate.key()));
        double baseX = coordinate.x() * (double) sectionSize - selection.cameraX();
        double baseY = coordinate.y() * (double) sectionSize - selection.cameraY();
        double baseZ = coordinate.z() * (double) sectionSize - selection.cameraZ();
        Matrix4f mvp = selection.viewProjection();

        double baseClipX = mvp.m00() * baseX + mvp.m10() * baseY + mvp.m20() * baseZ + mvp.m30();
        double baseClipY = mvp.m01() * baseX + mvp.m11() * baseY + mvp.m21() * baseZ + mvp.m31();
        double baseClipW = mvp.m03() * baseX + mvp.m13() * baseY + mvp.m23() * baseZ + mvp.m33();
        double axisXClipX = mvp.m00() * sectionSize;
        double axisXClipY = mvp.m01() * sectionSize;
        double axisXClipW = mvp.m03() * sectionSize;
        double axisYClipX = mvp.m10() * sectionSize;
        double axisYClipY = mvp.m11() * sectionSize;
        double axisYClipW = mvp.m13() * sectionSize;
        double axisZClipX = mvp.m20() * sectionSize;
        double axisZClipY = mvp.m21() * sectionSize;
        double axisZClipW = mvp.m23() * sectionSize;

        double minimumW = Double.POSITIVE_INFINITY;
        double maximumW = Double.NEGATIVE_INFINITY;
        for (int corner = 0; corner < 8; corner++) {
            double clipX = baseClipX;
            double clipY = baseClipY;
            double clipW = baseClipW;
            if ((corner & 1) != 0) {
                clipX += axisXClipX;
                clipY += axisXClipY;
                clipW += axisXClipW;
            }
            if ((corner & 2) != 0) {
                clipX += axisYClipX;
                clipY += axisYClipY;
                clipW += axisYClipW;
            }
            if ((corner & 4) != 0) {
                clipX += axisZClipX;
                clipY += axisZClipY;
                clipW += axisZClipW;
            }
            if (Math.abs(clipW) < 1.0e-7) {
                // The box crosses the camera plane. Treat it as maximally important instead of
                // allowing an undefined perspective divide to collapse the hierarchy.
                selection.screenTestedNodes++;
                return true;
            }
            minimumW = Math.min(minimumW, clipW);
            maximumW = Math.max(maximumW, clipW);
            selection.screenX[corner] = clipX / clipW * 0.5 + 0.5;
            selection.screenY[corner] = clipY / clipW * 0.5 + 0.5;
        }
        selection.screenTestedNodes++;
        if (minimumW < 0.0 && maximumW > 0.0) {
            return true;
        }

        double screenArea = projectedCornerArea(selection.screenX, selection.screenY, 0, 1, 2, 4)
                + projectedCornerArea(selection.screenX, selection.screenY, 7, 6, 5, 3);
        screenArea *= 0.5;
        return screenArea * selection.viewportWidth() * selection.viewportHeight() > selection.subdivisionArea();
    }

    private static double projectedCornerArea(double[] x, double[] y, int origin, int first, int second, int third) {
        double firstX = x[first] - x[origin];
        double firstY = y[first] - y[origin];
        double secondX = x[second] - x[origin];
        double secondY = y[second] - y[origin];
        double thirdX = x[third] - x[origin];
        double thirdY = y[third] - y[origin];
        return crossMagnitude(firstX, firstY, secondX, secondY)
                + crossMagnitude(firstX, firstY, thirdX, thirdY)
                + crossMagnitude(thirdX, thirdY, secondX, secondY);
    }

    private static double crossMagnitude(double firstX, double firstY, double secondX, double secondY) {
        return Math.abs(firstX * secondY - firstY * secondX);
    }

    private static boolean viewParametersChanged(Matrix4f previous, Matrix4f current) {
        // Ignore the final translation column: view bob and tiny temporal offsets do not warrant
        // rebuilding a 10k-node CPU selection. The projection scale and rotated axes still catch
        // FOV/aspect changes and real camera rotation.
        return Math.abs(previous.m00() - current.m00()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m01() - current.m01()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m02() - current.m02()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m03() - current.m03()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m10() - current.m10()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m11() - current.m11()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m12() - current.m12()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m13() - current.m13()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m20() - current.m20()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m21() - current.m21()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m22() - current.m22()) > LOD_SELECTION_MATRIX_EPSILON
                || Math.abs(previous.m23() - current.m23()) > LOD_SELECTION_MATRIX_EPSILON;
    }

    private static boolean isOutsideVoxyFrustum(LodSectionCoordinate coordinate,
                                                 FrustumIntersection frustum,
                                                 double cameraX,
                                                 double cameraY,
                                                 double cameraZ) {
        int size = sectionSize(WorldEngine.getLevel(coordinate.key()));
        float minimumX = (float) (coordinate.x() * (double) size - cameraX);
        float minimumY = (float) (coordinate.y() * (double) size - cameraY);
        float minimumZ = (float) (coordinate.z() * (double) size - cameraZ);
        return frustum.intersectAab(minimumX, minimumY, minimumZ,
                minimumX + size, minimumY + size, minimumZ + size, VOXY_FRUSTUM_PLANE_MASK) >= 0;
    }

    private static double distanceSquaredToCamera(LodSectionCoordinate coordinate, CameraTransform camera) {
        return distanceSquaredToCamera(coordinate, camera.x, camera.y, camera.z);
    }

    private static double distanceSquaredToCamera(LodSectionCoordinate coordinate, double cameraX, double cameraY, double cameraZ) {
        int sectionSize = sectionSize(WorldEngine.getLevel(coordinate.key()));
        double dx = (coordinate.x() + 0.5) * sectionSize - cameraX;
        double dy = (coordinate.y() + 0.5) * sectionSize - cameraY;
        double dz = (coordinate.z() + 0.5) * sectionSize - cameraZ;
        return dx * dx + dy * dy + dz * dz;
    }

    private static List<LodSectionCoordinate> findStoredSections(WorldEngine world, LodGridKey grid) {
        List<LodSectionCoordinate> sections = new ArrayList<>();
        try {
            world.storage.iteratePositions(grid.lodLevel(), key -> {
                int sectionX = WorldEngine.getX(key);
                int sectionY = WorldEngine.getY(key);
                int sectionZ = WorldEngine.getZ(key);
                if (isInsideGrid(grid, sectionX, sectionY, sectionZ)) {
                    sections.add(new LodSectionCoordinate(key, sectionX, sectionY, sectionZ));
                }
            });
        } catch (RuntimeException exception) {
            Logger.warn("Blaze3D LoD storage index is unavailable; probing the configured render grid instead: " + exception.getMessage());
            for (int sectionY = grid.minY(); sectionY <= grid.maxY(); sectionY++) {
                for (int sectionZ = grid.centerZ() - grid.radius(); sectionZ <= grid.centerZ() + grid.radius(); sectionZ++) {
                    for (int sectionX = grid.centerX() - grid.radius(); sectionX <= grid.centerX() + grid.radius(); sectionX++) {
                        if (isInsideGrid(grid, sectionX, sectionY, sectionZ)) {
                            sections.add(new LodSectionCoordinate(
                                    WorldEngine.getWorldSectionId(grid.lodLevel(), sectionX, sectionY, sectionZ),
                                    sectionX, sectionY, sectionZ));
                        }
                    }
                }
            }
        }
        sections.sort(Comparator.comparingLong(section -> sectionDistanceSquared(grid, section)));
        return sections;
    }

    private static boolean isInsideGrid(LodGridKey grid, int sectionX, int sectionY, int sectionZ) {
        if (sectionY < grid.minY() || sectionY > grid.maxY()) {
            return false;
        }
        long dx = sectionX - (long) grid.centerX();
        long dz = sectionZ - (long) grid.centerZ();
        return dx * dx + dz * dz <= (long) grid.radius() * grid.radius();
    }

    private static long sectionDistanceSquared(LodGridKey grid, LodSectionCoordinate section) {
        long dx = section.x() - (long) grid.centerX();
        long dz = section.z() - (long) grid.centerZ();
        return dx * dx + dz * dz;
    }

    private static void resetLodDiagnostics() {
        lodMeshBuildAttempts = 0;
        lodMeshUploads = 0;
        lodMeshUnchanged = 0;
        lodMeshMissingSections = 0;
        lodMeshEmpty = 0;
        peakLodGeometryBytes = lodGeometryBytes;
        lodGeometryBudgetRejections = 0;
        lodCacheEvictions = 0;
        lodGeometryBudgetExhausted = false;
        loggedLodGeometryBudgetExhaustion = false;
        lastOpaqueDrawCalls = 0;
        lastOpaqueVertices = 0;
        lastWaterDrawCalls = 0;
        lastWaterVertices = 0;
        lastSelectionFrustumCulledNodes = 0;
        lastSelectionScreenTestedNodes = 0;
        lodBranchHandoffs = 0;
        lodSelectionRuns = 0;
        lodTopologyChanges = 0;
        lodPriorityOnlyChanges = 0;
        lodHierarchyAvailabilityRefreshes = 0;
        lastSelectionReason = "none";
    }

    private static long computeNeighborhoodFingerprint(WorldEngine world, long key, Blaze3dBenchmark session) {
        long started = session == null || !session.active() ? 0 : System.nanoTime();
        int level = WorldEngine.getLevel(key), x = WorldEngine.getX(key), y = WorldEngine.getY(key), z = WorldEngine.getZ(key);
        int acquisitions = 1;
        try {
            long center = readSectionRevision(world, key);
            if (center == Long.MIN_VALUE) return Long.MIN_VALUE;
            long fingerprint = mixRevision(0x9E3779B97F4A7C15L, center);
            // Cortex samples diagonals too, notably for fluid corner heights.
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        acquisitions++;
                        fingerprint = mixRevision(fingerprint, readSectionRevision(world,
                                WorldEngine.getWorldSectionId(level, x + dx, y + dy, z + dz)));
                    }
                }
            }
            return fingerprint;
        } finally {
            if (started != 0 && session.active()) session.event("ASYNC_FINGERPRINT",
                    "key=" + key + " ns=" + (System.nanoTime() - started) + " acquisitions=" + acquisitions);
        }
    }

    private static long readSectionRevision(WorldEngine world, long key) {
        WorldSection section = world.acquireIfExists(key);
        if (section == null) return Long.MIN_VALUE;
        try { return section.getRenderRevision(); }
        finally { section.release(); }
    }

    private static long mixRevision(long hash, long revision) {
        return (hash ^ revision) * 0x100000001B3L;
    }

    private static long[] copySectionData(WorldEngine world, int lodLevel, int sectionX, int sectionY, int sectionZ) {
        WorldSection section = benchmarkAcquire(world, WorldEngine.getWorldSectionId(lodLevel, sectionX, sectionY, sectionZ));
        if (section == null) {
            return null;
        }
        try {
            return section.copyData();
        } finally {
            section.release();
        }
    }

    private static QuadCounts countModelQuads(SectionNeighborhood neighborhood,
                                              Mapper mapper,
                                              TextureAtlasSprite fallbackSprite,
                                              LodSectionCoordinate coordinate,
                                              int voxelSize,
                                              VanillaRenderBoundary vanillaBoundary) {
        int opaqueQuads = 0;
        int waterQuads = 0;
        for (int y = 0; y < 32; y++) {
            for (int z = 0; z < 32; z++) {
                for (int x = 0; x < 32; x++) {
                    long state = neighborhood.center()[WorldSection.getIndex(x, y, z)];
                    if (Mapper.isAir(state)) {
                        continue;
                    }
                    BlockRenderDefinition definition = getBlockRenderDefinition(mapper, Mapper.getBlockId(state), fallbackSprite);
                    opaqueQuads += countQuads(definition.unculledQuads(), false);
                    waterQuads += countQuads(definition.unculledQuads(), true);
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.DOWN, x, y - 1, z)) {
                        opaqueQuads += countQuads(definition.culledQuads(0), false);
                        waterQuads += countQuads(definition.culledQuads(0), true);
                    }
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.UP, x, y + 1, z)) {
                        opaqueQuads += countQuads(definition.culledQuads(1), false);
                        waterQuads += countQuads(definition.culledQuads(1), true);
                    }
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.WEST, x - 1, y, z)) {
                        opaqueQuads += countQuads(definition.culledQuads(2), false);
                        waterQuads += countQuads(definition.culledQuads(2), true);
                    }
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.EAST, x + 1, y, z)) {
                        opaqueQuads += countQuads(definition.culledQuads(3), false);
                        waterQuads += countQuads(definition.culledQuads(3), true);
                    }
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.NORTH, x, y, z - 1)) {
                        opaqueQuads += countQuads(definition.culledQuads(4), false);
                        waterQuads += countQuads(definition.culledQuads(4), true);
                    }
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.SOUTH, x, y, z + 1)) {
                        opaqueQuads += countQuads(definition.culledQuads(5), false);
                        waterQuads += countQuads(definition.culledQuads(5), true);
                    }
                    if (opaqueQuads + waterQuads >= MAX_LOD_QUAD_COUNT_PER_SECTION) {
                        return new QuadCounts(opaqueQuads, waterQuads);
                    }
                }
            }
        }
        return new QuadCounts(opaqueQuads, waterQuads);
    }

    private static int countQuads(List<ModelQuad> quads, boolean translucentOnly) {
        int count = 0;
        for (ModelQuad quad : quads) {
            if (quad.translucent() == translucentOnly) {
                count++;
            }
        }
        return count;
    }

    private static int emitModelQuads(BufferBuilder builder,
                                      SectionNeighborhood neighborhood,
                                      int sectionX, int sectionY, int sectionZ,
                                      int voxelSize,
                                      int maxQuads,
                                      Mapper mapper,
                                      TextureAtlasSprite fallbackSprite,
                                      LodSectionCoordinate coordinate,
                                      VanillaRenderBoundary vanillaBoundary,
                                      boolean translucentOnly) {
        int quads = 0;
        int sectionSize = SECTION_EDGE * voxelSize;
        float originX = sectionX * (float) sectionSize;
        float originY = sectionY * (float) sectionSize;
        float originZ = sectionZ * (float) sectionSize;
        for (int y = 0; y < 32; y++) {
            for (int z = 0; z < 32; z++) {
                for (int x = 0; x < 32; x++) {
                    long state = neighborhood.center()[WorldSection.getIndex(x, y, z)];
                    if (Mapper.isAir(state)) {
                        continue;
                    }

                    float blockX = originX + x * voxelSize;
                    float blockY = originY + y * voxelSize;
                    float blockZ = originZ + z * voxelSize;
                    BlockRenderDefinition definition = getBlockRenderDefinition(mapper, Mapper.getBlockId(state), fallbackSprite);
                    quads = emitQuads(builder, definition.unculledQuads(), neighborhood, x, y, z, state, mapper, blockX, blockY, blockZ, voxelSize,
                            brightestLight(neighborhood, x, y, z, state), translucentOnly, quads, maxQuads);
                    if (quads == maxQuads) return quads;
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.DOWN, x, y - 1, z)) quads = emitQuads(builder, definition.culledQuads(0), neighborhood, x, y, z, state, mapper, blockX, blockY, blockZ, voxelSize,
                            visibleFaceLight(state, getState(neighborhood, x, y - 1, z)), translucentOnly, quads, maxQuads);
                    if (quads == maxQuads) return quads;
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.UP, x, y + 1, z)) quads = emitQuads(builder, definition.culledQuads(1), neighborhood, x, y, z, state, mapper, blockX, blockY, blockZ, voxelSize,
                            visibleFaceLight(state, getState(neighborhood, x, y + 1, z)), translucentOnly, quads, maxQuads);
                    if (quads == maxQuads) return quads;
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.WEST, x - 1, y, z)) quads = emitQuads(builder, definition.culledQuads(2), neighborhood, x, y, z, state, mapper, blockX, blockY, blockZ, voxelSize,
                            visibleFaceLight(state, getState(neighborhood, x - 1, y, z)), translucentOnly, quads, maxQuads);
                    if (quads == maxQuads) return quads;
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.EAST, x + 1, y, z)) quads = emitQuads(builder, definition.culledQuads(3), neighborhood, x, y, z, state, mapper, blockX, blockY, blockZ, voxelSize,
                            visibleFaceLight(state, getState(neighborhood, x + 1, y, z)), translucentOnly, quads, maxQuads);
                    if (quads == maxQuads) return quads;
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.NORTH, x, y, z - 1)) quads = emitQuads(builder, definition.culledQuads(4), neighborhood, x, y, z, state, mapper, blockX, blockY, blockZ, voxelSize,
                            visibleFaceLight(state, getState(neighborhood, x, y, z - 1)), translucentOnly, quads, maxQuads);
                    if (quads == maxQuads) return quads;
                    if (shouldEmitCulledFace(neighborhood, mapper, definition, fallbackSprite, state, Direction.SOUTH, x, y, z + 1)) quads = emitQuads(builder, definition.culledQuads(5), neighborhood, x, y, z, state, mapper, blockX, blockY, blockZ, voxelSize,
                            visibleFaceLight(state, getState(neighborhood, x, y, z + 1)), translucentOnly, quads, maxQuads);
                    if (quads == maxQuads) return quads;
                }
            }
        }
        return quads;
    }

    private static boolean shouldEmitCulledFace(SectionNeighborhood neighborhood,
                                                Mapper mapper,
                                                BlockRenderDefinition current,
                                                TextureAtlasSprite fallbackSprite,
                                                long currentState,
                                                Direction direction,
                                                int x,
                                                int y,
                                                int z) {
        long neighborState = getState(neighborhood, x, y, z);
        if (Mapper.isAir(neighborState)) {
            return true;
        }
        BlockRenderDefinition neighbor = getBlockRenderDefinition(mapper, Mapper.getBlockId(neighborState), fallbackSprite);
        BlockState currentBlockState = mapper.getBlockStateFromBlockId(Mapper.getBlockId(currentState));
        BlockState neighborBlockState = mapper.getBlockStateFromBlockId(Mapper.getBlockId(neighborState));
        // Fluids occupy a separate surface within a block. They do not hide solid faces, but
        // adjacent fluid cells must still cull each other or every depth layer becomes visible.
        if (current.hasFluid() && neighbor.hasFluid()) {
            return false;
        }
        // Minecraft's own shape/skipRendering test handles adjacent full cubes as well as glass
        // and other same-material translucent blocks. It is much less conservative than the old
        // collision-cube approximation, which emitted nearly every underground interface.
        return Block.shouldRenderFace(currentBlockState, neighborBlockState, direction);
    }

    private static long getState(SectionNeighborhood neighborhood, int x, int y, int z) {
        if (x < 0) return getState(neighborhood.negativeX(), 31, y, z);
        if (x >= 32) return getState(neighborhood.positiveX(), 0, y, z);
        if (y < 0) return getState(neighborhood.negativeY(), x, 31, z);
        if (y >= 32) return getState(neighborhood.positiveY(), x, 0, z);
        if (z < 0) return getState(neighborhood.negativeZ(), x, y, 31);
        if (z >= 32) return getState(neighborhood.positiveZ(), x, y, 0);
        return neighborhood.center()[WorldSection.getIndex(x, y, z)];
    }

    private static long getState(long[] data, int x, int y, int z) {
        return data == null ? 0L : data[WorldSection.getIndex(x, y, z)];
    }

    private static int visibleFaceLight(long state, long neighborState) {
        // The original renderer assigns the adjacent voxel's light to exterior faces. Preserve
        // the block's contribution too for non-opaque and mip-mapped Voxy cells.
        return brightestLight(Mapper.getLightId(state), Mapper.getLightId(neighborState));
    }

    private static int brightestLight(SectionNeighborhood neighborhood, int x, int y, int z, long state) {
        int light = Mapper.getLightId(state);
        light = brightestLight(light, Mapper.getLightId(getState(neighborhood, x, y - 1, z)));
        light = brightestLight(light, Mapper.getLightId(getState(neighborhood, x, y + 1, z)));
        light = brightestLight(light, Mapper.getLightId(getState(neighborhood, x - 1, y, z)));
        light = brightestLight(light, Mapper.getLightId(getState(neighborhood, x + 1, y, z)));
        light = brightestLight(light, Mapper.getLightId(getState(neighborhood, x, y, z - 1)));
        return brightestLight(light, Mapper.getLightId(getState(neighborhood, x, y, z + 1)));
    }

    private static int brightestLight(int first, int second) {
        int blockLight = Math.max(first >>> 4 & 0xF, second >>> 4 & 0xF);
        int skyLight = Math.max(first & 0xF, second & 0xF);
        return blockLight << 4 | skyLight;
    }

    private static int emitQuads(BufferBuilder builder,
                                 List<ModelQuad> quads,
                                 SectionNeighborhood neighborhood,
                                 int cellX,
                                 int cellY,
                                 int cellZ,
                                 long state,
                                 Mapper mapper,
                                 float blockX,
                                 float blockY,
                                 float blockZ,
                                 int voxelSize,
                                 int packedLight,
                                 boolean translucentOnly,
                                 int emitted,
                                 int maxQuads) {
        for (ModelQuad quad : quads) {
            if (quad.translucent() != translucentOnly) {
                continue;
            }
            if (quad.fluidTint()) {
                quad = createFluidQuad(neighborhood, mapper, state, cellX, cellY, cellZ, quad.direction());
            }
            int color = quad.tinted()
                    ? resolveTintColor(mapper, Mapper.getBlockId(state), Mapper.getBiomeId(state), quad.tintIndex(), quad.fluidTint(), blockX, blockY, blockZ)
                    : 0xFFFFFF;
            color = shadeColor(color, quad.direction());
            addModelQuad(builder, quad, blockX, blockY, blockZ, voxelSize, color, quad.fluidTint() ? 204 : 255, packedLight,
                    quad.shaded() ? cornerAmbientOcclusion(neighborhood, mapper, cellX, cellY, cellZ, quad) : NO_CORNER_OCCLUSION);
            if (++emitted == maxQuads) {
                return emitted;
            }
        }
        return emitted;
    }

    private static BlockRenderDefinition getBlockRenderDefinition(Mapper mapper, int blockId, TextureAtlasSprite fallbackSprite) {
        BlockRenderDefinition cached = blockRenderDefinitions.get(blockId);
        if (cached != null) {
            return cached;
        }

        List<ModelQuad> unculled = new ArrayList<>();
        List<ModelQuad>[] culled = createQuadBuckets();
        BlockState state = null;
        try {
            state = mapper.getBlockStateFromBlockId(blockId);
            if (state.getBlock() instanceof LiquidBlock) {
                addFluidCube(culled, state);
            } else {
                if (state.getRenderShape() != RenderShape.INVISIBLE) {
                    var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
                    List<BlockStateModelPart> parts = new ArrayList<>();
                    model.collectParts(new SingleThreadedRandomSource(blockId * 0x9E3779B9L), parts);
                    for (BlockStateModelPart part : parts) {
                        for (int face = 0; face < 6; face++) {
                            for (BakedQuad quad : part.getQuads(faceToDirection(face))) {
                                culled[face].add(toModelQuad(quad));
                            }
                        }
                        for (BakedQuad quad : part.getQuads(null)) {
                            unculled.add(toModelQuad(quad));
                        }
                    }
                }
                // Waterlogged vegetation and decorations still own a fluid surface.
                if (!state.getFluidState().isEmpty()) {
                    addFluidCube(culled, state);
                }
            }
        } catch (RuntimeException exception) {
            Logger.warn("Blaze3D LoD model lookup failed for Voxy block id=" + blockId
                    + "; using the particle-texture cube: " + exception.getMessage());
        }

        if (unculled.isEmpty() && allBucketsEmpty(culled)) {
            addFallbackCube(culled, fallbackSprite);
        }
        boolean fullCubeModel = isFullCubeModel(unculled, culled);
        boolean occludesNeighbors = state != null && Minecraft.getInstance().level != null && state.getFluidState().isEmpty()
                && state.canOcclude() && state.isCollisionShapeFullBlock(Minecraft.getInstance().level, BlockPos.ZERO)
                && fullCubeModel;
        BlockRenderDefinition definition = new BlockRenderDefinition(unculled, culled,
                state != null && !state.getFluidState().isEmpty(), occludesNeighbors);
        blockRenderDefinitions.put(blockId, definition);
        logMaterialDefinition(blockId, state, definition);
        return definition;
    }

    @SuppressWarnings("unchecked")
    private static List<ModelQuad>[] createQuadBuckets() {
        List<ModelQuad>[] buckets = (List<ModelQuad>[]) new List<?>[6];
        for (int index = 0; index < buckets.length; index++) {
            buckets[index] = new ArrayList<>();
        }
        return buckets;
    }

    private static boolean allBucketsEmpty(List<ModelQuad>[] buckets) {
        for (List<ModelQuad> bucket : buckets) {
            if (!bucket.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static boolean isFullCubeModel(List<ModelQuad> unculled, List<ModelQuad>[] culled) {
        if (!unculled.isEmpty()) {
            return false;
        }
        for (int face = 0; face < 6; face++) {
            boolean hasFullFace = false;
            for (ModelQuad quad : culled[face]) {
                if (isUnitCubeFace(quad.positions(), face)) {
                    hasFullFace = true;
                } else {
                    return false;
                }
            }
            if (!hasFullFace) {
                return false;
            }
        }
        return true;
    }

    private static boolean isUnitCubeFace(float[] positions, int face) {
        float[] expected = UNIT_CUBE_FACE_POSITIONS[face];
        if (positions.length != expected.length) {
            return false;
        }
        for (int vertex = 0; vertex < 4; vertex++) {
            int positionOffset = vertex * 3;
            boolean matchesCubeCorner = false;
            for (int expectedVertex = 0; expectedVertex < 4; expectedVertex++) {
                int expectedOffset = expectedVertex * 3;
                if (Math.abs(positions[positionOffset] - expected[expectedOffset]) <= 0.0001f
                        && Math.abs(positions[positionOffset + 1] - expected[expectedOffset + 1]) <= 0.0001f
                        && Math.abs(positions[positionOffset + 2] - expected[expectedOffset + 2]) <= 0.0001f) {
                    matchesCubeCorner = true;
                    break;
                }
            }
            if (!matchesCubeCorner) {
                return false;
            }
        }
        return true;
    }

    private static ModelQuad toModelQuad(BakedQuad quad) {
        float[] positions = new float[12];
        float[] uvs = new float[8];
        for (int index = 0; index < 4; index++) {
            var position = quad.position(index);
            positions[index * 3] = position.x();
            positions[index * 3 + 1] = position.y();
            positions[index * 3 + 2] = position.z();
            long packedUv = quad.packedUV(index);
            // FaceBakery has already translated these model UVs into atlas coordinates.
            uvs[index * 2] = UVPair.unpackU(packedUv);
            uvs[index * 2 + 1] = UVPair.unpackV(packedUv);
        }
        return new ModelQuad(positions, uvs, quad.materialInfo().isTinted(), quad.materialInfo().tintIndex(), quad.direction(),
//? if MC_26_3
                quad.materialInfo().layer() == ChunkSectionLayer.TRANSLUCENT, false, quad.materialInfo().shadeDirectionOverride() == null);
//? else
                quad.materialInfo().layer() == ChunkSectionLayer.TRANSLUCENT, false, quad.materialInfo().shade());
//? endif
    }

    private static void addFallbackCube(List<ModelQuad>[] culled, TextureAtlasSprite sprite) {
        for (int face = 0; face < 6; face++) {
            culled[face].add(cubeQuad(sprite, faceToDirection(face), UNIT_CUBE_FACE_POSITIONS[face]));
        }
    }

    private static void addFluidCube(List<ModelQuad>[] culled, BlockState state) {
        FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(state.getFluidState());
        TextureAtlasSprite stillSprite = fluidModel.stillMaterial().sprite();
        TextureAtlasSprite flowingSprite = fluidModel.flowingMaterial().sprite();
        // The cached definitions only classify fluid faces. Their sprite and the four top-edge
        // heights are resolved from the neighboring Voxy cells when the section is built.
        culled[0].add(cubeQuad(stillSprite, Direction.DOWN, true, 0, UNIT_CUBE_FACE_POSITIONS[0]));
        culled[1].add(cubeQuad(stillSprite, Direction.UP, true, 0, UNIT_CUBE_FACE_POSITIONS[1]));
        culled[2].add(cubeQuad(flowingSprite, Direction.WEST, true, 0, UNIT_CUBE_FACE_POSITIONS[2]));
        culled[3].add(cubeQuad(flowingSprite, Direction.EAST, true, 0, UNIT_CUBE_FACE_POSITIONS[3]));
        culled[4].add(cubeQuad(flowingSprite, Direction.NORTH, true, 0, UNIT_CUBE_FACE_POSITIONS[4]));
        culled[5].add(cubeQuad(flowingSprite, Direction.SOUTH, true, 0, UNIT_CUBE_FACE_POSITIONS[5]));
    }

    private static ModelQuad createFluidQuad(SectionNeighborhood neighborhood,
                                             Mapper mapper,
                                             long state,
                                             int cellX,
                                             int cellY,
                                             int cellZ,
                                             Direction direction) {
        FluidState fluidState = mapper.getBlockStateFromBlockId(Mapper.getBlockId(state)).getFluidState();
        FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluidState);
        float[] positions = UNIT_CUBE_FACE_POSITIONS[directionToFace(direction)].clone();
        for (int vertex = 0; vertex < 4; vertex++) {
            int offset = vertex * 3;
            if (positions[offset + 1] != 0.0f) {
                positions[offset + 1] = fluidCornerHeight(neighborhood, mapper, fluidState, cellX, cellY, cellZ,
                        positions[offset] == 0.0f ? 0 : 1, positions[offset + 2] == 0.0f ? 0 : 1);
            }
        }
        if (direction == Direction.UP) {
            return createFluidTopQuad(neighborhood, mapper, fluidState, cellX, cellY, cellZ, fluidModel, positions);
        }
        return cubeQuad(fluidModel.flowingMaterial().sprite(), direction, true, 0, positions);
    }

    private static ModelQuad createFluidTopQuad(SectionNeighborhood neighborhood,
                                                Mapper mapper,
                                                FluidState fluidState,
                                                int cellX,
                                                int cellY,
                                                int cellZ,
                                                FluidModel fluidModel,
                                                float[] positions) {
        Vec3 flow = fluidState.getFlow(new VoxyFluidGetter(neighborhood, mapper, cellX, cellY, cellZ), BlockPos.ZERO);
        if (flow.x == 0.0 && flow.z == 0.0) {
            return cubeQuad(fluidModel.stillMaterial().sprite(), Direction.UP, true, 0, positions);
        }

        // Match FluidRenderer: the flowing sprite is rotated around its centre by FluidState#getFlow.
        float angle = (float) Math.atan2(flow.z, flow.x) - (float) (Math.PI / 2.0);
        float sin = (float) Math.sin(angle) * 0.25f;
        float cos = (float) Math.cos(angle) * 0.25f;
        TextureAtlasSprite sprite = fluidModel.flowingMaterial().sprite();
        float[] uvs = {
                sprite.getU(0.5f - cos + sin), sprite.getV(0.5f + cos + sin),
                sprite.getU(0.5f + cos + sin), sprite.getV(0.5f + cos - sin),
                sprite.getU(0.5f + cos - sin), sprite.getV(0.5f - cos - sin),
                sprite.getU(0.5f - cos - sin), sprite.getV(0.5f - cos + sin)
        };
        return new ModelQuad(positions, uvs, true, 0, Direction.UP, true, true, false);
    }

    private static float fluidCornerHeight(SectionNeighborhood neighborhood,
                                           Mapper mapper,
                                           FluidState expectedFluid,
                                           int cellX,
                                           int cellY,
                                           int cellZ,
                                           int cornerX,
                                           int cornerZ) {
        int offsetX = cornerX == 0 ? -1 : 1;
        int offsetZ = cornerZ == 0 ? -1 : 1;
        float center = fluidHeight(neighborhood, mapper, expectedFluid, cellX, cellY, cellZ);
        if (center >= 1.0f) {
            return 1.0f;
        }
        float alongX = fluidHeight(neighborhood, mapper, expectedFluid, cellX + offsetX, cellY, cellZ);
        float alongZ = fluidHeight(neighborhood, mapper, expectedFluid, cellX, cellY, cellZ + offsetZ);
        if (alongX >= 1.0f || alongZ >= 1.0f) {
            return 1.0f;
        }

        // This is FluidRenderer#calculateAverageHeight.  Its high-water weighting is what keeps
        // a flowing surface joined to an adjacent source block instead of leaving a visible seam.
        float[] weighted = new float[2];
        if (alongX > 0.0f || alongZ > 0.0f) {
            float diagonal = fluidHeight(neighborhood, mapper, expectedFluid, cellX + offsetX, cellY, cellZ + offsetZ);
            if (diagonal >= 1.0f) {
                return 1.0f;
            }
            addWeightedFluidHeight(weighted, diagonal);
        }
        addWeightedFluidHeight(weighted, center);
        addWeightedFluidHeight(weighted, alongX);
        addWeightedFluidHeight(weighted, alongZ);
        return weighted[1] == 0.0f ? expectedFluid.getOwnHeight() : weighted[0] / weighted[1];
    }

    private static float fluidHeight(SectionNeighborhood neighborhood,
                                     Mapper mapper,
                                     FluidState expectedFluid,
                                     int cellX,
                                     int cellY,
                                     int cellZ) {
        BlockState state = mapper.getBlockStateFromBlockId(Mapper.getBlockId(getState(neighborhood, cellX, cellY, cellZ)));
        FluidState sample = state.getFluidState();
//? if MC_26_4
        if ((expectedFluid.getType() == sample.getType())) {
//? else
        if (expectedFluid.getType().isSame(sample.getType())) {
//? endif
            FluidState above = mapper.getBlockStateFromBlockId(Mapper.getBlockId(
                    getState(neighborhood, cellX, cellY + 1, cellZ))).getFluidState();
//? if MC_26_4
            return (expectedFluid.getType() == above.getType()) ? 1.0f : sample.getOwnHeight();
//? else
            return expectedFluid.getType().isSame(above.getType()) ? 1.0f : sample.getOwnHeight();
//? endif
        }
        return state.isSolid() ? -1.0f : 0.0f;
    }

    private static void addWeightedFluidHeight(float[] weighted, float height) {
        if (height >= 0.8f) {
            weighted[0] += height * 10.0f;
            weighted[1] += 10.0f;
        } else if (height >= 0.0f) {
            weighted[0] += height;
            weighted[1] += 1.0f;
        }
    }

    private static ModelQuad cubeQuad(TextureAtlasSprite sprite, Direction direction, float... positions) {
        return cubeQuad(sprite, direction, false, 0, positions);
    }

    private static ModelQuad cubeQuad(TextureAtlasSprite sprite,
                                      Direction direction,
                                      boolean tinted,
                                      int tintIndex,
                                      float... positions) {
        if (positions.length != 12) {
            throw new IllegalArgumentException("Expected four cube vertices for " + direction
                    + ", got " + positions.length + " position coordinates.");
        }
        return new ModelQuad(positions, new float[]{
                sprite.getU(0), sprite.getV(1), sprite.getU(1), sprite.getV(1),
                sprite.getU(1), sprite.getV(0), sprite.getU(0), sprite.getV(0)}, tinted, tintIndex, direction, tinted, tinted, false);
    }

    private static void logMaterialDefinition(int blockId, @Nullable BlockState state, BlockRenderDefinition definition) {
        if (loggedMaterialDefinitions >= MATERIAL_LOG_LIMIT) {
            return;
        }
        loggedMaterialDefinitions++;
        int quadCount = definition.unculledQuads().size();
        for (int face = 0; face < 6; face++) {
            quadCount += definition.culledQuads(face).size();
        }
        Logger.info("Blaze3D LoD material " + loggedMaterialDefinitions + "/" + MATERIAL_LOG_LIMIT
                + ": blockId=" + blockId
                + ", state=" + state
                + ", fluid=" + (state != null && state.getBlock() instanceof LiquidBlock)
                + ", quads=" + quadCount
                + ", uvSpace=atlas, alphaMode=" + (definition.hasFluid() ? "split-water" : "opaque") + ".");
    }

    private static Direction faceToDirection(int face) {
        return switch (face) {
            case 0 -> Direction.DOWN;
            case 1 -> Direction.UP;
            case 2 -> Direction.WEST;
            case 3 -> Direction.EAST;
            case 4 -> Direction.NORTH;
            case 5 -> Direction.SOUTH;
            default -> throw new IllegalArgumentException("Unknown cube face " + face);
        };
    }

    private static int directionToFace(Direction direction) {
        return switch (direction) {
            case DOWN -> 0;
            case UP -> 1;
            case WEST -> 2;
            case EAST -> 3;
            case NORTH -> 4;
            case SOUTH -> 5;
        };
    }

    private static void addModelQuad(BufferBuilder builder,
                                     ModelQuad quad,
                                     float blockX,
                                     float blockY,
                                     float blockZ,
                                     int voxelSize,
                                     int color,
                                     int alpha,
                                     int packedLight,
                                     float[] cornerOcclusion) {
        int red = color >> 16 & 0xFF;
        int green = color >> 8 & 0xFF;
        int blue = color & 0xFF;
        addModelVertex(builder, quad, 0, blockX, blockY, blockZ, voxelSize, red, green, blue, alpha, packedLight, cornerOcclusion[0]);
        addModelVertex(builder, quad, 1, blockX, blockY, blockZ, voxelSize, red, green, blue, alpha, packedLight, cornerOcclusion[1]);
        addModelVertex(builder, quad, 2, blockX, blockY, blockZ, voxelSize, red, green, blue, alpha, packedLight, cornerOcclusion[2]);
        addModelVertex(builder, quad, 3, blockX, blockY, blockZ, voxelSize, red, green, blue, alpha, packedLight, cornerOcclusion[3]);
    }

    private static void addModelVertex(BufferBuilder builder,
                                       ModelQuad quad,
                                       int vertex,
                                       float blockX,
                                       float blockY,
                                       float blockZ,
                                       int voxelSize,
                                       int red,
                                       int green,
                                       int blue,
                                       int alpha,
                                       int packedLight,
                                       float occlusion) {
        float[] positions = quad.positions();
        float[] uvs = quad.uvs();
        int positionOffset = vertex * 3;
        int uvOffset = vertex * 2;
        builder.addVertex(blockX + positions[positionOffset] * voxelSize,
                        blockY + positions[positionOffset + 1] * voxelSize,
                        blockZ + positions[positionOffset + 2] * voxelSize)
                .setUv(uvs[uvOffset], uvs[uvOffset + 1])
                .setUv2((packedLight >>> 4 & 0xF) << 4, (packedLight & 0xF) << 4)
                .setColor(Math.round(red * occlusion), Math.round(green * occlusion), Math.round(blue * occlusion), alpha);
    }

    private static int resolveTintColor(Mapper mapper,
                                        int blockId,
                                        int biomeId,
                                        int tintIndex,
                                        boolean fluidTint,
                                        float blockX,
                                        float blockY,
                                        float blockZ) {
        TintKey key = new TintKey(blockId, biomeId, tintIndex, fluidTint);
        Integer cached = tintColors.get(key);
        if (cached != null) {
            return cached;
        }
        int color = 0xFFFFFF;
        try {
            BlockState state = mapper.getBlockStateFromBlockId(blockId);
            BlockTintSource tintSource = fluidTint
                    ? Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(state.getFluidState()).tintSource()
                    : Minecraft.getInstance().getBlockColors().getTintSource(state, tintIndex);
            if (tintSource != null) {
                BlockPos position = BlockPos.containing(blockX, blockY, blockZ);
                int resolved = tintSource.colorInWorld(state, new VoxyTintGetter(state, resolveBiome(mapper, biomeId)), position);
                if (resolved != -1) {
                    color = resolved & 0xFFFFFF;
                }
            }
        } catch (RuntimeException exception) {
            Logger.warn("Blaze3D LoD tint lookup failed for Voxy block id=" + blockId + ": " + exception.getMessage());
        }
        tintColors.put(key, color);
        return color;
    }

    private static Biome resolveBiome(Mapper mapper, int biomeId) {
        Biome cached = voxyBiomes.get(biomeId);
        if (cached != null) {
            return cached;
        }
        Biome biome = null;
        Mapper.BiomeEntry[] entries = mapper.getBiomeEntries();
        if (biomeId >= 0 && biomeId < entries.length && entries[biomeId].biome != null) {
            biome = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.BIOME)
                    .getValue(Identifier.parse(entries[biomeId].biome));
        }
        if (biome == null) {
            biome = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.BIOME)
                    .getValue(net.minecraft.world.level.biome.Biomes.PLAINS);
        }
        voxyBiomes.put(biomeId, biome);
        return biome;
    }

    private static int shadeColor(int color, Direction direction) {
        float shade = switch (direction) {
            case DOWN -> 0.45f;
            case UP -> 1.0f;
            case NORTH, WEST -> 0.68f;
            default -> 0.82f;
        };
        int red = Math.round(((color >> 16) & 0xFF) * shade);
        int green = Math.round(((color >> 8) & 0xFF) * shade);
        int blue = Math.round((color & 0xFF) * shade);
        return red << 16 | green << 8 | blue;
    }

    private static float[] cornerAmbientOcclusion(SectionNeighborhood neighborhood,
                                                   Mapper mapper,
                                                   int cellX,
                                                   int cellY,
                                                   int cellZ,
                                                   ModelQuad quad) {
        float[] occlusion = new float[4];
        Direction face = quad.direction();
        for (int vertex = 0; vertex < 4; vertex++) {
            int positionOffset = vertex * 3;
            float[] positions = quad.positions();
            int signA;
            int signB;
            int tangentAX;
            int tangentAY;
            int tangentAZ;
            int tangentBX;
            int tangentBY;
            int tangentBZ;
            switch (face.getAxis()) {
                case Y -> {
                    signA = positions[positionOffset] == 0.0f ? -1 : 1;
                    signB = positions[positionOffset + 2] == 0.0f ? -1 : 1;
                    tangentAX = 1; tangentAY = 0; tangentAZ = 0;
                    tangentBX = 0; tangentBY = 0; tangentBZ = 1;
                }
                case X -> {
                    signA = positions[positionOffset + 1] == 0.0f ? -1 : 1;
                    signB = positions[positionOffset + 2] == 0.0f ? -1 : 1;
                    tangentAX = 0; tangentAY = 1; tangentAZ = 0;
                    tangentBX = 0; tangentBY = 0; tangentBZ = 1;
                }
                case Z -> {
                    signA = positions[positionOffset] == 0.0f ? -1 : 1;
                    signB = positions[positionOffset + 1] == 0.0f ? -1 : 1;
                    tangentAX = 1; tangentAY = 0; tangentAZ = 0;
                    tangentBX = 0; tangentBY = 1; tangentBZ = 0;
                }
                default -> throw new IllegalStateException("Unknown face axis " + face.getAxis());
            }
            int normalX = face.getStepX();
            int normalY = face.getStepY();
            int normalZ = face.getStepZ();
            boolean sideA = isAmbientOccluder(neighborhood, mapper,
                    cellX + normalX + tangentAX * signA,
                    cellY + normalY + tangentAY * signA,
                    cellZ + normalZ + tangentAZ * signA);
            boolean sideB = isAmbientOccluder(neighborhood, mapper,
                    cellX + normalX + tangentBX * signB,
                    cellY + normalY + tangentBY * signB,
                    cellZ + normalZ + tangentBZ * signB);
            boolean corner = isAmbientOccluder(neighborhood, mapper,
                    cellX + normalX + tangentAX * signA + tangentBX * signB,
                    cellY + normalY + tangentAY * signA + tangentBY * signB,
                    cellZ + normalZ + tangentAZ * signA + tangentBZ * signB);
            int blockers = sideA && sideB ? 3 : (sideA ? 1 : 0) + (sideB ? 1 : 0) + (corner ? 1 : 0);
            occlusion[vertex] = 1.0f - blockers * 0.18f;
        }
        return occlusion;
    }

    private static boolean isAmbientOccluder(SectionNeighborhood neighborhood, Mapper mapper, int x, int y, int z) {
        long stateId = getState(neighborhood, x, y, z);
        if (Mapper.isAir(stateId)) {
            return false;
        }
        BlockState state = mapper.getBlockStateFromBlockId(Mapper.getBlockId(stateId));
        return state.getFluidState().isEmpty() && state.canOcclude() && state.isSolid();
    }


    private static boolean isAir(SectionNeighborhood neighborhood, int x, int y, int z) {
        if (x < 0) return isAir(neighborhood.negativeX(), 31, y, z);
        if (x >= 32) return isAir(neighborhood.positiveX(), 0, y, z);
        if (y < 0) return isAir(neighborhood.negativeY(), x, 31, z);
        if (y >= 32) return isAir(neighborhood.positiveY(), x, 0, z);
        if (z < 0) return isAir(neighborhood.negativeZ(), x, y, 31);
        if (z >= 32) return isAir(neighborhood.positiveZ(), x, y, 0);
        return Mapper.isAir(neighborhood.center()[WorldSection.getIndex(x, y, z)]);
    }

    private static boolean isAir(long[] data, int x, int y, int z) {
        return data == null || Mapper.isAir(data[WorldSection.getIndex(x, y, z)]);
    }

    private record SectionNeighborhood(long[] center,
                                       long[] negativeX, long[] positiveX,
                                       long[] negativeY, long[] positiveY,
                                       long[] negativeZ, long[] positiveZ) {
    }

    private record ModelQuad(float[] positions,
                             float[] uvs,
                             boolean tinted,
                             int tintIndex,
                             Direction direction,
                             boolean translucent,
                             boolean fluidTint,
                             boolean shaded) {
    }

    private record BlockRenderDefinition(List<ModelQuad> unculledQuads,
                                         List<ModelQuad>[] culledQuadBuckets,
                                         boolean hasFluid,
                                         boolean occludesNeighbors) {
        private List<ModelQuad> culledQuads(int face) {
            return culledQuadBuckets[face];
        }
    }

    private record TintKey(int blockId, int biomeId, int tintIndex, boolean fluidTint) {
    }

    private static final class VoxyTintGetter implements BlockAndTintGetter {
        private final BlockState state;
        private final Biome biome;

        private VoxyTintGetter(BlockState state, Biome biome) {
            this.state = state;
            this.biome = biome;
        }

        @Override
        public int getBrightness(LightLayer type, BlockPos pos) {
            return 0;
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return LevelLightEngine.EMPTY;
        }

        @Override
        public CardinalLighting cardinalLighting() {
            return CardinalLighting.DEFAULT;
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
            return colorResolver.getColor(biome, pos.getX(), pos.getZ());
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return state;
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return state.getFluidState();
        }

        @Override
        public int getHeight() {
            return 0;
        }

        @Override
        public int getMinY() {
            return 0;
        }
    }

    private static final class VoxyFluidGetter implements BlockGetter {
        private final SectionNeighborhood neighborhood;
        private final Mapper mapper;
        private final int cellX;
        private final int cellY;
        private final int cellZ;

        private VoxyFluidGetter(SectionNeighborhood neighborhood, Mapper mapper, int cellX, int cellY, int cellZ) {
            this.neighborhood = neighborhood;
            this.mapper = mapper;
            this.cellX = cellX;
            this.cellY = cellY;
            this.cellZ = cellZ;
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            long state = getState(neighborhood, cellX + pos.getX(), cellY + pos.getY(), cellZ + pos.getZ());
            return mapper.getBlockStateFromBlockId(Mapper.getBlockId(state));
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public int getHeight() {
            return 0;
        }

        @Override
        public int getMinY() {
            return 0;
        }
    }

    private static GpuBuffer uploadMesh(GpuBuffer buffer, CommandEncoder encoder, String label, MeshData mesh) {
        int byteCount = mesh.vertexBuffer().remaining();
        if (buffer == null || buffer.isClosed() || buffer.size() != byteCount) {
            releaseBuffer(buffer, label);
            buffer = RenderSystem.getDevice().createBuffer(() -> label,
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
                    mesh.vertexBuffer());
            Logger.info("Blaze3D probe allocated a " + byteCount + " byte " + label + " buffer.");
        } else {
            encoder.writeToBuffer(buffer.slice(0, byteCount), mesh.vertexBuffer());
        }
        return buffer;
    }

    private static void replaceLodMesh(LodSectionCoordinate coordinate, GpuBuffer instances,
                                       int opaqueQuadCount, int waterQuadCount, int aabb) {
        removeLodMesh(coordinate.key());
        LodSectionMesh mesh = new LodSectionMesh(coordinate, instances, opaqueQuadCount, waterQuadCount, aabb);
        lodMeshes.put(coordinate.key(), mesh);
        lodMeshLastUsedFrames.put(coordinate.key(), frameCount);
        lodGeometryBytes += geometryBytes(mesh);
        peakLodGeometryBytes = Math.max(peakLodGeometryBytes, lodGeometryBytes);
        updateGeometryBudgetState();
    }

    private static void removeLodMesh(long sectionKey) {
        LodSectionMesh previous = lodMeshes.remove(sectionKey);
        if (previous == null) {
            return;
        }
        lodMeshLastUsedFrames.remove(sectionKey);
        lodGeometryBytes = Math.max(0L, lodGeometryBytes - geometryBytes(previous));
        releaseLodMeshBuffer(previous.instanceBuffer(), sectionKey);
        updateGeometryBudgetState();
    }

    private static void clearLodMeshes() {
        unavailableLodSections.clear();
        coarseningCoverage.clear();
        visibleLodMeshes.clear();
        visibleWaterMeshes.clear();
        publishedLodViewProjection = null;
        clearCachedLodMeshes();
        zoomRetainedKeys.clear();
        preZoomSelection = List.of();
        zoomRetentionActive = false;
        int meshCount = lodMeshes.size();
        for (LodSectionMesh mesh : lodMeshes.values()) {
            releaseLodMeshBuffer(mesh.instanceBuffer(), mesh.coordinate().key());
        }
        lodMeshes.clear();
        lodMeshLastUsedFrames.clear();
        lodGeometryBytes = 0L;
        budgetDeferredMeshes.clear();
        updateGeometryBudgetState();
        loggedLodGeometryBudgetExhaustion = false;
        lodMeshFingerprints.clear();
        if (meshCount != 0) {
            Logger.info("Blaze3D probe released " + meshCount + " cached LoD meshes after " + frameCount + " frames.");
        }
    }

    private static Set<Long> captureRefinedDrawAncestors(@Nullable CameraTransform nearCamera) {
        Set<Long> refined = new HashSet<>();
        for (LodSectionMesh mesh : lodMeshes.values()) {
            LodSectionCoordinate coordinate = mesh.coordinate();
            if (!isActiveRenderMesh(coordinate.key()) || isCoveredByCoarserMesh(coordinate)
                    || (nearCamera != null && lodGeometryBudgetExhausted
                    && !isNearZoomCamera(coordinate, nearCamera))) continue;
            // Frustum visibility affects draw calls only. A camera turn must not undo a resident
            // branch's refinement, nor let an ancestor hide it while a different sibling loads.
            // Retain distant detail too while it fits; real budget backoff bypasses retention.
            int level = WorldEngine.getLevel(coordinate.key());
            for (int ancestorLevel = level + 1; ancestorLevel <= WorldEngine.MAX_LOD_LAYER; ancestorLevel++) {
                int shift = ancestorLevel - level;
                refined.add(WorldEngine.getWorldSectionId(ancestorLevel,
                        Math.floorDiv(coordinate.x(), 1 << shift),
                        Math.floorDiv(coordinate.y(), 1 << shift),
                        Math.floorDiv(coordinate.z(), 1 << shift)));
            }
        }
        return refined;
    }

    private static void retainCoarseningCoverage(List<LodSectionCoordinate> selected) {
        List<Long> drawn = new ArrayList<>();
        for (LodSectionMesh mesh : lodMeshes.values()) {
            long key = mesh.coordinate().key();
            if (isActiveRenderMesh(key) && !isCoveredByCoarserMesh(mesh.coordinate())) drawn.add(key);
        }
        coarseningCoverage.retarget(drawn, sectionKeys(selected), lodMeshFingerprints.keySet(), key -> {
            if (WorldEngine.getLevel(key) == WorldEngine.MAX_LOD_LAYER) return key;
            return parentKey(new LodSectionCoordinate(key,
                    WorldEngine.getX(key), WorldEngine.getY(key), WorldEngine.getZ(key)));
        });
    }

    private static void prepareLodTransition(List<LodSectionCoordinate> selected, Set<Long> refinedParents) {
        long transitionStart = profileNow();
        Set<Long> pendingReveals = Set.copyOf(transitionRevealKeys);
        LinkedHashMap<Long, LodSectionCoordinate> requiredNodes = new LinkedHashMap<>();
        for (LodSectionCoordinate leaf : selected) {
            int leafLevel = WorldEngine.getLevel(leaf.key());
            for (int level = WorldEngine.MAX_LOD_LAYER; level >= leafLevel; level--) {
                int shift = level - leafLevel;
                int x = Math.floorDiv(leaf.x(), 1 << shift);
                int y = Math.floorDiv(leaf.y(), 1 << shift);
                int z = Math.floorDiv(leaf.z(), 1 << shift);
                long key = WorldEngine.getWorldSectionId(level, x, y, z);
                requiredNodes.putIfAbsent(key, new LodSectionCoordinate(key, x, y, z));
            }
        }

        Map<Long, List<Long>> childrenByParent = new HashMap<>();
        for (LodSectionCoordinate child : requiredNodes.values()) {
            int childLevel = WorldEngine.getLevel(child.key());
            if (childLevel >= WorldEngine.MAX_LOD_LAYER) {
                continue;
            }
            long parentKey = parentKey(child);
            if (requiredNodes.containsKey(parentKey)) {
                childrenByParent.computeIfAbsent(parentKey, ignored -> new ArrayList<>(8)).add(child.key());
            }
        }

        // Establish nearby coverage before detail within each ring. Siblings share priority, but a
        // branch waiting on data, models or memory never acts as a global streaming barrier.
        transitionBuildSections = orderLodBuildsByRing(requiredNodes.values());
        budgetDeferredMeshes.keySet().retainAll(requiredNodes.keySet());
        unavailableLodSections.retainAll(requiredNodes.keySet());
        updateGeometryBudgetState();
        transitionPendingChildren.clear();
        transitionParentKeys.clear();
        bypassedIntermediateKeys.clear();
        clearTransitionReveals();
        transitionCoverageReadyKeys.clear();

        // An existing node covers its branch immediately. A missing intermediate node is also
        // covered when all of its required direct child branches already have coverage.
        for (LodSectionCoordinate node : transitionBuildSections) {
            if (lodMeshFingerprints.containsKey(node.key())) {
                transitionCoverageReadyKeys.add(node.key());
            }
        }
        for (int level = 1; level <= WorldEngine.MAX_LOD_LAYER; level++) {
            for (LodSectionCoordinate node : transitionBuildSections) {
                if (WorldEngine.getLevel(node.key()) != level || selectedLodSectionKeys.contains(node.key())) {
                    continue;
                }
                List<Long> children = childrenByParent.get(node.key());
                if (children != null && children.stream().allMatch(transitionCoverageReadyKeys::contains)) {
                    transitionCoverageReadyKeys.add(node.key());
                    if (Blaze3dLodStreaming.skipIntermediate(level, WorldEngine.MAX_LOD_LAYER,
                            false, lodMeshFingerprints.containsKey(node.key()), true)) {
                        bypassedIntermediateKeys.add(node.key());
                        benchmarkCount(Blaze3dBenchmark.Counter.BYPASSED);
                    }
                }
            }
        }

        for (Map.Entry<Long, List<Long>> entry : childrenByParent.entrySet()) {
            long parentKey = entry.getKey();
            if (!selectedLodSectionKeys.contains(parentKey) && !refinedParents.contains(parentKey)) {
                transitionParentKeys.add(parentKey);
            }
            int pendingChildren = 0;
            for (long childKey : entry.getValue()) {
                if (!transitionCoverageReadyKeys.contains(childKey)) {
                    pendingChildren++;
                }
            }
            if (pendingChildren != 0) {
                transitionPendingChildren.put(parentKey, pendingChildren);
            }
        }

        // Collapse already-prepared branches from fine to coarse before scheduling new work.
        for (int level = 1; level <= WorldEngine.MAX_LOD_LAYER; level++) {
            List<Long> readyParents = new ArrayList<>();
            for (long parentKey : transitionParentKeys) {
                if (WorldEngine.getLevel(parentKey) == level
                        && !transitionPendingChildren.containsKey(parentKey)
                        && transitionCoverageReadyKeys.contains(parentKey)) {
                    readyParents.add(parentKey);
                }
            }
            for (long parentKey : readyParents) {
                // Already-resident branches should not regress merely because the camera moved.
                // Preserve pacing only for handoffs that were waiting on uploads/recovery.
                if (pendingReveals.contains(parentKey)) {
                    releaseTransitionParent(parentKey);
                } else {
                    finishTransitionParent(parentKey);
                }
            }
        }
        Set<Long> watched = new HashSet<>(selectedLodSectionKeys);
        watched.addAll(transitionParentKeys);
        watchedLodKeys = Set.copyOf(watched);
        dirtyLodKeys.retainAll(watched);
        // Partial publications restart scheduling. Do not repeatedly scan thousands of already
        // resident nodes before reaching the newly selected work at the end of the frontier.
        transitionBuildSections = transitionBuildSections.stream()
                .filter(node -> isActiveRenderMesh(node.key())
                        && !transitionCoverageReadyKeys.contains(node.key()))
                .toList();
        benchmarkStage(Blaze3dBenchmark.Stage.TRANSITION, transitionStart);
    }

    private static void markTransitionCoverageReady(long sectionKey) {
        if (!transitionCoverageReadyKeys.add(sectionKey)) {
            releaseTransitionParent(sectionKey);
            return;
        }
        int level = WorldEngine.getLevel(sectionKey);
        if (level < WorldEngine.MAX_LOD_LAYER) {
            int x = WorldEngine.getX(sectionKey);
            int y = WorldEngine.getY(sectionKey);
            int z = WorldEngine.getZ(sectionKey);
            long parentKey = WorldEngine.getWorldSectionId(level + 1,
                    Math.floorDiv(x, 2), Math.floorDiv(y, 2), Math.floorDiv(z, 2));
            Integer remaining = transitionPendingChildren.get(parentKey);
            if (remaining != null) {
                if (remaining <= 1) {
                    transitionPendingChildren.remove(parentKey);
                    releaseTransitionParent(parentKey);
                    markTransitionCoverageReady(parentKey);
                } else {
                    transitionPendingChildren.put(parentKey, remaining - 1);
                }
            }
        }
        releaseTransitionParent(sectionKey);
    }

    private static void releaseTransitionParent(long parentKey) {
        if (!transitionParentKeys.contains(parentKey)
                || transitionPendingChildren.containsKey(parentKey)
                || !transitionCoverageReadyKeys.contains(parentKey)) {
            return;
        }
        if (transitionRevealKeys.add(parentKey)) transitionRevealQueue.addLast(parentKey);
    }

    private static void clearTransitionReveals() {
        transitionRevealQueue.clear();
        transitionRevealKeys.clear();
        lastTransitionRevealFrame = Long.MIN_VALUE;
    }

    private static void drainTransitionReveals() {
        if (lastTransitionRevealFrame == frameCount) return;
        lastTransitionRevealFrame = frameCount;
        Set<Long> revealedThisFrame = new HashSet<>();
        int remaining = Math.min(transitionRevealQueue.size(), 256);
        long deadline = System.nanoTime() + 500_000L;
        int revealed = 0;
        while (remaining-- > 0 && revealed < getLodUploadsPerFrame() && System.nanoTime() < deadline) {
            long key = transitionRevealQueue.removeFirst();
            if (!transitionParentKeys.contains(key) || transitionPendingChildren.containsKey(key)
                    || !transitionCoverageReadyKeys.contains(key)) {
                transitionRevealKeys.remove(key);
                continue;
            }
            int level = WorldEngine.getLevel(key);
            boolean hidden = false;
            for (int ancestorLevel = level + 1; ancestorLevel <= WorldEngine.MAX_LOD_LAYER; ancestorLevel++) {
                int shift = ancestorLevel - level;
                long ancestor = WorldEngine.getWorldSectionId(ancestorLevel,
                        Math.floorDiv(WorldEngine.getX(key), 1 << shift),
                        Math.floorDiv(WorldEngine.getY(key), 1 << shift),
                        Math.floorDiv(WorldEngine.getZ(key), 1 << shift));
                if (revealedThisFrame.contains(ancestor)
                        || (transitionParentKeys.contains(ancestor) && lodMeshes.containsKey(ancestor))) {
                    hidden = true;
                    break;
                }
            }
            if (hidden) {
                transitionRevealQueue.addLast(key);
                continue;
            }
            transitionRevealKeys.remove(key);
            boolean resident = lodMeshes.containsKey(key);
            finishTransitionParent(key);
            if (resident) {
                revealedThisFrame.add(key);
                revealed++;
            }
        }
    }

    private static void finishTransitionParent(long parentKey) {
        transitionParentKeys.remove(parentKey);
        benchmarkEvent("HANDOFF", "frame=" + frameCount + " key=" + parentKey + " level=" + WorldEngine.getLevel(parentKey)
                + " resident=" + lodMeshes.containsKey(parentKey) + " remainingParents=" + transitionParentKeys.size());
        if (lodMeshFingerprints.containsKey(parentKey)) {
            // The parent stops drawing, but remains resident just like Cortex's native node
            // cache. A later camera turn can reuse it without rebuilding its geometry.
            lodMeshLastUsedFrames.put(parentKey, frameCount);
            lodBranchHandoffs++;
        }
    }

    private static long parentKey(LodSectionCoordinate coordinate) {
        int parentLevel = WorldEngine.getLevel(coordinate.key()) + 1;
        return WorldEngine.getWorldSectionId(parentLevel,
                Math.floorDiv(coordinate.x(), 2),
                Math.floorDiv(coordinate.y(), 2),
                Math.floorDiv(coordinate.z(), 2));
    }

    private static Set<Long> sectionKeys(List<LodSectionCoordinate> sections) {
        Set<Long> keys = new HashSet<>(sections.size());
        for (LodSectionCoordinate section : sections) {
            keys.add(section.key());
        }
        return Set.copyOf(keys);
    }

    private static List<LodSectionCoordinate> withMissingRootCoverage(
            List<LodSectionCoordinate> selected,
            List<LodSectionCoordinate> storedRoots) {
        Set<Long> coveredRoots = new HashSet<>(selected.size());
        for (LodSectionCoordinate section : selected) {
            int level = WorldEngine.getLevel(section.key());
            int shift = WorldEngine.MAX_LOD_LAYER - level;
            int scale = 1 << shift;
            coveredRoots.add(WorldEngine.getWorldSectionId(WorldEngine.MAX_LOD_LAYER,
                    Math.floorDiv(section.x(), scale),
                    Math.floorDiv(section.y(), scale),
                    Math.floorDiv(section.z(), scale)));
        }

        List<LodSectionCoordinate> coveredSelection = null;
        for (LodSectionCoordinate root : storedRoots) {
            if (!coveredRoots.add(root.key())) {
                continue;
            }
            if (coveredSelection == null) {
                coveredSelection = new ArrayList<>(selected.size() + storedRoots.size());
                coveredSelection.addAll(selected);
            }
            coveredSelection.add(root);
        }
        return coveredSelection == null ? selected : List.copyOf(coveredSelection);
    }

    private static int countReadySelectedSections() {
        int ready = 0;
        for (LodSectionCoordinate section : selectedLodSections) {
            if (lodMeshFingerprints.containsKey(section.key())) {
                ready++;
            }
        }
        return ready;
    }

    private static int countActiveResidentMeshes() {
        int active = 0;
        for (long key : lodMeshes.keySet()) {
            if (isActiveRenderMesh(key)) {
                active++;
            }
        }
        return active;
    }

    private static String formatLevelHistogram(List<LodSectionCoordinate> sections) {
        int[] counts = new int[WorldEngine.MAX_LOD_LAYER + 1];
        for (LodSectionCoordinate section : sections) {
            counts[WorldEngine.getLevel(section.key())]++;
        }
        StringBuilder histogram = new StringBuilder();
        for (int level = 0; level < counts.length; level++) {
            if (level != 0) histogram.append(',');
            histogram.append('L').append(level).append('=').append(counts[level]);
        }
        return histogram.toString();
    }

    private static String lodModeDescription() {
        return "screen-space-min-L" + minimumLodLevel;
    }

    private static void retainMeshesInGrid(List<LodSectionCoordinate> sections) {
        // Selection controls drawing, not residency. Keeping inactive nodes is what lets the
        // native renderer turn the camera without regenerating the same geometry repeatedly.
        transitionPendingChildren.clear();
        transitionParentKeys.clear();
        bypassedIntermediateKeys.clear();
        clearTransitionReveals();
        transitionCoverageReadyKeys.clear();
        transitionBuildSections = sections;
        nextLodSectionRefresh = sections.size();
        markActiveMeshesUsed();
        evictMeshesOutsideRenderGrid();
    }

    private static void markActiveMeshesUsed() {
        for (long key : selectedLodSectionKeys) {
            if (lodMeshes.containsKey(key)) {
                lodMeshLastUsedFrames.put(key, frameCount);
            }
        }
        for (long key : transitionParentKeys) {
            if (lodMeshes.containsKey(key)) {
                lodMeshLastUsedFrames.put(key, frameCount);
            }
        }
    }

    private static List<LodSectionCoordinate> orderLodBuildsByRing(Collection<LodSectionCoordinate> nodes) {
        buildPriorityCameraX = currentDrawFrustumValid ? currentDrawCameraX : lastLodSelectionX;
        buildPriorityCameraZ = currentDrawFrustumValid ? currentDrawCameraZ : lastLodSelectionZ;
        if (!Double.isFinite(buildPriorityCameraX)) buildPriorityCameraX = 0.0;
        if (!Double.isFinite(buildPriorityCameraZ)) buildPriorityCameraZ = 0.0;
        float subdivision = VoxyConfig.CONFIG.subDivisionSize * lodBudgetSubdivisionScale;
        buildRingWidth = lodRingWidth(subdivision * subdivision);
        return nodes.stream().sorted(Comparator
                .comparingInt(VoxyBlaze3DProbeRenderer::buildPriority)
                .thenComparingInt(node -> -WorldEngine.getLevel(node.key()))
                .thenComparingDouble(node -> horizontalSectionDistance(node, buildPriorityCameraX, buildPriorityCameraZ))
                .thenComparingLong(LodSectionCoordinate::key)).toList();
    }

    private static int buildRing(LodSectionCoordinate coordinate) {
        // All siblings needed to reveal a parent share its ring. Completing that immediate
        // frontier is a prerequisite for nearby detail, even if a sibling straddles a ring edge.
        if (WorldEngine.getLevel(coordinate.key()) < WorldEngine.MAX_LOD_LAYER) {
            long parent = parentKey(coordinate);
            coordinate = new LodSectionCoordinate(parent, WorldEngine.getX(parent),
                    WorldEngine.getY(parent), WorldEngine.getZ(parent));
        }
        return lodRing(coordinate, buildPriorityCameraX, buildPriorityCameraZ, buildRingWidth);
    }

    private static int buildPriority(LodSectionCoordinate coordinate) {
        return Blaze3dLodStreaming.buildPriority(WorldEngine.getLevel(coordinate.key()),
                WorldEngine.MAX_LOD_LAYER, buildRing(coordinate));
    }

    private static void evictMeshesOutsideRenderGrid() {
        if (lodRenderGrid == null) {
            return;
        }
        List<Long> evicted = new ArrayList<>();
        for (LodSectionMesh mesh : lodMeshes.values()) {
            long key = mesh.coordinate().key();
            if (!isActiveRenderMesh(key) && isOutsideCurrentRenderGrid(mesh.coordinate())) {
                evicted.add(key);
            }
        }
        evictCachedKeys(evicted);
    }

    private static boolean isOutsideCurrentRenderGrid(LodSectionCoordinate coordinate) {
        if (lodRenderGrid == null) {
            return false;
        }
        int level = WorldEngine.getLevel(coordinate.key());
        int shift = WorldEngine.MAX_LOD_LAYER - level;
        int rootX = Math.floorDiv(coordinate.x(), 1 << shift);
        int rootY = Math.floorDiv(coordinate.y(), 1 << shift);
        int rootZ = Math.floorDiv(coordinate.z(), 1 << shift);
        return !isInsideGrid(lodRenderGrid.key(), rootX, rootY, rootZ);
    }

    /**
     * CPU equivalent of Cortex's NodeCleaner residency rule. The current selection and its
     * fallback parents are untouchable; only dormant cache entries can be reclaimed. Entries
     * outside render distance go first, then the farthest and finest stale geometry.
     */
    private static void evictInactiveCachedGeometry(long requestedBytes, long replacingKey) {
        if (lodGeometryBytes > lodGeometryBudgetBytes) {
            // A real capacity reduction/allocation failure may override zoom retention.
            zoomRetainedKeys.clear();
            preZoomSelection = List.of();
        }
        long retainedBytes = lodGeometryBytes;
        long capacity = geometryAdmissionLimit(replacingKey);
        if (retainedBytes + requestedBytes <= capacity) {
            return;
        }

        double cameraX = currentDrawFrustumValid ? currentDrawCameraX : lastLodSelectionX;
        double cameraY = currentDrawFrustumValid ? currentDrawCameraY : lastLodSelectionY;
        double cameraZ = currentDrawFrustumValid ? currentDrawCameraZ : lastLodSelectionZ;
        if (!Double.isFinite(cameraX)) cameraX = 0.0;
        if (!Double.isFinite(cameraY)) cameraY = 0.0;
        if (!Double.isFinite(cameraZ)) cameraZ = 0.0;
        final double evictionCameraX = cameraX;
        final double evictionCameraY = cameraY;
        final double evictionCameraZ = cameraZ;

        List<LodSectionMesh> candidates = lodMeshes.values().stream()
                .filter(mesh -> mesh.coordinate().key() != replacingKey)
                .filter(mesh -> !isActiveRenderMesh(mesh.coordinate().key()))
                .filter(mesh -> !zoomRetainedKeys.contains(mesh.coordinate().key()))
                .sorted(Comparator
                        .comparingInt((LodSectionMesh mesh) -> isOutsideCurrentRenderGrid(mesh.coordinate()) ? 0 : 1)
                        .thenComparing(Comparator.comparingDouble((LodSectionMesh mesh) ->
                                distanceSquaredToCamera(mesh.coordinate(), evictionCameraX,
                                        evictionCameraY, evictionCameraZ)).reversed())
                        .thenComparingInt(mesh -> WorldEngine.getLevel(mesh.coordinate().key()))
                        .thenComparingLong(mesh -> lodMeshLastUsedFrames.getOrDefault(
                                mesh.coordinate().key(), Long.MIN_VALUE)))
                .toList();

        List<Long> evicted = new ArrayList<>();
        for (LodSectionMesh candidate : candidates) {
            if (retainedBytes + requestedBytes <= capacity) {
                break;
            }
            retainedBytes -= geometryBytes(candidate);
            evicted.add(candidate.coordinate().key());
        }
        evictCachedKeys(evicted);
    }

    private static void evictCachedKeys(List<Long> keys) {
        for (long key : keys) {
            removeLodMesh(key);
            lodMeshFingerprints.remove(key);
            budgetDeferredMeshes.remove(key);
            lodCacheEvictions++;
        }
        updateGeometryBudgetState();
    }

    private static int findIncompleteSelectedSection() {
        for (int index = 0; index < selectedLodSections.size(); index++) {
            if (!lodMeshFingerprints.containsKey(selectedLodSections.get(index).key())) {
                return index;
            }
        }
        return -1;
    }

    private static boolean hasGeometryCapacity(long sectionKey, long requestedBytes) {
        return lodGeometryBytes + requestedBytes <= geometryAdmissionLimit(sectionKey);
    }

    private static long geometryAdmissionLimit(long sectionKey) {
        // Keep the existing 16 MiB replacement reserve even with compact quads. The saved
        // space can cover more resident detail and concurrent handoffs instead of shrinking VRAM.
        return lodMeshes.containsKey(sectionKey) || coarseningCoverage.isReplacement(sectionKey)
                ? lodGeometryBudgetBytes
                : Math.max(0L, lodGeometryBudgetBytes - 16L * 1024L * 1024L);
    }

    private static boolean hasStagingCapacity() {
        return preparedLodMeshBytes.get() < lodStagingBudgetBytes;
    }

    private static void updateGeometryBudgetState() {
        lodGeometryBudgetExhausted = lodGeometryBytes > lodGeometryBudgetBytes || !budgetDeferredMeshes.isEmpty();
    }

    private static void requestCoarserLodSelectionForBudget() {
        // Optional zoom detail must not evict local coverage or permanently degrade its quality.
        if (!zoomRetainedKeys.isEmpty() && lodGeometryBytes <= lodGeometryBudgetBytes) return;
        if (lodBudgetBackoffPending) return;
        if (lodBudgetSubdivisionScale >= MAX_LOD_BUDGET_SUBDIVISION_SCALE) {
            int roots = lodRenderGrid == null ? 0 : Math.min(lodBudgetRootLimit, lodRenderGrid.sections().size());
            if (roots <= 1) return;
            lodBudgetRootLimit = Math.max(1, roots * 3 / 4);
            lodBudgetBackoffPending = true;
            pendingLodSelection = null;
            lastLodSelectionFrame = Long.MIN_VALUE;
            Logger.warn("Blaze3D coarsest coverage exceeds memory capacity; limiting coverage to the nearest "
                    + lodBudgetRootLimit + " root sections.");
            return;
        }
        float previousScale = lodBudgetSubdivisionScale;
        lodBudgetSubdivisionScale = Math.min(MAX_LOD_BUDGET_SUBDIVISION_SCALE,
                lodBudgetSubdivisionScale * LOD_BUDGET_SUBDIVISION_BACKOFF);
        lodBudgetBackoffPending = true;
        pendingLodSelection = null;
        lastLodSelectionFrame = Long.MIN_VALUE;
        Logger.warn("Blaze3D is adapting LoD quality to its dynamic memory budget: subdivision "
                + Math.round(VoxyConfig.CONFIG.subDivisionSize * previousScale) + " -> "
                + Math.round(VoxyConfig.CONFIG.subDivisionSize * lodBudgetSubdivisionScale)
                + " pixels to reduce geometry residency.");
    }

    /**
     * A parent stays visible while the CPU prepares all of its selected descendants. The child
     * buffers are uploaded but skipped here, then become visible together when the transition
     * deactivates the parent. This gives the hierarchy the same no-overdraw hand-off as Voxy's GL
     * traversal without leaving unfilled regions during asynchronous world updates.
     */
    private static boolean isCoveredByCoarserMesh(LodSectionCoordinate coordinate) {
        int lodLevel = WorldEngine.getLevel(coordinate.key());
        for (int parentLevel = lodLevel + 1; parentLevel <= WorldEngine.MAX_LOD_LAYER; parentLevel++) {
            int shift = parentLevel - lodLevel;
            int parentX = Math.floorDiv(coordinate.x(), 1 << shift);
            int parentY = Math.floorDiv(coordinate.y(), 1 << shift);
            int parentZ = Math.floorDiv(coordinate.z(), 1 << shift);
            long parentKey = WorldEngine.getWorldSectionId(parentLevel, parentX, parentY, parentZ);
            if (transitionParentKeys.contains(parentKey) && lodMeshes.containsKey(parentKey)) {
                return true;
            }
        }
        return false;
    }

    private static void releaseBuffer(GpuBuffer buffer, String label) {
        if (buffer == null) {
            return;
        }
        try {
            buffer.close();
            Logger.info("Blaze3D probe " + label + " buffer released after " + frameCount + " frames.");
        } catch (RuntimeException exception) {
            Logger.error("Failed to release the Blaze3D probe " + label + " buffer.", exception);
        }
    }

    private static long geometryBytes(int opaqueQuads, int waterQuads) {
        return Blaze3dQuadEncoder.bytes(opaqueQuads + waterQuads);
    }

    private static long geometryBytes(LodSectionMesh mesh) {
        return mesh.instanceBuffer().size();
    }

    private static long readGeometryBudgetBytes() {
        Long configuredMiB = Long.getLong(LOD_GEOMETRY_BUDGET_PROPERTY);
        if (configuredMiB != null) {
            return Math.max(256L, Math.min(8192L, configuredMiB)) * 1024L * 1024L;
        }
        return Blaze3dMemoryBudget.estimate(
                VoxyConfig.CONFIG.sectionRenderDistance, VoxyConfig.CONFIG.subDivisionSize).geometryBudgetBytes();
    }

    private static long readStagingBudgetBytes() {
        Long configuredMiB = Long.getLong(LOD_STAGING_BUDGET_PROPERTY);
        if (configuredMiB != null) {
            return Math.max(64L, Math.min(2048L, configuredMiB)) * 1024L * 1024L;
        }
        return Blaze3dMemoryBudget.estimate(
                VoxyConfig.CONFIG.sectionRenderDistance, VoxyConfig.CONFIG.subDivisionSize).stagingBudgetBytes();
    }

    private static void updateDynamicMemoryBudgets() {
        if (lodDeviceGeometryLimit == 0L) {
            lodDeviceGeometryLimit = Blaze3dMemoryBudget.detectGeometryLimit(
                    RenderSystem.getDevice().getDeviceInfo().name());
            lodMeshCacheBudgetBytes = Blaze3dMemoryBudget.detectMeshCacheLimit();
            lodMeshCacheHits = 0L;
        }
        long geometryBudget = Math.min(readGeometryBudgetBytes(),
                Math.min(lodDeviceGeometryLimit, lodAllocationGeometryLimit));
        long stagingBudget = readStagingBudgetBytes();
        if (geometryBudget == lodGeometryBudgetBytes && stagingBudget == lodStagingBudgetBytes) {
            return;
        }
        lodGeometryBudgetBytes = geometryBudget;
        lodStagingBudgetBytes = stagingBudget;
        updateGeometryBudgetState();
        Logger.info("Blaze3D memory budgets updated for render distance/quality: geometry="
                + formatBytes(lodGeometryBudgetBytes) + ", CPU staging=" + formatBytes(lodStagingBudgetBytes) + ".");
        if (lodGeometryBytes > lodGeometryBudgetBytes) {
            evictInactiveCachedGeometry(0L, Long.MIN_VALUE);
            if (lodGeometryBytes > lodGeometryBudgetBytes) {
                requestCoarserLodSelectionForBudget();
            }
        }
    }

    private static TextureAtlas getBlockAtlas() {
        return (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
    }

    private static int sectionSize(int lodLevel) {
        return SECTION_EDGE << lodLevel;
    }

    private static int voxelSize(int lodLevel) {
        return 1 << lodLevel;
    }

    /** Camera-relative boundary used only to invalidate meshes near Sodium's real render range. */
    private record VanillaRenderBoundary(int cameraBlockX,
                                         int cameraBlockY,
                                         int cameraBlockZ,
                                         float cameraFractionX,
                                          float cameraFractionY,
                                          float cameraFractionZ,
                                          int radius,
                                          VanillaBoundaryKey key) {
        private static VanillaRenderBoundary create(CameraTransform camera, int radius) {
            int blockX = (int) Math.floor(camera.x);
            int blockY = (int) Math.floor(camera.y);
            int blockZ = (int) Math.floor(camera.z);
            return new VanillaRenderBoundary(blockX, blockY, blockZ,
                    (float) (camera.x - blockX), (float) (camera.y - blockY), (float) (camera.z - blockZ), radius,
                    new VanillaBoundaryKey(Math.floorDiv(blockX, 16), Math.floorDiv(blockY, 16), Math.floorDiv(blockZ, 16),
                            radius));
        }

        private boolean intersectsSection(LodSectionCoordinate coordinate) {
            int sectionSize = sectionSize(WorldEngine.getLevel(coordinate.key()));
            int minimumX = coordinate.x() * sectionSize;
            int minimumY = coordinate.y() * sectionSize;
            int minimumZ = coordinate.z() * sectionSize;
            float closestX = clamp(cameraBlockX + cameraFractionX, minimumX, minimumX + sectionSize);
            float closestY = clamp(cameraBlockY + cameraFractionY, minimumY, minimumY + sectionSize);
            float closestZ = clamp(cameraBlockZ + cameraFractionZ, minimumZ, minimumZ + sectionSize);
            float dx = closestX - cameraBlockX - cameraFractionX;
            float dy = closestY - cameraBlockY - cameraFractionY;
            float dz = closestZ - cameraBlockZ - cameraFractionZ;
            return dx * dx + dz * dz < (float) radius * radius && Math.abs(dy) < radius;
        }
    }

    private record VanillaBoundaryKey(int chunkX, int chunkY, int chunkZ, int radius) {
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private record LodGridKey(int lodLevel, int centerX, int centerZ, int minY, int maxY, int radius) {
    }

    private record LodRenderGrid(LodGridKey key, List<LodSectionCoordinate> sections) {
    }

    private record LodSectionCoordinate(long key, int x, int y, int z) {
    }

    private static final class LodSelectionTask {
        private Set<Long> retainedRefinements = Set.of();
        private final WorldEngine world;
        private final Matrix4f viewProjection;
        private final FrustumIntersection frustum;
        private final double cameraX;
        private final double cameraY;
        private final double cameraZ;
        private final int viewportWidth;
        private final int viewportHeight;
        private final VanillaRenderBoundary vanillaBoundary;
        private final float subdivisionArea;
        private final PriorityQueue<LodSectionCoordinate> pending;
        private final double ringWidth;
        private int publishedRing = -1;
        private long lastPublishedFrame;
        private final Map<Long, List<LodSectionCoordinate>> previousDescendants = new HashMap<>();
        private final List<LodSectionCoordinate> selected;
        private final long startedFrame;
        private final String invalidationReason;
        private final double[] screenX = new double[8];
        private final double[] screenY = new double[8];
        private int processedNodes;
        private int frustumCulledNodes;
        private int screenTestedNodes;

        private LodSelectionTask(WorldEngine world,
                                 Matrix4f viewProjection,
                                 double cameraX,
                                 double cameraY,
                                 double cameraZ,
                                 int viewportWidth,
                                 int viewportHeight,
                                 VanillaRenderBoundary vanillaBoundary,
                                 float subdivisionArea,
                                 List<LodSectionCoordinate> selected,
                                 long startedFrame,
                                 String invalidationReason) {
            this.world = world;
            this.viewProjection = new Matrix4f(viewProjection);
            // Refine just beyond the screen edges before a turn exposes those branches.
            // Actual draw culling continues to use the exact, unexpanded projection.
            this.frustum = new FrustumIntersection(new Matrix4f().scaling(0.85f, 0.85f, 1.0f)
                    .mul(this.viewProjection), false);
            this.cameraX = cameraX;
            this.cameraY = cameraY;
            this.cameraZ = cameraZ;
            this.viewportWidth = viewportWidth;
            this.viewportHeight = viewportHeight;
            this.vanillaBoundary = vanillaBoundary;
            this.subdivisionArea = subdivisionArea;
            this.ringWidth = lodRingWidth(subdivisionArea);
            this.pending = new PriorityQueue<>(Comparator
                    .comparingInt((LodSectionCoordinate node) -> lodRing(node, cameraX, cameraZ, this.ringWidth))
                    .thenComparingInt(node -> -WorldEngine.getLevel(node.key()))
                    .thenComparingInt(node -> isOutsideVoxyFrustum(node, this.frustum, cameraX, cameraY, cameraZ) ? 1 : 0)
                    .thenComparingDouble(node -> distanceSquaredToCamera(node, cameraX, cameraY, cameraZ))
                    .thenComparingLong(LodSectionCoordinate::key));
            this.selected = selected;
            this.startedFrame = startedFrame;
            this.lastPublishedFrame = startedFrame;
            this.invalidationReason = invalidationReason;
        }

        private WorldEngine world() { return world; }
        private Matrix4f viewProjection() { return viewProjection; }
        private FrustumIntersection frustum() { return frustum; }
        private double cameraX() { return cameraX; }
        private double cameraY() { return cameraY; }
        private double cameraZ() { return cameraZ; }
        private int viewportWidth() { return viewportWidth; }
        private int viewportHeight() { return viewportHeight; }
        private VanillaRenderBoundary vanillaBoundary() { return vanillaBoundary; }
        private float subdivisionArea() { return subdivisionArea; }
        private PriorityQueue<LodSectionCoordinate> pending() { return pending; }
        private List<LodSectionCoordinate> selected() { return selected; }
        private long startedFrame() { return startedFrame; }
        private String invalidationReason() { return invalidationReason; }
    }

    private static void releaseLodMeshBuffer(@Nullable GpuBuffer buffer, long sectionKey) {
        if (buffer == null) {
            return;
        }
        try {
            buffer.close();
        } catch (RuntimeException exception) {
            Logger.error("Failed to release Blaze3D LoD mesh " + WorldEngine.pprintPos(sectionKey) + ".", exception);
        }
    }

    private record QuadCounts(int opaque, int water) {
        private boolean isEmpty() {
            return opaque == 0 && water == 0;
        }
    }

    private record LodSectionMesh(LodSectionCoordinate coordinate, GpuBuffer instanceBuffer,
                                  int opaqueQuadCount, int waterQuadCount, int aabb,
                                  GpuBufferSlice sectionUniform, @Nullable GpuBufferSlice opaqueInstances,
                                  @Nullable GpuBufferSlice waterInstances) {
        private LodSectionMesh(LodSectionCoordinate coordinate, GpuBuffer buffer,
                               int opaqueQuads, int waterQuads, int aabb) {
            this(coordinate, buffer, opaqueQuads, waterQuads, aabb, buffer.slice(0, Blaze3dQuadEncoder.SECTION_BYTES),
                    opaqueQuads == 0 ? null : buffer.slice(Blaze3dQuadEncoder.SECTION_BYTES + (long) waterQuads * Blaze3dSectionMesh.QUAD_STRIDE,
                            (long) opaqueQuads * Blaze3dSectionMesh.QUAD_STRIDE),
                    waterQuads == 0 ? null : buffer.slice(Blaze3dQuadEncoder.SECTION_BYTES, (long) waterQuads * Blaze3dSectionMesh.QUAD_STRIDE));
        }
    }

    private static void addMarker(BufferBuilder builder, CameraTransform camera, TextureAtlasSprite dirtSprite) {
        Vector3fc forward = Minecraft.getInstance().gameRenderer.mainCamera().forwardVector();
        float horizontalLength = (float) Math.sqrt(forward.x() * forward.x() + forward.z() * forward.z());
        float forwardX = horizontalLength > 0.0001f ? forward.x() / horizontalLength : 1.0f;
        float forwardZ = horizontalLength > 0.0001f ? forward.z() / horizontalLength : 0.0f;
        int vanillaRenderDistance = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
        int markerDistance = Math.max(24, Math.min(64, Math.max(24, vanillaRenderDistance / 2)));

        float centerX = (float) (camera.x + forwardX * markerDistance);
        float centerY = (float) camera.y;
        float centerZ = (float) (camera.z + forwardZ * markerDistance);
        float halfSize = LOD_MARKER_SIZE * 0.5f;

        int markerLodLevel = 0;
        int sectionSize = sectionSize(markerLodLevel);
        int lodX = Math.floorDiv((int) Math.floor(centerX), sectionSize);
        int lodY = Math.floorDiv((int) Math.floor(centerY), sectionSize);
        int lodZ = Math.floorDiv((int) Math.floor(centerZ), sectionSize);

        float minX = centerX - halfSize;
        float minY = centerY - halfSize;
        float minZ = centerZ - halfSize;
        float maxX = centerX + halfSize;
        float maxY = centerY + halfSize;
        float maxZ = centerZ + halfSize;

        if (frameCount == 0) {
            Logger.info("Blaze3D probe marker: camera=" + camera.x + "," + camera.y + "," + camera.z
                    + ", level=" + markerLodLevel + " section=" + lodX + "," + lodY + "," + lodZ
                    + ", center=" + centerX + "," + centerY + "," + centerZ
                    + ", size=" + (halfSize * 2.0f) + ", distance=" + markerDistance);
        }

        addTexturedFace(builder, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, dirtSprite, 255, 255, 255);
        addTexturedFace(builder, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, dirtSprite, 215, 215, 215);
        addTexturedFace(builder, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, dirtSprite, 190, 190, 190);
        addTexturedFace(builder, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, dirtSprite, 225, 225, 225);
        addTexturedFace(builder, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ, dirtSprite, 255, 255, 255);
        addTexturedFace(builder, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, dirtSprite, 115, 115, 115);
    }

    private static void addTexturedFace(BufferBuilder builder,
                                        float x1, float y1, float z1,
                                        float x2, float y2, float z2,
                                        float x3, float y3, float z3,
                                        float x4, float y4, float z4,
                                        TextureAtlasSprite sprite,
                                        int red, int green, int blue) {
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        addTexturedVertex(builder, x1, y1, z1, u0, v1, red, green, blue);
        addTexturedVertex(builder, x2, y2, z2, u1, v1, red, green, blue);
        addTexturedVertex(builder, x3, y3, z3, u1, v0, red, green, blue);
        addTexturedVertex(builder, x1, y1, z1, u0, v1, red, green, blue);
        addTexturedVertex(builder, x3, y3, z3, u1, v0, red, green, blue);
        addTexturedVertex(builder, x4, y4, z4, u0, v0, red, green, blue);
    }

    private static void addTexturedVertex(BufferBuilder builder, float x, float y, float z, float u, float v, int red, int green, int blue) {
        builder.addVertex(x, y, z).setUv(u, v).setColor(red, green, blue, 255);
    }
}
