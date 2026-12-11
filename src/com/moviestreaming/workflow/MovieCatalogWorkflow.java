package com.moviestreaming.workflow;

import com.moviestreaming.model.Movie;
import com.moviestreaming.service.MovieGenreService;
import com.moviestreaming.service.MovieService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MovieCatalogWorkflow {

    private final Connection connection;
    private final MovieService movieService;
    private final MovieGenreService movieGenreService;

    public MovieCatalogWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.connection = connection;
        this.movieService = new MovieService(connection);
        this.movieGenreService = new MovieGenreService(connection);
    }

    public Integer registerMovieWithGenres(
            Movie movie,
            List<Integer> genreIds
    ) throws SQLException {

        if (movie == null) {
            throw new IllegalArgumentException(
                    "Movie cannot be null."
            );
        }

        if (genreIds == null || genreIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Genre IDs cannot be null or empty."
            );
        }

        validateGenreIds(genreIds);

        return WorkflowTransaction.execute(
                connection,
                () -> {

                    int movieId = movieService.addMovie(movie);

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
                    }

                    return movieId;
                }
        );
    }

    private void validateGenreIds(List<Integer> genreIds) {

        Set<Integer> uniqueGenreIds = new HashSet<>();

        for (Integer genreId : genreIds) {

            if (genreId == null || genreId <= 0) {
                throw new IllegalArgumentException(
                        "Genre ID must be greater than zero."
                );
            }

            if (!uniqueGenreIds.add(genreId)) {
                throw new IllegalArgumentException(
                        "Duplicate genre ID: " + genreId
                );
            }
        }
    }
}