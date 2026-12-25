package com.stevekung.squidnoglitch.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.squid.Squid;

@Mixin(Squid.class)
abstract class MixinSquid extends AgeableWaterCreature
{
    MixinSquid()
    {
        super(null, null);
    }

    /**
     * <p>Fix for <a href="https://bugs.mojang.com/browse/MC-167008">MC-167008</a></p>
     *
     * <p>Squids apply raw gravity when out of water, which ignores the Slow Falling effect. Limit the gravity while falling, same as {@link net.minecraft.world.entity.LivingEntity#getEffectiveGravity()}.</p>
     *
     * <p>Originally based on the fix by <a href="https://bugs.mojang.com/secure/ViewProfile.jspa?name=Thumpbacker">Thumpbacker</a></p>
     */
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "net/minecraft/world/entity/animal/squid/Squid.getGravity()D"))
    private double squidnoglitch$applySlowFallingGravity(double gravity)
    {
        return this.getDeltaMovement().y <= 0.0D && this.hasEffect(MobEffects.SLOW_FALLING) ? Math.min(gravity, 0.01D) : gravity;
    }

    /**
     * <p>Fix for <a href="https://bugs.mojang.com/browse/MC-132473">MC-132473</a></p>
     *
     * <p>Decreasing Y movement vector to {@code 0.175f} which should stop squids become stuck on land.</p>
     */
    @Mixin(targets = "net.minecraft.world.entity.animal.squid.Squid$SquidRandomMovementGoal")
    static class SquidRandomMovementGoal_MC132473
    {
        @ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "floatValue=0.2F", ordinal = 1))
        private float squidnoglitch$modifyYMovementSpeed(float oldSpeed)
        {
            return 0.175f;
        }
    }

    /**
     * <p>Fix <a href="https://bugs.mojang.com/browse/MC-212687">MC-212687</a></p>
     *
     * <p>Removing {@link net.minecraft.world.entity.LivingEntity#getNoActionTime()} check will restore the movement of squid if the player is far from them.</p>
     *
     * <p>FYI: I'm not sure what is a Mojang standard for mobs that are far from the player. Since Dolphins and Turtles doesn't freeze their movement when the player is far from them.</p>
     */
    @Mixin(targets = "net.minecraft.world.entity.animal.squid.Squid$SquidRandomMovementGoal")
    static class SquidRandomMovementGoal_MC212687
    {
        @Definition(id = "noActionTime", local = @Local(type = int.class))
        @Expression("noActionTime > 100")
        @ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
        private boolean squidnoglitch$skipNoActionTime(boolean original)
        {
            return false;
        }
    }
}