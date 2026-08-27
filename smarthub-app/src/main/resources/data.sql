-- Dữ liệu mẫu cho bảng deliveries (idempotent).
INSERT INTO deliveries (tracking_code, customer_name, hub_code, status, cod_amount) VALUES
    ('RK-2026-001', 'Nguyễn Văn An',  'HN-01', 'IN_TRANSIT', 250000),
    ('RK-2026-002', 'Trần Thị Bình',  'HN-01', 'DELAYED',    0),
    ('RK-2026-003', 'Lê Hoàng Cường', 'SG-02', 'DELIVERED',  1200000),
    ('RK-2026-004', 'Phạm Thu Dung',  'DN-03', 'IN_TRANSIT', 550000),
    ('RK-2026-005', 'Vũ Minh Đức',    'HN-01', 'DELAYED',    300000)
ON CONFLICT (tracking_code) DO NOTHING;
