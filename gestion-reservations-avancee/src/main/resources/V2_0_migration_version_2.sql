-- =====================================================
-- SCRIPT DE MIGRATION VERSION 2.0 POUR H2
-- =====================================================

-- Table d'historique des versions
CREATE TABLE IF NOT EXISTS historique_version (
                                                  id_version INT AUTO_INCREMENT PRIMARY KEY,
                                                  numero_version VARCHAR(10) NOT NULL,
    description TEXT,
    date_deploiement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    script_source VARCHAR(255)
    );

-- Pour H2, on ne peut pas utiliser ADD COLUMN IF NOT EXISTS directement
-- On va créer les colonnes sans vérification (si elles existent déjà, la commande échouera)

-- Ajout de colonnes à la table utilisateurs
ALTER TABLE utilisateurs ADD COLUMN IF NOT EXISTS service VARCHAR(100);
ALTER TABLE utilisateurs ADD COLUMN IF NOT EXISTS poste VARCHAR(100);
ALTER TABLE utilisateurs ADD COLUMN IF NOT EXISTS actif BOOLEAN DEFAULT TRUE;

-- Ajout de colonnes à la table salles
ALTER TABLE salles ADD COLUMN IF NOT EXISTS code_salle VARCHAR(20);
ALTER TABLE salles ADD COLUMN IF NOT EXISTS description TEXT;

-- Ajout de colonnes à la table equipements
ALTER TABLE equipements ADD COLUMN IF NOT EXISTS reference VARCHAR(50);
ALTER TABLE equipements ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- Ajout de colonnes à la table reservations
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS statut VARCHAR(20) DEFAULT 'CONFIRMEE';
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- Création des index (H2 supporte IF NOT EXISTS pour les index)
CREATE INDEX IF NOT EXISTS idx_reservation_dates ON reservations(date_debut, date_fin);
CREATE INDEX IF NOT EXISTS idx_salle_capacite ON salles(capacite);
CREATE INDEX IF NOT EXISTS idx_utilisateur_email ON utilisateurs(email);

-- Enregistrement de la migration
INSERT INTO historique_version (numero_version, description, script_source)
VALUES ('2.0', 'Migration version 2.0 pour H2', 'V2_0_migration_version_2.sql');

-- =====================================================
-- FIN DU SCRIPT
-- =====================================================1