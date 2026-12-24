-- Tabella gym:

CREATE TABLE fitora.gym (
    id UUID PRIMARY KEY,
    name VARCHAR(150),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabella Identity:

CREATE TABLE fitora.identity (
    id UUID PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabella Gym_Membership:

CREATE TABLE fitora.gym_membership (
    id UUID PRIMARY KEY,
    gym_id UUID NOT NULL,
    identity_id UUID NOT NULL,
    role VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    crated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_gym_membership_identity_gym
        UNIQUE (identity_id, gym_id),

    CONSTRAINT uq_gym_membership_id_gym
        UNIQUE (id, gym_id),

    CONSTRAINT fk_gym_membership_gym
        FOREIGN KEY (gym_id)
        REFERENCES fitora.gym(id),

    CONSTRAINT fk_gym_membership_identity
        FOREIGN KEY (identity_id)
        REFERENCES fitora.identity(id),

    CONSTRAINT chk_gym_membership_role
        CHECK ( role IN ('GYM_ADMIN', 'INSTRUCTOR', 'MEMBER') ),

    CONSTRAINT chk_gym_membership_status
        CHECK ( status IN ('ACTIVE', 'INACTIVE') )
);

-- Tabella member:

CREATE TABLE fitora.member (
    id UUID PRIMARY KEY,
    gym_id UUID NOT NULL,
    gym_membership_id UUID,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_member_id_gym
        UNIQUE (id, gym_id),

    CONSTRAINT uq_member_gym_membership
        UNIQUE (gym_membership_id),

    CONSTRAINT fk_member_gym
        FOREIGN KEY (gym_id)
        REFERENCES fitora.gym(id),

    CONSTRAINT fk_member_gym_membership
        FOREIGN KEY (gym_membership_id, gym_id)
        REFERENCES fitora.gym_membership(id, gym_id)
);