-- Seed script to insert 10 example invoices with varied data
INSERT INTO invoices (id, created_at, recipient, invoice_sum, currency, iban, service_fee) VALUES
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '10 days', 'Justin Case', 1500.00, 'EUR', 'DE89370400440532013000', 0.00),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '9 days', 'Robin Banks', 450.00, 'USD', 'GB29NWBK60161331926819', 5.00),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '8 days', 'Lou Scannon', 2500.00, 'GBP', 'FR1420041010050500013M02606', 25.00),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '7 days', 'Noah Fence', 5000.00, 'EUR', 'IT60X0542811101000000123456', 0.00),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '6 days', 'Chris B. Bacon', 800.00, 'USD', 'ES9121000418450200051332', 8.00),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '5 days', 'Paige Turner', 300.00, 'GBP', 'NL91ABNA0417164300', 5.00),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '4 days', 'Ayden A. Mistake', 1200.00, 'EUR', 'BE68539007547034', 0.00),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '3 days', 'Anita Bath', 950.00, 'USD', 'CH9300762011623852957', 9.50),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '2 days', 'Dee Zaster', 1800.00, 'GBP', 'AT611904300234573201', 18.00),
    (gen_random_uuid(), CURRENT_TIMESTAMP - INTERVAL '1 day', 'Barry A. Live', 3200.00, 'EUR', 'DK5000400440116243', 0.00);
