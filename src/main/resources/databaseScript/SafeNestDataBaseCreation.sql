create database SafeNestDatabase;
use SafeNestDatabase;

-- Drop existing tables if they exist (in reverse order of dependencies)
IF OBJECT_ID('AuditLog', 'U') IS NOT NULL DROP TABLE AuditLog;
IF OBJECT_ID('Sessions', 'U') IS NOT NULL DROP TABLE Sessions;
IF OBJECT_ID('Schedules', 'U') IS NOT NULL DROP TABLE Schedules;
IF OBJECT_ID('Notifications', 'U') IS NOT NULL DROP TABLE Notifications;
IF OBJECT_ID('RuleChannels', 'U') IS NOT NULL DROP TABLE RuleChannels;
IF OBJECT_ID('NotificationChannels', 'U') IS NOT NULL DROP TABLE NotificationChannels;
IF OBJECT_ID('AlertRules', 'U') IS NOT NULL DROP TABLE AlertRules;
IF OBJECT_ID('Alerts', 'U') IS NOT NULL DROP TABLE Alerts;
IF OBJECT_ID('Events', 'U') IS NOT NULL DROP TABLE Events;
IF OBJECT_ID('TestLogs', 'U') IS NOT NULL DROP TABLE TestLogs;
IF OBJECT_ID('Cameras', 'U') IS NOT NULL DROP TABLE Cameras;
IF OBJECT_ID('Sensors', 'U') IS NOT NULL DROP TABLE Sensors;
IF OBJECT_ID('Devices', 'U') IS NOT NULL DROP TABLE Devices;
IF OBJECT_ID('Zones', 'U') IS NOT NULL DROP TABLE Zones;
IF OBJECT_ID('Homes', 'U') IS NOT NULL DROP TABLE Homes;
IF OBJECT_ID('Users', 'U') IS NOT NULL DROP TABLE Users;
GO

-- Users Table
CREATE TABLE Users (
    user_id INT PRIMARY KEY IDENTITY(1,1),
    name NVARCHAR(100) NOT NULL,
    email NVARCHAR(100) UNIQUE NOT NULL,
    login_id NVARCHAR(50) UNIQUE NOT NULL,
    password_hash NVARCHAR(255) NOT NULL,
    pin NVARCHAR(100) NOT NULL,
    role NVARCHAR(20) CHECK (role IN ('ADMIN', 'USER', 'GUEST')),
    status NVARCHAR(20) CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED')),
    phone NVARCHAR(20),
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE()
);

-- Homes Table
CREATE TABLE Homes (
    home_id INT PRIMARY KEY IDENTITY(1,1),
    user_id INT FOREIGN KEY REFERENCES Users(user_id) ON DELETE CASCADE,
    address NVARCHAR(255) NOT NULL,
    system_mode NVARCHAR(20) CHECK (system_mode IN ('ARMED', 'DISARMED', 'AWAY', 'HOME')),
    created_at DATETIME DEFAULT GETDATE()
);

-- Zones Table
CREATE TABLE Zones (
    zone_id INT PRIMARY KEY IDENTITY(1,1),
    home_id INT FOREIGN KEY REFERENCES Homes(home_id) ON DELETE CASCADE,
    name NVARCHAR(50) NOT NULL,
    description NVARCHAR(255)
);

-- Devices Table (FIXED - NO ACTION on zone_id to avoid cascade conflict)
CREATE TABLE Devices (
    device_id INT PRIMARY KEY IDENTITY(1,1),
    home_id INT FOREIGN KEY REFERENCES Homes(home_id) ON DELETE CASCADE,
    zone_id INT FOREIGN KEY REFERENCES Zones(zone_id) ON DELETE NO ACTION,
    device_type NVARCHAR(20) CHECK (device_type IN ('CAMERA', 'SENSOR', 'ALARM')),
    name NVARCHAR(100) NOT NULL,
    model NVARCHAR(100),
    status NVARCHAR(20) CHECK (status IN ('ONLINE', 'OFFLINE', 'MALFUNCTION')),
    location NVARCHAR(100),
    enrolled_at DATETIME DEFAULT GETDATE(),
    last_seen DATETIME
);

-- Sensors Table
CREATE TABLE Sensors (
    sensor_id INT PRIMARY KEY IDENTITY(1,1),
    device_id INT FOREIGN KEY REFERENCES Devices(device_id) ON DELETE CASCADE,
    sensor_type NVARCHAR(50),
    sensitivity INT CHECK (sensitivity BETWEEN 0 AND 100),
    threshold FLOAT
);

-- Cameras Table
CREATE TABLE Cameras (
    camera_id INT PRIMARY KEY IDENTITY(1,1),
    device_id INT FOREIGN KEY REFERENCES Devices(device_id) ON DELETE CASCADE,
    resolution NVARCHAR(20),
    recording_mode NVARCHAR(20)
);

-- Events Table (FIXED - NO ACTION to avoid cascade conflict)
-- Updated: Added user_id field for tracking which user performed the action
CREATE TABLE Events (
    event_id INT PRIMARY KEY IDENTITY(1,1),
    device_id INT FOREIGN KEY REFERENCES Devices(device_id) ON DELETE NO ACTION,
    user_id INT NULL, -- Tracks which user performed the action (NULL for system events)
    event_type NVARCHAR(50) CHECK (event_type IN (
        'MOTION', 'DOOR_OPEN', 'WINDOW_BREACH', 
        'SYSTEM_ARM', 'SYSTEM_DISARM', 'CONFIG_CHANGE',
        'USER_LOGIN', 'USER_LOGOUT', 
        'DEVICE_ADDED', 'DEVICE_REMOVED', 'DEVICE_TEST',
        'ALERT_CREATED', 'ALERT_RESOLVED',
        'EXPORT_REPORT', 'PROFILE_UPDATED'
    )),
    severity NVARCHAR(20) CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    result NVARCHAR(MAX),
    timestamp DATETIME DEFAULT GETDATE()
);

-- TestLogs Table (for device testing/calibration)
CREATE TABLE TestLogs (
    test_id INT PRIMARY KEY IDENTITY(1,1),
    device_id INT FOREIGN KEY REFERENCES Devices(device_id) ON DELETE CASCADE,
    test_type NVARCHAR(50) NOT NULL,
    test_result NVARCHAR(20) CHECK (test_result IN ('PASS', 'FAIL', 'PENDING')) NOT NULL,
    details NVARCHAR(MAX),
    tested_by INT FOREIGN KEY REFERENCES Users(user_id) ON DELETE NO ACTION,
    tested_at DATETIME DEFAULT GETDATE()
);

-- Alerts Table
CREATE TABLE Alerts (
    alert_id INT PRIMARY KEY IDENTITY(1,1),
    event_id INT FOREIGN KEY REFERENCES Events(event_id) ON DELETE CASCADE,
    alert_type NVARCHAR(50),
    status NVARCHAR(20) CHECK (status IN ('PENDING', 'ACKNOWLEDGED', 'ESCALATED', 'RESOLVED')),
    escalated BIT DEFAULT 0,
    timestamp DATETIME DEFAULT GETDATE(),
    response_time DATETIME
);

-- AlertRules Table
CREATE TABLE AlertRules (
    rule_id INT PRIMARY KEY IDENTITY(1,1),
    home_id INT FOREIGN KEY REFERENCES Homes(home_id) ON DELETE CASCADE,
    condition NVARCHAR(255),
    priority INT,
    active_from TIME,
    active_to TIME,
    is_active BIT DEFAULT 1
);

-- NotificationChannels Table
CREATE TABLE NotificationChannels (
    channel_id INT PRIMARY KEY IDENTITY(1,1),
    user_id INT FOREIGN KEY REFERENCES Users(user_id) ON DELETE CASCADE,
    channel_type NVARCHAR(20) CHECK (channel_type IN ('SMS', 'EMAIL', 'PUSH')),
    recipient NVARCHAR(100),
    is_enabled BIT DEFAULT 1
);

-- RuleChannels (Many-to-Many)
CREATE TABLE RuleChannels (
    rule_id INT FOREIGN KEY REFERENCES AlertRules(rule_id) ON DELETE CASCADE,
    channel_id INT FOREIGN KEY REFERENCES NotificationChannels(channel_id) ON DELETE NO ACTION,
    PRIMARY KEY (rule_id, channel_id)
);

-- Notifications Table
CREATE TABLE Notifications (
    notification_id INT PRIMARY KEY IDENTITY(1,1),
    alert_id INT FOREIGN KEY REFERENCES Alerts(alert_id) ON DELETE CASCADE,
    channel_id INT FOREIGN KEY REFERENCES NotificationChannels(channel_id) ON DELETE NO ACTION,
    message NVARCHAR(MAX),
    sent_at DATETIME DEFAULT GETDATE(),
    delivery_status NVARCHAR(20) CHECK (delivery_status IN ('SENT', 'FAILED', 'PENDING'))
);

-- Schedules Table
CREATE TABLE Schedules (
    schedule_id INT PRIMARY KEY IDENTITY(1,1),
    home_id INT FOREIGN KEY REFERENCES Homes(home_id) ON DELETE CASCADE,
    action NVARCHAR(20) CHECK (action IN ('ARM', 'DISARM')),
    scheduled_time TIME NOT NULL,
    recurrence NVARCHAR(50),
    is_active BIT DEFAULT 1
);

-- Sessions Table
CREATE TABLE Sessions (
    session_id INT PRIMARY KEY IDENTITY(1,1),
    user_id INT FOREIGN KEY REFERENCES Users(user_id) ON DELETE CASCADE,
    login_time DATETIME DEFAULT GETDATE(),
    logout_time DATETIME,
    ip_address NVARCHAR(45),
    is_active BIT DEFAULT 1
);

-- AuditLog Table
CREATE TABLE AuditLog (
    log_id INT PRIMARY KEY IDENTITY(1,1),
    user_id INT FOREIGN KEY REFERENCES Users(user_id) ON DELETE NO ACTION,
    action NVARCHAR(100),
    details NVARCHAR(MAX),
    timestamp DATETIME DEFAULT GETDATE()
);

GO

-- Insert test data
INSERT INTO Users (name, email, login_id, password_hash, pin, role, status, phone)
VALUES ('Admin User', 'admin@safenest.com', 'admin', 'hashed_password_here', '1234', 'ADMIN', 'ACTIVE', '03001234567');

INSERT INTO Users (name, email, login_id, password_hash, pin, role, status, phone)
VALUES ('John Doe', 'john@example.com', 'john123', 'hashed_password_here', '5678', 'USER', 'ACTIVE', '03009876543');

PRINT 'Database schema created successfully!';

INSERT INTO Users (name, email, login_id, password_hash, pin, role, status, phone, created_at, updated_at)
VALUES (
    'Sameer Amjad',
    'sameeramjad202@gmail.com',
    'sameeramjad202@gmail.com',
    '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', -- This is hashed 'password123'
    '1234',
    'ADMIN',
    'ACTIVE',
    '+92-300-1234567',
    GETDATE(),
    GETDATE()
);

-- Create a home for this user
DECLARE @userId INT = SCOPE_IDENTITY();

INSERT INTO Homes (user_id, address, system_mode, created_at)
VALUES (
    @userId,
    '123 Main Street, Lahore',
    'DISARMED',
    GETDATE()
);


USE master;
GO

-- Drop login if it exists (cleanup)
IF EXISTS (SELECT * FROM sys.server_principals WHERE name = 'SafeNestUser')
    DROP LOGIN SafeNestUser;
GO

-- Create SQL Server Login
CREATE LOGIN SafeNestUser 
WITH PASSWORD = 'StrongPassword123!',
     DEFAULT_DATABASE = SafeNestDatabase,
     CHECK_EXPIRATION = OFF,
     CHECK_POLICY = OFF;
GO

PRINT 'Login created successfully!';

-- Switch to your database
USE SafeNestDatabase;
GO

-- Create database user from login
IF EXISTS (SELECT * FROM sys.database_principals WHERE name = 'SafeNestUser')
    DROP USER SafeNestUser;
GO

CREATE USER SafeNestUser FOR LOGIN SafeNestUser;
GO

-- Grant full permissions to the user
ALTER ROLE db_owner ADD MEMBER SafeNestUser;
GO

PRINT '✅ User created and permissions granted!';

-- Verify the user was created
SELECT name, type_desc, default_schema_name 
FROM sys.database_principals 
WHERE name = 'SafeNestUser';
GO

---

USE master;
GO

-- Drop and recreate
IF EXISTS (SELECT * FROM sys.server_principals WHERE name = 'SafeNestUser')
    DROP LOGIN SafeNestUser;
GO

CREATE LOGIN SafeNestUser 
WITH PASSWORD = 'StrongPassword123!',
     DEFAULT_DATABASE = SafeNestDatabase,
     CHECK_EXPIRATION = OFF,
     CHECK_POLICY = OFF;
GO

USE SafeNestDatabase;
GO

IF EXISTS (SELECT * FROM sys.database_principals WHERE name = 'SafeNestUser')
    DROP USER SafeNestUser;
GO

CREATE USER SafeNestUser FOR LOGIN SafeNestUser;
GO

ALTER ROLE db_owner ADD MEMBER SafeNestUser;
GO

PRINT 'SafeNestUser login created with password: StrongPassword123!';

SELECT user_id, name, email, login_id, role, status 
FROM Users 
WHERE email = 'sameeramjad202@gmail.com';

UPDATE Users SET password_hash = '1/GMyDPUFR/DMUkmWiaKJQ==:EEhSaB7wPHt1zLk1EdjQQnd8zOP/izpAJT2+yaYqWeI=' WHERE email = 'sameeramjad202@gmail.com';

USE SafeNestDatabase;
GO

-- Get your home_id
DECLARE @homeId INT = (SELECT TOP 1 home_id FROM Homes WHERE user_id = (SELECT user_id FROM Users WHERE email = 'sameeramjad202@gmail.com'));

-- Add some test devices
INSERT INTO Devices (home_id, zone_id, device_type, name, model, status, location, enrolled_at, last_seen)
VALUES 
    (@homeId, NULL, 'CAMERA', 'Front Door Camera', 'Ring Pro', 'ONLINE', 'Front Door', GETDATE(), GETDATE()),
    (@homeId, NULL, 'SENSOR', 'Living Room Motion', 'PIR-100', 'ONLINE', 'Living Room', GETDATE(), GETDATE()),
    (@homeId, NULL, 'SENSOR', 'Back Door Sensor', 'MS-200', 'OFFLINE', 'Back Door', GETDATE(), GETDATE());

PRINT 'Test devices added!';

select * from Users;