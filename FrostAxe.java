package com.example.myhud;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class FrostAxe extends AxeItem {
    public FrostAxe(Settings settings) {
        super(ToolMaterial.NETHERITE, 8.0f, -3.0f, settings);
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHit(stack, target, attacker);
        freeze(target);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world instanceof ServerWorld server) {
            for (var entity : server.getOtherEntities(user, user.getBoundingBox().expand(5))) {
                if (entity instanceof LivingEntity target) {
                    target.damage(server, server.getDamageSources().playerAttack(user), 6.0f);
                    target.takeKnockback(1.5, user.getX() - target.getX(), user.getZ() - target.getZ());
                    freeze(target);
                }
            }
            server.spawnParticles(ParticleTypes.SNOWFLAKE, user.getX(), user.getY() + 0.5, user.getZ(),
                    250, 2.5, 0.5, 2.5, 0.05);
            user.getItemCooldownManager().set(user.getStackInHand(hand), 100);
        }
        return ActionResult.SUCCESS;
    }

    private void freeze(LivingEntity target) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2));
        if (target.getEntityWorld() instanceof ServerWorld server) {
            server.spawnParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + 1, target.getZ(),
                    30, 0.4, 0.6, 0.4, 0.02);
        }
    }
}
