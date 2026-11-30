-- Layer 4: Database Layer (MySQL) - reference script (Hibernate also creates this with ddl-auto=update)
CREATE DATABASE IF NOT EXISTS hostel_db;
USE hostel_db;

CREATE TABLE IF NOT EXISTS HostelStudents (
    StudentID     INT            NOT NULL AUTO_INCREMENT,
    StudentName   VARCHAR(100)   NOT NULL,
    RoomNumber    VARCHAR(10)    NOT NULL,
    AdmissionDate DATE           NOT NULL,
    FeesPaid      DECIMAL(10,2)  NOT NULL,
    PendingFees   DECIMAL(10,2)  NOT NULL,
    PRIMARY KEY (StudentID)
);
