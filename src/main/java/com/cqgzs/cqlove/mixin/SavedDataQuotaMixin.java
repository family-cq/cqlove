package com.cqgzs.cqlove.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.nbt.NbtAccounter;
import net.minecraft.world.level.storage.LevelStorageSource;

/**
 * 26.1.2 把世界生成设置（所有维度、群系源参数）保存到存档的
 * {@code data/minecraft/world_gen_settings.dat}，重新进入世界时由
 * {@link LevelStorageSource#readExistingSavedData} 用默认 2MB 的 NBT 记账配额读取。
 *
 * <p>本整合包群系较多（原版 + 暮色森林 + 天境 II + bloxys 等），
 * multi-noise 群系参数使该文件解压后的 NBT 记账体积超过 2MB，
 * 导致“创建世界能进、退出后再进报数据包错误无法加载”。这里把
 * {@code NbtAccounter.defaultQuota()} 的调用替换为 64MB 配额，
 * 其它逻辑保持不变。</p>
 */
@Mixin(LevelStorageSource.class)
public abstract class SavedDataQuotaMixin {

    private static final long CQLOVE_SAVED_DATA_QUOTA = 64L * 1024L * 1024L;

    @Redirect(
            method = "readExistingSavedData",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NbtAccounter;defaultQuota()Lnet/minecraft/nbt/NbtAccounter;"))
    private static NbtAccounter cqlove$enlargeSavedDataQuota() {
        return NbtAccounter.create(CQLOVE_SAVED_DATA_QUOTA);
    }
}
