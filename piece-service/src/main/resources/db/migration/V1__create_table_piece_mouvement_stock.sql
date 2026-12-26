CREATE TABLE piece (
  id int AUTO_INCREMENT PRIMARY KEY,
  reference varchar(100) NOT NULL,
  nom varchar(255) NOT NULL,
  prix double NOT NULL,
  quantite_stock int NOT NULL,
  CONSTRAINT uk_piece_reference UNIQUE (reference)
) ENGINE=InnoDB;

CREATE TABLE mouvement_stock (
  id int AUTO_INCREMENT PRIMARY KEY,
  type varchar(20) NOT NULL,
  quantite int NOT NULL,
  date_mouvement datetime(6) NOT NULL,
  piece_id int NOT NULL,
  CONSTRAINT fk_mouvement_piece FOREIGN KEY (piece_id) REFERENCES piece (id)
) ENGINE=InnoDB;
