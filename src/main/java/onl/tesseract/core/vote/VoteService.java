package onl.tesseract.core.vote;

import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.Calendar;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class VoteService {

    private final VoteSiteRepository siteRepository;
    private final PlayerVoteRepository playerVoteRepository;
    private final PlayerVotePointsRepository playerVotePointsRepository;

    public VoteService(VoteSiteRepository siteRepository,
                       PlayerVoteRepository playerVoteRepository,
                       PlayerVotePointsRepository playerVotePointsRepository) {
        this.siteRepository = siteRepository;
        this.playerVoteRepository = playerVoteRepository;
        this.playerVotePointsRepository = playerVotePointsRepository;
    }

    public enum VotePeriod { YEARLY, MONTHLY, WEEKLY, DAILY, TOTAL }

    public List<VoteSite> getVoteSites() {
        return siteRepository.getAll();
    }

    public Map<VoteSite, Duration> getRemainingTimeUntilVote(UUID playerID) {
        Map<VoteSite, Duration> result = new LinkedHashMap<>();
        for (VoteSite site : getVoteSites())
            result.put(site, getRemainingTimeUntilVote(playerID, site));
        return result;
    }

    public Duration getRemainingTimeUntilVote(UUID playerID, VoteSite site) {
        PlayerVote lastVote = playerVoteRepository.getLastVote(playerID, site.getServiceName());
        if (lastVote == null)
            return Duration.ZERO;
        Duration remainingDelay = Duration.between(Instant.now(), lastVote.getDate().plus(site.getDelay()));
        return remainingDelay.isPositive() ? remainingDelay : Duration.ZERO;
    }

    public List<TopVoter> getTop() {
        return getTop(0);
    }

    public List<TopVoter> getTop(int monthDelta) {
        return playerVoteRepository.getTopVotes(monthDelta);
    }

    public int getPlayerVotePoints(UUID playerID) {
        PlayerVotePoints points = playerVotePointsRepository.getById(playerID);
        return points != null ? points.getPoints() : 0;
    }

    public void remotePlayerVotePoints(UUID playerID, int amount) {
        playerVotePointsRepository.removePoints(playerID, amount);
    }

    public int countVotesBetween(Instant start, Instant end) {
        return playerVoteRepository.countVotesBetween(start, end);
    }

    public Collection<UUID> getVotersBetween(Instant start, Instant end) {
        return playerVoteRepository.getVotesBetween(start, end).stream()
                .map(PlayerVote::getPlayerID)
                .toList();
    }

    public long countVotesDuringPeriod(VotePeriod period) {
        return countVotesDuringPeriod(period, null, null);
    }

    public long countVotesDuringPeriod(VotePeriod period, @Nullable UUID playerID) {
        return countVotesDuringPeriod(period, playerID, null);
    }

    public long countVotesDuringPeriod(VotePeriod period, @Nullable UUID playerID, @Nullable VoteSite site) {
        return playerVoteRepository.getPlayerVoteCount(playerID, periodToStartDate(period),
                site != null ? site.getServiceName() : null);
    }

    private Instant periodToStartDate(VotePeriod period) {
        if (period == VotePeriod.TOTAL)
            return Instant.EPOCH;
        Calendar start = Calendar.getInstance();
        if (period == VotePeriod.YEARLY)
            start.set(Calendar.MONTH, 0);
        if (period == VotePeriod.MONTHLY)
            start.set(Calendar.DAY_OF_MONTH, 0);
        if (period == VotePeriod.WEEKLY)
            start.set(Calendar.DAY_OF_WEEK, 0);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        return start.toInstant();
    }
}
