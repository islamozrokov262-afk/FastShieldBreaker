package ru.shieldbreaker;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class ShieldBreakerManager {
    
    // Защита от бесконечной рекурсии
    private static boolean isBreakerActive = false;

    public static boolean handleAttack(PlayerEntity player, Entity target) {
        if (!ShieldBreakerMod.enabled) return false;
        
        // Если мы уже ломаем щит (вызван этот же метод) - просто пропускаем удар
        if (isBreakerActive) {
            return false; 
        }

        if (target instanceof LivingEntity living && living.isBlocking() && living.getActiveItem().isOf(Items.SHIELD)) {
            
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.interactionManager == null) return false;

            int axeSlot = findAxe(player);
            if (axeSlot == -1) return false; 
            
            int oldSlot = player.getInventory().getSelectedSlot();
            
            // Включаем флаг, чтобы миксин не сработал на наш же удар
            isBreakerActive = true; 
            try {
                // 1. Меняем слот на топор
                player.getInventory().setSelectedSlot(axeSlot);
                
                // 2. Бьем топором
                mc.interactionManager.attackEntity(player, target);
                player.swingHand(Hand.MAIN_HAND);
                
                // 3. Возвращаем слот на меч
                player.getInventory().setSelectedSlot(oldSlot);
            } finally {
                // Выключаем флаг
                isBreakerActive = false;
            }
            
            return true; // Отменяем обычный удар мечом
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
