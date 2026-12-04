package onl.tesseract.core.vote;

import onl.tesseract.core.vote.goal.VoteGoal;
import onl.tesseract.core.vote.goal.VoteGoalReward;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.Collection;
import java.util.UUID;

public class VoteGoalService {

    private final VoteService voteService;
    private final VoteGoalRepository goalRepository;

    public VoteGoalService(VoteService voteService, VoteGoalRepository goalRepository) {
        this.voteService = voteService;
        this.goalRepository = goalRepository;
    }

    public VoteService getVoteService() {
        return voteService;
    }

    /**
     * Get the amount of votes made during the period of time defined by the given vote goal
     */
    public int getVoteCount(VoteGoal goal) {
        return voteService.countVotesBetween(goal.start(), goal.end());
    }

    public void createVoteGoal(Instant start, Instant end, int quantity, @Nullable VoteGoalReward reward) {
        goalRepository.create(new VoteGoal(-1, start, end, quantity, reward));
    }

    /**
     * Get a collection of all players that contributed to the completion of the given vote goal
     */
    public Collection<UUID> getContributors(VoteGoal goal) {
        return voteService.getVotersBetween(goal.start(), goal.end());
    }
}
