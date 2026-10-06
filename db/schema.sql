IF DB_ID('movies') IS NULL
    CREATE DATABASE movies;
GO

USE movies;
GO

IF OBJECT_ID('dbo.movies', 'U') IS NULL
    CREATE TABLE dbo.movies (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        name VARCHAR(100) NOT NULL,
        genre VARCHAR(50) NOT NULL,
        release_year INT NOT NULL,
        rating FLOAT NULL
    );
GO

IF OBJECT_ID('dbo.actors', 'U') IS NULL
    CREATE TABLE dbo.actors (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        name VARCHAR(100) NOT NULL,
        birth_year INT NULL,
        nationality VARCHAR(50) NULL
    );
GO

IF NOT EXISTS (SELECT 1 FROM dbo.movies)
    INSERT INTO dbo.movies (name, genre, release_year, rating) VALUES
        ('Interstellar', 'Sci-Fi', 2014, 8.7),
        ('The Godfather', 'Crime', 1972, 9.2),
        ('Cidade de Deus', 'Crime', 2002, 8.6),
        ('Inception', 'Sci-Fi', 2010, 8.8);
GO

IF NOT EXISTS (SELECT 1 FROM dbo.actors)
    INSERT INTO dbo.actors (name, birth_year, nationality) VALUES
        ('Matthew McConaughey', 1969, 'American'),
        ('Al Pacino', 1940, 'American'),
        ('Alice Braga', 1983, 'Brazilian'),
        ('Wagner Moura', 1976, 'Brazilian');
GO
