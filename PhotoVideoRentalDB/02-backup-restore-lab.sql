-- ============================================================================
-- Лабораторная работа: полный бэкап → изменения после бэкапа → удаление
-- таблицы → восстановление из бэкапа → проверка результатов.
--
-- ВАЖНО: запускай скрипт ЧАСТЯМИ (выдели блок мышью и нажми F5),
-- между шагами делай настоящие скриншоты (Win+Shift+S).
-- Перед запуском создай папку C:\Backups (или измени путь в BACKUP/RESTORE).
-- ============================================================================

USE master;
GO

-- ----------------------------------------------------------------------------
-- ШАГ 1. Полный бэкап базы
-- ----------------------------------------------------------------------------
EXEC master.dbo.xp_create_subdir 'C:\SQLBackups';
GO

BACKUP DATABASE PhotoVideoRentalDB
TO DISK = 'C:\SQLBackups\PhotoVideoRentalDB_FULL.bak'
WITH INIT, NAME = 'PhotoVideoRentalDB Full Backup';
GO
-- >>> Скриншот №1: сообщение "BACKUP DATABASE successfully processed ..."

-- ----------------------------------------------------------------------------
-- ШАГ 2. Изменения, добавленные ПОСЛЕ создания бэкапа
-- (новый клиент, новая аренда, новый платёж — всё с ID = 6)
-- ----------------------------------------------------------------------------
USE PhotoVideoRentalDB;
GO

DECLARE @ClientID INT, @RentalID INT;

INSERT INTO dbo.Clients (FirstName, LastName, Phone, Email, PassportData)
VALUES (N'New', N'Client', N'+79990000000', N'new@mail.ru', N'9999 000000');
SET @ClientID = SCOPE_IDENTITY();

INSERT INTO dbo.Rentals (ClientID, RentalDate, PlannedReturnDate, TotalCost, Status)
VALUES (@ClientID, '2024-05-20', '2024-05-25', 1000.00, N'Active');
SET @RentalID = SCOPE_IDENTITY();

INSERT INTO dbo.Payments (RentalID, PaymentDate, Amount, PaymentMethod)
VALUES (@RentalID, '2024-05-20', 1000.00, N'Card');
GO

-- >>> Скриншот №2: таблицы с новыми записями (по 6 строк в каждой)
SELECT * FROM dbo.Clients;   -- уже 6 клиентов
SELECT * FROM dbo.Rentals;   -- уже 6 аренд
SELECT * FROM dbo.Payments;  -- уже 6 платежей

-- ----------------------------------------------------------------------------
-- ШАГ 3. Удаляем таблицу Payments (имитация ошибки/изменения схемы)
-- ----------------------------------------------------------------------------
USE PhotoVideoRentalDB;
GO

DROP TABLE dbo.Payments;
GO
-- >>> Скриншот №3: в Обозревателе объектов таблицы dbo.Payments больше нет,
--     а запрос SELECT * FROM dbo.Payments выдаёт ошибку "Invalid object name"

-- ----------------------------------------------------------------------------
-- ШАГ 4. Восстановление базы из файла полного бэкапа
-- ----------------------------------------------------------------------------
USE master;
GO

ALTER DATABASE PhotoVideoRentalDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
GO

RESTORE DATABASE PhotoVideoRentalDB
FROM DISK = N'C:\Backups\PhotoVideoRentalDB_Full.bak'
WITH REPLACE, STATS = 10;
GO

ALTER DATABASE PhotoVideoRentalDB SET MULTI_USER;
GO
-- >>> Скриншот №4: сообщение "RESTORE DATABASE successfully processed ..."

-- ----------------------------------------------------------------------------
-- ШАГ 5. Проверка результатов восстановления
-- ----------------------------------------------------------------------------
USE PhotoVideoRentalDB;
GO

-- Клиент с ID = 6 исчез — его не было в бэкапе
SELECT * FROM dbo.Clients;   -- снова 5 клиентов

-- Аренда с ID = 6 исчезла
SELECT * FROM dbo.Rentals;   -- снова 5 аренд

-- Таблица Payments ВОССТАНОВИЛАСЬ (её структура была в бэкапе),
-- но платёж с ID = 6 пропал — он был добавлен после бэкапа
SELECT * FROM dbo.Payments;  -- снова 5 платежей

-- Остальные данные вернулись в состоянии на момент бэкапа
SELECT * FROM dbo.Equipment;
SELECT * FROM dbo.RentalItems;
SELECT * FROM dbo.Maintenance;
GO
