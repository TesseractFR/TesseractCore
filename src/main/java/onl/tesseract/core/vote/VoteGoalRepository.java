package onl.tesseract.core.vote;

import onl.tesseract.core.vote.goal.VoteGoal;
import onl.tesseract.lib.repository.Repository;

import java.util.Collection;

public interface VoteGoalRepository extends Repository<VoteGoal, Integer> {

    Collection<VoteGoal> getAll();

    Collection<VoteGoal> getCurrentGoals();

    void create(VoteGoal goal);
}
