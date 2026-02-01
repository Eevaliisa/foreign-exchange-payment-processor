CREATE TABLE invoices (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    recipient VARCHAR(255) NOT NULL,
    invoice_sum NUMERIC(19, 2) NOT NULL CHECK (invoice_sum > 0),
    currency VARCHAR(3) NOT NULL CHECK (currency IN ('EUR', 'USD', 'GBP')),
    iban VARCHAR(34) NOT NULL,
    service_fee NUMERIC(19, 2) NOT NULL
);

CREATE INDEX idx_invoices_created_at ON invoices(created_at DESC);