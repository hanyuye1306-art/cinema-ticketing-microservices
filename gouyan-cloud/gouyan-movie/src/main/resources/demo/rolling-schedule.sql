-- Executed on the movie_demo connection while holding the demo scheduler lock.
-- Use the latest non-generated showing as a template for each active hall.
INSERT INTO sys_session
    (cinema_id, hall_id, language_version, movie_id, movie_runtime_id, session_date,
     session_state, session_price, session_tips, session_seats, seat_nums)
WITH RECURSIVE days AS (
    SELECT DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+08:00')) AS show_date, 1 AS day_num
    UNION ALL
    SELECT DATE_ADD(show_date, INTERVAL 1 DAY), day_num + 1 FROM days WHERE day_num < 7
), templates AS (
    SELECT s.*, h.seat_state,
           ROW_NUMBER() OVER (PARTITION BY s.cinema_id, s.hall_id ORDER BY s.session_id DESC) AS preference
    FROM sys_session s
    JOIN sys_hall h ON h.cinema_id = s.cinema_id AND h.hall_id = s.hall_id
    JOIN sys_cinema c ON c.cinema_id = s.cinema_id
    JOIN sys_movie m ON m.movie_id = s.movie_id
    JOIN sys_movie_runtime rt ON rt.movie_runtime_id = s.movie_runtime_id
    WHERE COALESCE(s.session_tips, '') <> '滚动演示场次'
      AND s.session_state = 1 AND s.session_price > 0
      AND h.hall_state = 1 AND h.seat_nums > 0 AND h.seat_state IS NOT NULL
)
SELECT h.cinema_id, h.hall_id, h.language_version, h.movie_id, h.movie_runtime_id, d.show_date,
       1, h.session_price, '滚动演示场次', h.seat_state, 0
FROM templates h CROSS JOIN days d
WHERE h.preference = 1
  AND NOT EXISTS (
      SELECT 1 FROM sys_session current_show
      WHERE current_show.cinema_id = h.cinema_id AND current_show.hall_id = h.hall_id
        AND current_show.session_date = d.show_date
        AND (current_show.session_state = 1 OR current_show.session_tips = '滚动演示场次')
  );

-- Keep movies with rolling sessions visible in the frontend's 30-day ongoing list.
UPDATE sys_movie m
JOIN (
    SELECT DISTINCT s.movie_id
    FROM sys_session s
    WHERE s.session_tips = '滚动演示场次' AND s.session_state = 1
      AND s.session_date >= DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+08:00'))
) rolling ON rolling.movie_id = m.movie_id
SET m.release_date = DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+08:00')), INTERVAL 1 DAY)
WHERE m.release_date IS NULL
   OR m.release_date < DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+08:00')), INTERVAL 28 DAY)
   OR m.release_date >= DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+08:00')), INTERVAL 1 DAY);
