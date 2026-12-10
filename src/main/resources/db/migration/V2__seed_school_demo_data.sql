-- Contraseña demo para todos los usuarios: demo123
INSERT INTO usuarios (codigo_estudiante, email, password_hash, nombres, apellidos, rol, status, last_seen_at) VALUES
(1, 'prof.james@colegio.edu.pe', 'demo123', 'Prof. James', 'Piñas', 'PROFESOR', 'online', CURRENT_TIMESTAMP),
(2, 'ana.torres@colegio.edu.pe', 'demo123', 'Ana', 'Torres', 'ESTUDIANTE', 'online', CURRENT_TIMESTAMP),
(3, 'carlos.ruiz@colegio.edu.pe', 'demo123', 'Carlos', 'Ruiz', 'ESTUDIANTE', 'offline', CURRENT_TIMESTAMP),
(4, 'coordinacion@colegio.edu.pe', 'demo123', 'Elena', 'Vargas', 'ADMIN', 'online', CURRENT_TIMESTAMP);

INSERT INTO cursos (id, nombre_curso, seccion, ciclo) VALUES
(1, 'Sistemas Distribuidos y Redes', 'A', '2026-II'),
(2, 'Matemática Aplicada', 'B', '2026-II');

INSERT INTO matriculas (id, usuario_id, curso_id, periodo) VALUES
('mat-001', 2, 1, '2026-II'),
('mat-002', 3, 1, '2026-II'),
('mat-003', 2, 2, '2026-II');

INSERT INTO conversaciones_hilos (id, participante_1_id, participante_2_id, ultima_actividad, tipo) VALUES
('conv-demo-001', 1, 2, CURRENT_TIMESTAMP, 'DIRECT'),
('conv-demo-002', 1, 3, CURRENT_TIMESTAMP, 'DIRECT');

INSERT INTO mensajes (id, client_message_id, hilo_id, remitente_id, contenido, timestamp_servidor, estado) VALUES
('msg-001', 'seed-001', 'conv-demo-001', 1, '¡Bienvenida Ana! Por aquí podemos coordinar las consultas del laboratorio de Sistemas Distribuidos.', CURRENT_TIMESTAMP, 'READ'),
('msg-002', 'seed-002', 'conv-demo-001', 2, 'Gracias profesor, ya probé el flujo WebSocket + RabbitMQ desde dos pestañas.', CURRENT_TIMESTAMP, 'DELIVERED'),
('msg-003', 'seed-003', 'conv-demo-002', 3, 'Buenas tardes profesor, ¿la entrega del diagrama AMQP es este viernes?', CURRENT_TIMESTAMP, 'SENT');
