-- Ajoute les competences travaillees par chaque annonce.
-- Ne supprime et ne modifie aucune annonce ; peut etre relance sans danger.
BEGIN;
CREATE TABLE IF NOT EXISTS t_skills (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    label VARCHAR(100) NOT NULL
);

-- Une annonce travaille 1 a 3 competences (la limite est verifiee par l'API)
CREATE TABLE IF NOT EXISTS t_annonces_skills (
    annonce_id INT NOT NULL,
    skill_id INT NOT NULL,
    PRIMARY KEY (annonce_id, skill_id),
    FOREIGN KEY (annonce_id) REFERENCES t_annonces(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES t_skills(id)
);

CREATE INDEX IF NOT EXISTS idx_annonces_skills_skill ON t_annonces_skills(skill_id);

INSERT INTO t_skills(code, label)
VALUES
('COMMUNIQUER', 'Communiquer'),
('IMITER', 'Imiter'),
('MOTRICITE_FINE', 'Motricité fine'),
('MOTRICITE_GLOBALE', 'Motricité globale'),
('ATTENTION_PARTAGEE', 'Attention partagée'),
('INTERAGIR', 'Interagir')
ON CONFLICT (code) DO NOTHING;
COMMIT;
