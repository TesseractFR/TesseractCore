package onl.tesseract.core.boutique;

import onl.tesseract.core.cosmetics.ElytraTrails;
import onl.tesseract.core.cosmetics.FlyFilter;
import onl.tesseract.core.cosmetics.TeleportationAnimation;
import onl.tesseract.core.cosmetics.familier.Pet;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class PlayerBoutiqueInfo {

    private final UUID playerID;
    private final ElytraTrails activeTrail;
    private final FlyFilter activeFlyFilter;
    private final TeleportationAnimation activeTpAnimation;
    private final int marketCurrency;
    private final int shopPoints;
    private final Collection<ElytraTrails> elytraTrails;
    private final Collection<FlyFilter> flyFilters;
    private final Collection<Pet> pets;
    private final Collection<TeleportationAnimation> teleportationAnimations;

    public PlayerBoutiqueInfo(UUID playerID) {
        this(playerID, ElytraTrails.NONE, FlyFilter.NONE, TeleportationAnimation.WATER, 0, 0,
                List.of(), List.of(), List.of(), List.of());
    }

    public PlayerBoutiqueInfo(UUID playerID,
                              ElytraTrails activeTrail,
                              FlyFilter activeFlyFilter,
                              TeleportationAnimation activeTpAnimation,
                              int marketCurrency,
                              int shopPoints,
                              Collection<ElytraTrails> elytraTrails,
                              Collection<FlyFilter> flyFilters,
                              Collection<Pet> pets,
                              Collection<TeleportationAnimation> teleportationAnimations) {
        this.playerID = Objects.requireNonNull(playerID, "playerID");
        this.activeTrail = Objects.requireNonNull(activeTrail, "activeTrail");
        this.activeFlyFilter = Objects.requireNonNull(activeFlyFilter, "activeFlyFilter");
        this.activeTpAnimation = Objects.requireNonNull(activeTpAnimation, "activeTpAnimation");
        this.marketCurrency = marketCurrency;
        this.shopPoints = shopPoints;
        this.elytraTrails = Objects.requireNonNull(elytraTrails, "elytraTrails");
        this.flyFilters = Objects.requireNonNull(flyFilters, "flyFilters");
        this.pets = Objects.requireNonNull(pets, "pets");
        this.teleportationAnimations = Objects.requireNonNull(teleportationAnimations, "teleportationAnimations");
    }

    public UUID getPlayerID() {
        return playerID;
    }

    public ElytraTrails getActiveTrail() {
        return activeTrail;
    }

    public FlyFilter getActiveFlyFilter() {
        return activeFlyFilter;
    }

    public TeleportationAnimation getActiveTpAnimation() {
        return activeTpAnimation;
    }

    public int getMarketCurrency() {
        return marketCurrency;
    }

    public int getShopPoints() {
        return shopPoints;
    }

    public Collection<ElytraTrails> getElytraTrails() {
        return elytraTrails;
    }

    public Collection<FlyFilter> getFlyFilters() {
        return flyFilters;
    }

    public Collection<Pet> getPets() {
        return pets;
    }

    public Collection<TeleportationAnimation> getTeleportationAnimations() {
        return teleportationAnimations;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof PlayerBoutiqueInfo that))
            return false;
        return marketCurrency == that.marketCurrency
                && shopPoints == that.shopPoints
                && playerID.equals(that.playerID)
                && activeTrail == that.activeTrail
                && activeFlyFilter == that.activeFlyFilter
                && activeTpAnimation == that.activeTpAnimation
                && elytraTrails.equals(that.elytraTrails)
                && flyFilters.equals(that.flyFilters)
                && pets.equals(that.pets)
                && teleportationAnimations.equals(that.teleportationAnimations);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerID, activeTrail, activeFlyFilter, activeTpAnimation, marketCurrency, shopPoints,
                elytraTrails, flyFilters, pets, teleportationAnimations);
    }

    @Override
    public String toString() {
        return "PlayerBoutiqueInfo(playerID=" + playerID
                + ", activeTrail=" + activeTrail
                + ", activeFlyFilter=" + activeFlyFilter
                + ", activeTpAnimation=" + activeTpAnimation
                + ", marketCurrency=" + marketCurrency
                + ", shopPoints=" + shopPoints
                + ", elytraTrails=" + elytraTrails
                + ", flyFilters=" + flyFilters
                + ", pets=" + pets
                + ", teleportationAnimations=" + teleportationAnimations + ")";
    }
}
