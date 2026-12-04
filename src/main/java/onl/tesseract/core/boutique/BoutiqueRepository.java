package onl.tesseract.core.boutique;

import onl.tesseract.core.cosmetics.ElytraTrails;
import onl.tesseract.core.cosmetics.FlyFilter;
import onl.tesseract.core.cosmetics.TeleportationAnimation;
import onl.tesseract.lib.repository.Repository;

import java.util.UUID;

public interface BoutiqueRepository extends Repository<PlayerBoutiqueInfo, UUID> {

    void addMarketCurrency(UUID id, int amount);

    void setActiveTrail(UUID id, ElytraTrails trail);

    void setActiveFilter(UUID id, FlyFilter filter);

    void setActiveTpAnimation(UUID id, TeleportationAnimation animation);
}
