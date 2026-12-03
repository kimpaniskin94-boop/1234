-- ============================================================================
-- PhotoVideoRentalDB — создание базы данных и заполнение данными
-- Для SQL Server 2019 (15.x) / SQLEXPRESS. Запуск целиком: меню F5.
-- ============================================================================

USE master;
GO

-- Если БД уже существует — удаляем для чистого старта.
-- Сначала переводим базу в OFFLINE: это разрывет все подключения и блокирует
-- новые, поэтому DROP проходит даже при открытых вкладках таблиц в SSMS.
-- Если всё же выпадет ошибка 3702 — закрой ВСЕ вкладки с таблицами (dbo.Clients,
-- dbo.Rentals и т.п.) и лишние окна запросов, после чего повтори запуск.
IF DB_ID('PhotoVideoRentalDB') IS NOT NULL
BEGIN
    ALTER DATABASE PhotoVideoRentalDB SET OFFLINE WITH ROLLBACK IMMEDIATE;
END
GO

IF DB_ID('PhotoVideoRentalDB') IS NOT NULL
BEGIN
    DROP DATABASE PhotoVideoRentalDB;
END
GO

-- Если здесь выпадет Msg 5170 «файл уже существует»: на диске остались
-- осиротевшие файлы .mdf/.ldf от прошлого неудачного создания или удаления.
-- См. README, раздел «Если что-то пошло не так» — удали файлы и повтори.

CREATE DATABASE PhotoVideoRentalDB;
GO

-- ----------------------------------------------------------------------------
-- Переключаемся на базу. Если её не создалось, следующий запрос выдаст 911 —
-- это не страшно: следующий же блок это увидит и остановит скрипт (RETURN),
-- чтобы таблицы НЕ создались в master.
-- ----------------------------------------------------------------------------
USE PhotoVideoRentalDB;
GO

IF DB_ID('PhotoVideoRentalDB') IS NULL
BEGIN
    RAISERROR(N'STOP: база данных "PhotoVideoRentalDB" не создана. Исправь ошибки выше и перезапусти скрипт.', 16, 1);
    RETURN;
END

-- ----------------------------------------------------------------------------
-- Таблица категорий оборудования
-- ----------------------------------------------------------------------------
CREATE TABLE dbo.EquipmentCategories
(
    CategoryID   INT IDENTITY(1,1) NOT NULL,
    CategoryName NVARCHAR(100) NOT NULL,
    Description  NVARCHAR(500) NULL,
    CONSTRAINT PK_EquipmentCategories PRIMARY KEY (CategoryID)
);

-- ----------------------------------------------------------------------------
-- Таблица клиентов
-- ----------------------------------------------------------------------------
CREATE TABLE dbo.Clients
(
    ClientID     INT IDENTITY(1,1) NOT NULL,
    FirstName    NVARCHAR(50)  NOT NULL,
    LastName     NVARCHAR(50)  NOT NULL,
    Phone        NVARCHAR(20)  NULL,
    Email        NVARCHAR(100) NULL,
    PassportData NVARCHAR(50)  NULL,
    CONSTRAINT PK_Clients PRIMARY KEY (ClientID)
);

-- ----------------------------------------------------------------------------
-- Таблица оборудования
-- ----------------------------------------------------------------------------
CREATE TABLE dbo.Equipment
(
    EquipmentID       INT IDENTITY(1,1) NOT NULL,
    CategoryID        INT NOT NULL,
    Name              NVARCHAR(100) NOT NULL,
    SerialNumber      NVARCHAR(50)  NOT NULL,
    RentalPricePerDay DECIMAL(10,2) NOT NULL,
    Status            NVARCHAR(20)  NOT NULL DEFAULT N'Available',
    CONSTRAINT PK_Equipment PRIMARY KEY (EquipmentID),
    CONSTRAINT FK_Equipment_Categories FOREIGN KEY (CategoryID)
        REFERENCES dbo.EquipmentCategories (CategoryID)
);

-- ----------------------------------------------------------------------------
-- Таблица аренд
-- ----------------------------------------------------------------------------
CREATE TABLE dbo.Rentals
(
    RentalID          INT IDENTITY(1,1) NOT NULL,
    ClientID          INT NOT NULL,
    RentalDate        DATE NOT NULL,
    PlannedReturnDate DATE NOT NULL,
    ActualReturnDate  DATE NULL,
    TotalCost         DECIMAL(10,2) NOT NULL,
    Status            NVARCHAR(20) NOT NULL DEFAULT N'Active',
    CONSTRAINT PK_Rentals PRIMARY KEY (RentalID),
    CONSTRAINT FK_Rentals_Clients FOREIGN KEY (ClientID)
        REFERENCES dbo.Clients (ClientID)
);

-- ----------------------------------------------------------------------------
-- Таблица позиций аренды (оборудование в конкретной аренде)
-- ----------------------------------------------------------------------------
CREATE TABLE dbo.RentalItems
(
    RentalItemID  INT IDENTITY(1,1) NOT NULL,
    RentalID      INT NOT NULL,
    EquipmentID   INT NOT NULL,
    PriceAtRental DECIMAL(10,2) NOT NULL,
    CONSTRAINT PK_RentalItems PRIMARY KEY (RentalItemID),
    CONSTRAINT FK_RentalItems_Rentals FOREIGN KEY (RentalID)
        REFERENCES dbo.Rentals (RentalID),
    CONSTRAINT FK_RentalItems_Equipment FOREIGN KEY (EquipmentID)
        REFERENCES dbo.Equipment (EquipmentID)
);

-- ----------------------------------------------------------------------------
-- Таблица платежей
-- ----------------------------------------------------------------------------
CREATE TABLE dbo.Payments
(
    PaymentID     INT IDENTITY(1,1) NOT NULL,
    RentalID      INT NOT NULL,
    PaymentDate   DATE NOT NULL,
    Amount        DECIMAL(10,2) NOT NULL,
    PaymentMethod NVARCHAR(20) NOT NULL,
    CONSTRAINT PK_Payments PRIMARY KEY (PaymentID),
    CONSTRAINT FK_Payments_Rentals FOREIGN KEY (RentalID)
        REFERENCES dbo.Rentals (RentalID)
);

-- ----------------------------------------------------------------------------
-- Таблица обслуживания оборудования
-- ----------------------------------------------------------------------------
CREATE TABLE dbo.Maintenance
(
    MaintenanceID   INT IDENTITY(1,1) NOT NULL,
    EquipmentID     INT NOT NULL,
    MaintenanceDate DATE NOT NULL,
    Description     NVARCHAR(500) NULL,
    Cost            DECIMAL(10,2) NOT NULL DEFAULT 0,
    Status          NVARCHAR(20) NOT NULL DEFAULT N'In Progress',
    CONSTRAINT PK_Maintenance PRIMARY KEY (MaintenanceID),
    CONSTRAINT FK_Maintenance_Equipment FOREIGN KEY (EquipmentID)
        REFERENCES dbo.Equipment (EquipmentID)
);

-- ============================================================================
-- ДАННЫЕ (как на фотографиях)
-- ============================================================================

INSERT INTO dbo.EquipmentCategories (CategoryName, Description) VALUES
(N'Cameras',   N'Professional photo and video equipment'),
(N'Lenses',    N'Interchangeable lenses for cameras'),
(N'Lighting',  N'Studio and on-location lighting'),
(N'Tripods',   N'Tripods, monopods and support equipment'),
(N'Audio',     N'Lavalier mics, audio recorders and accessories');

INSERT INTO dbo.Clients (FirstName, LastName, Phone, Email, PassportData) VALUES
(N'Ivan',   N'Ivanov',     N'+79001112233', N'ivan@mail.ru',   N'4500 123456'),
(N'Petr',   N'Petrov',     N'+79004445566', N'petr@mail.ru',   N'4501 654321'),
(N'Anna',   N'Sidorova',   N'+79007778899', N'anna@mail.ru',   N'4502 111222'),
(N'Elena',  N'Kuznetsova', N'+79001234567', N'elena@mail.ru',  N'4503 333444'),
(N'Dmitry', N'Smirnov',    N'+79009876543', N'dmitry@mail.ru', N'4504 555666');

INSERT INTO dbo.Equipment (CategoryID, Name, SerialNumber, RentalPricePerDay, Status) VALUES
(1, N'Sony A7 III',             N'SN-CAM-001',    1500.00, N'Available'),
(1, N'Canon EOS R5',            N'SN-CAM-002',    2500.00, N'Rented'),
(2, N'Canon RF 24-70mm f/2.8L', N'SN-LENS-001',    800.00, N'Available'),
(3, N'Godox SL-60W',            N'SN-LIGHT-001',   500.00, N'Maintenance'),
(4, N'Manfrotto MTOPTEX3',      N'SN-TRIPOD-001',  300.00, N'Available');

INSERT INTO dbo.Rentals (ClientID, RentalDate, PlannedReturnDate, ActualReturnDate, TotalCost, Status) VALUES
(1, '2023-10-01', '2023-10-05', '2023-10-05', 6000.00, N'Completed'),
(2, '2023-10-10', '2023-10-12', NULL,         5000.00, N'Active'),
(3, '2023-10-15', '2023-10-20', NULL,         4000.00, N'Active'),
(4, '2023-09-20', '2023-09-25', '2023-09-26', 7500.00, N'Completed'),
(5, '2023-10-22', '2023-10-25', NULL,         3000.00, N'Active');

INSERT INTO dbo.RentalItems (RentalID, EquipmentID, PriceAtRental) VALUES
(1, 1, 1500.00),
(2, 2, 2500.00),
(3, 3,  800.00),
(4, 5,  300.00),
(5, 1, 1500.00);

INSERT INTO dbo.Payments (RentalID, PaymentDate, Amount, PaymentMethod) VALUES
(1, '2023-10-01', 6000.00, N'Card'),
(2, '2023-10-10', 2500.00, N'Cash'),
(3, '2023-10-15', 4000.00, N'Transfer'),
(4, '2023-09-20', 7500.00, N'Card'),
(5, '2023-10-22', 3000.00, N'Card');

INSERT INTO dbo.Maintenance (EquipmentID, MaintenanceDate, Description, Cost, Status) VALUES
(4, '2023-10-01', N'Lamp replacement',    2000.00, N'In Progress'),
(1, '2023-09-15', N'Sensor cleaning',     1500.00, N'Completed'),
(2, '2023-10-05', N'Firmware update',        0.00, N'Completed'),
(3, '2023-10-12', N'Calibration',         3000.00, N'Completed'),
(5, '2023-08-20', N'Routine maintenance', 1000.00, N'Completed');

-- ----------------------------------------------------------------------------
-- Контрольный запрос: количество строк в каждой таблице
-- ----------------------------------------------------------------------------
SELECT N'EquipmentCategories' AS TableName, COUNT(*) AS RowsCount FROM dbo.EquipmentCategories
UNION ALL SELECT N'Clients',    COUNT(*) FROM dbo.Clients
UNION ALL SELECT N'Equipment',  COUNT(*) FROM dbo.Equipment
UNION ALL SELECT N'Rentals',    COUNT(*) FROM dbo.Rentals
UNION ALL SELECT N'RentalItems',COUNT(*) FROM dbo.RentalItems
UNION ALL SELECT N'Payments',   COUNT(*) FROM dbo.Payments
UNION ALL SELECT N'Maintenance',COUNT(*) FROM dbo.Maintenance;
