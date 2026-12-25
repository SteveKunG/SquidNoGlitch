package com.stevekung.squidnoglitch.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.passive.EntitySquid;

@Mixin(EntityTrackerEntry.class)
class MixinEntityTrackerEntry
{
    @Shadow
    Entity myEntity;

    /**
     * <p>Fix for <a href="https://bugs.mojang.com/browse/MC-39263">MC-39263</a></p>
     *
     * <p>On the first update, the tracker saves the new position as already sent, but only sends the movement packet if the entity is an arrow.
     * A squid summoned with {@code Motion} makes its whole horizontal move in that tick, so the client never receives it and renders the squid away from its real position.</p>
     *
     * <p>Treat squids the same as arrows, so the first movement is sent to the client.</p>
     */
    @ModifyExpressionValue(method = "sendLocationToAllClients", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/entity/projectile/EntityArrow"))
    private boolean squidnoglitch$sendFirstMovement(boolean isArrow)
    {
        return isArrow || this.myEntity instanceof EntitySquid;
    }
}