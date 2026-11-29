CREATE DATABASE IF NOT EXISTS netflix_clone;
USE netflix_clone;

CREATE TABLE IF NOT EXISTS users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(100) NOT NULL,
  email         VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(64)  NOT NULL,
  salt          VARCHAR(32)  NOT NULL,
  created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS movies (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  title        VARCHAR(150) NOT NULL,
  description  TEXT,
  genre        VARCHAR(50)  NOT NULL,
  release_year INT,
  rating       DECIMAL(2,1),
  poster_url   VARCHAR(300),
  featured     BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS watchlist (
  user_id  INT NOT NULL,
  movie_id INT NOT NULL,
  added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, movie_id),
  FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE,
  FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE
);

-- Sample data (fictional titles)
INSERT INTO movies (title, description, genre, release_year, rating, featured) VALUES
('Midnight Circuit',  'A street racer uncovers a conspiracy hidden inside a city-wide racing league.', 'Action', 2023, 8.1, TRUE),
('Iron Horizon',      'A retired pilot is pulled back in for one last impossible rescue mission.',     'Action', 2022, 7.6, FALSE),
('Steel Harbor',      'Dock workers fight back when a syndicate takes over their port town.',          'Action', 2021, 7.2, FALSE),
('Paper Lanterns',    'Two strangers share one rainy night and a decision that changes both lives.',   'Drama',  2023, 8.4, FALSE),
('The Quiet Orchard', 'A family returns to their ancestral farm and the secrets buried there.',        'Drama',  2020, 7.9, FALSE),
('Last Train Home',   'A widower travels across the country to keep a promise to his late wife.',      'Drama',  2022, 8.0, FALSE),
('Glitch Protocol',   'A developer finds her AI assistant is quietly rewriting the news.',             'Sci-Fi', 2024, 8.3, FALSE),
('Orbit Nine',        'The crew of a failing space station has 48 hours to decide who goes home.',     'Sci-Fi', 2023, 7.8, FALSE),
('Neon Tide',         'In a flooded future city, a diver searches for a lost memory archive.',         'Sci-Fi', 2021, 7.4, FALSE),
('Laugh Track',       'A failing comedian discovers his bad jokes go viral for all the wrong reasons.','Comedy', 2022, 7.1, FALSE),
('Office Hours',      'Three professors compete to win the worst-run department of the year award.',   'Comedy', 2023, 6.9, FALSE),
('Wedding Crashers Inc.','A catering team accidentally becomes the star of a chaotic royal wedding.',  'Comedy', 2020, 7.0, FALSE);
