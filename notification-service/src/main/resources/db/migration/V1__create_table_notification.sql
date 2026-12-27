-- les notifications sont créées à partir des messages reçus de RabbitMQ
CREATE TABLE notification (
  id int AUTO_INCREMENT PRIMARY KEY,
  reparation_id int NOT NULL,
  client_id int NOT NULL,
  message varchar(500) NOT NULL,
  date_notification datetime(6) NOT NULL,
  lue bit(1) NOT NULL
) ENGINE=InnoDB;
