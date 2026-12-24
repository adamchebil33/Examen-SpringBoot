-- données fictives pour la démonstration
INSERT INTO client (id, nom, prenom, email, tel) VALUES
  (1, 'Ben Salah', 'Ali', 'ali@example.com', '20000001'),
  (2, 'Trabelsi', 'Mariem', 'mariem@example.com', '20000002'),
  (3, 'Gharbi', 'Youssef', 'youssef@example.com', '20000003');

INSERT INTO appareil (id, marque, modele, numero_serie, client_id) VALUES
  (1, 'Samsung', 'Galaxy S23', 'SN-1001', 1),
  (2, 'Apple', 'iPhone 14', 'SN-1002', 2),
  (3, 'Lenovo', 'ThinkPad T14', 'SN-1003', 2),
  (4, 'HP', 'Pavilion 15', 'SN-1004', 3);

INSERT INTO accessoire (id, nom) VALUES
  (1, 'Chargeur'),
  (2, 'Housse'),
  (3, 'Souris');

INSERT INTO appareil_accessoires (appareil_id, accessoires_id) VALUES
  (1, 1), (1, 2), (3, 1), (3, 3);
