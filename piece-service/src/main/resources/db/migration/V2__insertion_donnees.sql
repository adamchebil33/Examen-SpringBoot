-- données fictives pour la démonstration
INSERT INTO piece (id, reference, nom, prix, quantite_stock) VALUES
  (1, 'ECR-S23', 'Ecran Galaxy S23', 350, 5),
  (2, 'BAT-IP14', 'Batterie iPhone 14', 120, 10),
  (3, 'SSD-512', 'Disque SSD 512 Go', 180, 2);

-- chaque quantité en stock correspond à une entrée dans l'historique
INSERT INTO mouvement_stock (type, quantite, date_mouvement, piece_id) VALUES
  ('ENTREE', 5, '2026-12-01 09:00:00', 1),
  ('ENTREE', 10, '2026-12-01 09:00:00', 2),
  ('ENTREE', 2, '2026-12-01 09:00:00', 3);
