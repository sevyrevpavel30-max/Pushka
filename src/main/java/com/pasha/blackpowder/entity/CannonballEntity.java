package com.pasha.blackpowder.entity;

import com.pasha.blackpowder.config.BlackpowderConfig;
import com.pasha.blackpowder.registry.ModEntities;
import com.pasha.blackpowder.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;

public class CannonballEntity extends ThrowableProjectile implements ItemSupplier {
    private int lifeTicks = 0;

    public CannonballEntity(EntityType<? extends CannonballEntity> type, Level level) {
        super(type, level);
    }

    public CannonballEntity(Level level, double x, double y, double z) {
        super(ModEntities.CANNONBALL.get(), x, y, z, level);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected float getGravity() {
        return 0.042F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), 0, 0.02, 0);
        }
        if (++lifeTicks > 200) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide) {
            Entity target = result.getEntity();
            float damage = BlackpowderConfig.CANNONBALL_DAMAGE.get().floatValue();
            target.hurt(this.damageSources().thrown(this, this.getOwner()), damage);
            explodeAndDiscard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            explodeAndDiscard();
        }
    }

    private void explodeAndDiscard() {
        float power = BlackpowderConfig.CANNON_EXPLOSION_POWER.get().floatValue();
        Level.ExplosionInteraction interaction = BlackpowderConfig.CANNON_BREAKS_BLOCKS.get()
                ? Level.ExplosionInteraction.TNT
                : Level.ExplosionInteraction.NONE;
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), power, interaction);
        this.discard();
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.CANNONBALL.get());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
