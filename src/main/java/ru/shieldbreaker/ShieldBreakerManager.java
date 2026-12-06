package ru.shieldbreaker;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class ShieldBreakerManager {
    
    // Вызывается из миксина ровно в момент клика
    public static boolean handleAttack(PlayerEntity player, Entity target) {
        if (!ShieldBreakerMod.enabled) return false;

        // Проверяем, что цель держит щит
        if (target instanceof LivingEntity living && living.isBlocking() && living.getActiveItem().isOf(Items.SHIELD)) {
            
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.interactionManager == null) return false;

            int axeSlot = findAxe(player);
            if (axeSlot == -1) return false; // Нет топора — бьем как обычно
            
            int oldSlot = player.getInventory().getSelectedSlot();
            
            // === МГНОВЕННЫЙ ХА-ХА ЩИЛДБРИКЕР ===
            // 1. Меняем слот на топор
            player.getInventory().setSelectedSlot(axeSlot);
            
            // 2. Бьем топором (ломаем щит)
            mc.interactionManager.attackEntity(player, target);
            player.swingHand(Hand.MAIN_HAND);
            
            // 3. Мгновенно возвращаем слот на меч
            player.getInventory().setSelectedSlot(oldSlot);
            
            return true; // Отменяем стандартный удар мечом
        }
        return false;
    }

    private static int findAxe(PlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getStack(i).getItem() instanceof AxeItem) return i;
        }
        return -1;
    }
}
