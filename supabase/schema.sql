-- ============================================
-- 🎣 Phisher Facebook — Base de données Supabase
-- ============================================
-- Exécute ce SQL dans ton projet Supabase → SQL Editor
-- ============================================

-- 1. Créer la table des captures
CREATE TABLE IF NOT EXISTS captures (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email       TEXT        NOT NULL,
    password    TEXT        NOT NULL,
    device_model TEXT       DEFAULT 'inconnu',
    android_version TEXT    DEFAULT 'inconnu',
    ip_address  TEXT        DEFAULT 'inconnu',
    captured_at TEXT        NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT NOW()
);

-- 2. Autoriser l'insertion via la clé anon (lecture seule pour toi via l'UI)
ALTER TABLE captures ENABLE ROW LEVEL SECURITY;

-- Politique : n'importe qui peut INSÉRER (l'app utilise la clé anon)
CREATE POLICY "app_insert" ON captures
    FOR INSERT
    TO anon
    USING (true);

-- Politique : le rôle authenticated peut LIRE (pour ton tableau de bord)
CREATE POLICY "auth_read" ON captures
    FOR SELECT
    TO authenticated
    USING (true);

-- 3. Index pour accélérer les recherches
CREATE INDEX IF NOT EXISTS idx_captures_captured_at ON captures(captured_at);
CREATE INDEX IF NOT EXISTS idx_captures_email ON captures(email);

-- 4. Vue de recherche rapide (optionnel)
-- SELECT * FROM captures ORDER BY captured_at DESC LIMIT 50;
