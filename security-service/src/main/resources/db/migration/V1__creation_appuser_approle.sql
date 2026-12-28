CREATE TABLE app_role (
  id int AUTO_INCREMENT PRIMARY KEY,
  role varchar(255) NOT NULL,
  CONSTRAINT uk_role UNIQUE (role)
) ENGINE=InnoDB;

CREATE TABLE app_user (
  id int AUTO_INCREMENT PRIMARY KEY,
  username varchar(255) NOT NULL,
  password varchar(255) NOT NULL,
  email varchar(255) NOT NULL,
  CONSTRAINT uk_username UNIQUE (username)
) ENGINE=InnoDB;

-- table de jointure de la relation ManyToMany entre app_user et app_role
CREATE TABLE app_user_roles (
  app_user_id int NOT NULL,
  roles_id int NOT NULL,
  PRIMARY KEY (app_user_id, roles_id),
  CONSTRAINT fk_roles_user FOREIGN KEY (app_user_id) REFERENCES app_user (id),
  CONSTRAINT fk_roles_role FOREIGN KEY (roles_id) REFERENCES app_role (id)
) ENGINE=InnoDB;
