/*=============================================================================
  JavaSimsFx — Ontario High-School Inventory Management System
  Full Database Schema (based on ERD)
  Target database: javasimsfx
=============================================================================*/

USE javasimsfx;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS purchase_order_items;
DROP TABLE IF EXISTS purchase_orders;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS locations;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

/*-----------------------------------------------------------------------------
  1. Users
-----------------------------------------------------------------------------*/
CREATE TABLE users (
    user_id       INT          NOT NULL AUTO_INCREMENT,
    full_name     VARCHAR(100) NOT NULL,
    username      VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    password      VARCHAR(255) NOT NULL,
    role          VARCHAR(50)  NOT NULL DEFAULT 'Employee',
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE INDEX uq_username (username),
    UNIQUE INDEX uq_email (email)
);

/*-----------------------------------------------------------------------------
  2. Suppliers
-----------------------------------------------------------------------------*/
CREATE TABLE suppliers (
    supplier_id   INT          NOT NULL AUTO_INCREMENT,
    supplier_name VARCHAR(100) NOT NULL,
    contact_name  VARCHAR(100) NULL,
    phone         VARCHAR(20)  NULL,
    email         VARCHAR(100) NULL,
    address       TEXT         NULL,
    PRIMARY KEY (supplier_id)
);

/*-----------------------------------------------------------------------------
  3. Locations
-----------------------------------------------------------------------------*/
CREATE TABLE locations (
    location_id   INT          NOT NULL AUTO_INCREMENT,
    location_name VARCHAR(100) NOT NULL,
    building      VARCHAR(100) NULL,
    description   TEXT         NULL,
    PRIMARY KEY (location_id)
);

/*-----------------------------------------------------------------------------
  4. Categories
-----------------------------------------------------------------------------*/
CREATE TABLE categories (
    category_id   INT          NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    description   TEXT         NULL,
    PRIMARY KEY (category_id)
);

/*-----------------------------------------------------------------------------
  5. Items
-----------------------------------------------------------------------------*/
CREATE TABLE items (
    item_id             INT          NOT NULL AUTO_INCREMENT,
    item_name           VARCHAR(100) NOT NULL,
    description         TEXT         NULL,
    quantity            INT          NOT NULL DEFAULT 0,
    low_stock_threshold INT          NOT NULL DEFAULT 5,
    item_condition      VARCHAR(50)  NOT NULL DEFAULT 'NEW',
    barcode             VARCHAR(50)  NULL,
    category_id         INT          NULL,
    location_id         INT          NULL,
    supplier_id         INT          NULL,
    added_by            INT          NULL,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (item_id),
    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories (category_id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_items_location FOREIGN KEY (location_id) REFERENCES locations (location_id)   ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_items_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id)   ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_items_added_by FOREIGN KEY (added_by)    REFERENCES users (user_id)           ON DELETE SET NULL ON UPDATE CASCADE
);

/*-----------------------------------------------------------------------------
  6. Purchase Orders
-----------------------------------------------------------------------------*/
CREATE TABLE purchase_orders (
    order_id    INT       NOT NULL AUTO_INCREMENT,
    supplier_id INT       NULL,
    created_by  INT       NULL,
    order_date  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status      VARCHAR(50) NOT NULL DEFAULT 'Pending',
    notes       TEXT      NULL,
    PRIMARY KEY (order_id),
    CONSTRAINT fk_po_supplier   FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_po_created_by FOREIGN KEY (created_by)  REFERENCES users (user_id)         ON DELETE SET NULL ON UPDATE CASCADE
);

/*-----------------------------------------------------------------------------
  7. Purchase Order Items
-----------------------------------------------------------------------------*/
CREATE TABLE purchase_order_items (
    order_item_id    INT            NOT NULL AUTO_INCREMENT,
    order_id         INT            NOT NULL,
    item_id          INT            NULL,
    item_description VARCHAR(255)   NULL,
    quantity_ordered INT            NOT NULL DEFAULT 1,
    unit_price       DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    PRIMARY KEY (order_item_id),
    CONSTRAINT fk_poi_order FOREIGN KEY (order_id) REFERENCES purchase_orders (order_id) ON DELETE CASCADE  ON UPDATE CASCADE,
    CONSTRAINT fk_poi_item  FOREIGN KEY (item_id)  REFERENCES items (item_id)            ON DELETE SET NULL ON UPDATE CASCADE
);

/*=============================================================================
  SEED DATA
=============================================================================*/

/*-- Users --*/
INSERT INTO users (full_name, username, email, password, role) VALUES
('Mark Andrews',   'mark.andrews',  'mark.andrews@gmail.com',  '123456', 'Admin'),
('Alice Wonder',   'alice.wonder',  'alice.wonder@gmail.com',   '123456', 'Employee'),
('John Paul',      'john.paul',     'john.paul@gmail.com',      '123456', 'Employee'),
('Grover Monster', 'grover.monster', 'grover.monster@mail.com',  '123456', 'Guest');

/*-- Categories --*/
INSERT INTO categories (category_name, description) VALUES
('IT Department',                  'Computers, laptops, networking hardware, AV equipment'),
('Science Labs',                   'Microscopes, chemicals, glassware, lab equipment'),
('Technical/Vocational Workshops', 'Power tools, workshop machinery, safety equipment'),
('Administration Office',          'Office supplies, furniture, printers, stationery'),
('Library',                        'Books, reference materials, periodicals'),
('Sports Department',              'Balls, nets, gym equipment, outdoor gear'),
('Maintenance',                    'Cleaning supplies, repair tools, electrical materials');

/*-- Locations --*/
INSERT INTO locations (location_name, building, description) VALUES
('Staff Room A',       'Main Building',    'Staff work area on first floor'),
('Admin Block',        'Main Building',    'Administrative offices'),
('Main Supply Closet', 'Main Building',    'Central supply storage'),
('Science Lab 1',      'Science Block',    'General science laboratory'),
('Science Lab 2',      'Science Block',    'Chemistry laboratory'),
('Science Lab 3',      'Science Block',    'Biology laboratory'),
('Gymnasium',          'Sports Complex',   'Main indoor sports hall'),
('IT Storage',         'Main Building',    'ICT equipment storage'),
('Server Room',        'Main Building',    'Network and server infrastructure'),
('Library',            'Library Building', 'Main school library'),
('Art Room',           'Arts Block',       'Art and design classroom'),
('Music Room',         'Arts Block',       'Music practice and instruction'),
('Math Dept',          'Main Building',    'Mathematics department office'),
('Storage Room A',     'Main Building',    'General storage'),
('Storage Room B',     'Main Building',    'Overflow storage'),
('Archive Room',       'Main Building',    'Document and records archive'),
('Workshop',           'Technical Block',  'Vocational workshop area'),
('Hall B',             'Main Building',    'Assembly and presentation hall');

/*-- Suppliers --*/
INSERT INTO suppliers (supplier_name, contact_name, phone, email, address) VALUES
('Global Tech Solutions',  'David Chen',     '(416) 555-1001', 'sales@globaltech.ca',    '100 Bay Street, Toronto, ON'),
('Office Depot Canada',    'Sarah Miller',   '(905) 555-2002', 'orders@officedepot.ca',  '55 Commerce Valley Dr, Markham, ON'),
('EduSupplies Co.',        'James Wilson',   '(647) 555-3003', 'info@edusupplies.ca',    '200 University Ave, Toronto, ON'),
('Precision Labs Inc.',    'Dr. Patel',      '(416) 555-4004', 'orders@precisionlabs.ca','75 Research Lane, Mississauga, ON'),
('Active Academy Sports',  'Mike Thompson',  '(905) 555-5005', 'sales@activeacademy.ca', '300 Steeles Ave, Brampton, ON'),
('SafetyFirst Co.',        'Linda Garcia',   '(647) 555-6006', 'info@safetyfirst.ca',    '40 Industrial Pkwy, Aurora, ON'),
('BookSource Inc.',        'Emma Brown',     '(416) 555-7007', 'orders@booksource.ca',   '150 Bloor Street, Toronto, ON'),
('MusicWorld Canada',      'Tom Richards',   '(905) 555-8008', 'sales@musicworld.ca',    '80 Dundas Street, London, ON');

/*-- Items --*/
INSERT INTO items (item_name, description, quantity, low_stock_threshold, item_condition, category_id, location_id, supplier_id, added_by) VALUES
('Dell Latitude 5420 Laptop',       'Staff laptop, 14-inch, i5 processor',    12, 5,  'NEW',          1, 1,  1, 1),
('Ergonomic Office Chair',           'Adjustable height, lumbar support',      45, 10, 'GOOD',         4, 2,  2, 1),
('Whiteboard Markers (Pack 10)',     'Assorted colours, dry-erase',           4,  10, 'LOW STOCK',    4, 3,  3, 1),
('Microscope Model B-150',           'Binocular, 40x-1000x magnification',   15, 5,  'GOOD',         2, 4,  4, 1),
('Industrial Heavy Duty Staples',    'Box of 5000, 26/6 gauge',              0,  5,  'OUT OF STOCK', 4, 16, 3, 1),
('Interactive Smart Board',          'Touch-enabled, 75-inch display',        8,  3,  'FAIR',         1, 18, 1, 1),
('Basketballs (Official Size)',      'Size 7, indoor/outdoor',               20, 5,  'GOOD',         6, 7,  5, 1),
('Paper Reams A4 (Box)',             'Box of 5 reams, 80gsm white',          102,20, 'NEW',          4, 2,  2, 1),
('Projector Epson EB-X41',           '3600 lumens, XGA resolution',          6,  3,  'GOOD',         1, 18, 1, 1),
('Student Chairs (Standard)',        'Stackable, polypropylene seat',        120,20, 'NEW',          4, 14, 2, 1),
('Scientific Calculators (Casio)',   'fx-991EX, solar powered',              50, 10, 'NEW',          2, 13, 3, 1),
('Lab Coats (Medium)',               'White, cotton/polyester blend',         25, 10, 'GOOD',         2, 4,  4, 1),
('Basketball Hoops',                 'Wall-mounted, regulation height',       2,  1,  'FAIR',         6, 7,  5, 1),
('Colour Printer Paper',             'A4, assorted colours, 100 sheets',     0,  5,  'OUT OF STOCK', 4, 2,  2, 1),
('Laptop Chargers (65W)',            'USB-C, universal compatible',           14, 5,  'GOOD',         1, 8,  1, 1),
('Teacher''s Whiteboard',            'Wall-mounted, 120x90cm, magnetic',     18, 5,  'NEW',          4, 14, 2, 1),
('Biology Specimens Set',            'Preserved specimens, 12-piece set',    8,  3,  'FAIR',         2, 6,  4, 1),
('Printer Ink Cartridges',           'HP 61XL, black and colour combo',      3,  5,  'LOW STOCK',    4, 2,  3, 1),
('HP LaserJet Printer',              'Mono, 30ppm, network-ready',           5,  2,  'GOOD',         1, 2,  1, 1),
('Volleyball Net',                   'Competition standard, steel cable',     1,  1,  'FAIR',         6, 7,  5, 1),
('Chemistry Beakers (Set of 12)',    'Borosilicate glass, assorted sizes',   30, 10, 'GOOD',         2, 4,  4, 1),
('Staple Removers',                  'Ergonomic grip, steel jaws',           12, 5,  'NEW',          4, 2,  2, 1),
('Digital Scale (500g)',             'Precision 0.01g, LCD display',          7,  3,  'GOOD',         2, 5,  4, 1),
('Soccer Balls',                     'Size 5, FIFA approved',                15, 5,  'GOOD',         6, 7,  5, 1),
('HDMI Cables (2m)',                 'High-speed, 4K compatible',            22, 5,  'NEW',          1, 8,  1, 1),
('Fire Extinguisher',                'ABC dry powder, 5kg',                  10, 3,  'GOOD',         7, 14, 6, 1),
('First Aid Kit (Standard)',         'Workplace kit, 50-person',             4,  2,  'GOOD',         7, 2,  6, 1),
('Ruler Set (30cm)',                 'Clear plastic, metric markings',        80, 20, 'NEW',          4, 3,  3, 1),
('Maths Compass Set',                'Metal, with pencil attachment',         35, 10, 'NEW',          2, 13, 3, 1),
('Periodic Table Poster',            'Laminated, A1 size, colour-coded',     8,  3,  'GOOD',         2, 4,  4, 1),
('Art Supplies Kit',                 'Acrylic paints, brushes, palette',     6,  3,  'FAIR',         5, 11, 3, 1),
('Piano (Digital)',                   '88-key weighted, with stand',          2,  1,  'GOOD',         5, 12, 8, 1),
('Guitar (Acoustic)',                'Full-size, spruce top, nylon string',  5,  2,  'FAIR',         5, 12, 8, 1),
('Network Switch (24-port)',         'Gigabit, managed, rack-mountable',     3,  2,  'GOOD',         1, 9,  1, 1),
('Storage Cabinet (Metal)',          '4-shelf, lockable, grey',              10, 3,  'NEW',          4, 15, 2, 1),
('Library Books (Assorted Set)',     'Fiction and non-fiction, 50 titles',   200,50, 'GOOD',         5, 10, 7, 1),
('World Atlas',                      'Hardcover, 2024 edition',              12, 5,  'NEW',          5, 10, 3, 1),
('Globe Models (30cm)',              'Political/physical, raised relief',    6,  3,  'GOOD',         5, 10, 3, 1),
('Volleyballs',                      'Indoor, synthetic leather',            8,  3,  'GOOD',         6, 7,  5, 1),
('Safety Goggles',                   'Anti-fog, adjustable strap',           40, 10, 'GOOD',         2, 4,  4, 1),
('Bunsen Burners',                   'Natural gas, with safety valve',       12, 5,  'FAIR',         2, 5,  4, 1),
('Computer Mouse (Wireless)',        'USB receiver, optical, ergonomic',     18, 5,  'NEW',          1, 8,  1, 1),
('Filing Cabinet (4-drawer)',        'Steel, legal size, lockable',          5,  2,  'GOOD',         4, 2,  2, 1),
('Projector Screen (100")',          'Motorized, wall-mounted, matte white', 7,  3,  'GOOD',         1, 14, 1, 1),
('Badminton Set',                    'Complete set, 4 rackets, net, shuttles',4, 2,  'GOOD',         6, 7,  5, 1),
('Drawing Paper A3 (Ream)',          '120gsm, acid-free, 500 sheets',        150,30, 'NEW',          5, 11, 3, 1),
('Permanent Markers',                'Black, fine tip, box of 12',           0,  5,  'OUT OF STOCK', 4, 2,  2, 1);
