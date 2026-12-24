ALTER TABLE fitora.gym
    RENAME COLUMN update_at TO updated_at;

ALTER TABLE fitora.gym_membership
    RENAME COLUMN crated_at TO created_at;

ALTER TABLE fitora.gym
    ALTER COLUMN name SET NOT NULL;