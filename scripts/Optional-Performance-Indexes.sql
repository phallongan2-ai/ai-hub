-- ============================================================================
-- AI Hub — Optional Performance Indexes for MySQL 8 (ai_hub_db)
-- ============================================================================
-- Opt-in, non-destructive index script for large deployments or evaluators.
-- Not auto-executed by Hibernate so existing personal MySQL schemas remain
-- untouched unless an administrator explicitly runs this script.
-- ============================================================================

USE ai_hub_db;

-- Speed up tutorial category filtering and featured/pin-order sorting
CREATE INDEX idx_tutorials_category ON tutorials (category);
CREATE INDEX idx_tutorials_featured_pin_created ON tutorials (featured, pin_order, created_at);

-- Speed up AI Deal category, free-access tier, and cheapest-plan USD sorting
CREATE INDEX idx_ai_deals_category_access ON ai_deals (category, free_access_type);
CREATE INDEX idx_ai_deals_cheapest_price ON ai_deals (cheapest_price);

-- Speed up reverse lookups and cascade cleanup when deleting tutorials
CREATE INDEX idx_favorite_tutorials_tutorial_id ON favorite_tutorials (tutorial_id);
