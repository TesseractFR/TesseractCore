-- One-shot fix to run ONCE, right before deploying the version that fixes the save of connection dates.
-- Before the fix, every save wrote the first connection into lastConnection and the last connection into
-- firstConnection. Every row was written by that save, so swapping the two columns restores the right values.
-- MySQL evaluates SET from left to right, hence the temporary variable.
UPDATE t_player_connection_dates
SET firstConnection = (@tmp := firstConnection),
    firstConnection = lastConnection,
    lastConnection  = @tmp;
