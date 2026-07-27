CREATE TABLE IF NOT EXISTS admin_permission (
    id INT NOT NULL AUTO_INCREMENT,
    can_verify_documents BOOLEAN,
    can_reject_documents BOOLEAN,
    can_approve_drivers BOOLEAN,
    can_manage_admins BOOLEAN,
    can_manage_customers BOOLEAN,
    can_manage_master_data BOOLEAN,
    can_manage_drivers BOOLEAN,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS permission (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS admin (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255),
    email VARCHAR(255),
    password VARCHAR(255),
    permission_id INT,
    is_super_admin BOOLEAN,
    PRIMARY KEY (id),
    CONSTRAINT fk_admin_permission_id
        FOREIGN KEY (permission_id) REFERENCES admin_permission (id)
);

CREATE TABLE IF NOT EXISTS user (
    id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(255),
    permission_id INT,
    PRIMARY KEY (id),
    CONSTRAINT fk_user_permission_id
        FOREIGN KEY (permission_id) REFERENCES admin_permission (id)
);

CREATE TABLE IF NOT EXISTS customer (
    id INT NOT NULL AUTO_INCREMENT,
    user_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(255) NOT NULL,
    otp_verified BOOLEAN DEFAULT FALSE,
    otp_code VARCHAR(255),
    otp_expires_at DATETIME,
    created_at DATETIME,
    deleted_at DATETIME,
    PRIMARY KEY (id),
    UNIQUE (email),
    UNIQUE (phone_number)
);

CREATE TABLE IF NOT EXISTS child (
    id INT NOT NULL AUTO_INCREMENT,
    customer_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    phone_number VARCHAR(255),
    created_at DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT fk_child_customer_id
        FOREIGN KEY (customer_id) REFERENCES customer (id)
);

CREATE TABLE IF NOT EXISTS location_category (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    search_term VARCHAR(255) NOT NULL,
    place_type VARCHAR(100),
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_location_category_name (name)
);

CREATE TABLE IF NOT EXISTS managed_location (
    id INT NOT NULL AUTO_INCREMENT,
    created_by_admin_id INT,
    created_by_customer_id INT,
    customer_id INT,
    category_id INT,
    name VARCHAR(255) NOT NULL,
    lat DOUBLE NOT NULL,
    lng DOUBLE NOT NULL,
    area VARCHAR(255),
    google_place_id VARCHAR(255),
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_managed_location_google_place_id (google_place_id),
    FOREIGN KEY (created_by_admin_id) REFERENCES admin (id),
    FOREIGN KEY (created_by_customer_id) REFERENCES customer (id),
    FOREIGN KEY (customer_id) REFERENCES customer (id),
    FOREIGN KEY (category_id) REFERENCES location_category (id)
);

CREATE TABLE IF NOT EXISTS scheduled_child_trip (
    id INT NOT NULL AUTO_INCREMENT,
    customer_id INT NOT NULL,
    created_by_admin_id INT,
    pickup_location_id INT,
    pickup_lat DOUBLE NOT NULL,
    pickup_lng DOUBLE NOT NULL,
    pickup_label VARCHAR(255),
    destination_location_id INT,
    destination_lat DOUBLE NOT NULL,
    destination_lng DOUBLE NOT NULL,
    destination_label VARCHAR(255),
    trip_direction VARCHAR(20) NOT NULL,
    outbound_time TIME NOT NULL,
    return_time TIME,
    recurrence_type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    days_of_week VARCHAR(80),
    status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    canceled_at DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT fk_scheduled_child_trip_customer_id
        FOREIGN KEY (customer_id) REFERENCES customer (id),
    CONSTRAINT fk_scheduled_child_trip_admin_id
        FOREIGN KEY (created_by_admin_id) REFERENCES admin (id),
    CONSTRAINT fk_scheduled_child_trip_pickup_location
        FOREIGN KEY (pickup_location_id) REFERENCES managed_location (id),
    CONSTRAINT fk_scheduled_child_trip_destination_location
        FOREIGN KEY (destination_location_id) REFERENCES managed_location (id)
);

CREATE TABLE IF NOT EXISTS scheduled_child_trip_child (
    id INT NOT NULL AUTO_INCREMENT,
    scheduled_trip_id INT NOT NULL,
    child_id INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_sctc_scheduled_trip_id
        FOREIGN KEY (scheduled_trip_id) REFERENCES scheduled_child_trip (id),
    CONSTRAINT fk_sctc_child_id
        FOREIGN KEY (child_id) REFERENCES child (id)
);

CREATE TABLE IF NOT EXISTS document (
    id INT NOT NULL AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    path VARCHAR(255) NOT NULL,
    uploaded_at DATETIME,
    auth_status VARCHAR(30) DEFAULT 'PENDING',
    document_type VARCHAR(30),
    owner_type VARCHAR(30),
    updated_at DATETIME,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS driver (
    id INT NOT NULL AUTO_INCREMENT,
    driver_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(255) NOT NULL,
    auth_status VARCHAR(30) DEFAULT 'PENDING',
    otp_verification BOOLEAN,
    otp_code VARCHAR(255),
    otp_expires_at DATETIME,
    created_at DATETIME,
    deleted_at DATETIME,
    driver_type VARCHAR(30),
    parent_driver_id INT,
    must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    UNIQUE (email),
    UNIQUE (phone_number),
    FOREIGN KEY (parent_driver_id) REFERENCES driver (id)
);

CREATE TABLE IF NOT EXISTS car (
    id INT NOT NULL AUTO_INCREMENT,
    doc_id INT,
    brand VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    color VARCHAR(255) NOT NULL,
    plate_number VARCHAR(255) NOT NULL,
    created_at DATETIME,
    verification_status VARCHAR(30),
    PRIMARY KEY (id),
    UNIQUE (plate_number)
);

CREATE TABLE IF NOT EXISTS car_doc (
    id INT NOT NULL AUTO_INCREMENT,
    document_id INT,
    car_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    path VARCHAR(255) NOT NULL,
    uploaded_at DATETIME,
    auth_status VARCHAR(30) DEFAULT 'PENDING',
    rejection_reason VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS driver_doc (
    id INT NOT NULL AUTO_INCREMENT,
    driver_id INT NOT NULL,
    document_id INT,
    file_name VARCHAR(255) NOT NULL,
    uploaded_at DATETIME,
    path VARCHAR(255),
    auth_status VARCHAR(30) DEFAULT 'PENDING',
    rejection_reason VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS trip (
    id INT NOT NULL AUTO_INCREMENT,
    driver_id INT,
    customer_id INT,
    start_location VARCHAR(255),
    end_location VARCHAR(255),
    distance DOUBLE,
    price DOUBLE,
    start_time DATETIME,
    end_time DATETIME,
    updated_at DATETIME,
    deleted_at DATETIME,
    trip_status VARCHAR(30),
    trip_type VARCHAR(30),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS audit_log (
    id INT NOT NULL AUTO_INCREMENT,
    entity_type VARCHAR(30) NOT NULL,
    entity_id INT NOT NULL,
    action VARCHAR(20) NOT NULL,
    actor_type VARCHAR(20) NOT NULL,
    actor_id INT,
    actor_label VARCHAR(255),
    customer_id INT,
    changes TEXT,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_audit_customer (customer_id),
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_created_at (created_at)
);

CREATE TABLE IF NOT EXISTS api_log (
    id INT NOT NULL AUTO_INCREMENT,
    http_method VARCHAR(10),
    endpoint VARCHAR(255),
    request_body TEXT,
    response_body TEXT,
    status_code INT,
    performed_by VARCHAR(255),
    ip_address VARCHAR(45),
    created_at DATETIME,
    PRIMARY KEY (id)
);
