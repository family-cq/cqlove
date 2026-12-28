package com.cqgzs.cqlove.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

/**
 * 精灵移动控制：地面时像普通生物一样行走（可跳台阶），需要上升 / 在空中时改为飞行。
 *
 * <p>地面路径仍由 {@code GroundPathNavigation} 规划；当目标明显高于自身或自身悬空时，
 * 关闭重力并按归一化方向飞行（含垂直分量），到达后缓慢悬停下降落地。</p>
 */
public class ElfMoveControl extends MoveControl {

    public ElfMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        if (this.operation == MoveControl.Operation.MOVE_TO) {
            double dx = this.wantedX - this.mob.getX();
            double dy = this.wantedY - this.mob.getY();
            double dz = this.wantedZ - this.mob.getZ();
            boolean canFly = !this.mob.isInWater() && !this.mob.isInLava() && !this.mob.isPassenger();
            boolean wantsFlight = canFly && (!this.mob.onGround() || dy > 1.0D);
            if (wantsFlight) {
                this.flyTick(dx, dy, dz);
            } else {
                this.mob.setNoGravity(false);
                super.tick();
            }
        } else {
            if (this.mob.onGround() || this.mob.isInWater() || this.mob.isInLava()) {
                this.mob.setNoGravity(false);
                super.tick();
            } else {
                // 飞在空中且没有目标：悬停缓降，不直接摔落
                this.mob.setNoGravity(true);
                this.mob.setZza(0.0F);
                this.mob.setXxa(0.0F);
                Vec3 current = this.mob.getDeltaMovement();
                this.mob.setDeltaMovement(current.x * 0.6D,
                        Math.max(-0.18D, Math.min(0.0D, current.y - 0.06D)),
                        current.z * 0.6D);
            }
        }
    }

    private void flyTick(double dx, double dy, double dz) {
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 0.05D) {
            this.operation = MoveControl.Operation.WAIT;
            return;
        }
        float yaw = (float) (Mth.atan2(dz, dx) * 180.0F / (float) Math.PI) - 90.0F;
        this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 90.0F));
        double speed = this.speedModifier * Math.max(0.2D, this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)) * 1.6D;
        Vec3 target = new Vec3(dx / dist * speed, dy / dist * speed, dz / dist * speed);
        Vec3 current = this.mob.getDeltaMovement();
        this.mob.setNoGravity(true);
        this.mob.setDeltaMovement(
                current.x + (target.x - current.x) * 0.35D,
                current.y + (target.y - current.y) * 0.35D,
                current.z + (target.z - current.z) * 0.35D);
        this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
    }
}
