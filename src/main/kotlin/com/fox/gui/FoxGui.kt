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
    
    override fun init() {
        super.init()
        val x = width / 2 - 50
        var y = height / 2 - 60
        
        killAuraCheck = CheckboxWidget.builder(Text.literal("KillAura"), textRenderer)
            .pos(x, y).checked(FoxClient.KILL_AURA.enabled).build()
        addDrawableChild(killAuraCheck)
        y += 25
        
        onlyCritsCheck = CheckboxWidget.builder(Text.literal("Only Crits"), textRenderer)
            .pos(x + 20, y).checked(FoxClient.KILL_AURA.onlyCrits).build()
        addDrawableChild(onlyCritsCheck)
        y += 35
        
        espCheck = CheckboxWidget.builder(Text.literal("ESP"), textRenderer)
            .pos(x, y).checked(FoxClient.ESP.enabled).build()
        addDrawableChild(espCheck)
        y += 25
        
        boxCheck = CheckboxWidget.builder(Text.literal("Box"), textRenderer)
            .pos(x + 20, y).checked(FoxClient.ESP.box).build()
        addDrawableChild(boxCheck)
        y += 25
        
        skeletonCheck = CheckboxWidget.builder(Text.literal("Skeleton"), textRenderer)
            .pos(x + 20, y).checked(FoxClient.ESP.skeleton).build()
        addDrawableChild(skeletonCheck)
        y += 35
        
        addDrawableChild(ButtonWidget.builder(Text.literal("Close")) { close() }
            .position(x, y).size(100, 20).build())
    }
    
    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground(context, mouseX, mouseY, delta)
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Fox Client"), width / 2, height / 2 - 80, 0xFFFFFF)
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
