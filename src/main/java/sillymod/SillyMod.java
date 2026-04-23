package sillymod;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.bukkit.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.Random;

public final class SillyMod extends JavaPlugin {

    private boolean active = false;
    private int countdown = 25;
    private final Random random = new Random();

    @Override
    public void onEnable() {
        getLogger().info("SillyMod has been enabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("enable")) {
            if (active) {
                sender.sendMessage(ChatColor.RED + "The chaos dice roll is already running!");
                return true;
            }

            active = true;
            Bukkit.broadcastMessage(ChatColor.BOLD + "" + ChatColor.GREEN + "SillyMod chaos has been enabled! Watch out, the timing is now unpredictable...");
            Bukkit.getScheduler().runTaskTimer(this, () -> {
                if (countdown <= 3 && countdown > 0) {
                    String color = (countdown == 3) ? "§e" : (countdown == 2) ? "§6" : "§c";
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        player.sendTitle(color + countdown, "§7Brace yourself...", 0, 20, 0);
                        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1.0f, 1.0f);
                    }
                }

                if (countdown <= 0) {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        String effectName = applyRandomEffect(player);
                        player.sendTitle("§a§lCHAOS!", "§e" + effectName, 0, 60, 20);
                    }
                    countdown = random.nextInt(21) + 15;
                } else {
                    countdown--;
                }

            }, 20L, 20L);

            return true;
        }
        return false;
    }

    private String applyRandomEffect(Player player) {
        int roll = random.nextInt(14);
        String effectName = "";

        switch (roll) {
            case 0:
                effectName = "TO THE MOON!";
                player.setVelocity(new Vector(0, 4.0, 0));
                break;

            case 1:
                effectName = "POSITION SWAP!";
                List<Player> others = new ArrayList<>(Bukkit.getOnlinePlayers());
                others.remove(player);
                if (!others.isEmpty()) {
                    Player target = others.get(random.nextInt(others.size()));
                    Location loc1 = player.getLocation();
                    Location loc2 = target.getLocation();
                    player.teleport(loc2);
                    target.teleport(loc1);
                    target.sendMessage(ChatColor.AQUA + "Chaos: Swapped with " + player.getName());
                } else {
                    effectName = "SAFE (NO ONE TO SWAP)";
                }
                break;

            case 2:
                effectName = "TOOL DISINTEGRATED!";
                ItemStack item = player.getInventory().getItemInMainHand();
                if (item != null && item.getType() != Material.AIR) {
                    player.getInventory().setItemInMainHand(null);
                } else {
                    effectName = "NOTHING TO BREAK!";
                }
                break;

            case 3:
                effectName = "DIVINE FAVOR!";
                double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
                player.setHealth(maxHealth);
                player.setFoodLevel(20);
                break;

            case 4:
                effectName = "CURSED!";
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 400, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 400, 2));
                break;

            case 5: 
                effectName = "ANVIL RAIN!";
                Location loc = player.getLocation().add(0, 5, 0);
                player.getWorld().spawnFallingBlock(loc, Material.ANVIL.createBlockData());
                break;

            case 6: 
                effectName = "HOTBAR SCRAMBLE!";
                for (int i = 0; i < 9; i++) {
                    int randomSlot = random.nextInt(9);
                    ItemStack item1 = player.getInventory().getItem(i);
                    ItemStack item2 = player.getInventory().getItem(randomSlot);
                    player.getInventory().setItem(i, item2);
                    player.getInventory().setItem(randomSlot, item1);
                }
                break;

            case 7: 
                effectName = "CREEPER SCARE!";
                player.playSound(player.getLocation(), Sound.ENTITY_CREEPER_PRIMED, 1.0f, 0.7f);
                break;

            case 8: 
                effectName = "GHOST MODE!";
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 400, 1));
                break;

            case 9: 
                effectName = "GET BACK!";
                Vector back = player.getLocation().getDirection().multiply(-5);
                back.setY(0.8);
                player.setVelocity(back);
                break;

            case 10: 
                effectName = "STRUCK BY LIGHTNING!";
                player.getWorld().strikeLightningEffect(player.getLocation());
                break;

            case 11: 
                effectName = "TNT SURPRISE!";
                Location center = player.getLocation();
                int radius = 3;
                int tntCount = 8;

                for (int i = 0; i < tntCount; i++) {
                    double angle = 2 * Math.PI * i / tntCount;
                    double x = center.getX() + radius * Math.cos(angle);
                    double z = center.getZ() + radius * Math.sin(angle);
                    Location tntLoc = new Location(center.getWorld(), x, center.getY(), z);
                    
                    player.getWorld().spawn(tntLoc, org.bukkit.entity.TNTPrimed.class, tnt -> {
                        tnt.setFuseTicks(40);
                        tnt.setYield(0.0f);
                        tnt.setIsIncendiary(false);
                    });
                }
                break;

            case 12:
                effectName = "ANIMAL PARTY!";
                List<EntityType> passiveMobs = Arrays.asList(EntityType.COW, EntityType.PIG, EntityType.SHEEP, EntityType.CHICKEN, EntityType.RABBIT, EntityType.VILLAGER, EntityType.FOX, EntityType.BEE);
                EntityType chosenMob = passiveMobs.get(random.nextInt(passiveMobs.size()));
                List<Entity> spawnedMobs = new ArrayList<>();

                for (int i = 0; i < 20; i++) {
                    Location spawnLoc = player.getLocation().add(random.nextDouble() * 2 - 1, 0.5, random.nextDouble() * 2 - 1);
                    spawnedMobs.add(player.getWorld().spawnEntity(spawnLoc, chosenMob));
                }

                Bukkit.getScheduler().runTaskLater(this, () -> spawnedMobs.forEach(Entity::remove), 400L);
                break;

            case 13:
                effectName = "DISCORD MODERATOR";
                for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        Vector away = entity.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(2);
                        away.setY(0.5);
                        entity.setVelocity(away);
                    }
                }
                break;
        }

        player.sendMessage(ChatColor.GOLD + "Dice Roll: " + ChatColor.WHITE + effectName);
        return effectName;
    }
}
