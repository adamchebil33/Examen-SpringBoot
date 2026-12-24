CREATE TABLE accessoire (
  id int AUTO_INCREMENT PRIMARY KEY,
  nom varchar(255) NOT NULL,
  CONSTRAINT uk_accessoire_nom UNIQUE (nom)
) ENGINE=InnoDB;

-- table de jointure de la relation ManyToMany entre appareil et accessoire
CREATE TABLE appareil_accessoires (
  appareil_id int NOT NULL,
  accessoires_id int NOT NULL,
  PRIMARY KEY (appareil_id, accessoires_id),
  CONSTRAINT fk_accessoires_appareil FOREIGN KEY (appareil_id) REFERENCES appareil (id),
  CONSTRAINT fk_accessoires_accessoire FOREIGN KEY (accessoires_id) REFERENCES accessoire (id)
) ENGINE=InnoDB;
