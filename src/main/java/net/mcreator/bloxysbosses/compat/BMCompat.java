package net.mcreator.bloxysbosses.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Bloxy 1.21.1 -> 26.1.2 通用兼容工具。
 */
public final class BMCompat {
    private BMCompat() {
    }

    /** 侧安全的 RegistryAccess（优先逻辑服务端，其次客户端世界）。 */
    public static RegistryAccess registryAccess() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.level != null) {
            return mc.level.registryAccess();
        }
        return RegistryAccess.EMPTY;
    }

    /** 26.1.2 的 ItemStack.enchant 需要 Holder&lt;Enchantment&gt;，此处接受旧式 ResourceKey。 */
    public static void enchant(ItemStack stack, ResourceKey<Enchantment> key, int level) {
        if (stack == null || key == null) {
            return;
        }
        RegistryAccess ra = registryAccess();
        stack.enchant(ra.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key), level);
    }

    /** 26.1.2 的 Entity.moveTo 不再接受 Vec3。 */
    public static void moveTo(Entity entity, Vec3 pos) {
        entity.setPos(pos.x, pos.y, pos.z);
    }

    /** LevelAccessor 在 26.1.2 不再暴露 isRaining()。 */
    public static boolean isRaining(LevelAccessor level) {
        return level instanceof Level l && l.isRaining();
    }

    /** 26.1.2 AbstractArrow 已移除 setKnockback(int)，保留空实现兼容旧调用。 */
    public static void setKnockback(AbstractArrow arrow, int knockback) {
    }
}
