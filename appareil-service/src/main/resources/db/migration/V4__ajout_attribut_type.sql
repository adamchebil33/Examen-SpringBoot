-- la table contient déjà des lignes : on choisit explicitement leur valeur par défaut
ALTER TABLE appareil ADD COLUMN type varchar(50) NOT NULL DEFAULT 'Smartphone';

UPDATE appareil SET type = 'Ordinateur' WHERE numero_serie IN ('SN-1003', 'SN-1004');
