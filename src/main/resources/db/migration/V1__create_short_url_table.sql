CREATE SEQUENCE short_url_id_seq
    START WITH 1
    INCREMENT BY 1
    NO CYCLE;

CREATE TABLE short_url (
    id BIGINT PRIMARY KEY
        DEFAULT nextval('short_url_id_seq'),

    short_code VARCHAR(32) NOT NULL,

    original_url TEXT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    expires_at TIMESTAMPTZ,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT uk_short_url_code
        UNIQUE (short_code),

    CONSTRAINT chk_short_url_expiration
        CHECK (
            expires_at IS NULL
            OR expires_at > created_at
        )
);

ALTER SEQUENCE short_url_id_seq
    OWNED BY short_url.id;