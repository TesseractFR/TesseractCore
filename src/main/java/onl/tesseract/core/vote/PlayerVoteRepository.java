package onl.tesseract.core.vote;

import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PlayerVoteRepository {

    @Nullable
    PlayerVote getLastVote(UUID playerID, String site);

    List<TopVoter> getTopVotes(int monthDelta);

    int countVotesBetween(Instant start, Instant end);

    Collection<PlayerVote> getVotesBetween(Instant start, Instant end);

    long getPlayerVoteCount(@Nullable UUID playerID, @Nullable Instant since, @Nullable String serviceName);
}
