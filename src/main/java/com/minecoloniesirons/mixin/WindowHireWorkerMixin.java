package com.minecoloniesirons.mixin;

import com.ldtteam.blockui.Alignment;
import com.ldtteam.blockui.PaneBuilders;
import com.ldtteam.blockui.controls.Button;
import com.ldtteam.blockui.controls.ButtonImage;
import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.api.colony.IColonyView;
import com.minecolonies.api.colony.buildings.modules.IAssignmentModuleView;
import com.minecolonies.api.colony.jobs.registry.JobEntry;
import com.minecolonies.core.client.gui.WindowHireWorker;
import com.minecolonies.core.client.gui.modules.building.WindowBuilderResModule;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(value = WindowHireWorker.class, remap = false)
public abstract class WindowHireWorkerMixin extends BOWindow {

    @Shadow
    protected List<IAssignmentModuleView> moduleViews;

    @Shadow
    protected IColonyView colony;

    @Shadow
    protected IAssignmentModuleView selectedModule;

    @Shadow
    private void jobClicked(Button button) {}

    /**
     * @author Minecolonies Iron's Integration
     * @reason Auto-fit job buttons dynamically when more than 4 jobs are available in Barracks Tower
     */
    @Overwrite
    public void setupJobButtons() {
        if (this.moduleViews == null || this.moduleViews.isEmpty()) {
            return;
        }

        // Count visible job views
        int visibleCount = 0;
        for (IAssignmentModuleView view : this.moduleViews) {
            if (view.getResearchRequirement() == null
                || (this.colony != null
                    && this.colony.getResearchManager() != null
                    && this.colony.getResearchManager().getResearchEffects().getEffectStrength(view.getResearchRequirement()) > 0.0)) {
                visibleCount++;
            }
        }

        if (visibleCount == 0) {
            return;
        }

        // Available horizontal width from start (x=15) to cancel button (x=375) is ~355px
        final int startX = 15;
        final int y = 30;
        final int height = 17;

        int btnWidth;
        int spacing;

        if (visibleCount <= 4) {
            btnWidth = 86;
            spacing = 4;
        } else {
            spacing = 3;
            btnWidth = Math.max(50, (355 - (visibleCount - 1) * spacing) / visibleCount);
        }

        int x = startX;

        for (IAssignmentModuleView view : this.moduleViews) {
            if (view.getResearchRequirement() != null
                && this.colony != null
                && this.colony.getResearchManager() != null
                && this.colony.getResearchManager().getResearchEffects().getEffectStrength(view.getResearchRequirement()) <= 0.0) {
                continue;
            }

            JobEntry jobEntry = view.getJobEntry();
            ButtonImage btn = new ButtonImage();
            btn.setImage(ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/builder_button_medium.png"));
            btn.setPosition(x, y);

            if (!view.getAssignedCitizens().isEmpty()) {
                btn.setText(Component.translatableEscape(jobEntry.getTranslationKey())
                    .append(Component.literal(" (" + view.getAssignedCitizens().size() + ")")));
            } else {
                btn.setText(Component.translatableEscape(jobEntry.getTranslationKey()));
            }

            btn.setID(jobEntry.getKey().toString());
            btn.setHandler(this::jobClicked);
            btn.setSize(btnWidth, height);
            btn.setTextSize(btnWidth, height);
            if (visibleCount > 4) {
                btn.setTextScale(0.82);
            }
            this.addChild(btn);

            PaneBuilders.tooltipBuilder()
                .hoverPane(btn)
                .build()
                .setText(Component.translatableEscape(jobEntry.getKey().toString() + ".desc"));

            if (selectedModule != null && jobEntry.equals(selectedModule.getJobEntry())) {
                btn.disable();
            } else {
                btn.enable();
            }

            btn.setColors(WindowBuilderResModule.BLACK);
            btn.setTextAlignment(Alignment.MIDDLE);

            x += btnWidth + spacing;
        }
    }
}
