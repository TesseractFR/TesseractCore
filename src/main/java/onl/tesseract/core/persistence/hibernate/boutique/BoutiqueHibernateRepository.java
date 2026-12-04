package onl.tesseract.core.persistence.hibernate.boutique;

import onl.tesseract.core.boutique.BoutiqueRepository;
import onl.tesseract.core.boutique.PlayerBoutiqueInfo;
import onl.tesseract.core.cosmetics.ElytraTrails;
import onl.tesseract.core.cosmetics.FlyFilter;
import onl.tesseract.core.cosmetics.TeleportationAnimation;
import onl.tesseract.core.persistence.hibernate.DaoUtils;
import onl.tesseract.lib.gender.Gender;
import org.hibernate.Session;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;

public final class BoutiqueHibernateRepository implements BoutiqueRepository {

    public static final BoutiqueHibernateRepository INSTANCE = new BoutiqueHibernateRepository();

    private BoutiqueHibernateRepository() {
    }

    @Override
    public PlayerBoutiqueInfo save(PlayerBoutiqueInfo entity) {
        PlayerBoutiqueInfo saved = DaoUtils.saveInsideTransaction(session -> {
            TPlayerInfo info = fromModel(entity);
            // The boutique model does not carry gender and locale: keep the stored values.
            TPlayerInfo existing = session.find(TPlayerInfo.class, entity.getPlayerID());
            if (existing != null) {
                info.setGenre(existing.getGenre());
                info.setLocale(existing.getLocale());
            }
            return toModel(session.merge(info));
        });
        if (saved == null)
            throw new AssertionError();
        return saved;
    }

    @Override
    @Nullable
    public PlayerBoutiqueInfo getById(UUID id) {
        return DaoUtils.queryInsideTransaction(session -> {
            TPlayerInfo info = session.find(TPlayerInfo.class, id);
            return info != null ? toModel(info) : null;
        });
    }

    @Override
    public UUID idOf(PlayerBoutiqueInfo entity) {
        return entity.getPlayerID();
    }

    @Override
    public void addMarketCurrency(UUID id, int amount) {
        updateInfo(id, info -> info.setMarket_currency(info.getMarket_currency() + amount));
    }

    @Override
    public void setActiveTrail(UUID id, ElytraTrails trail) {
        updateInfo(id, info -> info.setActive_trail(trail));
    }

    @Override
    public void setActiveFilter(UUID id, FlyFilter filter) {
        updateInfo(id, info -> info.setActive_fly_filter(filter));
    }

    @Override
    public void setActiveTpAnimation(UUID id, TeleportationAnimation animation) {
        updateInfo(id, info -> info.setActive_tp_animation(animation));
    }

    private static void updateInfo(UUID id, Consumer<TPlayerInfo> update) {
        DaoUtils.executeInsideTransaction(session -> {
            TPlayerInfo info = findOrCreate(session, id);
            update.accept(info);
            session.merge(info);
        });
    }

    private static TPlayerInfo findOrCreate(Session session, UUID id) {
        TPlayerInfo info = session.find(TPlayerInfo.class, id);
        return info != null ? info : new TPlayerInfo(id);
    }

    public static PlayerBoutiqueInfo toModel(TPlayerInfo info) {
        return new PlayerBoutiqueInfo(
                info.getUuid(),
                info.getActive_trail(),
                info.getActive_fly_filter(),
                info.getActive_tp_animation(),
                info.getMarket_currency(),
                info.getShop_point(),
                info.getElytraTrails(),
                info.getFlyFilters(),
                info.getPets(),
                info.getTeleportationAnimations());
    }

    private static TPlayerInfo fromModel(PlayerBoutiqueInfo model) {
        return new TPlayerInfo(
                model.getPlayerID(),
                Gender.OTHER,
                Locale.FRANCE,
                model.getActiveTrail(),
                model.getActiveFlyFilter(),
                model.getActiveTpAnimation(),
                model.getMarketCurrency(),
                model.getShopPoints(),
                new LinkedHashSet<>(),
                new LinkedHashSet<>(model.getElytraTrails()),
                new LinkedHashSet<>(model.getFlyFilters()),
                new LinkedHashSet<>(model.getPets()),
                new LinkedHashSet<>(model.getTeleportationAnimations()));
    }
}
