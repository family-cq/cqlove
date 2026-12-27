package com.cqgzs.cqlove.mixin;

import java.util.List;
import net.minecraft.world.level.levelgen.SurfaceRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * SurfaceRules.SequenceRuleSource 为包级私有记录类，
 * 通过 Mixin 访问器读取 sequence 列表以插入自定义地表明细规则。
 */
@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$SequenceRuleSource")
public interface SurfaceRulesSequenceAccessor {
    @Accessor("sequence")
    List<SurfaceRules.RuleSource> cqlove$getSequence();
}
