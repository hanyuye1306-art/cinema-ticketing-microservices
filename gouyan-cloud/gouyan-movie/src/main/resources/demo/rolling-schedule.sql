-- Executed on the configured Movie connection with the schema-specific scheduler lock.
-- Use the latest non-generated showing as a template for each active hall.
-- 由电影模块定时任务在指定库执行。INSERT 接收后面 SELECT 产生的场次记录，目标列顺序须与查询一致。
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
-- CROSS JOIN 让每个入选影厅与日期配对；NOT EXISTS 检查已存在的同影厅同日期场次，避免重复生成。
FROM templates h CROSS JOIN days d
WHERE h.preference = 1
  AND NOT EXISTS (
      SELECT 1 FROM sys_session current_show
      WHERE current_show.cinema_id = h.cinema_id AND current_show.hall_id = h.hall_id
        AND current_show.session_date = d.show_date
  );

-- Backfill missing release dates only for movies with active rolling sessions in this window.
-- Keep all existing dates, including valid historical releases and future premieres.
-- 先取七日窗口内有演示场次的电影 ID，再仅给上映日期为空的电影设置昨天。
UPDATE sys_movie m
JOIN (
    SELECT DISTINCT s.movie_id
    FROM sys_session s
    WHERE s.session_tips = '滚动演示场次' AND s.session_state = 1
      AND s.session_date BETWEEN DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+08:00'))
          AND DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+08:00')), INTERVAL 6 DAY)
) rolling ON rolling.movie_id = m.movie_id
SET m.release_date = DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+08:00')), INTERVAL 1 DAY)
WHERE m.release_date IS NULL;
