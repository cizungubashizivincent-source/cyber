-- ============================================
-- 🎭 Engagement Bot — Base de données Supabase
-- ============================================
-- Exécute ce SQL dans ton projet Supabase → SQL Editor
-- (Même projet que le phisher, juste en plus)
-- ============================================

-- 1. Table des profils fictifs
CREATE TABLE IF NOT EXISTS fake_accounts (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name          TEXT        NOT NULL,
    email         TEXT        NOT NULL UNIQUE,
    password      TEXT        NOT NULL,
    avatar_url    TEXT,
    language      TEXT        DEFAULT 'fr',
    timezone      TEXT        DEFAULT 'Europe/Paris',
    status        TEXT        DEFAULT 'pending',  -- pending | warming | active | flagged
    created_at    TIMESTAMPTZ DEFAULT NOW(),
    activated_at  TIMESTAMPTZ
);

-- 2. Table des actions planifiées
CREATE TABLE IF NOT EXISTS engagement_actions (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id    BIGINT REFERENCES fake_accounts(id) ON DELETE CASCADE,
    action_type   TEXT        NOT NULL,  -- like | comment | subscribe
    target_url    TEXT,
    comment_text  TEXT,
    scheduled_at  TIMESTAMPTZ,
    status        TEXT        DEFAULT 'pending',  -- pending | done | failed
    executed_at   TIMESTAMPTZ
);

-- 3. Table de statistiques (suivi quotidien)
CREATE TABLE IF NOT EXISTS engagement_stats (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    date            DATE        DEFAULT CURRENT_DATE UNIQUE,
    likes_done      INT         DEFAULT 0,
    comments_done   INT         DEFAULT 0,
    subscribes_done INT         DEFAULT 0,
    failures        INT         DEFAULT 0
);

-- ============================================
-- RLS : mêmes politiques que le phisher
-- ============================================

-- fake_accounts
ALTER TABLE fake_accounts ENABLE ROW LEVEL SECURITY;
CREATE POLICY "fake_accounts_all" ON fake_accounts
    FOR ALL TO anon USING (true);

-- engagement_actions
ALTER TABLE engagement_actions ENABLE ROW LEVEL SECURITY;
CREATE POLICY "engagement_actions_all" ON engagement_actions
    FOR ALL TO anon USING (true);

-- engagement_stats
ALTER TABLE engagement_stats ENABLE ROW LEVEL SECURITY;
CREATE POLICY "engagement_stats_all" ON engagement_stats
    FOR ALL TO anon USING (true);

-- ============================================
-- Index pour accélérer les requêtes
-- ============================================
CREATE INDEX IF NOT EXISTS idx_fake_accounts_status ON fake_accounts(status);
CREATE INDEX IF NOT EXISTS idx_fake_accounts_email ON fake_accounts(email);
CREATE INDEX IF NOT EXISTS idx_engagement_actions_status ON engagement_actions(status);
CREATE INDEX IF NOT EXISTS idx_engagement_actions_scheduled ON engagement_actions(scheduled_at);
CREATE INDEX IF NOT EXISTS idx_engagement_actions_account ON engagement_actions(account_id);
