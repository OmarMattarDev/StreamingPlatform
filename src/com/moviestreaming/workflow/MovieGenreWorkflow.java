package com.moviestreaming.workflow;

import com.moviestreaming.service.MovieGenreService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MovieGenreWorkflow {

    private final Connection connection;
    private final MovieGenreService movieGenreService;

    public MovieGenreWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.connection = connection;
        this.movieGenreService = new MovieGenreService(connection);
    }

    public int assignGenresToMovie(
            Integer movieId,
            List<Integer> genreIds
    ) throws SQLException {

        validateId(movieId, "Movie ID");

        if (genreIds == null || genreIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Genre IDs cannot be null or empty."
            );
        }

        validateGenreIds(genreIds);

        return WorkflowTransaction.execute(
                connection,
                () -> {

                    int assignedCount = 0;

                    for (Integer genreId : genreIds) {

                        boolean added = movieGenreService.addGenreToMovie(
                                movieId,
                                genreId
                        );

                        if (!added) {
                            throw new SQLException(
                                    "Failed to assign genre: " + genreId
                            );
                        }

                        assignedCount++;
                    }

                    return assignedCount;
                }
        );
    }

    public int replaceMovieGenres(
            Integer movieId,
            List<Integer> newGenreIds
    ) throws SQLException {

        validateId(movieId, "Movie ID");

        if (newGenreIds == null || newGenreIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Genre IDs cannot be null or empty."
            );
        }

        validateGenreIds(newGenreIds);

        return WorkflowTransaction.execute(
                connection,
                () -> {

                    movieGenreService.removeAllGenresFromMovie(movieId);

                    int assignedCount = 0;

                    for (Integer genreId : newGenreIds) {

                        boolean added = movieGenreService.addGenreToMovie(
                                movieId,
                                genreId
                        );

                        if (!added) {
                            throw new SQLException(
                                    "Failed to assign genre: " + genreId
                            );
                        }

                        assignedCount++;
                    }

                    return assignedCount;
                }
        );
    }

    private void validateGenreIds(List<Integer> genreIds) {

        Set<Integer> uniqueGenreIds = new HashSet<>();

        for (Integer genreId : genreIds) {

            validateId(genreId, "Genre ID");

            if (!uniqueGenreIds.add(genreId)) {
                throw new IllegalArgumentException(
                        "Duplicate genre ID: " + genreId
                );
            }
        }
    }

    private void validateId(Integer id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero."
            );
        }
    }
}