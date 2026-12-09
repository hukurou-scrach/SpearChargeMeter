package com.example.spearchargemeter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public class SpearChargeMeter extends JavaPlugin {

    @Override
    public void onEnable() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.isHandRaised()) continue;

                ItemStack activeItem = player.getInventory().getItemInMainHand();
                if (!isSpear(activeItem.getType())) {
                    activeItem = player.getInventory().getItemInOffHand();
                    if (!isSpear(activeItem.getType())) continue;
                }

                Entity mover = player.isInsideVehicle() ? player.getVehicle() : player;
                if (mover == null) continue;

                Vector vel = mover.getVelocity();
                double horizontalSpeed = Math.hypot(vel.getX(), vel.getZ()) * 20.0;

                Component status;
                if (horizontalSpeed >= 12.0) {
                    status = Component.text("★ 突撃MAX！落馬・大ダメージ圏内 ", NamedTextColor.GOLD);
                } else if (horizontalSpeed >= 7.0) {
                    status = Component.text("▲ 突撃OK！ノックバック圏内 ", NamedTextColor.GREEN);
                } else {
                    status = Component.text("・ 加速不足 ", NamedTextColor.GRAY);
                }

                Component message = status.append(
                    Component.text(String.format("(速度: %.1f m/s)", horizontalSpeed), NamedTextColor.AQUA)
                );
                player.sendActionBar(message);
            }
        }, 0L, 2L);

        getLogger().info("SpearChargeMeter (1.21.11) が有効になりました！");
    }

    private boolean isSpear(Material material) {
        return material != null && material.name().endsWith("_SPEAR");
    }
}
