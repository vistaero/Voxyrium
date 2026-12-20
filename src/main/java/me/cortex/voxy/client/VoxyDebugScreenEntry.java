package me.cortex.voxy.client;

import me.cortex.voxy.client.core.IVoxyRenderSystemHolder;
import me.cortex.voxy.client.core.VoxyRenderSystem;
import me.cortex.voxy.commonImpl.VoxyCommon;
//? if MC_26_4
import net.minecraft.client.gui.components.debug.DebugGroup;
//? endif
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
//? if MC_26_4
//? else
import net.minecraft.resources.Identifier;
//? endif
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class VoxyDebugScreenEntry implements DebugScreenEntry {
//? if MC_26_4
    private static final DebugGroup INSTANCE_DEBUG = DebugGroup.Builder.titled("Voxy").build();
    private static final DebugGroup RENDER_DEBUG = DebugGroup.Builder.titled("Voxy Rendering").build();

//? endif
    @Override
    public void display(DebugScreenDisplayer lines, @Nullable Level world, @Nullable LevelChunk clientChunk, @Nullable LevelChunk chunk) {
        if (!VoxyCommon.isAvailable()) {
            return;
        }

        var instance = VoxyCommon.getInstance();
        if (instance == null) {
            return;
        }

        VoxyRenderSystem vrs = IVoxyRenderSystemHolder.getNullable();

        //lines.addLineToSection();
        List<String> instanceLines = new ArrayList<>();
        instance.addDebug(instanceLines);
//? if MC_26_4
        lines.addToGroup(INSTANCE_DEBUG, instanceLines);
//? else
        lines.addToGroup(Identifier.fromNamespaceAndPath("voxy", "instance_debug"), instanceLines);
//? endif

        if (vrs != null) {
            List<String> renderLines = new ArrayList<>();
            vrs.addDebugInfo(renderLines);
//? if MC_26_4
            lines.addToGroup(RENDER_DEBUG, renderLines);
//? else
            lines.addToGroup(Identifier.fromNamespaceAndPath("voxy", "render_debug"), renderLines);
//? endif
        }
    }


}
