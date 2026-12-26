-- appareil_id et piece_id référencent des lignes d'autres microservices :
-- chaque microservice a sa propre BD, il n'y a donc pas de clé étrangère sur ces colonnes
CREATE TABLE reparation (
  id int AUTO_INCREMENT PRIMARY KEY,
  description varchar(255) NOT NULL,
  etat varchar(20) NOT NULL,
  date_depot datetime(6) NOT NULL,
  date_fin datetime(6) DEFAULT NULL,
  cout_total double NOT NULL,
  appareil_id int NOT NULL
) ENGINE=InnoDB;

CREATE TABLE ligne_piece (
  id int AUTO_INCREMENT PRIMARY KEY,
  piece_id int NOT NULL,
  nom_piece varchar(255) NOT NULL,
  prix_unitaire double NOT NULL,
  quantite int NOT NULL,
  reparation_id int NOT NULL,
  CONSTRAINT fk_ligne_reparation FOREIGN KEY (reparation_id) REFERENCES reparation (id)
) ENGINE=InnoDB;
