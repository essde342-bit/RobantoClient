package com.fox.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

/**
 * Client-side brewing helper. It only interacts with an already-open brewing stand.
 */
public final class AutoBrewer {
    private static final int FIRST_PLAYER_SLOT = 5;
    private static final int FIRST_BOTTLE_SLOT = 0;
    private static final int LAST_BOTTLE_SLOT = 2;
    private static final int INGREDIENT_SLOT = 3;
    private static final int FUEL_SLOT = 4;
    private static final int ACTION_DELAY_TICKS = 6;

    private static boolean enabled = false;
    private static int actionCooldown = 0;
    private static String lastStatus = "";

    private AutoBrewer() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        actionCooldown = 0;
        lastStatus = "";

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            publish(client, enabled
                ? "Автозельевар включён. Открой зельеварку."
                : "Автозельевар выключен.");
        }
    }

    public static void tick(MinecraftClient client) {
        if (!enabled || client.player == null || client.interactionManager == null) {
            return;
        }

        if (!(client.currentScreen instanceof net.minecraft.client.gui.screen.ingame.BrewingStandScreen)
            || !(client.player.currentScreenHandler instanceof BrewingStandScreenHandler handler)) {
            publish(client, "Открой окно зельеварки для работы автозельевара.");
            return;
        }

        if (actionCooldown > 0) {
            actionCooldown--;
            return;
        }

        if (!handler.getCursorStack().isEmpty()) {
            publish(client, "Освободи курсор, чтобы автозельевар мог работать.");
            return;
        }

        if (handler.getBrewTime() > 0) {
            publish(client, "Зелье варится...");
            return;
        }

        BrewPlan plan = inspectBottles(handler);
        if (!plan.hasBottle()) {
            publish(client, "Поставь обычную бутылочку с водой в один из слотов зельеварки.");
            return;
        }

        if (plan.step() == null) {
            if (plan.hasUnsupportedPotion()) {
                publish(client, "Поддерживаются только вода, неловкое зелье, ночное зрение и невидимость.");
                return;
            }

            ItemStack leftover = handler.getSlot(INGREDIENT_SLOT).getStack();
            if (!leftover.isEmpty()) {
                quickMove(client, handler, INGREDIENT_SLOT);
                actionCooldown = ACTION_DELAY_TICKS;
                publish(client, "Возвращаю остаток ингредиента в инвентарь.");
                return;
            }

            publish(client, "Готово: зелье невидимости 8:00.");
            return;
        }

        ItemStack fuelStack = handler.getSlot(FUEL_SLOT).getStack();
        if (handler.getFuel() <= 0) {
            if (fuelStack.isOf(Items.BLAZE_POWDER)) {
                actionCooldown = ACTION_DELAY_TICKS;
                publish(client, "Загружается топливо...");
                return;
            }

            int fuelInventorySlot = findInventorySlot(handler, Items.BLAZE_POWDER);
            if (fuelInventorySlot < 0) {
                publish(client, "Не хватает топлива: Blaze Powder.");
                return;
            }

            quickMove(client, handler, fuelInventorySlot);
            actionCooldown = ACTION_DELAY_TICKS;
            publish(client, "Добавляю Blaze Powder в топливный слот.");
            return;
        }

        ItemStack currentIngredient = handler.getSlot(INGREDIENT_SLOT).getStack();
        if (!currentIngredient.isEmpty()) {
            if (currentIngredient.isOf(plan.step().ingredient())) {
                publish(client, "Ожидаю завершения варки...");
                return;
            }

            quickMove(client, handler, INGREDIENT_SLOT);
            actionCooldown = ACTION_DELAY_TICKS;
            publish(client, "Возвращаю предыдущий ингредиент в инвентарь.");
            return;
        }

        int ingredientInventorySlot = findInventorySlot(handler, plan.step().ingredient());
        if (ingredientInventorySlot < 0) {
            publish(client, "Не хватает ингредиента: " + plan.step().ingredient().getName().getString() + ".");
            return;
        }

        quickMove(client, handler, ingredientInventorySlot);
        actionCooldown = ACTION_DELAY_TICKS;
        publish(client, "Добавляю ингредиент: " + plan.step().ingredient().getName().getString() + ".");
    }

    private static BrewPlan inspectBottles(BrewingStandScreenHandler handler) {
        boolean hasBottle = false;
        boolean hasUnsupportedPotion = false;
        BrewStep selected = null;

        for (int slot = FIRST_BOTTLE_SLOT; slot <= LAST_BOTTLE_SLOT; slot++) {
            ItemStack bottle = handler.getSlot(slot).getStack();
            if (bottle.isEmpty() || !bottle.isOf(Items.POTION)) {
                continue;
            }

            hasBottle = true;
            PotionContentsComponent contents = bottle.get(DataComponentTypes.POTION_CONTENTS);
            if (contents == null) {
                hasUnsupportedPotion = true;
                continue;
            }

            if (contents.matches(Potions.LONG_INVISIBILITY)) {
                continue;
            }

            BrewStep candidate = getStep(contents);
            if (candidate == null) {
                hasUnsupportedPotion = true;
                continue;
            }

            if (selected == null || candidate.order() < selected.order()) {
                selected = candidate;
            }
        }

        return new BrewPlan(hasBottle, hasUnsupportedPotion, selected);
    }

    private static BrewStep getStep(PotionContentsComponent contents) {
        if (contents.matches(Potions.WATER)) {
            return new BrewStep(0, Items.NETHER_WART);
        }
        if (contents.matches(Potions.AWKWARD)) {
            return new BrewStep(1, Items.GOLDEN_CARROT);
        }
        if (contents.matches(Potions.NIGHT_VISION)) {
            return new BrewStep(2, Items.FERMENTED_SPIDER_EYE);
        }
        if (contents.matches(Potions.INVISIBILITY)) {
            return new BrewStep(3, Items.REDSTONE);
        }
        return null;
    }

    private static int findInventorySlot(BrewingStandScreenHandler handler, Item item) {
        for (int slot = FIRST_PLAYER_SLOT; slot < handler.slots.size(); slot++) {
            if (handler.getSlot(slot).getStack().isOf(item)) {
                return slot;
            }
        }
        return -1;
    }

    private static void quickMove(
        MinecraftClient client,
        BrewingStandScreenHandler handler,
        int slot
    ) {
        client.interactionManager.clickSlot(
            handler.syncId,
            slot,
            0,
            SlotActionType.QUICK_MOVE,
            client.player
        );
    }

    private static void publish(MinecraftClient client, String message) {
        if (client.player != null && !message.equals(lastStatus)) {
            client.player.sendMessage(Text.literal(message), true);
            lastStatus = message;
        }
    }

    private record BrewStep(int order, Item ingredient) {
    }

    private record BrewPlan(boolean hasBottle, boolean hasUnsupportedPotion, BrewStep step) {
    }
}
