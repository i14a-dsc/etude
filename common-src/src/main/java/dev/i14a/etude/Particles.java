package dev.i14a.etude;

import java.util.Set;

public final class Particles {
    private static final Set<String> CRYSTAL = Set.of(
            "totem_of_undying", "explosion", "explosion_emitter", "block", "block_marker",
            "sonic_boom", "flash");
    private static final Set<String> SWORD = Set.of(
            "enchanted_hit", "sweep_attack", "damage_indicator");
    private static final Set<String> FALL = Set.of(
            "dripping_dripstone_lava", "dripping_dripstone_water", "falling_dripstone_lava",
            "falling_dripstone_water", "splash", "fishing", "lava", "dripping_lava",
            "falling_lava", "landing_lava", "dripping_water", "falling_water",
            "dripping_honey", "falling_honey", "landing_honey", "falling_dust",
            "falling_spore_blossom", "spore_blossom_air", "cherry_leaves", "pale_oak_leaves",
            "tinted_leaves", "dripping_obsidian_tear", "falling_obsidian_tear", "landing_obsidian_tear");
    private static final Set<String> SMP = Set.of(
            "campfire_cosy_smoke", "campfire_signal_smoke", "smoke", "large_smoke",
            "bubble", "bubble_pop", "bubble_column_up", "current_down", "underwater",
            "heart", "note", "happy_villager", "angry_villager", "enchant", "portal",
            "reverse_portal", "flame", "soul_fire_flame", "end_rod", "electric_spark",
            "glow", "wax_on", "wax_off", "scrape", "composter", "firefly");
    private static final Set<String> BIOME = Set.of(
            "ash", "white_ash", "crimson_spore", "warped_spore", "soul", "sculk_soul",
            "sculk_charge", "sculk_charge_pop", "shriek", "snowflake", "mycelium",
            "dust_plume", "spore_blossom_air");

    private static final Set<String> MOB_DEATH = Set.of("cloud", "poof");
    private static final Set<String> CRITICAL = Set.of("crit");
    private static final Set<String> MACE = Set.of(
            "gust", "gust_emitter_large", "gust_emitter_small", "small_gust", "block");

    private Particles() {
    }

    public static boolean shouldBlock(String id) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.particles) {
            return false;
        }
        return (config.particlesCrystal && CRYSTAL.contains(id))
                || (config.particlesSword && SWORD.contains(id))
                || (config.particlesFall && FALL.contains(id))
                || (config.particlesSmp && SMP.contains(id))
                || (config.particlesBiome && BIOME.contains(id))
                || (config.particlesMobDeath && MOB_DEATH.contains(id))
                || (config.particlesCritical && CRITICAL.contains(id))
                || (config.particlesMace && MACE.contains(id));
    }
}
