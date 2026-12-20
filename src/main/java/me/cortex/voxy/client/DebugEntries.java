package me.cortex.voxy.client;

import me.cortex.voxy.client.core.IVoxyRenderSystemHolder;
import me.cortex.voxy.client.core.util.GPUTiming;
import me.cortex.voxy.commonImpl.VoxyCommon;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
//? if MC_26_4
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugGroups;
//? else
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
//? endif
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
//? if MC_26_4
import net.minecraft.core.Registry;
//? endif
import net.minecraft.resources.Identifier;
//? if MC_26_4
import net.minecraft.resources.ResourceKey;
//? endif
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class DebugEntries {
//? if MC_26_4
    public static final ResourceKey<DebugScreenEntry> VERSION = key("version");
    public static final ResourceKey<DebugScreenEntry> GPU_DEBUG = key("gpu_debug");

    private static ResourceKey<DebugScreenEntry> key(String path) {
        return ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, Identifier.fromNamespaceAndPath("voxy", path));
    }

//? else
    public static final Identifier GPU_DEBUG = Identifier.fromNamespaceAndPath("voxy", "gpu_debug");
//? endif
    public static void init() {
//? if MC_26_4
        Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, VERSION, new DebugScreenEntry() {
//? else
        DebugScreenEntries.register(Identifier.fromNamespaceAndPath("voxy", "version"), new DebugScreenEntry() {
//? endif
            @Override
            public void display(DebugScreenDisplayer lines, @Nullable Level level, @Nullable LevelChunk levelChunk, @Nullable LevelChunk levelChunk2) {
                if (!VoxyCommon.isAvailable()) {
//? if MC_26_4
                    lines.addToGroup(DebugGroups.MISC, ChatFormatting.RED + "voxy-"+VoxyCommon.MOD_VERSION);//Voxy installed, not avalible
//? else
                    lines.addLine(ChatFormatting.RED + "voxy-"+VoxyCommon.MOD_VERSION);//Voxy installed, not avalible
//? endif
                    return;
                }
                var instance = VoxyCommon.getInstance();
                if (instance == null) {
//? if MC_26_4
                    lines.addToGroup(DebugGroups.MISC, ChatFormatting.YELLOW + "voxy-" + VoxyCommon.MOD_VERSION);//Voxy avalible, no instance active
//? else
                    lines.addLine(ChatFormatting.YELLOW + "voxy-" + VoxyCommon.MOD_VERSION);//Voxy avalible, no instance active
//? endif
                    return;
                }
                //Voxy instance active
//? if MC_26_4
                lines.addToGroup(DebugGroups.MISC, (IVoxyRenderSystemHolder.getNullable()==null?ChatFormatting.DARK_GREEN:ChatFormatting.GREEN)+"voxy-"+VoxyCommon.MOD_VERSION);
//? else
                lines.addLine((IVoxyRenderSystemHolder.getNullable()==null?ChatFormatting.DARK_GREEN:ChatFormatting.GREEN)+"voxy-"+VoxyCommon.MOD_VERSION);
//? endif
            }
        });

//? if MC_26_4
        Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, key("debug"), new VoxyDebugScreenEntry());
//? else
        DebugScreenEntries.register(Identifier.fromNamespaceAndPath("voxy","debug"), new VoxyDebugScreenEntry());
//? endif

//? if MC_26_4
        Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, GPU_DEBUG, new DebugScreenEntry() {
//? else
        DebugScreenEntries.register(GPU_DEBUG, new DebugScreenEntry() {
//? endif
            @Override
            public void display(DebugScreenDisplayer debugScreenDisplayer, @Nullable Level level, @Nullable LevelChunk levelChunk, @Nullable LevelChunk levelChunk2) {

            }
        });
    }

    private static boolean previousGpuDebugEnabled = false;
//? if MC_26_4
    public static void onRebuild(Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> allStatuses, List<ResourceKey<DebugScreenEntry>> enabled) {
//? else
    public static void onRebuild(Map<Identifier, DebugScreenEntryStatus> allStatuses, List<Identifier> enabled) {
//? endif
        var entry = allStatuses.getOrDefault(GPU_DEBUG, DebugScreenEntryStatus.NEVER);
        if ((entry!=DebugScreenEntryStatus.NEVER)!=previousGpuDebugEnabled) {
            previousGpuDebugEnabled ^= true;

            GPUTiming.INSTANCE.setEnabled(previousGpuDebugEnabled);
            RenderStatistics.enabled = previousGpuDebugEnabled;
            var renderer = Minecraft.getInstance().levelExtractor;
            if (renderer!=null)renderer.allChanged();
        }
    }
}
