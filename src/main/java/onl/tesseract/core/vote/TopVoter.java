package onl.tesseract.core.vote;

import java.util.UUID;

/**
 * Entry of the top voters ranking
 *
 * @param playerID  Voter
 * @param voteCount Number of votes during the ranking period
 */
public record TopVoter(UUID playerID, int voteCount) {
}
