package onl.tesseract.core.cosmetics;

import com.destroystokyo.paper.ParticleBuilder;
import onl.tesseract.core.TesseractCorePlugin;
import onl.tesseract.core.boutique.BoutiqueService;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.util.Util;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;

public class TrailsAndFilterEventHandlers implements Listener {

    @EventHandler
    public void onGlide(EntityToggleGlideEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;

        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        Player player = (Player) event.getEntity();

        PlayerBoutiqueInfo playerInfo = boutiqueService.getPlayerBoutiqueInfo(player.getUniqueId());
        TesseractCorePlugin plugin = TesseractCorePlugin.getInstance();
        plugin.getServer().getScheduler().runTaskTimer(plugin, task -> {
            if (!player.isOnline() || !player.isGliding())
                task.cancel();
            ElytraTrails trail = playerInfo.getActiveTrail();
            if (trail == ElytraTrails.NONE)
                return;
            ParticleBuilder builder = new ParticleBuilder(trail.getParticle());
            if (trail == ElytraTrails.SHINNING)
                builder.count(1);
            else
                builder.count(2);
            builder.offset(.5, .5, .5);
            if (trail == ElytraTrails.POTION || trail == ElytraTrails.MUSICAL)
                builder.extra(0.2);
            else
                builder.extra(0.0);
            builder.location(Util.Locations.backward(event.getEntity().getLocation(), 2.0));
            builder.receivers(100);
            if (trail == ElytraTrails.REDSTONE)
                builder.color(Color.RED);
            builder.spawn();
        }, 0, 2);
    }

    @EventHandler
    public void onFly(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        BoutiqueService boutiqueService = ServiceContainer.get(BoutiqueService.class);
        PlayerBoutiqueInfo playerInfo = boutiqueService.getPlayerBoutiqueInfo(player.getUniqueId());
        TesseractCorePlugin plugin = TesseractCorePlugin.getInstance();
        plugin.getServer().getScheduler().runTaskTimer(plugin, task -> {
            if (!player.isFlying())
                task.cancel();
            FlyFilter selectedFilter = playerInfo.getActiveFlyFilter();
            if (selectedFilter == FlyFilter.NONE)
                return;
            Location loc = player.getLocation();
            float yaw = loc.getYaw();
            loc = loc.add(-((float) Math.cos(yaw)), 0.0, -Math.sin(yaw));
            Particle particle = selectedFilter.getParticle();
            double extra = event.getPlayer().isSprinting() ? 0.5 : 0.0;
            if (selectedFilter == FlyFilter.REDSTONE)
                loc.getWorld().spawnParticle(particle, loc, 15, .5, .5, .5, .5,
                        new Particle.DustOptions(Color.RED, 1.2f));
            else if (selectedFilter == FlyFilter.POTION || selectedFilter == FlyFilter.MUSICAL)
                loc.getWorld().spawnParticle(particle, loc, 15, .5, .5, .5, 0.2);
            else
                loc.getWorld().spawnParticle(particle, loc, 15, .5, .5, .5, extra);
        }, 0, 10);
    }
}
