CREATE TABLE known_attractions (
                                   attraction_id  BIGINT       PRIMARY KEY,
                                   name           VARCHAR(150) NOT NULL,
                                   location_name  VARCHAR(100) NOT NULL,
                                   updated_at     TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE reviews (
                         id             BIGSERIAL    PRIMARY KEY,
                         attraction_id  BIGINT       NOT NULL REFERENCES known_attractions (attraction_id) ON DELETE CASCADE,
                         user_id        BIGINT       NOT NULL,
                         author_name    VARCHAR(100) NOT NULL,
                         rating         INTEGER      NOT NULL,
                         comment        TEXT,
                         created_at     TIMESTAMP    NOT NULL DEFAULT now(),
                         updated_at     TIMESTAMP    NOT NULL DEFAULT now(),
                         CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5),
                         CONSTRAINT uk_reviews_user_attraction UNIQUE (user_id, attraction_id)
);

CREATE INDEX idx_reviews_attraction ON reviews (attraction_id);

CREATE TABLE wishlist_items (
                                id             BIGSERIAL    PRIMARY KEY,
                                user_id        BIGINT       NOT NULL,
                                attraction_id  BIGINT       NOT NULL REFERENCES known_attractions (attraction_id) ON DELETE CASCADE,
                                created_at     TIMESTAMP    NOT NULL DEFAULT now(),
                                CONSTRAINT uk_wishlist_user_attraction UNIQUE (user_id, attraction_id)
);

CREATE INDEX idx_wishlist_attraction ON wishlist_items (attraction_id);