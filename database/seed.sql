-- Cultural Events Management System - Seed Data
-- Sample Users and Events

-- Insert Sample Users
-- Password for all users: "password123" (BCrypt hashed)
INSERT INTO users (name, email, password_hash, role, status) VALUES
('Admin User', 'admin@culturalevents.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ADMIN', 'ACTIVE'),
('Rajesh Kumar', 'rajesh.organizer@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ORGANIZER', 'ACTIVE'),
('Priya Sharma', 'priya.events@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ORGANIZER', 'ACTIVE'),
('Amit Patel', 'amit.cultural@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ORGANIZER', 'ACTIVE'),
('Sneha Reddy', 'sneha.attendee@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ATTENDEE', 'ACTIVE'),
('Vikram Singh', 'vikram.fan@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ATTENDEE', 'ACTIVE'),
('Anjali Desai', 'anjali.culture@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ATTENDEE', 'ACTIVE'),
('Karthik Iyer', 'karthik.art@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ATTENDEE', 'ACTIVE'),
('Meera Nair', 'meera.music@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ATTENDEE', 'ACTIVE'),
('Rohit Verma', 'rohit.films@gmail.com', '$2a$10$EIXhNQ8VkVZOGJXW8KJrKuL6Z3VXJ0qX4hZVhZqZYPQnEJfKJqZ3G', 'ATTENDEE', 'ACTIVE');

-- Insert 10 Sample Cultural Events
INSERT INTO events (title, description, category, venue, address, start_datetime, end_datetime, capacity, status, organizer_id) VALUES
(
    'Contemporary Indian Art Exhibition',
    'Explore the vibrant world of contemporary Indian art featuring works from emerging and established artists across the country. This exhibition showcases paintings, sculptures, and mixed media installations that reflect modern India''s cultural diversity.',
    'ART_EXHIBITION',
    'National Art Gallery',
    '123 MG Road, Bangalore, Karnataka 560001',
    '2025-11-15 10:00:00',
    '2025-11-25 18:00:00',
    200,
    'PUBLISHED',
    2
),
(
    'Sufi Music Night Under Stars',
    'Experience the mystical melodies of Sufi music performed by renowned Qawwali singers. An evening of soul-stirring music that transcends boundaries and connects hearts. Includes performances by traditional Sufi musicians and contemporary fusion artists.',
    'MUSIC_NIGHT',
    'Nehru Park Open Air Theatre',
    '45 Park Street, Delhi 110001',
    '2025-11-20 19:00:00',
    '2025-11-20 22:30:00',
    500,
    'PUBLISHED',
    3
),
(
    'Mumbai Independent Film Festival 2025',
    'A celebration of independent cinema featuring award-winning short films, documentaries, and feature films from Indian and international filmmakers. Includes panel discussions with directors and actors.',
    'FILM_FESTIVAL',
    'Liberty Cinema',
    'Marine Drive, Mumbai, Maharashtra 400020',
    '2025-12-01 15:00:00',
    '2025-12-05 22:00:00',
    300,
    'PUBLISHED',
    2
),
(
    'Classical Theatre: Shakuntala Revival',
    'A modern interpretation of Kalidasa''s timeless masterpiece Shakuntala. This theatrical production combines classical Sanskrit drama with contemporary stagecraft, featuring elaborate costumes and traditional Kathakali movements.',
    'THEATRE',
    'Kalakshetra Auditorium',
    '78 Rukmini Devi Road, Chennai, Tamil Nadu 600041',
    '2025-11-28 18:00:00',
    '2025-11-28 21:00:00',
    250,
    'PUBLISHED',
    4
),
(
    'National Photography Contest: Heritage India',
    'Submit your best photographs capturing India''s architectural heritage, cultural festivals, and traditional lifestyles. Winners will be featured in a traveling exhibition across major cities. Open to amateur and professional photographers.',
    'PHOTOGRAPHY_CONTEST',
    'India Habitat Centre',
    'Lodhi Road, New Delhi 110003',
    '2025-11-10 09:00:00',
    '2025-12-10 18:00:00',
    150,
    'PUBLISHED',
    3
),
(
    'Diwali Cultural Fair 2025',
    'Celebrate the Festival of Lights with traditional dance performances, folk music, handicraft exhibitions, and authentic regional cuisines from across India. A family-friendly event showcasing India''s diverse cultural traditions.',
    'CULTURAL_FAIR',
    'Jawaharlal Nehru Stadium Grounds',
    'Pragati Vihar, New Delhi 110092',
    '2025-11-12 11:00:00',
    '2025-11-14 21:00:00',
    1000,
    'PUBLISHED',
    2
),
(
    'Bharatanatyam & Odissi Dance Festival',
    'Witness mesmerizing performances by acclaimed Bharatanatyam and Odissi dancers from across India. This festival celebrates classical Indian dance forms with solo and group performances, lecture demonstrations, and workshops.',
    'DANCE_PERFORMANCE',
    'Kamani Auditorium',
    '1 Copernicus Marg, New Delhi 110001',
    '2025-12-08 17:00:00',
    '2025-12-08 20:30:00',
    400,
    'PUBLISHED',
    4
),
(
    'Poetry & Literature Symposium: Voices of India',
    'Join celebrated poets, authors, and literary critics for readings, discussions, and book launches. Features sessions in multiple Indian languages including Hindi, English, Tamil, Bengali, and Urdu.',
    'LITERARY_EVENT',
    'India International Centre',
    '40 Max Mueller Marg, New Delhi 110003',
    '2025-11-25 10:00:00',
    '2025-11-26 18:00:00',
    180,
    'PUBLISHED',
    3
),
(
    'Street Art Festival: Colors of Kolkata',
    'Experience live street art creation by talented graffiti artists transforming city walls into vibrant canvases. Includes workshops on spray painting techniques, urban art history, and interactive art installations.',
    'ART_EXHIBITION',
    'Park Street Area',
    'Park Street, Kolkata, West Bengal 700016',
    '2025-12-15 10:00:00',
    '2025-12-17 19:00:00',
    350,
    'PUBLISHED',
    2
),
(
    'Fusion Jazz & Indian Classical Concert',
    'An innovative musical collaboration bringing together jazz musicians and Indian classical instrumentalists. Experience the magical blend of saxophone with sitar, drums with tabla, creating unique cross-cultural harmonies.',
    'MUSIC_NIGHT',
    'NCPA Tata Theatre',
    'Nariman Point, Mumbai, Maharashtra 400021',
    '2025-12-20 19:30:00',
    '2025-12-20 22:00:00',
    450,
    'PUBLISHED',
    4
);

-- Insert Sample Registrations
INSERT INTO registrations (user_id, event_id, ticket_code, status) VALUES
(5, 1, 'TKT-2025-001-A1B2C3', 'CONFIRMED'),
(6, 1, 'TKT-2025-001-D4E5F6', 'CHECKED_IN'),
(7, 1, 'TKT-2025-001-G7H8I9', 'CONFIRMED'),
(5, 2, 'TKT-2025-002-J1K2L3', 'CHECKED_IN'),
(8, 2, 'TKT-2025-002-M4N5O6', 'CONFIRMED'),
(9, 2, 'TKT-2025-002-P7Q8R9', 'CONFIRMED'),
(6, 3, 'TKT-2025-003-S1T2U3', 'CONFIRMED'),
(10, 3, 'TKT-2025-003-V4W5X6', 'CONFIRMED'),
(5, 4, 'TKT-2025-004-Y7Z8A9', 'CONFIRMED'),
(7, 5, 'TKT-2025-005-B1C2D3', 'CONFIRMED'),
(8, 6, 'TKT-2025-006-E4F5G6', 'CHECKED_IN'),
(9, 6, 'TKT-2025-006-H7I8J9', 'CONFIRMED'),
(10, 7, 'TKT-2025-007-K1L2M3', 'CONFIRMED'),
(5, 8, 'TKT-2025-008-N4O5P6', 'CONFIRMED'),
(6, 9, 'TKT-2025-009-Q7R8S9', 'CONFIRMED');

-- Insert Sample Audit Logs
INSERT INTO audit_log (user_id, action, target_table, target_id, message) VALUES
(1, 'LOGIN', 'users', 1, 'Admin logged in successfully'),
(2, 'CREATE', 'events', 1, 'Created event: Contemporary Indian Art Exhibition'),
(3, 'CREATE', 'events', 2, 'Created event: Sufi Music Night Under Stars'),
(5, 'REGISTER', 'registrations', 1, 'Registered for event: Contemporary Indian Art Exhibition'),
(2, 'UPDATE', 'events', 1, 'Updated event status to PUBLISHED');
