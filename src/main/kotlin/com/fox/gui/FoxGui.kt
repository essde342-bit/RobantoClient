package com.fox.gui

import com.fox.FoxClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.widget.ButtonWidget
import net.minecraft.client.gui.widget.CheckboxWidget
import net.minecraft.text.Text

class FoxGui : Screen(Text.literal("Fox Client")) {
    private lateinit var killAuraCheck: CheckboxWidget
    private lateinit var onlyCritsCheck: CheckboxWidget
    private lateinit var espCheck: CheckboxWidget
    private lateinit var boxCheck: CheckboxWidget
    private lateinit var skeletonCheck: CheckboxWidget

    private companion object {
        const val PANEL_WIDTH = 240
        const val PANEL_HEIGHT = 214
    }

    override fun init() {
        super.init()

        val panelX = (width - PANEL_WIDTH) / 2
        val panelY = (height - PANEL_HEIGHT) / 2
        val controlX = panelX + 22
        var y = panelY + 47

        killAuraCheck = CheckboxWidget.builder(Text.literal("KillAura"), textRenderer)
            .pos(controlX, y)
            .checked(FoxClient.KILL_AURA.enabled)
            .build()
        addDrawableChild(killAuraCheck)
        y += 24

        onlyCritsCheck = CheckboxWidget.builder(Text.literal("Only Crits"), textRenderer)
            .pos(controlX + 18, y)
            .checked(FoxClient.KILL_AURA.onlyCrits)
            .build()
        addDrawableChild(onlyCritsCheck)
        y += 33

        espCheck = CheckboxWidget.builder(Text.literal("ESP"), textRenderer)
            .pos(controlX, y)
            .checked(FoxClient.ESP.enabled)
            .build()
        addDrawableChild(espCheck)
        y += 24

        boxCheck = CheckboxWidget.builder(Text.literal("Box"), textRenderer)
            .pos(controlX + 18, y)
            .checked(FoxClient.ESP.box)
            .build()
        addDrawableChild(boxCheck)
        y += 24

        skeletonCheck = CheckboxWidget.builder(Text.literal("Skeleton"), textRenderer)
            .pos(controlX + 18, y)
            .checked(FoxClient.ESP.skeleton)
            .build()
        addDrawableChild(skeletonCheck)

        addDrawableChild(
            ButtonWidget.builder(Text.literal("Close")) { close() }
                .position(panelX + (PANEL_WIDTH - 100) / 2, panelY + 180)
                .size(100, 20)
                .build()
        )
    }

    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        val panelX = (width - PANEL_WIDTH) / 2
        val panelY = (height - PANEL_HEIGHT) / 2
        val panelRight = panelX + PANEL_WIDTH
        val panelBottom = panelY + PANEL_HEIGHT

        // Use flat fills instead of Minecraft's blurred screen background.
        context.fill(0, 0, width, height, 0x78000000.toInt())

        // Square-cornered panel with a subtle shadow and a simple border.
        context.fill(panelX + 4, panelY + 4, panelRight + 4, panelBottom + 4, 0x50000000)
        context.fill(panelX, panelY, panelRight, panelBottom, 0xF0181D26.toInt())
        context.fill(panelX, panelY, panelRight, panelY + 2, 0xFF78A9FF.toInt())
        context.fill(panelX, panelY, panelX + 1, panelBottom, 0xFF454D5B.toInt())
        context.fill(panelRight - 1, panelY, panelRight, panelBottom, 0xFF454D5B.toInt())
        context.fill(panelX, panelBottom - 1, panelRight, panelBottom, 0xFF454D5B.toInt())
        context.fill(panelX + 14, panelY + 34, panelRight - 14, panelY + 35, 0xFF343B48.toInt())

        context.drawCenteredTextWithShadow(
            textRenderer,
            Text.literal("FOX CLIENT"),
            width / 2,
            panelY + 14,
            0xFFFFFFFF.toInt()
        )

        super.render(context, mouseX, mouseY, delta)
    }

    override fun close() {
        FoxClient.KILL_AURA.enabled = killAuraCheck.isChecked
        FoxClient.KILL_AURA.onlyCrits = onlyCritsCheck.isChecked
        FoxClient.ESP.enabled = espCheck.isChecked
        FoxClient.ESP.box = boxCheck.isChecked
        FoxClient.ESP.skeleton = skeletonCheck.isChecked
        super.close()
    }

    override fun shouldCloseOnEsc() = true
}
