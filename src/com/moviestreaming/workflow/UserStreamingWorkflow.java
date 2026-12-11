package com.moviestreaming.workflow;

import com.moviestreaming.model.UserSubscription;
import com.moviestreaming.model.WatchHistory;
import com.moviestreaming.service.UserSubscriptionService;
import com.moviestreaming.service.WatchHistoryService;
import com.moviestreaming.service.WatchlistService;

import java.sql.Connection;
import java.sql.SQLException;

public class UserStreamingWorkflow {

    private final Connection connection;
    private final UserSubscriptionService subscriptionService;
    private final WatchHistoryService watchHistoryService;
    private final WatchlistService watchlistService;

    public UserStreamingWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.connection = connection;
        this.subscriptionService = new UserSubscriptionService(connection);
        this.watchHistoryService = new WatchHistoryService(connection);
        this.watchlistService = new WatchlistService(connection);
    }

    public Integer startMovieStream(
            Integer userId,
            Integer movieId
    ) throws SQLException {

        validateId(userId, "User ID");
        validateId(movieId, "Movie ID");

        return WorkflowTransaction.execute(
                connection,
                () -> {

                    UserSubscription activeSubscription =
                            subscriptionService.getActiveSubscriptionByUser(
                                    userId
                            );

                    if (activeSubscription == null
                            || !activeSubscription.isActive()) {
                        throw new IllegalStateException(
                                "User does not have an active subscription."
                        );
                    }

                    WatchHistory existingHistory =
                            watchHistoryService.getWatchHistoryByUserAndMovie(
                                    userId,
                                    movieId
                            );

                    if (existingHistory != null) {
                        return existingHistory.getHistoryId();
                    }

                    WatchHistory newHistory = new WatchHistory(
                            userId,
                            movieId,
                            0,
                            false
                    );

                    int historyId =
                            watchHistoryService.addWatchHistory(newHistory);

                    if (watchlistService.isMovieInWatchlist(userId, movieId)) {
                        watchlistService.removeFromWatchlist(userId, movieId);
                    }

                    return historyId;
                }
        );
    }

    private void validateId(Integer id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero."
            );
        }
    }
}