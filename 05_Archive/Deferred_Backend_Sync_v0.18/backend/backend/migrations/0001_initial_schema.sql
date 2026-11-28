-- Math Adventure PostgreSQL schema baseline v0.1
-- Review and convert into versioned ORM migrations before production.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE parents (
  parent_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  phone_e164 VARCHAR(20) NOT NULL UNIQUE,
  status VARCHAR(20) NOT NULL DEFAULT 'active' CHECK (status IN ('active','locked','deleted')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE child_profiles (
  child_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  parent_id UUID NOT NULL REFERENCES parents(parent_id) ON DELETE CASCADE,
  display_name VARCHAR(24) NOT NULL,
  avatar_key VARCHAR(80) NOT NULL,
  grade SMALLINT NOT NULL CHECK (grade = 1),
  row_version BIGINT NOT NULL DEFAULT 1,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ
);
CREATE INDEX idx_child_profiles_parent ON child_profiles(parent_id) WHERE deleted_at IS NULL;

CREATE TABLE auth_challenges (
  challenge_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  phone_e164 VARCHAR(20) NOT NULL,
  purpose VARCHAR(20) NOT NULL CHECK (purpose IN ('sign_in','sign_up')),
  code_hash TEXT NOT NULL,
  expires_at TIMESTAMPTZ NOT NULL,
  attempts SMALLINT NOT NULL DEFAULT 0,
  consumed_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_auth_challenges_phone_created ON auth_challenges(phone_e164, created_at DESC);

CREATE TABLE refresh_sessions (
  session_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  parent_id UUID NOT NULL REFERENCES parents(parent_id) ON DELETE CASCADE,
  refresh_token_hash TEXT NOT NULL UNIQUE,
  family_id UUID NOT NULL,
  expires_at TIMESTAMPTZ NOT NULL,
  revoked_at TIMESTAMPTZ,
  replaced_by_session_id UUID REFERENCES refresh_sessions(session_id),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_refresh_sessions_parent ON refresh_sessions(parent_id);

CREATE TABLE curriculum_versions (
  curriculum_version_id VARCHAR(100) PRIMARY KEY,
  grade SMALLINT NOT NULL CHECK (grade = 1),
  academic_year VARCHAR(20) NOT NULL,
  book_code VARCHAR(20) NOT NULL,
  print_edition SMALLINT,
  source_scope_note TEXT NOT NULL,
  status VARCHAR(20) NOT NULL CHECK (status IN ('draft','review','approved','retired')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE curriculum_sections (
  section_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  curriculum_version_id VARCHAR(100) NOT NULL REFERENCES curriculum_versions(curriculum_version_id),
  section_number SMALLINT NOT NULL CHECK (section_number BETWEEN 1 AND 25),
  printed_page_start SMALLINT,
  printed_page_end SMALLINT,
  working_title_fa VARCHAR(200),
  UNIQUE(curriculum_version_id, section_number)
);

CREATE TABLE skills (
  skill_id VARCHAR(40) PRIMARY KEY,
  grade SMALLINT NOT NULL CHECK (grade = 1),
  domain VARCHAR(20) NOT NULL,
  objective_fa TEXT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'draft' CHECK (status IN ('draft','review','approved','retired')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE skill_prerequisites (
  skill_id VARCHAR(40) NOT NULL REFERENCES skills(skill_id) ON DELETE CASCADE,
  prerequisite_skill_id VARCHAR(40) NOT NULL REFERENCES skills(skill_id),
  PRIMARY KEY(skill_id, prerequisite_skill_id),
  CHECK (skill_id <> prerequisite_skill_id)
);

CREATE TABLE lessons (
  lesson_id VARCHAR(100) PRIMARY KEY,
  grade SMALLINT NOT NULL CHECK (grade = 1),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE lesson_versions (
  lesson_version_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  lesson_id VARCHAR(100) NOT NULL REFERENCES lessons(lesson_id),
  version INTEGER NOT NULL CHECK (version > 0),
  title_fa VARCHAR(160) NOT NULL,
  objectives JSONB NOT NULL,
  skill_ids JSONB NOT NULL,
  state VARCHAR(20) NOT NULL CHECK (state IN ('draft','submitted','educational_review','ux_asset_review','approved','published','retired')),
  content_hash CHAR(64),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(lesson_id, version)
);

CREATE TABLE activity_versions (
  activity_version_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  activity_id VARCHAR(100) NOT NULL,
  version INTEGER NOT NULL CHECK (version > 0),
  lesson_version_id UUID NOT NULL REFERENCES lesson_versions(lesson_version_id),
  activity_type VARCHAR(40) NOT NULL CHECK (activity_type IN ('count_objects','match_one_to_one','continue_pattern','make_quantity','compare_sets','shape_classify')),
  definition JSONB NOT NULL,
  source_trace JSONB NOT NULL,
  state VARCHAR(20) NOT NULL CHECK (state IN ('draft','submitted','educational_review','ux_asset_review','approved','published','retired')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(activity_id, version)
);
CREATE INDEX idx_activity_versions_lesson ON activity_versions(lesson_version_id);

CREATE TABLE assets (
  asset_id VARCHAR(100) PRIMARY KEY,
  object_key TEXT NOT NULL,
  sha256 CHAR(64) NOT NULL,
  mime_type VARCHAR(100) NOT NULL,
  rights_status VARCHAR(30) NOT NULL CHECK (rights_status IN ('owned','licensed','public_domain','pending_review')),
  license_ref TEXT,
  alt_text_fa VARCHAR(180) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE content_releases (
  release_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  grade SMALLINT NOT NULL CHECK (grade = 1),
  curriculum_version_id VARCHAR(100) NOT NULL REFERENCES curriculum_versions(curriculum_version_id),
  release_version VARCHAR(40) NOT NULL,
  manifest JSONB NOT NULL,
  manifest_sha256 CHAR(64) NOT NULL,
  minimum_app_version VARCHAR(40),
  status VARCHAR(20) NOT NULL CHECK (status IN ('draft','published','withdrawn')),
  published_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(grade, release_version)
);
CREATE INDEX idx_content_releases_status ON content_releases(grade, status, published_at DESC);

CREATE TABLE learning_sessions (
  session_id UUID PRIMARY KEY,
  child_id UUID NOT NULL REFERENCES child_profiles(child_id) ON DELETE CASCADE,
  lesson_version_id UUID NOT NULL REFERENCES lesson_versions(lesson_version_id),
  device_install_id UUID NOT NULL,
  state VARCHAR(20) NOT NULL CHECK (state IN ('active','paused','completed','abandoned')),
  started_at TIMESTAMPTZ NOT NULL,
  last_activity_at TIMESTAMPTZ NOT NULL,
  completed_at TIMESTAMPTZ
);
CREATE INDEX idx_learning_sessions_child ON learning_sessions(child_id, started_at DESC);

CREATE TABLE learning_events (
  event_id UUID PRIMARY KEY,
  parent_id UUID NOT NULL REFERENCES parents(parent_id) ON DELETE CASCADE,
  child_id UUID NOT NULL REFERENCES child_profiles(child_id) ON DELETE CASCADE,
  session_id UUID REFERENCES learning_sessions(session_id) ON DELETE SET NULL,
  event_type VARCHAR(40) NOT NULL CHECK (event_type IN ('session.started','attempt.recorded','hint.used','activity.completed','session.completed')),
  payload_version INTEGER NOT NULL DEFAULT 1,
  occurred_at TIMESTAMPTZ NOT NULL,
  received_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  payload JSONB NOT NULL,
  CHECK (jsonb_typeof(payload) = 'object')
);
CREATE INDEX idx_learning_events_child_time ON learning_events(child_id, occurred_at DESC);
CREATE INDEX idx_learning_events_parent_time ON learning_events(parent_id, occurred_at DESC);

CREATE TABLE skill_evidence (
  evidence_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  child_id UUID NOT NULL REFERENCES child_profiles(child_id) ON DELETE CASCADE,
  skill_id VARCHAR(40) NOT NULL REFERENCES skills(skill_id),
  source_event_id UUID NOT NULL REFERENCES learning_events(event_id) ON DELETE CASCADE,
  correctness BOOLEAN NOT NULL,
  hint_count SMALLINT NOT NULL DEFAULT 0,
  context_variant VARCHAR(100) NOT NULL,
  response_mode VARCHAR(40) NOT NULL,
  policy_version VARCHAR(40),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(source_event_id, skill_id)
);
CREATE INDEX idx_skill_evidence_child_skill ON skill_evidence(child_id, skill_id, created_at DESC);

CREATE TABLE skill_status_snapshots (
  snapshot_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  child_id UUID NOT NULL REFERENCES child_profiles(child_id) ON DELETE CASCADE,
  skill_id VARCHAR(40) NOT NULL REFERENCES skills(skill_id),
  canonical_status VARCHAR(20) NOT NULL CHECK (canonical_status IN ('unassessed','introducing','developing','independent','stable')),
  policy_version VARCHAR(40) NOT NULL,
  evidence_count INTEGER NOT NULL DEFAULT 0,
  confidence_label VARCHAR(20) NOT NULL DEFAULT 'provisional' CHECK (confidence_label IN ('provisional','reviewed')),
  calculated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(child_id, skill_id, policy_version)
);

CREATE TABLE admin_users (
  admin_user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email VARCHAR(255) NOT NULL UNIQUE,
  status VARCHAR(20) NOT NULL DEFAULT 'active' CHECK (status IN ('active','locked','disabled')),
  mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);


-- Review history is append-only. A review approval is tied to an immutable lesson version.
CREATE TABLE content_reviews (
  review_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  lesson_version_id UUID NOT NULL REFERENCES lesson_versions(lesson_version_id) ON DELETE CASCADE,
  reviewer_admin_user_id UUID NOT NULL REFERENCES admin_users(admin_user_id),
  review_type VARCHAR(30) NOT NULL CHECK (review_type IN ('educational','ux_asset')),
  decision VARCHAR(30) NOT NULL CHECK (decision IN ('approved','changes_requested','rejected')),
  note TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_content_reviews_lesson_version ON content_reviews(lesson_version_id, created_at DESC);

CREATE TABLE admin_roles (
  admin_user_id UUID NOT NULL REFERENCES admin_users(admin_user_id) ON DELETE CASCADE,
  role VARCHAR(30) NOT NULL CHECK (role IN ('author','educational_reviewer','ux_reviewer','publisher','admin')),
  PRIMARY KEY(admin_user_id, role)
);

CREATE TABLE audit_logs (
  audit_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  actor_type VARCHAR(20) NOT NULL CHECK (actor_type IN ('parent','admin','system')),
  actor_id UUID,
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(60) NOT NULL,
  entity_id TEXT NOT NULL,
  trace_id VARCHAR(100),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  metadata JSONB NOT NULL DEFAULT '{}'::jsonb
);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id, created_at DESC);

-- IMPORTANT: enforce parent-child ownership in service layer for every parent-facing query.
-- Learning events are append-only. Corrections should be compensating events, not destructive updates.
-- Do not store OTP plaintext, access tokens, raw child voice/image, precise location or textbook assets.
