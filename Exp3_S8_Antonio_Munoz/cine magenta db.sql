-- Eliminar la base de datos si ya existe
DROP DATABASE IF EXISTS Cine_DB;

-- Crear la base de datos llamada "Cine_DB"
CREATE DATABASE Cine_DB;

-- Decirle a MySQL que vamos a usar esa BD
USE Cine_DB;

-- Crear la tabla "Cartelera"
CREATE TABLE Cartelera (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    director VARCHAR(50) NOT NULL,
    anio INT NOT NULL,
    duracion INT NOT NULL,
    genero VARCHAR(50) NOT NULL
);

-- Insercion de ejemplos
INSERT INTO Cartelera (titulo, director, anio, duracion, genero) VALUES
('La La Land', 'Damien Chazelle', 2016, 128, 'Comedia'),
('Gladiator', 'Ridley Scott', 2000, 155, 'Acción'),
('Interestelar', 'Christopher Nolan', 2014, 169, 'Ciencia Ficción');

-- Procedimiento para insertar una nueva película
DELIMITER //
CREATE PROCEDURE sp_insertar_pelicula(
    IN p_titulo VARCHAR(150),
    IN p_director VARCHAR(50),
    IN p_anio INT,
    IN p_duracion INT,
    IN p_genero VARCHAR(50)
)
BEGIN
  INSERT INTO Cartelera(titulo, director, anio, duracion, genero)
  VALUES(p_titulo, p_director, p_anio, p_duracion, p_genero);
END//
DELIMITER ;

-- Procedimiento para listar todas las películas
DELIMITER //
CREATE PROCEDURE sp_listar_peliculas()
BEGIN
  SELECT * FROM Cartelera ORDER BY id;
END//
DELIMITER ;

-- Procedimiento para modificar película
DELIMITER //
CREATE PROCEDURE sp_modificar_pelicula(
    IN p_id INT,
    IN p_titulo VARCHAR(150),
    IN p_director VARCHAR(50),
    IN p_anio INT,
    IN p_duracion INT,
    IN p_genero VARCHAR(50)
)
BEGIN
  UPDATE Cartelera
  SET titulo=p_titulo, director=p_director, anio=p_anio, duracion=p_duracion, genero=p_genero
  WHERE id=p_id;
END//
DELIMITER ;

-- Procedimiento para eliminar película
DELIMITER //
CREATE PROCEDURE sp_eliminar_pelicula(IN p_id INT)
BEGIN
  DELETE FROM Cartelera WHERE id=p_id;
END//
DELIMITER ;

-- Procedimiento para buscar películas por cualquier campo y rango de años

DELIMITER //
CREATE PROCEDURE sp_buscar_peliculas(
    IN p_id INT,
    IN p_titulo VARCHAR(150),
    IN p_director VARCHAR(50),
    IN p_anio INT,
    IN p_anioMin INT,
    IN p_anioMax INT,
    IN p_genero VARCHAR(50)
)
BEGIN
    SELECT * 
    FROM Cartelera
    WHERE (p_id IS NULL OR id = p_id)
      AND (p_titulo IS NULL OR titulo LIKE CONCAT('%', p_titulo, '%'))
      AND (p_director IS NULL OR director LIKE CONCAT('%', p_director, '%'))
      AND (p_anio IS NULL OR anio = p_anio)  -- Búsqueda por año exacto
      AND ((p_anioMin IS NULL AND p_anioMax IS NULL) 
           OR (anio BETWEEN IFNULL(p_anioMin, anio) AND IFNULL(p_anioMax, anio))) -- rango
      AND (p_genero IS NULL OR genero LIKE CONCAT('%', p_genero, '%'));
END//
DELIMITER ;