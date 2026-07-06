-- status is NOT NULL: an unknown value is preserved (that is the point of the open enum),
-- but a payment with no status at all is not a valid payment. "Not yet settled" is expressed
-- as a status value, never as null.
CREATE TABLE IF NOT EXISTS payment (
    id     VARCHAR(64) PRIMARY KEY,
    status VARCHAR(64) NOT NULL
);

-- Append-only record of the domain effect each KNOWN status triggers. An unknown status
-- writes nothing here: it is preserved on the payment row but drives no ledger entry until
-- this service learns what it means.
CREATE TABLE IF NOT EXISTS payment_ledger (
    payment_id VARCHAR(64) NOT NULL,
    entry_type VARCHAR(32) NOT NULL
);
