USE apotek_db;

START TRANSACTION;

-- =====================================================
-- 1. AKUN DEMO
-- Username : demo
-- Password : Demo123!
-- Role     : ADMIN
-- =====================================================

INSERT INTO users (
    username, password_hash, name, phone, role,
    active, created_at, updated_at
) VALUES (
    'demo',
    'ABEiM0RVZneImaq7zN3u/w==:IT217VXEu0J2qFjxqfNPosvxYDys3W1cG9CeuEEY1sE=',
    'Administrator Demo',
    '081234567890',
    'ADMIN',
    TRUE,
    '2026-12-01 08:00:00',
    '2026-12-01 08:00:00'
);

SET @demo_user = LAST_INSERT_ID();


-- =====================================================
-- 2. DATA OBAT
-- =====================================================

INSERT INTO medicines (
    code, name, category, unit, sell_price,
    minimum_stock, description, active,
    created_at, updated_at
) VALUES

('OBT001', 'Paracetamol 500mg', 'Analgesik', 'Strip',
 5000, 10, 'Obat pereda demam dan nyeri', TRUE,
 '2026-12-01 08:00:00', '2026-12-01 08:00:00'),

('OBT002', 'Amoxicillin 500mg', 'Antibiotik', 'Strip',
 12000, 8, 'Antibiotik kapsul 500mg', TRUE,
 '2026-12-01 08:00:00', '2026-12-01 08:00:00'),

('OBT003', 'Vitamin C 500mg', 'Vitamin', 'Strip',
 8000, 15, 'Suplemen vitamin C', TRUE,
 '2026-12-01 08:00:00', '2026-12-01 08:00:00'),

('OBT004', 'Antasida Tablet', 'Obat Lambung', 'Strip',
 4000, 10, 'Obat untuk mengurangi asam lambung', TRUE,
 '2026-12-01 08:00:00', '2026-12-01 08:00:00'),

('OBT005', 'Cetirizine 10mg', 'Antialergi', 'Strip',
 6000, 5, 'Obat antihistamin', TRUE,
 '2026-12-01 08:00:00', '2026-12-01 08:00:00'),

('OBT006', 'Omeprazole 20mg', 'Obat Lambung', 'Strip',
 15000, 5, 'Obat untuk mengurangi produksi asam lambung', TRUE,
 '2026-12-01 08:00:00', '2026-12-01 08:00:00');


-- Mengambil ID obat

SET @para = (SELECT id FROM medicines WHERE code = 'OBT001');
SET @amox = (SELECT id FROM medicines WHERE code = 'OBT002');
SET @vitc = (SELECT id FROM medicines WHERE code = 'OBT003');
SET @anta = (SELECT id FROM medicines WHERE code = 'OBT004');
SET @ceti = (SELECT id FROM medicines WHERE code = 'OBT005');
SET @omep = (SELECT id FROM medicines WHERE code = 'OBT006');


-- =====================================================
-- 3. DATA BATCH STOK
-- =====================================================

INSERT INTO stock_batches (
    id_batch, id_obat, jumlah_stok,
    tanggal_masuk, tanggal_kedaluwarsa
) VALUES

('BCH-DEMO-001', @para, 45, '2026-12-01', '2027-01-10'),

('BCH-DEMO-002', @para, 30, '2026-12-01', '2027-02-15'),

('BCH-DEMO-003', @amox, 24, '2026-12-01', '2027-01-05'),

('BCH-DEMO-004', @vitc, 8, '2026-12-01', '2026-12-28'),

('BCH-DEMO-005', @anta, 5, '2026-12-01', '2026-12-10'),

('BCH-DEMO-006', @anta, 23, '2026-12-01', '2027-07-20'),

('BCH-DEMO-007', @ceti, 3, '2026-12-01', '2027-01-01'),

('BCH-DEMO-008', @omep, 40, '2026-12-01', '2027-05-01');


-- =====================================================
-- 4. HISTORI PERGERAKAN STOK
-- =====================================================

INSERT INTO stock_movements (
    id_movement, id_batch, perubahan_jumlah,
    jenis_pergerakan, alasan, dibuat_pada
) VALUES

-- Paracetamol
('MOV-DEMO-001', 'BCH-DEMO-001', 47, 'MASUK',
 'Penerimaan stok awal', '2026-12-01 08:00:00'),

('MOV-DEMO-002', 'BCH-DEMO-001', -2, 'KELUAR_FEFO',
 'Penjualan obat', '2026-12-10 13:00:00'),

('MOV-DEMO-003', 'BCH-DEMO-002', 31, 'MASUK',
 'Penerimaan stok awal', '2026-12-01 08:00:00'),

('MOV-DEMO-004', 'BCH-DEMO-002', -1, 'KELUAR_FEFO',
 'Penjualan obat', '2026-12-14 09:00:00'),

-- Amoxicillin
('MOV-DEMO-005', 'BCH-DEMO-003', 25, 'MASUK',
 'Penerimaan stok awal', '2026-12-01 08:00:00'),

('MOV-DEMO-006', 'BCH-DEMO-003', -1, 'KELUAR_FEFO',
 'Penjualan obat', '2026-12-12 10:00:00'),

-- Vitamin C
('MOV-DEMO-007', 'BCH-DEMO-004', 9, 'MASUK',
 'Penerimaan stok awal', '2026-12-01 08:00:00'),

('MOV-DEMO-008', 'BCH-DEMO-004', -1, 'KELUAR_FEFO',
 'Penjualan obat', '2026-12-10 13:00:00'),

-- Antasida expired
('MOV-DEMO-009', 'BCH-DEMO-005', 5, 'MASUK',
 'Penerimaan stok awal', '2026-12-01 08:00:00'),

-- Antasida aktif
('MOV-DEMO-010', 'BCH-DEMO-006', 25, 'MASUK',
 'Penerimaan stok awal', '2026-12-01 08:00:00'),

('MOV-DEMO-011', 'BCH-DEMO-006', -2, 'KELUAR_FEFO',
 'Penjualan obat', '2026-12-14 09:00:00'),

-- Cetirizine
('MOV-DEMO-012', 'BCH-DEMO-007', 5, 'MASUK',
 'Penerimaan stok awal', '2026-12-01 08:00:00'),

('MOV-DEMO-013', 'BCH-DEMO-007', -2, 'KELUAR_FEFO',
 'Penjualan obat', '2026-12-12 10:00:00'),

-- Omeprazole
('MOV-DEMO-014', 'BCH-DEMO-008', 40, 'MASUK',
 'Penerimaan stok awal', '2026-12-01 08:00:00');


-- =====================================================
-- 5. TRANSAKSI PENJUALAN PERTAMA
-- Total: Rp18.000
-- Pembayaran: CASH
-- =====================================================

INSERT INTO sales (
    transaction_number, cashier_id,
    sub_total, discount_total, total,
    completed, cancelled, created_at
) VALUES (
    'TRX-DEMO-001',
    @demo_user,
    18000, 0, 18000,
    TRUE, FALSE,
    '2026-12-10 13:00:00'
);

SET @sale1 = LAST_INSERT_ID();


-- Detail transaksi pertama

INSERT INTO sale_items (
    sale_id, medicine_id, medicine_name_snapshot,
    quantity, unit_price, discount_amount, line_total
) VALUES

(@sale1, @para, 'Paracetamol 500mg', 2, 5000, 0, 10000),

(@sale1, @vitc, 'Vitamin C 500mg', 1, 8000, 0, 8000);


-- Pembayaran pertama

INSERT INTO payments (
    sale_id, payment_method, amount_paid,
    payment_reference, confirmed
) VALUES (
    @sale1, 'CASH', 20000, NULL, TRUE
);


-- =====================================================
-- 6. TRANSAKSI PENJUALAN KEDUA
-- Total: Rp24.000
-- Pembayaran: NON_CASH
-- =====================================================

INSERT INTO sales (
    transaction_number, cashier_id,
    sub_total, discount_total, total,
    completed, cancelled, created_at
) VALUES (
    'TRX-DEMO-002',
    @demo_user,
    24000, 0, 24000,
    TRUE, FALSE,
    '2026-12-12 10:00:00'
);

SET @sale2 = LAST_INSERT_ID();


-- Detail transaksi kedua

INSERT INTO sale_items (
    sale_id, medicine_id, medicine_name_snapshot,
    quantity, unit_price, discount_amount, line_total
) VALUES

(@sale2, @amox, 'Amoxicillin 500mg', 1, 12000, 0, 12000),

(@sale2, @ceti, 'Cetirizine 10mg', 2, 6000, 0, 12000);


-- Pembayaran kedua

INSERT INTO payments (
    sale_id, payment_method, amount_paid,
    payment_reference, confirmed
) VALUES (
    @sale2, 'NON_CASH', 24000, 'DEMO-QRIS-0002', TRUE
);


-- =====================================================
-- 7. TRANSAKSI PENJUALAN KETIGA
-- Total: Rp13.000
-- Pembayaran: CASH
-- =====================================================

INSERT INTO sales (
    transaction_number, cashier_id,
    sub_total, discount_total, total,
    completed, cancelled, created_at
) VALUES (
    'TRX-DEMO-003',
    @demo_user,
    13000, 0, 13000,
    TRUE, FALSE,
    '2026-12-14 09:00:00'
);

SET @sale3 = LAST_INSERT_ID();


-- Detail transaksi ketiga

INSERT INTO sale_items (
    sale_id, medicine_id, medicine_name_snapshot,
    quantity, unit_price, discount_amount, line_total
) VALUES

(@sale3, @para, 'Paracetamol 500mg', 1, 5000, 0, 5000),

(@sale3, @anta, 'Antasida Tablet', 2, 4000, 0, 8000);


-- Pembayaran ketiga

INSERT INTO payments (
    sale_id, payment_method, amount_paid,
    payment_reference, confirmed
) VALUES (
    @sale3, 'CASH', 15000, NULL, TRUE
);


-- =====================================================
-- 8. SELESAI
-- =====================================================

COMMIT;


-- =====================================================
-- 9. CEK DATA
-- =====================================================

SELECT id, username, name, role, active
FROM users;

SELECT code, name, sell_price, minimum_stock
FROM medicines;

SELECT *
FROM stock_batches;

SELECT *
FROM stock_movements
ORDER BY dibuat_pada DESC;

SELECT
    s.transaction_number,
    s.created_at,
    s.total,
    p.payment_method,
    p.amount_paid,
    p.confirmed
FROM sales s
JOIN payments p ON s.id = p.sale_id
ORDER BY s.created_at DESC;