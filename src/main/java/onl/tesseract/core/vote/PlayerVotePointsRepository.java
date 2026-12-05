package onl.tesseract.core.vote;

import onl.tesseract.lib.repository.Repository;

import java.util.UUID;

public interface PlayerVotePointsRepository extends Repository<PlayerVotePoints, UUID> {

    void removePoints(UUID playerID, int amount);
}
