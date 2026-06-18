-- ==========================================
-- SCRIPT DE CREACIÓN DE BASE DE DATOS
-- Sistema de Gestión de Biblioteca Comunitaria
-- ==========================================

-- Eliminar tablas si existen (para reinicio limpio)
DROP TABLE IF EXISTS prestamos CASCADE;
DROP TABLE IF EXISTS libros CASCADE;
DROP TABLE IF EXISTS socios CASCADE;
DROP TABLE IF EXISTS auditoria_prestamos CASCADE;

-- 1. CREACIÓN DE TABLAS Y RESTRICCIONES DE INTEGRIDAD
CREATE TABLE socios (
    id_socio SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    fecha_registro DATE DEFAULT CURRENT_DATE NOT NULL,
    estado VARCHAR(20) DEFAULT 'Activo' NOT NULL CHECK (estado IN ('Activo', 'Bloqueado'))
);

CREATE TABLE libros (
    id_libro SERIAL PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    ejemplares_totales INT NOT NULL CHECK (ejemplares_totales >= 0),
    ejemplares_disponibles INT NOT NULL CHECK (ejemplares_disponibles >= 0),
    CONSTRAINT chk_ejemplares CHECK (ejemplares_disponibles <= ejemplares_totales)
);

CREATE TABLE prestamos (
    id_prestamo SERIAL PRIMARY KEY,
    id_socio INT NOT NULL REFERENCES socios(id_socio) ON DELETE RESTRICT,
    id_libro INT NOT NULL REFERENCES libros(id_libro) ON DELETE RESTRICT,
    fecha_prestamo DATE DEFAULT CURRENT_DATE NOT NULL,
    fecha_devolucion_esperada DATE NOT NULL,
    fecha_devolucion_real DATE,
    multa_acumulada NUMERIC(10,2) DEFAULT 0.00 NOT NULL CHECK (multa_acumulada >= 0),
    estado VARCHAR(20) DEFAULT 'Prestado' NOT NULL CHECK (estado IN ('Prestado', 'Devuelto', 'Vencido')),
    CONSTRAINT chk_fechas CHECK (fecha_devolucion_real IS NULL OR fecha_devolucion_real >= fecha_prestamo)
);

-- Tabla para auditoría (Adicional para enriquecer el diseño)
CREATE TABLE auditoria_prestamos (
    id_auditoria SERIAL PRIMARY KEY,
    id_prestamo INT,
    accion VARCHAR(50) NOT NULL,
    fecha_cambio TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    detalles TEXT
);


-- ==========================================
-- 2. PROCEDIMIENTOS ALMACENADOS PARA CRUD
-- ==========================================

-- CRUD SOCIOS
-- Crear Socio
CREATE OR REPLACE PROCEDURE sp_crear_socio(
    IN p_nombre VARCHAR,
    IN p_email VARCHAR,
    OUT p_id_socio INT
) AS $$
BEGIN
    -- Validación de email único
    IF EXISTS (SELECT 1 FROM socios WHERE email = p_email) THEN
        RAISE EXCEPTION 'El correo electrónico % ya está registrado.', p_email;
    END IF;

    INSERT INTO socios (nombre, email, fecha_registro, estado)
    VALUES (p_nombre, p_email, CURRENT_DATE, 'Activo')
    RETURNING id_socio INTO p_id_socio;
END;
$$ LANGUAGE plpgsql;

-- Leer Socio
CREATE OR REPLACE PROCEDURE sp_leer_socio(
    IN p_id_socio INT,
    OUT p_nombre VARCHAR,
    OUT p_email VARCHAR,
    OUT p_fecha_registro DATE,
    OUT p_estado VARCHAR
) AS $$
BEGIN
    SELECT nombre, email, fecha_registro, estado
    INTO p_nombre, p_email, p_fecha_registro, p_estado
    FROM socios
    WHERE id_socio = p_id_socio;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Socio con ID % no encontrado.', p_id_socio;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Actualizar Socio
CREATE OR REPLACE PROCEDURE sp_actualizar_socio(
    IN p_id_socio INT,
    IN p_nombre VARCHAR,
    IN p_email VARCHAR,
    IN p_estado VARCHAR
) AS $$
BEGIN
    -- Validar existencia del socio
    IF NOT EXISTS (SELECT 1 FROM socios WHERE id_socio = p_id_socio) THEN
        RAISE EXCEPTION 'Socio con ID % no existe.', p_id_socio;
    END IF;

    -- Validar email único excluyendo al socio actual
    IF EXISTS (SELECT 1 FROM socios WHERE email = p_email AND id_socio <> p_id_socio) THEN
        RAISE EXCEPTION 'El correo electrónico % ya está registrado por otro socio.', p_email;
    END IF;

    -- Validar estado correcto
    IF p_estado NOT IN ('Activo', 'Bloqueado') THEN
        RAISE EXCEPTION 'Estado no válido. Debe ser "Activo" o "Bloqueado".';
    END IF;

    UPDATE socios
    SET nombre = p_nombre,
        email = p_email,
        estado = p_estado
    WHERE id_socio = p_id_socio;
END;
$$ LANGUAGE plpgsql;

-- Eliminar Socio
CREATE OR REPLACE PROCEDURE sp_eliminar_socio(
    IN p_id_socio INT
) AS $$
BEGIN
    -- Validar existencia del socio
    IF NOT EXISTS (SELECT 1 FROM socios WHERE id_socio = p_id_socio) THEN
        RAISE EXCEPTION 'Socio con ID % no existe.', p_id_socio;
    END IF;

    -- Validar que no tenga préstamos pendientes (estado 'Prestado')
    IF EXISTS (SELECT 1 FROM prestamos WHERE id_socio = p_id_socio AND estado = 'Prestado') THEN
        RAISE EXCEPTION 'No se puede eliminar el socio. Tiene préstamos pendientes de devolución.';
    END IF;

    -- Restricción de borrado por historial de préstamos (Integridad referencial restrictiva)
    IF EXISTS (SELECT 1 FROM prestamos WHERE id_socio = p_id_socio) THEN
        RAISE EXCEPTION 'No se puede eliminar el socio debido a que tiene un historial de préstamos. Restricción de integridad referencial.';
    END IF;

    DELETE FROM socios WHERE id_socio = p_id_socio;
END;
$$ LANGUAGE plpgsql;


-- CRUD LIBROS
-- Crear Libro
CREATE OR REPLACE PROCEDURE sp_crear_libro(
    IN p_titulo VARCHAR,
    IN p_autor VARCHAR,
    IN p_isbn VARCHAR,
    IN p_ejemplares_totales INT,
    OUT p_id_libro INT
) AS $$
BEGIN
    -- Validación de ISBN único
    IF EXISTS (SELECT 1 FROM libros WHERE isbn = p_isbn) THEN
        RAISE EXCEPTION 'El libro con ISBN % ya está registrado.', p_isbn;
    END IF;

    -- Validación de ejemplares positivos
    IF p_ejemplares_totales < 0 THEN
        RAISE EXCEPTION 'La cantidad de ejemplares totales no puede ser negativa.';
    END IF;

    INSERT INTO libros (titulo, autor, isbn, ejemplares_totales, ejemplares_disponibles)
    VALUES (p_titulo, p_autor, p_isbn, p_ejemplares_totales, p_ejemplares_totales)
    RETURNING id_libro INTO p_id_libro;
END;
$$ LANGUAGE plpgsql;

-- Leer Libro
CREATE OR REPLACE PROCEDURE sp_leer_libro(
    IN p_id_libro INT,
    OUT p_titulo VARCHAR,
    OUT p_autor VARCHAR,
    OUT p_isbn VARCHAR,
    OUT p_ejemplares_totales INT,
    OUT p_ejemplares_disponibles INT
) AS $$
BEGIN
    SELECT titulo, autor, isbn, ejemplares_totales, ejemplares_disponibles
    INTO p_titulo, p_autor, p_isbn, p_ejemplares_totales, p_ejemplares_disponibles
    FROM libros
    WHERE id_libro = p_id_libro;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Libro con ID % no encontrado.', p_id_libro;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Actualizar Libro
CREATE OR REPLACE PROCEDURE sp_actualizar_libro(
    IN p_id_libro INT,
    IN p_titulo VARCHAR,
    IN p_autor VARCHAR,
    IN p_isbn VARCHAR,
    IN p_ejemplares_totales INT
) AS $$
DECLARE
    v_prestados INT;
BEGIN
    -- Validar existencia del libro
    IF NOT EXISTS (SELECT 1 FROM libros WHERE id_libro = p_id_libro) THEN
        RAISE EXCEPTION 'Libro con ID % no existe.', p_id_libro;
    END IF;

    -- Validar ISBN único
    IF EXISTS (SELECT 1 FROM libros WHERE isbn = p_isbn AND id_libro <> p_id_libro) THEN
        RAISE EXCEPTION 'El ISBN % ya está registrado por otro libro.', p_isbn;
    END IF;

    -- Calcular cuántos ejemplares están actualmente prestados
    SELECT (ejemplares_totales - ejemplares_disponibles)
    INTO v_prestados
    FROM libros
    WHERE id_libro = p_id_libro;

    -- El nuevo total de ejemplares no puede ser menor a los ejemplares actualmente prestados
    IF p_ejemplares_totales < v_prestados THEN
        RAISE EXCEPTION 'No se pueden reducir los ejemplares totales a % porque hay % unidades en préstamo actualmente.', p_ejemplares_totales, v_prestados;
    END IF;

    UPDATE libros
    SET titulo = p_titulo,
        autor = p_autor,
        isbn = p_isbn,
        ejemplares_totales = p_ejemplares_totales,
        ejemplares_disponibles = p_ejemplares_totales - v_prestados
    WHERE id_libro = p_id_libro;
END;
$$ LANGUAGE plpgsql;

-- Eliminar Libro
CREATE OR REPLACE PROCEDURE sp_eliminar_libro(
    IN p_id_libro INT
) AS $$
BEGIN
    -- Validar existencia del libro
    IF NOT EXISTS (SELECT 1 FROM libros WHERE id_libro = p_id_libro) THEN
        RAISE EXCEPTION 'Libro con ID % no existe.', p_id_libro;
    END IF;

    -- Validar que no esté prestado actualmente
    IF EXISTS (SELECT 1 FROM prestamos WHERE id_libro = p_id_libro AND estado = 'Prestado') THEN
        RAISE EXCEPTION 'No se puede eliminar el libro. Hay ejemplares activos en préstamo.';
    END IF;

    -- Restricción de borrado por historial de préstamos (Integridad referencial restrictiva)
    IF EXISTS (SELECT 1 FROM prestamos WHERE id_libro = p_id_libro) THEN
        RAISE EXCEPTION 'No se puede eliminar el libro debido a que tiene un historial de préstamos. Restricción de integridad referencial.';
    END IF;

    DELETE FROM libros WHERE id_libro = p_id_libro;
END;
$$ LANGUAGE plpgsql;


-- ==========================================
-- 3. TRIGGERS DE AUTOMATIZACIÓN DE NEGOCIO
-- ==========================================

-- TRIGGER 1: VALIDAR Y PREPARAR PRESTAMO (BEFORE INSERT)
CREATE OR REPLACE FUNCTION fn_tr_antes_de_prestamo()
RETURNS TRIGGER AS $$
DECLARE
    v_estado_socio VARCHAR;
    v_disponibles INT;
BEGIN
    -- Si es un registro histórico ya devuelto, omitir reglas de negocio de préstamo activo
    IF NEW.fecha_devolucion_real IS NOT NULL OR NEW.estado = 'Devuelto' THEN
        IF NEW.estado IS NULL THEN
            NEW.estado := 'Devuelto';
        END IF;
        RETURN NEW;
    END IF;

    -- 1. Validar que el socio existe y está Activo
    SELECT estado INTO v_estado_socio FROM socios WHERE id_socio = NEW.id_socio;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'El socio con ID % no existe.', NEW.id_socio;
    END IF;
    IF v_estado_socio <> 'Activo' THEN
        RAISE EXCEPTION 'El socio está Bloqueado y no puede realizar préstamos.';
    END IF;

    -- 2. Validar que el socio no tenga préstamos vencidos sin devolver
    IF EXISTS (
        SELECT 1 FROM prestamos 
        WHERE id_socio = NEW.id_socio 
          AND estado = 'Prestado' 
          AND fecha_devolucion_esperada < CURRENT_DATE
    ) THEN
        RAISE EXCEPTION 'El socio tiene préstamos vencidos sin devolver. Debe regularizar su situación antes de realizar nuevos préstamos.';
    END IF;

    -- 3. Validar disponibilidad del libro
    SELECT ejemplares_disponibles INTO v_disponibles FROM libros WHERE id_libro = NEW.id_libro;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'El libro con ID % no existe.', NEW.id_libro;
    END IF;
    IF v_disponibles <= 0 THEN
        RAISE EXCEPTION 'No hay ejemplares disponibles de este libro en este momento.';
    END IF;

    -- 4. Asignar fecha_devolucion_esperada automáticamente (14 días desde la fecha de préstamo)
    IF NEW.fecha_prestamo IS NULL THEN
        NEW.fecha_prestamo := CURRENT_DATE;
    END IF;
    NEW.fecha_devolucion_esperada := NEW.fecha_prestamo + 14;
    NEW.estado := 'Prestado';
    NEW.multa_acumulada := 0.00;

    -- 5. Actualizar stock del libro (restar 1)
    UPDATE libros 
    SET ejemplares_disponibles = ejemplares_disponibles - 1 
    WHERE id_libro = NEW.id_libro;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_antes_de_prestamo
BEFORE INSERT ON prestamos
FOR EACH ROW
EXECUTE FUNCTION fn_tr_antes_de_prestamo();


-- TRIGGER 2: PROCESAR DEVOLUCIÓN DE LIBRO Y CÁLCULO DE MULTAS (BEFORE UPDATE)
CREATE OR REPLACE FUNCTION fn_tr_devolucion_libro()
RETURNS TRIGGER AS $$
DECLARE
    v_dias_retraso INT;
BEGIN
    -- Validar que solo se procese si se está registrando la devolución real por primera vez
    IF NEW.fecha_devolucion_real IS NOT NULL AND OLD.fecha_devolucion_real IS NULL THEN
        -- 1. Validar fecha de devolución lógica
        IF NEW.fecha_devolucion_real < OLD.fecha_prestamo THEN
            RAISE EXCEPTION 'La fecha de devolución real no puede ser anterior a la fecha de préstamo.';
        END IF;

        -- 2. Calcular días de retraso
        v_dias_retraso := NEW.fecha_devolucion_real - OLD.fecha_devolucion_esperada;

        -- 3. Calcular multa si hay retraso (2.00 dólares/pesos por día)
        IF v_dias_retraso > 0 THEN
            NEW.multa_acumulada := v_dias_retraso * 2.00;
        ELSE
            NEW.multa_acumulada := 0.00;
        END IF;

        NEW.estado := 'Devuelto';

        -- 4. Devolver stock del libro (sumar 1)
        UPDATE libros 
        SET ejemplares_disponibles = ejemplares_disponibles + 1 
        WHERE id_libro = OLD.id_libro;

    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_devolucion_libro
BEFORE UPDATE ON prestamos
FOR EACH ROW
EXECUTE FUNCTION fn_tr_devolucion_libro();


-- TRIGGER 3 (ADICIONAL): AUDITORÍA AUTOMÁTICA DE PRÉSTAMOS (AFTER INSERT OR UPDATE)
CREATE OR REPLACE FUNCTION fn_tr_auditar_prestamo()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO auditoria_prestamos (id_prestamo, accion, detalles)
        VALUES (NEW.id_prestamo, 'CREACIÓN', 'Préstamo iniciado para el socio ' || NEW.id_socio || ' con el libro ' || NEW.id_libro || '. Esperado para: ' || NEW.fecha_devolucion_esperada);
    ELSIF TG_OP = 'UPDATE' THEN
        IF NEW.fecha_devolucion_real IS NOT NULL AND OLD.fecha_devolucion_real IS NULL THEN
            INSERT INTO auditoria_prestamos (id_prestamo, accion, detalles)
            VALUES (NEW.id_prestamo, 'DEVOLUCIÓN', 'Libro devuelto en fecha ' || NEW.fecha_devolucion_real || '. Multa aplicada: $' || NEW.multa_acumulada);
        ELSE
            INSERT INTO auditoria_prestamos (id_prestamo, accion, detalles)
            VALUES (NEW.id_prestamo, 'MODIFICACIÓN', 'Préstamo actualizado. Estado actual: ' || NEW.estado);
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_auditar_prestamo
AFTER INSERT OR UPDATE ON prestamos
FOR EACH ROW
EXECUTE FUNCTION fn_tr_auditar_prestamo();


-- ==========================================
-- 4. FUNCIÓN QUE RETORNA TABLA (REPORTE)
-- ==========================================

-- Reporte de Libros y su Nivel de Demanda (Uso de CASE, agregación y TABLE)
CREATE OR REPLACE FUNCTION fn_reporte_libros_mas_prestados()
RETURNS TABLE(
    id_libro INT,
    titulo VARCHAR,
    autor VARCHAR,
    total_prestamos BIGINT,
    ejemplares_disponibles INT,
    nivel_demanda VARCHAR
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        l.id_libro,
        l.titulo,
        l.autor,
        COALESCE(COUNT(p.id_prestamo), 0) AS total_prestamos,
        l.ejemplares_disponibles,
        CASE 
            WHEN COALESCE(COUNT(p.id_prestamo), 0) >= 5 THEN 'Alta Demanda (5+ préstamos)'
            WHEN COALESCE(COUNT(p.id_prestamo), 0) BETWEEN 2 AND 4 THEN 'Demanda Moderada (2-4 préstamos)'
            ELSE 'Baja Demanda (<2 préstamos)'
        END::VARCHAR AS nivel_demanda
    FROM libros l
    LEFT JOIN prestamos p ON l.id_libro = p.id_libro
    GROUP BY l.id_libro, l.titulo, l.autor, l.ejemplares_disponibles
    ORDER BY total_prestamos DESC, l.titulo ASC;
END;
$$ LANGUAGE plpgsql;


-- ==========================================
-- 5. FUNCIONES AUXILIARES PARA EL LISTADO
-- ==========================================
CREATE OR REPLACE FUNCTION fn_listar_socios()
RETURNS TABLE(
    id_socio INT,
    nombre VARCHAR,
    email VARCHAR,
    fecha_registro DATE,
    estado VARCHAR
) AS $$
BEGIN
    RETURN QUERY SELECT s.id_socio, s.nombre, s.email, s.fecha_registro, s.estado FROM socios s ORDER BY s.id_socio;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION fn_listar_libros()
RETURNS TABLE(
    id_libro INT,
    titulo VARCHAR,
    autor VARCHAR,
    isbn VARCHAR,
    ejemplares_totales INT,
    ejemplares_disponibles INT
) AS $$
BEGIN
    RETURN QUERY SELECT l.id_libro, l.titulo, l.autor, l.isbn, l.ejemplares_totales, l.ejemplares_disponibles FROM libros l ORDER BY l.id_libro;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION fn_listar_prestamos_activos()
RETURNS TABLE(
    id_prestamo INT,
    id_socio INT,
    nombre_socio VARCHAR,
    id_libro INT,
    titulo_libro VARCHAR,
    fecha_prestamo DATE,
    fecha_devolucion_esperada DATE,
    estado VARCHAR
) AS $$
BEGIN
    RETURN QUERY 
    SELECT 
        p.id_prestamo,
        p.id_socio,
        s.nombre,
        p.id_libro,
        l.titulo,
        p.fecha_prestamo,
        p.fecha_devolucion_esperada,
        p.estado
    FROM prestamos p
    JOIN socios s ON p.id_socio = s.id_socio
    JOIN libros l ON p.id_libro = l.id_libro
    WHERE p.fecha_devolucion_real IS NULL
    ORDER BY p.id_prestamo;
END;
$$ LANGUAGE plpgsql;


-- ==========================================
-- 6. INSERCIÓN DE DATOS DE PRUEBA (5+ por tabla)
-- ==========================================

-- Socios
INSERT INTO socios (nombre, email, fecha_registro, estado) VALUES
('Juan Pérez', 'juan.perez@email.com', '2026-01-15', 'Activo'),
('María Rodríguez', 'maria.rod@email.com', '2026-02-10', 'Activo'),
('Carlos Mendoza', 'carlos.men@email.com', '2026-03-05', 'Activo'),
('Ana Gómez', 'ana.gomez@email.com', '2026-03-22', 'Bloqueado'),
('Sofía Silva', 'sofia.silva@email.com', '2026-04-01', 'Activo'),
('Luis Torres', 'luis.torres@email.com', '2026-04-18', 'Activo');

-- Libros
INSERT INTO libros (titulo, autor, isbn, ejemplares_totales, ejemplares_disponibles) VALUES
('Cien años de soledad', 'Gabriel García Márquez', '978-0307474728', 5, 5),
('Don Quijote de la Mancha', 'Miguel de Cervantes', '978-8420676678', 3, 3),
('1984', 'George Orwell', '978-0451524935', 4, 4),
('El Principito', 'Antoine de Saint-Exupéry', '978-0156012195', 6, 6),
('El señor de los anillos', 'J.R.R. Tolkien', '978-0618640157', 2, 2);

-- Préstamos históricos y activos (para detonar triggers y acumular estadísticas)
-- Socio 1 presta Libro 1 (Cien años...) y ya lo devolvió a tiempo
INSERT INTO prestamos (id_socio, id_libro, fecha_prestamo, fecha_devolucion_esperada, fecha_devolucion_real, estado, multa_acumulada)
VALUES (1, 1, '2026-05-01', '2026-05-15', '2026-05-12', 'Devuelto', 0.00);

-- Socio 2 presta Libro 1 (Cien años...) y lo devolvió con retraso (fecha_devolucion_esperada era 2026-05-20, devolvió el 2026-05-25 -> 5 días tarde = 10 USD de multa)
INSERT INTO prestamos (id_socio, id_libro, fecha_prestamo, fecha_devolucion_esperada, fecha_devolucion_real, estado, multa_acumulada)
VALUES (2, 1, '2026-05-06', '2026-05-20', '2026-05-25', 'Devuelto', 10.00);

-- Préstamos activos (que restarán de ejemplares_disponibles automáticamente por trigger BEFORE INSERT)
INSERT INTO prestamos (id_socio, id_libro, fecha_prestamo) VALUES (1, 1, '2026-06-10'); -- Libro 1 (Cien años...)
INSERT INTO prestamos (id_socio, id_libro, fecha_prestamo) VALUES (3, 1, '2026-06-11'); -- Libro 1 (Cien años...)
INSERT INTO prestamos (id_socio, id_libro, fecha_prestamo) VALUES (5, 1, '2026-06-12'); -- Libro 1 (Cien años...)
INSERT INTO prestamos (id_socio, id_libro, fecha_prestamo) VALUES (2, 3, '2026-06-14'); -- Libro 3 (1984)
INSERT INTO prestamos (id_socio, id_libro, fecha_prestamo) VALUES (6, 4, '2026-06-15'); -- Libro 4 (El Principito)
