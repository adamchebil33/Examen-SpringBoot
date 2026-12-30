-- NULL pour les notifications créées avant cet ajout
ALTER TABLE notification ADD COLUMN email_client varchar(255) DEFAULT NULL;
