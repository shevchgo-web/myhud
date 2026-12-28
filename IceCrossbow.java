package com.example.myhud;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class IceCrossbow extends Item {
    public IceCrossbow(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world instanceof ServerWorld server) {
            shoot(server, user);
            user.getItemCooldownManager().set(user.getStackInHand(hand), 20);
        }
        return ActionResult.SUCCESS;
    }

    private void shoot(ServerWorld server, PlayerEntity user) {
        Vec3d start = user.getEyePos();
        Vec3d dir = user.getRotationVec(1.0f);
        for (double d = 1; d <= 30; d += 0.5) {
            Vec3d p = start.add(dir.multiply(d));
            if (server.getBlockState(BlockPos.ofFloored(p)).isOpaque()) return;
            server.spawnParticles(ParticleTypes.SNOWFLAKE, p.x, p.y, p.z, 3, 0.05, 0.05, 0.05, 0.0);
            Box box = new Box(p.x - 0.4, p.y - 0.4, p.z - 0.4, p.x + 0.4, p.y + 0.4, p.z + 0.4);
            for (var entity : server.getOtherEntities(user, box)) {
                if (entity instanceof LivingEntity target && target.isAlive()) {
                    target.damage(server, server.getDamageSources().playerAttack(user), 9.0f);
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 4));
                    target.setFrozenTicks(300);
                    server.spawnParticles(ParticleTypes.SNOWFLAKE, p.x, p.y, p.z, 60, 0.4, 0.6, 0.4, 0.1);
                    return;
                }
            }
        }
    }
}
