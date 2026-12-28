package com.example.myhud;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SatanSword extends Item {
    public SatanSword(Settings settings) {
        super(settings);
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHit(stack, target, attacker);
        target.setOnFireFor(5);
        attacker.heal(2.0f);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user.isSneaking()) {
            Vec3d dir = user.getRotationVec(1.0f);
            user.addVelocity(dir.x * 1.8, 0.4, dir.z * 1.8);
        } else if (world instanceof ServerWorld server) {
            for (var entity : server.getOtherEntities(user, user.getBoundingBox().expand(6))) {
                if (entity instanceof LivingEntity target) {
                    target.damage(server, server.getDamageSources().playerAttack(user), 8.0f);
                    target.setOnFireFor(6);
                    target.takeKnockback(1.2, user.getX() - target.getX(), user.getZ() - target.getZ());
                }
            }
            server.spawnParticles(ParticleTypes.FLAME, user.getX(), user.getY() + 0.5, user.getZ(),
                    300, 3.0, 0.4, 3.0, 0.05);
        }
        user.getItemCooldownManager().set(user.getStackInHand(hand), 100);
        return ActionResult.SUCCESS;
    }
}
