-- Sequences
CREATE SEQUENCE users_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE contacts_seq START WITH 1 INCREMENT BY 1;

-- Users table
CREATE TABLE users (
    id         NUMBER        DEFAULT users_seq.NEXTVAL NOT NULL,
    email      VARCHAR2(255) NOT NULL,
    password   VARCHAR2(255) NOT NULL,
    first_name VARCHAR2(100) NOT NULL,
    last_name  VARCHAR2(100) NOT NULL,
    role       VARCHAR2(20)  DEFAULT 'USER' NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(255),
    updated_by VARCHAR2(255),
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('ADMIN', 'USER'))
);

-- Contacts table
CREATE TABLE contacts (
    id         NUMBER        DEFAULT contacts_seq.NEXTVAL NOT NULL,
    first_name VARCHAR2(100) NOT NULL,
    last_name  VARCHAR2(100) NOT NULL,
    email      VARCHAR2(255) NOT NULL,
    phone      VARCHAR2(20) ,
    notes      VARCHAR2(500),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(255),
    updated_by VARCHAR2(255),
    CONSTRAINT pk_contacts PRIMARY KEY (id)
);
