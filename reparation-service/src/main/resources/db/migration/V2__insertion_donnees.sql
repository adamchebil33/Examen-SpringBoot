-- données fictives pour la démonstration (les appareils 1 et 3 existent dans appareil-service)
INSERT INTO reparation (id, description, etat, date_depot, date_fin, cout_total, appareil_id) VALUES
  (1, 'Ecran cassé', 'EN_COURS', '2026-12-10 10:00:00', NULL, 0, 1),
  (2, 'Nettoyage du ventilateur', 'TERMINEE', '2026-12-05 14:30:00', '2026-12-06 11:00:00', 40, 3);
