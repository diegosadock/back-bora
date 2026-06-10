-- V5__seed_initial_data.sql
-- Seed inicial para popular o StudyRats Global

-- =========================================================
-- SUBJECTS
-- =========================================================

INSERT INTO tbl_subjects
(public_id, name, description, category)
VALUES
(UUID_TO_BIN(UUID(), TRUE), 'Sistemas Distribuídos', 'Estudo de APIs, comunicação HTTP, arquitetura cliente-servidor, microsserviços e sistemas distribuídos.', 'Tecnologia'),
(UUID_TO_BIN(UUID(), TRUE), 'Mobile', 'Estudo de desenvolvimento mobile, interfaces, consumo de APIs e aplicações móveis.', 'Tecnologia'),
(UUID_TO_BIN(UUID(), TRUE), 'Java', 'Estudo da linguagem Java, orientação a objetos, collections, streams e boas práticas.', 'Programação'),
(UUID_TO_BIN(UUID(), TRUE), 'Spring Boot', 'Framework Java para criação de APIs REST, autenticação, persistência e aplicações backend.', 'Backend'),
(UUID_TO_BIN(UUID(), TRUE), 'Banco de Dados', 'Modelagem, SQL, relacionamentos, normalização e persistência de dados.', 'Dados'),
(UUID_TO_BIN(UUID(), TRUE), 'Frontend', 'Estudo de HTML, CSS, JavaScript, React, Angular e consumo de APIs.', 'Desenvolvimento Web'),
(UUID_TO_BIN(UUID(), TRUE), 'Arquitetura de Software', 'Estudo de DDD, Clean Architecture, camadas, casos de uso e organização de sistemas.', 'Engenharia de Software'),
(UUID_TO_BIN(UUID(), TRUE), 'Testes de API', 'Estudo de Postman, testes manuais, status HTTP, payloads JSON e validação de endpoints.', 'Qualidade');


-- =========================================================
-- ACHIEVEMENTS
-- =========================================================

INSERT INTO tbl_achievements
(public_id, name, description, criteria, points)
VALUES
(UUID_TO_BIN(UUID(), TRUE), 'Primeiro Estudo', 'Registrou a primeira sessão de estudo no StudyRats.', 'FIRST_STUDY_SESSION', 10),
(UUID_TO_BIN(UUID(), TRUE), 'Foco Total', 'Registrou uma sessão de estudo com nível de foco 10.', 'FOCUS_LEVEL_10', 20),
(UUID_TO_BIN(UUID(), TRUE), 'Maratonista dos Estudos', 'Acumulou mais de 300 minutos de estudo.', 'TOTAL_300_MINUTES', 30),
(UUID_TO_BIN(UUID(), TRUE), 'Consistência Inicial', 'Estudou em dias diferentes e começou a criar rotina.', 'MULTIPLE_STUDY_DAYS', 25),
(UUID_TO_BIN(UUID(), TRUE), 'Especialista em Matéria', 'Acumulou mais de 180 minutos em uma mesma matéria.', 'SUBJECT_180_MINUTES', 30),
(UUID_TO_BIN(UUID(), TRUE), 'Rato de Biblioteca', 'Registrou pelo menos 5 sessões de estudo.', 'FIVE_STUDY_SESSIONS', 25),
(UUID_TO_BIN(UUID(), TRUE), 'Líder do Squad', 'Criou um grupo de estudos.', 'FIRST_GROUP_CREATED', 15),
(UUID_TO_BIN(UUID(), TRUE), 'Competidor Nato', 'Entrou no ranking do grupo pela primeira vez.', 'FIRST_RANKING_ENTRY', 15),
(UUID_TO_BIN(UUID(), TRUE), 'Streak de 3 Dias', 'Manteve uma sequência de 3 dias estudando.', 'STREAK_3_DAYS', 30),
(UUID_TO_BIN(UUID(), TRUE), 'Preparado para a A3', 'Acumulou pelo menos 600 minutos estudando para o projeto final.', 'A3_READY_600_MINUTES', 50);


-- =========================================================
-- USERS
-- Atenção: se o backend usa BCrypt, esses usuários podem não logar.
-- Para login real, crie usuário pelo /api/auth/register.
-- =========================================================

INSERT INTO tbl_users
(public_id, name, email, password, country, city, course, institution)
VALUES
(UUID_TO_BIN(UUID(), TRUE), 'Diego Sadock', 'diego.sadock@studyrats.com', '$2y$10$Jmqx2YUbZAluWA/hQ/dn1u5OCzuzrDg/Tsk6hhdpSfuNv3mCUbl6q', 'Brasil', 'Rio de Janeiro', 'Ciência da Computação', 'IBMR'),
(UUID_TO_BIN(UUID(), TRUE), 'Ana Souza', 'ana.souza@studyrats.com', '$2y$10$Jmqx2YUbZAluWA/hQ/dn1u5OCzuzrDg/Tsk6hhdpSfuNv3mCUbl6q', 'Brasil', 'São Paulo', 'Engenharia de Software', 'FIAP'),
(UUID_TO_BIN(UUID(), TRUE), 'Lucas Pereira', 'lucas.pereira@studyrats.com', '$2y$10$Jmqx2YUbZAluWA/hQ/dn1u5OCzuzrDg/Tsk6hhdpSfuNv3mCUbl6q', 'Portugal', 'Lisboa', 'Sistemas de Informação', 'Universidade de Lisboa'),
(UUID_TO_BIN(UUID(), TRUE), 'Mariana Costa', 'mariana.costa@studyrats.com', '$2y$10$Jmqx2YUbZAluWA/hQ/dn1u5OCzuzrDg/Tsk6hhdpSfuNv3mCUbl6q', 'Brasil', 'Belo Horizonte', 'Análise e Desenvolvimento de Sistemas', 'PUC Minas'),
(UUID_TO_BIN(UUID(), TRUE), 'Rafael Lima', 'rafael.lima@studyrats.com', '$2y$10$Jmqx2YUbZAluWA/hQ/dn1u5OCzuzrDg/Tsk6hhdpSfuNv3mCUbl6q', 'Brasil', 'Curitiba', 'Ciência da Computação', 'UTFPR');


-- =========================================================
-- STUDY GROUPS
-- =========================================================

INSERT INTO tbl_study_groups
(public_id, owner_user_id, name, description, visibility, invite_code)
VALUES
(
    UUID_TO_BIN(UUID(), TRUE),
    (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'),
    'Squad A3 Sistemas Distribuídos',
    'Grupo de estudos para o trabalho final de Sistemas Distribuídos e Mobile. Foco em API REST, frontend, banco de dados, Postman e entrega final.',
    'PRIVATE',
    'A3JAVA9K'
),
(
    UUID_TO_BIN(UUID(), TRUE),
    (SELECT id FROM tbl_users WHERE email = 'ana.souza@studyrats.com'),
    'Spring Boot Warriors',
    'Squad para estudar Java, Spring Boot, Clean Architecture, autenticação, JPA e boas práticas de backend.',
    'PUBLIC',
    'SPRING7'
),
(
    UUID_TO_BIN(UUID(), TRUE),
    (SELECT id FROM tbl_users WHERE email = 'mariana.costa@studyrats.com'),
    'Frontend Focus Club',
    'Grupo focado em React, Angular, CSS, responsividade, consumo de APIs e construção de interfaces bonitas.',
    'PUBLIC',
    'FRONT22'
);


-- =========================================================
-- GROUP MEMBERS
-- =========================================================

INSERT INTO tbl_group_members
(public_id, group_id, user_id, role, status)
VALUES
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'), 'OWNER', 'ACTIVE'),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_users WHERE email = 'ana.souza@studyrats.com'), 'MEMBER', 'ACTIVE'),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_users WHERE email = 'lucas.pereira@studyrats.com'), 'MEMBER', 'ACTIVE'),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_users WHERE email = 'mariana.costa@studyrats.com'), 'MEMBER', 'ACTIVE'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'SPRING7'), (SELECT id FROM tbl_users WHERE email = 'ana.souza@studyrats.com'), 'OWNER', 'ACTIVE'),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'SPRING7'), (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'), 'MEMBER', 'ACTIVE'),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'SPRING7'), (SELECT id FROM tbl_users WHERE email = 'rafael.lima@studyrats.com'), 'MEMBER', 'ACTIVE'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'FRONT22'), (SELECT id FROM tbl_users WHERE email = 'mariana.costa@studyrats.com'), 'OWNER', 'ACTIVE'),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_study_groups WHERE invite_code = 'FRONT22'), (SELECT id FROM tbl_users WHERE email = 'lucas.pereira@studyrats.com'), 'MEMBER', 'ACTIVE');


-- =========================================================
-- STUDY SESSIONS
-- =========================================================

INSERT INTO tbl_study_sessions
(public_id, user_id, group_id, subject_id, topic, study_minutes, focus_level, difficulty, status, study_date, notes)
VALUES
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_subjects WHERE name = 'Sistemas Distribuídos'), 'API REST e métodos HTTP', 90, 8, 'MEDIUM', 'COMPLETED', CURRENT_DATE, 'Revisei GET, POST, PUT, DELETE, status HTTP e comunicação cliente-servidor.'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_subjects WHERE name = 'Spring Boot'), 'Controllers e Services no Spring Boot', 75, 9, 'MEDIUM', 'COMPLETED', CURRENT_DATE, 'Implementei endpoints REST e revisei separação em camadas.'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'ana.souza@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_subjects WHERE name = 'Mobile'), 'Consumo de API no frontend/mobile', 60, 7, 'MEDIUM', 'COMPLETED', CURRENT_DATE, 'Estudei integração entre aplicação cliente e backend via HTTP.'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'lucas.pereira@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_subjects WHERE name = 'Banco de Dados'), 'Relacionamentos e chaves estrangeiras', 80, 8, 'MEDIUM', 'COMPLETED', DATE_SUB(CURRENT_DATE, INTERVAL 1 DAY), 'Revisei modelagem relacional, constraints e integridade referencial.'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'mariana.costa@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_subjects WHERE name = 'Frontend'), 'Tela de dashboard e consumo de API', 110, 9, 'HARD', 'COMPLETED', DATE_SUB(CURRENT_DATE, INTERVAL 1 DAY), 'Pratiquei criação de componentes, chamadas Axios e estados de loading.'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'rafael.lima@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'SPRING7'), (SELECT id FROM tbl_subjects WHERE name = 'Arquitetura de Software'), 'Clean Architecture e DDD', 120, 10, 'HARD', 'COMPLETED', CURRENT_DATE, 'Estudei domínio, aplicação, infraestrutura, adapters e DTOs.'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'ana.souza@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'SPRING7'), (SELECT id FROM tbl_subjects WHERE name = 'Spring Boot'), 'Spring Security e autenticação', 95, 8, 'HARD', 'COMPLETED', DATE_SUB(CURRENT_DATE, INTERVAL 2 DAY), 'Revisei access token, refresh token, cookies HttpOnly e filtros de segurança.'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'lucas.pereira@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'FRONT22'), (SELECT id FROM tbl_subjects WHERE name = 'Frontend'), 'React Router e layout privado', 70, 7, 'MEDIUM', 'COMPLETED', CURRENT_DATE, 'Estudei rotas privadas, layout com sidebar e navegação entre páginas.');


-- =========================================================
-- STUDY GOALS
-- =========================================================

INSERT INTO tbl_study_goals
(public_id, user_id, group_id, subject_id, title, target_minutes, start_date, end_date, status)
VALUES
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'A3JAVA9K'), (SELECT id FROM tbl_subjects WHERE name = 'Sistemas Distribuídos'), 'Fechar a A3 de Sistemas Distribuídos', 600, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 10 DAY), 'ACTIVE'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'ana.souza@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'SPRING7'), (SELECT id FROM tbl_subjects WHERE name = 'Spring Boot'), 'Revisar Spring Boot para o MVP', 420, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY), 'ACTIVE'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'mariana.costa@studyrats.com'), (SELECT id FROM tbl_study_groups WHERE invite_code = 'FRONT22'), (SELECT id FROM tbl_subjects WHERE name = 'Frontend'), 'Criar uma interface bonita e responsiva', 300, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 5 DAY), 'ACTIVE'),

(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'), NULL, (SELECT id FROM tbl_subjects WHERE name = 'Arquitetura de Software'), 'Estudar Clean Architecture individualmente', 240, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY), 'ACTIVE');


-- =========================================================
-- USER ACHIEVEMENTS
-- =========================================================

INSERT INTO tbl_user_achievements
(public_id, user_id, achievement_id)
VALUES
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'), (SELECT id FROM tbl_achievements WHERE criteria = 'FIRST_STUDY_SESSION')),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'diego.sadock@studyrats.com'), (SELECT id FROM tbl_achievements WHERE criteria = 'FIRST_GROUP_CREATED')),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'ana.souza@studyrats.com'), (SELECT id FROM tbl_achievements WHERE criteria = 'FIRST_STUDY_SESSION')),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'lucas.pereira@studyrats.com'), (SELECT id FROM tbl_achievements WHERE criteria = 'FIRST_STUDY_SESSION')),
(UUID_TO_BIN(UUID(), TRUE), (SELECT id FROM tbl_users WHERE email = 'rafael.lima@studyrats.com'), (SELECT id FROM tbl_achievements WHERE criteria = 'FOCUS_LEVEL_10'));