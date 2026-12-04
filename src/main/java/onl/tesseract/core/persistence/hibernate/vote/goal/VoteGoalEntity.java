package onl.tesseract.core.persistence.hibernate.vote.goal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import onl.tesseract.core.vote.goal.VoteGoal;
import onl.tesseract.core.vote.goal.VoteGoalRewardManager;

import java.sql.Timestamp;

@Entity
@Table(name = "t_vote_goal")
public class VoteGoalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private Timestamp start;
    private Timestamp end;
    private int quantity;
    @Column(name = "reward_type")
    private String rewardType;
    @Column(name = "reward_raw")
    private String rewardRaw;

    protected VoteGoalEntity() {
        // Required by JPA
    }

    public VoteGoalEntity(int id, Timestamp start, Timestamp end, int quantity, String rewardType, String rewardRaw) {
        this.id = id;
        this.start = start;
        this.end = end;
        this.quantity = quantity;
        this.rewardType = rewardType;
        this.rewardRaw = rewardRaw;
    }

    public int getId() {
        return id;
    }

    public Timestamp getStart() {
        return start;
    }

    public Timestamp getEnd() {
        return end;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getRewardType() {
        return rewardType;
    }

    public String getRewardRaw() {
        return rewardRaw;
    }

    public VoteGoal toModel() {
        return new VoteGoal(
                id,
                start.toInstant(),
                end.toInstant(),
                quantity,
                VoteGoalRewardManager.getRewardType(rewardType).deserialize(rewardRaw));
    }
}
