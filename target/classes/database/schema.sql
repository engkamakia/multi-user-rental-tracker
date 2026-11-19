CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY,
    username TEXT NOT NULL UNIQUE,
    password TEXT,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS listed_items (
    item_id INTEGER PRIMARY KEY,
    owner_id INTEGER NOT NULL,
    item_name TEXT NOT NULL,
    description TEXT NOT NULL,
    cost_per_day NUMERIC NOT NULL,
    status TEXT NOT NULL
        CHECK (status IN ('available', 'rented', 'unlisted')),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id)
);

--rental table--

CREATE TABLE IF NOT EXISTS rentals (
    rental_id INTEGER PRIMARY KEY,
    item_id INTEGER NOT NULL,
    renter_id INTEGER NOT NULL,
    start_time TEXT NOT NULL,
    end_time TEXT NOT NULL,
    returned_at TEXT,
    status TEXT NOT NULL
        CHECK (status IN ('active', 'closed')),
    FOREIGN KEY (item_id) REFERENCES listed_items(item_id),
    FOREIGN KEY (renter_id) REFERENCES users(id)
);
