package com.pasha.blackpowder.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class BlackpowderConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue RIFLE_DAMAGE;
    public static final ForgeConfigSpec.IntValue RIFLE_RELOAD_TICKS;
    public static final ForgeConfigSpec.DoubleValue CANNONBALL_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue CANNON_EXPLOSION_POWER;
    public static final ForgeConfigSpec.BooleanValue CANNON_BREAKS_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue GRAPESHOT_PELLET_DAMAGE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("flintlock_rifle");
        RIFLE_DAMAGE = builder
                .comment("Direct hit damage of the flintlock rifle (default: 18.0 = 9 hearts)")
                .defineInRange("rifleDamage", 18.0, 2.0, 100.0);
        RIFLE_RELOAD_TICKS = builder
                .comment("Reload time in ticks (20 ticks = 1 second, default: 28 = 1.4s)")
                .defineInRange("rifleReloadTicks", 28, 5, 200);
        builder.pop();

        builder.push("field_cannon");
        CANNONBALL_DAMAGE = builder
                .comment("Direct hit damage of a cast-iron cannonball (default: 40.0)")
                .defineInRange("cannonballDamage", 40.0, 5.0, 200.0);
        CANNON_EXPLOSION_POWER = builder
                .comment("Explosion radius/power of a cannonball impact (default: 3.0, TNT is 4.0)")
                .defineInRange("cannonExplosionPower", 3.0, 0.5, 10.0);
        CANNON_BREAKS_BLOCKS = builder
                .comment("Whether cannonballs destroy blocks on impact (default: true)")
                .define("cannonBreaksBlocks", true);
        GRAPESHOT_PELLET_DAMAGE = builder
                .comment("Damage per pellet when firing grapeshot (10 pellets per shot, default: 8.0)")
                .defineInRange("grapeshotPelletDamage", 8.0, 1.0, 50.0);
        builder.pop();

        SPEC = builder.build();
    }
}
