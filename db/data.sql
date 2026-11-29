
INSERT INTO FLIGHTS
(flight_id, flight_number, destination, origin, airline, date, price, time) VALUES
(1, 'AC101', 'Calgary', 'Vancouver', 'Air Canada', '2026-12-05',  129.00, '11:00'),
(2, 'WS202', 'London', 'Ibiza', 'WestJet', '2026-12-05',  109.50, '14:00'),
(3, 'AC305', 'New York', 'Toronto', 'Air Canada', '2026-12-06',  389.00, '20:00'),
(4, 'WS404', 'Calgary', 'Vancouver', 'WestJet', '2026-12-05', 149.99, '15:00'),
(5, 'AC506', 'Calgary', 'Vancouver', 'Air Canada', '2026-12-05', 199.00, '18:00');

INSERT INTO SEATS
(flight_id, seat_number, is_available)
VALUES
(1, 1, 1),
(1, 2, 1),
(1, 3, 0),
(1, 4, 1),

(2, 1, 0),
(2, 2, 0),

(3, 1, 1),

(4, 1, 1),
(4, 2, 1),

(5, 1, 0),
(5, 2, 0);

INSERT INTO USERS (name, password, role) VALUES
('Alex Admin', 'cool123', 'ADMIN'),
('Aisha Agent', 'yurr123', 'AGENT'),
('Liam Chen', 'sup123', 'CUSTOMER'),
('Sofia Martins', 'passwordunique', 'CUSTOMER'),
('Noah Patel', 'passuniword', 'CUSTOMER');

INSERT INTO RESERVATIONS (customer_id, flight_id, status) VALUES
(3, 1, 'CONFIRMED'),
(4, 3, 'CONFIRMED'),
(5, 2, 'CANCELLED');

INSERT INTO PAYMENTS (reservation_id, payment_type, amount, payment_date, status) VALUES
(1, 'CREDIT', 258.00, '2026-11-15', 'COMPLETED'),
(2, 'DEBIT',  389.00, '2026-11-17', 'COMPLETED');

INSERT INTO MONTHLYPROMOTIONS (promotion_id, title, details, month) VALUES
(1, 'Winter Escape',  '15% off all flights to Vancouver', '2026-12'),
(2, 'Holiday Travel', 'Free seat selection on bookings over $300', '2026-12'),
(3, 'New Year Deals', 'Business class upgrade from $99', '2027-01');
