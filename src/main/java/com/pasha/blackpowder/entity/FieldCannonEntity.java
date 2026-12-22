package com.pasha.blackpowder.entity;

import com.pasha.blackpowder.config.BlackpowderConfig;
import com.pasha.blackpowder.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class FieldCannonEntity extends Entity {
    public static final int AMMO_NONE = 0;
    public static final int AMMO_CANNONBALL = 1;
    public static final int AMMO_GRAPESHOT = 2;

    public static final String LEAD_TOW_UUID_TAG = "BlackpowderTowUUID";
    public static final String LEAD_TOW_NAME_TAG = "BlackpowderTowName";

    private static final EntityDataAccessor<Boolean> DATA_POWDER =
            SynchedEntityData.defineId(FieldCannonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_AMMO =
            SynchedEntityData.defineId(FieldCannonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_BARREL_PITCH =
            SynchedEntityData.defineId(FieldCannonEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_TOWING_ID =
            SynchedEntityData.defineId(FieldCannonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_RECOIL =
            SynchedEntityData.defineId(FieldCannonEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID towingEntityUuid = null;
    private float driverForwardInput = 0.0F;
    private float damageTaken = 0.0F;
    private int fireCooldown = 0;

    // Client-side smooth animation state
    public float wheelRotation = 0.0F;
    public float wheelRotationO = 0.0F;

    public FieldCannonEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
        this.setMaxUpStep(1.1F);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_POWDER, false);
        this.entityData.define(DATA_AMMO, AMMO_NONE);
        this.entityData.define(DATA_BARREL_PITCH, -6.0F);
        this.entityData.define(DATA_TOWING_ID, -1);
        this.entityData.define(DATA_RECOIL, 0);
    }

    public boolean hasPowder() {
        return this.entityData.get(DATA_POWDER);
    }

    public void setPowder(boolean powder) {
        this.entityData.set(DATA_POWDER, powder);
    }

    public int getAmmoType() {
        return this.entityData.get(DATA_AMMO);
    }

    public void setAmmoType(int ammo) {
        this.entityData.set(DATA_AMMO, ammo);
    }

    public float getBarrelPitch() {
        return this.entityData.get(DATA_BARREL_PITCH);
    }

    public void setBarrelPitch(float pitch) {
        this.entityData.set(DATA_BARREL_PITCH, Mth.clamp(pitch, -38.0F, 12.0F));
    }

    public int getTowingEntityId() {
        return this.entityData.get(DATA_TOWING_ID);
    }

    public int getRecoilTicks() {
        return this.entityData.get(DATA_RECOIL);
    }

    public void setDriverInput(float forward) {
        this.driverForwardInput = Mth.clamp(forward, -1.0F, 1.0F);
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setPowder(tag.getBoolean("Powder"));
        setAmmoType(tag.getInt("Ammo"));
        setBarrelPitch(tag.contains("BarrelPitch") ? tag.getFloat("BarrelPitch") : -6.0F);
        if (tag.hasUUID("TowingUUID")) {
            this.towingEntityUuid = tag.getUUID("TowingUUID");
        } else {
            this.towingEntityUuid = null;
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Powder", hasPowder());
        tag.putInt("Ammo", getAmmoType());
        tag.putFloat("BarrelPitch", getBarrelPitch());
        if (this.towingEntityUuid != null) {
            tag.putUUID("TowingUUID", this.towingEntityUuid);
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.wheelRotationO = this.wheelRotation;

        if (this.fireCooldown > 0) {
            this.fireCooldown--;
        }
        if (this.damageTaken > 0.0F) {
            this.damageTaken = Math.max(0.0F, this.damageTaken - 0.1F);
        }

        if (!this.level().isClientSide) {
            int recoil = getRecoilTicks();
            if (recoil > 0) {
                this.entityData.set(DATA_RECOIL, recoil - 1);
            }
            tickServerPhysics();
        }

        // Spin wheels visually based on horizontal movement
        double dx = this.getX() - this.xo;
        double dz = this.getZ() - this.zo;
        double horizDist = Math.sqrt(dx * dx + dz * dz);
        if (horizDist > 0.002) {
            float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
            double fwdX = -Mth.sin(yawRad);
            double fwdZ = Mth.cos(yawRad);
            double dot = dx * fwdX + dz * fwdZ;
            float sign = dot >= 0.0 ? 1.0F : -1.0F;
            this.wheelRotation += (float) (horizDist * 2.2 * sign);
        }
    }

    private void tickServerPhysics() {
        Vec3 motion = this.getDeltaMovement();
        double vx = motion.x * 0.72;
        double vy = this.isNoGravity() ? motion.y : (motion.y - 0.06);
        double vz = motion.z * 0.72;

        if (this.onGround() && vy < 0) {
            vy = 0;
        }

        // 1. Horse / mount towing logic (works with vanilla AND modded mounts like Livestock Overhaul!)
        Entity towTarget = resolveTowingEntity();
        if (towTarget != null) {
            double dx = towTarget.getX() - this.getX();
            double dz = towTarget.getZ() - this.getZ();
            double horizDist = Math.sqrt(dx * dx + dz * dz);

            if (horizDist > 18.0 || !towTarget.isAlive()) {
                detachTowing(null);
            } else if (horizDist > 2.65) {
                double pullStrength = Math.min(0.42, (horizDist - 2.4) * 0.22);
                vx = (dx / horizDist) * pullStrength;
                vz = (dz / horizDist) * pullStrength;

                // Point the trail toward the horse (so barrel faces backward like a real limbered cannon)
                float angleToHorse = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float targetYaw = Mth.wrapDegrees(angleToHorse + 180.0F);
                float yawDiff = Mth.wrapDegrees(targetYaw - this.getYRot());
                this.setYRot(this.getYRot() + Mth.clamp(yawDiff, -8.0F, 8.0F));
                setBarrelPitch(-4.0F);
            }
        } else if (this.getFirstPassenger() instanceof Player gunner) {
            // 2. Manual aiming & rolling by mounted gunner
            float yawDiff = Mth.wrapDegrees(gunner.getYRot() - this.getYRot());
            this.setYRot(this.getYRot() + Mth.clamp(yawDiff, -4.5F, 4.5F));
            setBarrelPitch(gunner.getXRot());

            if (Math.abs(this.driverForwardInput) > 0.05F) {
                float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
                double speed = 0.095 * this.driverForwardInput;
                vx = -Mth.sin(yawRad) * speed;
                vz = Mth.cos(yawRad) * speed;
            }
        } else {
            this.driverForwardInput = 0.0F;
        }

        this.setDeltaMovement(vx, vy, vz);
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    @Nullable
    private Entity resolveTowingEntity() {
        if (this.towingEntityUuid == null) {
            if (getTowingEntityId() != -1) {
                this.entityData.set(DATA_TOWING_ID, -1);
            }
            return null;
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity target = serverLevel.getEntity(this.towingEntityUuid);
            if (target != null && target.isAlive()) {
                if (getTowingEntityId() != target.getId()) {
                    this.entityData.set(DATA_TOWING_ID, target.getId());
                }
                return target;
            }
        }
        this.entityData.set(DATA_TOWING_ID, -1);
        return null;
    }

    public void attachTowing(LivingEntity mount, @Nullable Player player) {
        this.towingEntityUuid = mount.getUUID();
        this.entityData.set(DATA_TOWING_ID, mount.getId());
        this.ejectPassengers();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.LEASH_KNOT_PLACE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        if (player != null) {
            player.displayClientMessage(
                    Component.translatable("message.blackpowder.cannon_hitched", mount.getDisplayName())
                            .withStyle(ChatFormatting.GREEN), true);
        }
    }

    public void detachTowing(@Nullable Player player) {
        this.towingEntityUuid = null;
        this.entityData.set(DATA_TOWING_ID, -1);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.LEASH_KNOT_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F);
        if (player != null) {
            player.displayClientMessage(Component.translatable("message.blackpowder.cannon_unhitched")
                    .withStyle(ChatFormatting.YELLOW), true);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        // Shift + Axe -> instant clean pickup
        if (player.isShiftKeyDown() && held.getItem() instanceof AxeItem) {
            if (!this.level().isClientSide) {
                dropSelfAndRefund();
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Shift + Lead -> attach or detach horse/mount towing
        if (player.isShiftKeyDown() && held.is(Items.LEAD)) {
            if (!this.level().isClientSide) {
                handleLeadHitch(player, held);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Load gunpowder
        if (held.is(Items.GUNPOWDER)) {
            if (!this.level().isClientSide) {
                if (hasPowder()) {
                    player.displayClientMessage(Component.translatable("message.blackpowder.already_powder")
                            .withStyle(ChatFormatting.YELLOW), true);
                } else {
                    setPowder(true);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 1.0F, 0.85F);
                    player.displayClientMessage(Component.translatable("message.blackpowder.powder_loaded")
                            .withStyle(ChatFormatting.GREEN), true);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Load cannonball
        if (held.is(ModItems.CANNONBALL.get())) {
            if (!this.level().isClientSide) {
                if (!hasPowder()) {
                    player.displayClientMessage(Component.translatable("message.blackpowder.need_powder_first")
                            .withStyle(ChatFormatting.RED), true);
                } else if (getAmmoType() != AMMO_NONE) {
                    player.displayClientMessage(Component.translatable("message.blackpowder.already_loaded")
                            .withStyle(ChatFormatting.YELLOW), true);
                } else {
                    setAmmoType(AMMO_CANNONBALL);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.65F, 1.2F);
                    player.displayClientMessage(Component.translatable("message.blackpowder.cannonball_loaded")
                            .withStyle(ChatFormatting.GREEN), true);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Load grapeshot
        if (held.is(ModItems.GRAPESHOT.get())) {
            if (!this.level().isClientSide) {
                if (!hasPowder()) {
                    player.displayClientMessage(Component.translatable("message.blackpowder.need_powder_first")
                            .withStyle(ChatFormatting.RED), true);
                } else if (getAmmoType() != AMMO_NONE) {
                    player.displayClientMessage(Component.translatable("message.blackpowder.already_loaded")
                            .withStyle(ChatFormatting.YELLOW), true);
                } else {
                    setAmmoType(AMMO_GRAPESHOT);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.9F, 1.1F);
                    player.displayClientMessage(Component.translatable("message.blackpowder.grapeshot_loaded")
                            .withStyle(ChatFormatting.GREEN), true);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Fire from outside with Flint & Steel or Torch
        if (held.is(Items.FLINT_AND_STEEL) || held.is(Items.TORCH)) {
            if (!this.level().isClientSide) {
                if (tryFire(player) && held.is(Items.FLINT_AND_STEEL) && !player.getAbilities().instabuild) {
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Mount the cannon to aim, roll, and fire with Space
        if (!player.isShiftKeyDown() && !this.isVehicle()) {
            if (!this.level().isClientSide) {
                if (this.towingEntityUuid != null) {
                    detachTowing(player);
                }
                player.startRiding(this);
                player.displayClientMessage(Component.translatable("message.blackpowder.cannon_mounted")
                        .withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return InteractionResult.PASS;
    }

    private void handleLeadHitch(Player player, ItemStack lead) {
        if (this.towingEntityUuid != null) {
            detachTowing(player);
            return;
        }

        // Method 1: Check if Lead has a saved mount UUID (Shift+Right-Click any mount with Lead)
        CompoundTag tag = lead.getTag();
        if (tag != null && tag.hasUUID(LEAD_TOW_UUID_TAG) && this.level() instanceof ServerLevel serverLevel) {
            UUID targetUuid = tag.getUUID(LEAD_TOW_UUID_TAG);
            Entity found = serverLevel.getEntity(targetUuid);
            if (found instanceof LivingEntity mount && mount.isAlive() && mount.distanceTo(this) <= 12.0F) {
                attachTowing(mount, player);
                tag.remove(LEAD_TOW_UUID_TAG);
                tag.remove(LEAD_TOW_NAME_TAG);
                return;
            }
        }

        // Method 2: Auto-detect any mob currently leashed to this player nearby
        AABB searchBox = this.getBoundingBox().inflate(10.0);
        List<Mob> nearbyMobs = this.level().getEntitiesOfClass(Mob.class, searchBox,
                mob -> mob.isAlive() && mob.getLeashHolder() == player);
        if (!nearbyMobs.isEmpty()) {
            Mob mount = nearbyMobs.get(0);
            mount.dropLeash(true, !player.getAbilities().instabuild);
            attachTowing(mount, player);
            return;
        }

        player.displayClientMessage(Component.translatable("message.blackpowder.tow_hint")
                .withStyle(ChatFormatting.GOLD), true);
    }

    public boolean tryFire(@Nullable Player shooter) {
        if (this.fireCooldown > 0) {
            return false;
        }
        int ammo = getAmmoType();
        if (!hasPowder() || ammo == AMMO_NONE) {
            if (shooter != null) {
                shooter.displayClientMessage(Component.translatable("message.blackpowder.cannon_not_ready")
                        .withStyle(ChatFormatting.RED), true);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            this.fireCooldown = 10;
            return false;
        }

        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        float pitchRad = getBarrelPitch() * Mth.DEG_TO_RAD;

        double dirX = -Mth.sin(yawRad) * Mth.cos(pitchRad);
        double dirY = -Mth.sin(pitchRad);
        double dirZ = Mth.cos(yawRad) * Mth.cos(pitchRad);

        Vec3 muzzle = new Vec3(
                this.getX() + dirX * 1.35,
                this.getY() + 0.82 + dirY * 1.0,
                this.getZ() + dirZ * 1.35
        );

        if (ammo == AMMO_CANNONBALL) {
            CannonballEntity ball = new CannonballEntity(this.level(), muzzle.x, muzzle.y, muzzle.z);
            if (shooter != null) {
                ball.setOwner(shooter);
            }
            ball.shoot(dirX, dirY, dirZ, 2.5F, 1.2F);
            this.level().addFreshEntity(ball);
        } else if (ammo == AMMO_GRAPESHOT) {
            float pelletDmg = BlackpowderConfig.GRAPESHOT_PELLET_DAMAGE.get().floatValue();
            for (int i = 0; i < 10; i++) {
                MusketBallEntity pellet = new MusketBallEntity(this.level(), muzzle.x, muzzle.y, muzzle.z);
                if (shooter != null) {
                    pellet.setOwner(shooter);
                }
                pellet.setDamage(pelletDmg);
                pellet.shoot(dirX, dirY, dirZ, 2.8F, 9.5F);
                this.level().addFreshEntity(pellet);
            }
        }

        setPowder(false);
        setAmmoType(AMMO_NONE);
        this.entityData.set(DATA_RECOIL, 12);
        this.fireCooldown = 15;

        // Physical recoil kick backward
        this.setDeltaMovement(this.getDeltaMovement().add(-dirX * 0.25, 0.04, -dirZ * 0.25));

        this.level().playSound(null, muzzle.x, muzzle.y, muzzle.z,
                SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 2.4F, 0.55F);
        this.level().playSound(null, muzzle.x, muzzle.y, muzzle.z,
                SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 2.0F, 0.55F);

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, muzzle.x, muzzle.y, muzzle.z,
                    2, 0.15, 0.15, 0.15, 0.02);
            serverLevel.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z,
                    18, 0.2, 0.2, 0.2, 0.12);
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, muzzle.x, muzzle.y, muzzle.z,
                    24, 0.35, 0.35, 0.35, 0.05);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z,
                    16, 0.25, 0.25, 0.25, 0.06);
        }
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isRemoved() || this.level().isClientSide) {
            return true;
        }
        if (source.getEntity() instanceof Player player && player.getAbilities().instabuild) {
            this.discard();
            return true;
        }
        this.damageTaken += amount;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.9F, 0.85F);
        if (this.damageTaken >= 14.0F) {
            dropSelfAndRefund();
        }
        return true;
    }

    private void dropSelfAndRefund() {
        this.spawnAtLocation(ModItems.FIELD_CANNON.get());
        if (hasPowder()) {
            this.spawnAtLocation(Items.GUNPOWDER);
        }
        if (getAmmoType() == AMMO_CANNONBALL) {
            this.spawnAtLocation(ModItems.CANNONBALL.get());
        } else if (getAmmoType() == AMMO_GRAPESHOT) {
            this.spawnAtLocation(ModItems.GRAPESHOT.get());
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
        this.discard();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        if (this.hasPassenger(passenger)) {
            float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
            double offsetX = Mth.sin(yawRad) * 1.15;
            double offsetZ = -Mth.cos(yawRad) * 1.15;
            callback.accept(passenger, this.getX() + offsetX, this.getY() + 0.18, this.getZ() + offsetZ);
        }
    }

    @Override
    public boolean canRiderInteract() {
        return true;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
