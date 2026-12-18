package com.zimberkik.zimqol.event;

import com.zimberkik.zimqol.ZimQoL;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EventHandler {
    
    private static long lastSuperJumpTime = 0;

    // --- НОВАЯ МЕХАНИКА: УРОН ОТ ПАДЕНИЯ ТОЛЬКО ПОСЛЕ 5 БЛОКОВ ---
    @SubscribeEvent
    public void onFallDamage(LivingFallEvent event) {
        if (event.getEntityLiving() instanceof PlayerEntity) {
            float distance = event.getDistance();
            
            if (distance <= 5.0f) {
                // Если упали на 5 блоков или меньше — урона нет
                event.setCanceled(true);
            } else {
                // Если больше 5, уменьшаем дистанцию на 2 блока, 
                // чтобы ванильный урон (который начинается с 3 блоков) начался только с 5.
                event.setDistance(distance - 2.0f);
            }
        }
    }

    @SubscribeEvent
    public void onItemEaten(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntityLiving() instanceof PlayerEntity) {
            if (event.getItem().getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
                PlayerEntity player = (PlayerEntity) event.getEntityLiving();
                player.getFoodData().eat(20, 20.0f);
            }
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        PlayerEntity player = event.getPlayer();
        ItemStack stack = event.getItemStack();
        if (player.isShiftKeyDown()) return;

        EquipmentSlotType slot = null;
        if (stack.getItem() == Items.ELYTRA) slot = EquipmentSlotType.CHEST;
        else if (stack.getItem() instanceof ArmorItem) slot = ((ArmorItem) stack.getItem()).getSlot();

        if (slot != null && !event.getWorld().isClientSide) {
            ItemStack equipped = player.getItemBySlot(slot);
            player.setItemSlot(slot, stack.copy());
            player.setItemInHand(event.getHand(), equipped.copy());
            event.setCanceled(true);
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        if (event.getEntityLiving() instanceof PlayerEntity && !event.getEntityLiving().level.isClientSide) {
            PlayerEntity player = (PlayerEntity) event.getEntityLiving();
            if (event.getAmount() >= player.getHealth() && !player.isInvulnerableTo(event.getSource())) {
                ItemStack offhand = player.getItemBySlot(EquipmentSlotType.OFFHAND);
                if (offhand.getItem() == Items.TOTEM_OF_UNDYING) {
                    player.getPersistentData().putBoolean("zimqol_totem_popped", true);
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            PlayerEntity player = event.player;

            if (!player.level.isClientSide && player.getPersistentData().getBoolean("zimqol_totem_popped")) {
                for (int i = 0; i < player.inventory.getContainerSize(); i++) {
                    ItemStack stack = player.inventory.getItem(i);
                    if (!stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) {
                        player.setItemSlot(EquipmentSlotType.OFFHAND, stack.copy());
                        player.inventory.setItem(i, ItemStack.EMPTY); 
                        break;
                    }
                }
                player.getPersistentData().putBoolean("zimqol_totem_popped", false);
            }
        }
    }

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (KeyHandler.isNoFog) {
            event.setDensity(0.0f);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) return;

            if (KeyHandler.isFullbright) {
                if (mc.options.gamma < 10.0) mc.options.gamma = 10.0;
            }

            // НАШ СУПЕР-ПРЫЖОК
            if (KeyHandler.SUPER_JUMP_KEY.consumeClick()) {
                if (mc.player.isOnGround()) {
                    long now = System.currentTimeMillis();
                    
                    if (now - lastSuperJumpTime >= 3000) {
                        lastSuperJumpTime = now;
                        
                        Vector3d look = mc.player.getLookAngle();
                        
                        double newX = look.x * 1.5;
                        double newY = 0.85;
                        double newZ = look.z * 1.5;
                        
                        mc.player.setDeltaMovement(newX, newY, newZ);
                        ZimQoL.CHANNEL.sendToServer(new com.zimberkik.zimqol.network.JumpPacket(newX, newY, newZ));
                    }
                }
            }
        }
    }
}