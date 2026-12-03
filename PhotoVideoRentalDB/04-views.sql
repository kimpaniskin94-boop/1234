-- ============================================================================
-- Задание 3: представления (VIEW)
-- Запускать после заданий 1 и 2. Блоки выполняй по одному через F5.
-- После каждой пометки ">>> Скриншот" снимай окно.
-- ============================================================================

USE PhotoVideoRentalDB;
GO

-- ----------------------------------------------------------------------------
-- БЛОК 0. Уборка за предыдущий запуск.
-- Именно из-за повторного запуска без этой уборки у учителя возникает
-- ошибка 2714 "уже существует объект с именем ...". Здесь её не будет.
-- ----------------------------------------------------------------------------
DROP VIEW IF EXISTS dbo.vw_ManagementDashboard;
DROP VIEW IF EXISTS dbo.vw_EquipmentInMaintenance;
DROP VIEW IF EXISTS dbo.vw_PaymentHistory;
DROP VIEW IF EXISTS dbo.vw_ClientPublicInfo;
DROP VIEW IF EXISTS dbo.vw_CurrentRentals;
GO

-- ----------------------------------------------------------------------------
-- БЛОК 1. Представление: активные аренды с именем клиента
-- ----------------------------------------------------------------------------
CREATE VIEW dbo.vw_CurrentRentals
AS
SELECT r.RentalID,
       c.FirstName + ' ' + c.LastName AS ClientName,
       r.RentalDate,
       r.PlannedReturnDate,
       r.Status
FROM dbo.Rentals r
JOIN dbo.Clients c ON r.ClientID = c.ClientID
WHERE r.Status = 'Active';
GO

-- ----------------------------------------------------------------------------
-- БЛОК 2. Представление: публичная информация о клиентах
-- (без паспортных данных — их наружу не отдаём)
-- ----------------------------------------------------------------------------
CREATE VIEW dbo.vw_ClientPublicInfo
AS
SELECT ClientID, FirstName, LastName, Phone, Email
FROM dbo.Clients;
GO

-- ----------------------------------------------------------------------------
-- БЛОК 3. Представление: история платежей с именем клиента
-- ----------------------------------------------------------------------------
CREATE VIEW dbo.vw_PaymentHistory
AS
SELECT p.PaymentID,
       c.FirstName + ' ' + c.LastName AS ClientName,
       p.RentalID,
       p.Amount,
       p.PaymentDate,
       p.PaymentMethod
FROM dbo.Payments p
JOIN dbo.Rentals r ON p.RentalID = r.RentalID
JOIN dbo.Clients c ON r.ClientID = c.ClientID;
GO

-- ----------------------------------------------------------------------------
-- БЛОК 4. Представление: оборудование на обслуживании
-- ----------------------------------------------------------------------------
CREATE VIEW dbo.vw_EquipmentInMaintenance
AS
SELECT e.EquipmentID,
       e.Name AS EquipmentName,
       e.SerialNumber,
       m.Description AS MaintenanceDesc,
       m.Cost,
       m.Status
FROM dbo.Equipment e
JOIN dbo.Maintenance m ON e.EquipmentID = m.EquipmentID
WHERE m.Status = 'In Progress' OR e.Status = 'Maintenance';
GO

-- ----------------------------------------------------------------------------
-- БЛОК 5. Представление: сводка для руководства
-- ----------------------------------------------------------------------------
CREATE VIEW dbo.vw_ManagementDashboard
AS
SELECT COUNT(DISTINCT r.RentalID) AS TotalRentals,
       ISNULL(SUM(p.Amount), 0)   AS TotalPaymentsSum,
       SUM(CASE WHEN r.Status = 'Active' THEN 1 ELSE 0 END) AS ActiveRentalsCount
FROM dbo.Rentals r
LEFT JOIN dbo.Payments p ON r.RentalID = p.RentalID;
GO
-- >>> Скриншот №1: все пять CREATE VIEW + "Выполнение команд успешно завершено."
-- >>> (Отдельно можно снять скриншот обозревателя объектов: папка
--      "Представления" с пятью новыми именами.)

-- ----------------------------------------------------------------------------
-- БЛОК 6. Проверка: читаем каждое представление
-- ----------------------------------------------------------------------------
SELECT * FROM dbo.vw_CurrentRentals;
-- Ожидаем 3 строки: аренды 2, 3, 5 (статус Active) с именами клиентов.

SELECT * FROM dbo.vw_ClientPublicInfo;
-- Ожидаем 6 строк (включая Test Operator из задания 2) и БЕЗ колонки PassportData.

SELECT * FROM dbo.vw_PaymentHistory;
-- Ожидаем 5 строк с колонкой ClientName. Если тест бухгалтера (задание 2)
-- выполнялся, у платежа 1 сумма 9999.00; если нет — 6000.00. Оба варианта
-- правильные: фиксируй то, что реально получилось.

SELECT * FROM dbo.vw_EquipmentInMaintenance;
-- Ожидаем 1 строку: Godox SL-60W / Lamp replacement / In Progress.

SELECT * FROM dbo.vw_ManagementDashboard;
-- Ожидаем 1 строку: TotalRentals = 5, ActiveRentalsCount = 3,
-- TotalPaymentsSum = 26999.00 (если бухгалтер менял платёж) или 23000.00 (если нет).
GO
-- >>> Скриншоты №2–№6: результаты каждого SELECT.

-- ----------------------------------------------------------------------------
-- Вывод для отчёта (своими словами):
-- Представления не хранят данные, а сохраняют запросы-«представления» на них.
-- Они упрощают работу (одна команда SELECT * FROM view вместо сложного JOIN),
-- скрывают лишние колонки (PassportData не попал в vw_ClientPublicInfo)
-- и дают разные срезы одних и тех же данных для разных ролей.
-- ----------------------------------------------------------------------------
