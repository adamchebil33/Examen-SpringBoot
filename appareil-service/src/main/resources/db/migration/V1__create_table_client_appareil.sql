CREATE TABLE client (
  id int AUTO_INCREMENT PRIMARY KEY,
  nom varchar(255) NOT NULL,
  prenom varchar(255) NOT NULL,
  email varchar(255) NOT NULL,
  tel varchar(20) NOT NULL,
  CONSTRAINT uk_client_tel UNIQUE (tel)
) ENGINE=InnoDB;

CREATE TABLE appareil (
  id int AUTO_INCREMENT PRIMARY KEY,
  marque varchar(255) NOT NULL,
  modele varchar(255) NOT NULL,
  numero_serie varchar(255) NOT NULL,
  client_id int NOT NULL,
  CONSTRAINT uk_appareil_numero_serie UNIQUE (numero_serie),
  CONSTRAINT fk_appareil_client FOREIGN KEY (client_id) REFERENCES client (id)
) ENGINE=InnoDB;
