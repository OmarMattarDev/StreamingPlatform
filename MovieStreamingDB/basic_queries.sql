
-- 1. Movie catalog with genres and average rating
SELECT m.title,
       m.release_year,
       m.director,
       GROUP_CONCAT(DISTINCT g.genre_name SEPARATOR ', ') AS genres,
       COUNT(DISTINCT r.review_id) AS review_count,
       ROUND(AVG(r.rating), 1) AS avg_rating
FROM movies m
LEFT JOIN movie_genres mg ON m.movie_id = mg.movie_id
LEFT JOIN genres g ON mg.genre_id = g.genre_id
LEFT JOIN reviews r ON m.movie_id = r.movie_id
GROUP BY m.movie_id, m.title, m.release_year, m.director
ORDER BY avg_rating DESC, m.title;

-- 2. User subscription details and remaining days
SELECT u.username,
       CONCAT(u.first_name, ' ', u.last_name) AS full_name,
       u.role,
       sp.plan_name,
       sp.price,
       us.subscription_status,
       DATEDIFF(us.end_date, CURDATE()) AS days_remaining
FROM users u
LEFT JOIN user_subscriptions us ON u.user_id = us.user_id
LEFT JOIN subscription_plans sp ON us.plan_id = sp.plan_id
ORDER BY u.user_id;

-- 3. User watch progress and completion status
SELECT u.username,
       m.title,
       ROUND(wh.watched_seconds / 60, 1) AS watched_minutes,
       m.duration_minutes AS total_minutes,
       ROUND((wh.watched_seconds / (m.duration_minutes * 60)) * 100, 1) AS completion_pct,
       wh.completed
FROM watch_history wh
JOIN users u ON wh.user_id = u.user_id
JOIN movies m ON wh.movie_id = m.movie_id
ORDER BY u.username, completion_pct DESC;

-- 4. User watchlist with movie genres
SELECT u.username,
       m.title,
       m.release_year,
       GROUP_CONCAT(g.genre_name SEPARATOR ', ') AS genres,
       w.added_at
FROM watchlist w
JOIN users u ON w.user_id = u.user_id
JOIN movies m ON w.movie_id = m.movie_id
LEFT JOIN movie_genres mg ON m.movie_id = mg.movie_id
LEFT JOIN genres g ON mg.genre_id = g.genre_id
GROUP BY w.watchlist_id, u.username, m.title, m.release_year, w.added_at
ORDER BY u.username, w.added_at DESC;

-- 5. Detailed user reviews with movie info
SELECT u.username,
       m.title AS movie_title,
       r.rating,
       r.comment,
       r.review_date
FROM reviews r
JOIN users u ON r.user_id = u.user_id
JOIN movies m ON r.movie_id = m.movie_id
ORDER BY r.rating DESC, r.review_date DESC;

-- 6. User activity summary across the platform
SELECT u.username,
       u.role,
       COUNT(DISTINCT wh.movie_id) AS movies_watched,
       COUNT(DISTINCT w.movie_id) AS watchlist_count,
       COUNT(DISTINCT r.review_id) AS reviews_written
FROM users u
LEFT JOIN watch_history wh ON u.user_id = wh.user_id
LEFT JOIN watchlist w ON u.user_id = w.user_id
LEFT JOIN reviews r ON u.user_id = r.user_id
GROUP BY u.user_id, u.username, u.role
ORDER BY movies_watched DESC, watchlist_count DESC;