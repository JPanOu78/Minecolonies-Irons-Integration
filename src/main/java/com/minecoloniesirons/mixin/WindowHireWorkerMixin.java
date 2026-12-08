package com.minecoloniesirons.mixin;

import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.controls.ButtonImage;
import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.api.colony.buildings.modules.IAssignmentModuleView;
import com.minecolonies.core.client.gui.WindowHireWorker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = WindowHireWorker.class, remap = false)
public abstract class WindowHireWorkerMixin extends BOWindow {

    @Shadow
    protected List<IAssignmentModuleView> moduleViews;

    /**
     * Auto-fits job buttons dynamically after MineColonies creates them when more than 4 jobs
     * are available in a Guard Tower / Barracks Tower. Uses @Inject(TAIL) instead of @Overwrite
     * for full compatibility with other mods and across MineColonies versions.
     */
    @Inject(method = "setupJobButtons", at = @At("TAIL"), require = 0)
    private void onSetupJobButtonsTail(CallbackInfo ci) {
        if (this.moduleViews == null || this.moduleViews.size() <= 4) {
            return;
        }

        // Map each job ID to its most recently added ButtonImage child (preserving module order)
        Map<String, ButtonImage> latestByJobId = new LinkedHashMap<>();
        for (IAssignmentModuleView view : this.moduleViews) {
            if (view == null || view.getJobEntry() == null || view.getJobEntry().getKey() == null) {
                continue;
            }
            String id = view.getJobEntry().getKey().toString();
            ButtonImage matched = null;
            for (Pane child : this.getChildren()) {
                if (child instanceof ButtonImage btn && id.equals(btn.getID())) {
                    matched = btn;
                }
            }
            if (matched != null) {
                latestByJobId.put(id, matched);
            }
        }

        List<ButtonImage> visibleButtons = new ArrayList<>(latestByJobId.values());
        int visibleCount = visibleButtons.size();
        if (visibleCount <= 4) {
            return;
        }

        // Available horizontal width from start (x=15) to cancel button (x=375) is ~355px
        final int startX = 15;
        final int y = 30;
        final int height = 17;
        final int spacing = 3;
        final int btnWidth = Math.max(50, (355 - (visibleCount - 1) * spacing) / visibleCount);

        int x = startX;
        for (ButtonImage btn : visibleButtons) {
            btn.setPosition(x, y);
            btn.setSize(btnWidth, height);
            btn.setTextSize(btnWidth, height);
            btn.setTextScale(0.82);
            x += btnWidth + spacing;
        }
    }
}
