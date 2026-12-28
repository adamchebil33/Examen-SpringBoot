-- données fictives pour la démonstration : comptes admin / admin123 et user / user123
-- (les mots de passe sont chiffrés avec BCrypt)
INSERT INTO app_role (id, role) VALUES
  (1, 'ADMIN'),
  (2, 'USER');

INSERT INTO app_user (id, username, password, email) VALUES
  (1, 'admin', '$2a$10$IXFGOIzHqTIrlir/BtzrQORiK6cB3jA33Mc9W2Cx20xJFG8y56Nfy', 'admin@example.com'),
  (2, 'user', '$2a$10$NqqEpVs3uhBvhrZTzPybMuQz2.kujd9C/H6kx7aA7jKrKxshdg62a', 'user@example.com');

-- admin possède les deux rôles
INSERT INTO app_user_roles (app_user_id, roles_id) VALUES
  (1, 1), (1, 2), (2, 2);
