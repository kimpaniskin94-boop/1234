-- ============================================================================
-- Задание 4: индексы и производительность запросов
-- Запускать после 05-views-advanced.sql. Блоки выполняй по одному через F5.
-- ============================================================================

USE PhotoVideoRentalDB;
GO

-- ----------------------------------------------------------------------------
-- БЛОК 0. Уборка за предыдущий запуск — раскомментировать и выполнить,
-- только если этот скрипт уже запускался полностью.
-- Предположение: состояние после заданий 1–2 (6 клиентов, 5 аренд).
-- ----------------------------------------------------------------------------
-- DROP INDEX IF EXISTS IX_Clients_Phone ON dbo.Clients;
-- DROP INDEX IF EXISTS IX_Rentals_Client_Date ON dbo.Rentals;
-- GO
-- DELETE FROM dbo.Rentals WHERE RentalID > 5;
-- DELETE FROM dbo.Clients WHERE ClientID > 6;
-- GO

-- ----------------------------------------------------------------------------
-- БЛОК 1. Значение TotalCost по умолчанию.
-- Массовая вставка (блок 3) не передаёт TotalCost. Без значения по умолчанию
-- появится ошибка «Нельзя вставить значение NULL в столбец 'TotalCost'».
-- Ограничение добавляется только если его ещё нет — повторный запуск безопасен.
-- ----------------------------------------------------------------------------
IF NOT EXISTS (
    SELECT 1
    FROM sys.default_constraints dc
    JOIN sys.columns c ON dc.object_id = c.default_object_id
    WHERE dc.parent_object_id = OBJECT_ID(N'dbo.Rentals')
      AND c.name = N'TotalCost'
)
BEGIN
    ALTER TABLE dbo.Rentals
        ADD CONSTRAINT DF_Rentals_TotalCost DEFAULT 0 FOR TotalCost;
END
GO

-- ----------------------------------------------------------------------------
-- БЛОК 2. Генерация 500 тестовых клиентов (как у учителя).
-- ----------------------------------------------------------------------------
WITH Nums AS (
    SELECT TOP 500 ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS n
    FROM sys.all_objects a CROSS JOIN sys.all_objects b
)
INSERT INTO dbo.Clients (FirstName, LastName, Phone, Email)
SELECT
    'Client_' + CAST(n AS VARCHAR),
    'Test_'   + CAST(n AS VARCHAR),
    '+799900' + RIGHT('00000' + CAST(n AS VARCHAR), 5),
    'client'  + CAST(n AS VARCHAR) + '@test.ru'
FROM Nums;

SELECT COUNT(*) AS TotalClients FROM dbo.Clients;
-- Ожидаем 506 (6 прежних + 500 новых).
-- Хочешь более наглядный контраст logical reads — замени TOP 500 на TOP 5000
-- в этом и следующем блоках: все проверочные запросы ниже продолжат работать.
GO
-- >>> Скриншот №1: вставка + TotalClients = 506.

-- ----------------------------------------------------------------------------
-- БЛОК 3. Генерация 500 тестовых аренд.
-- ----------------------------------------------------------------------------
WITH Nums AS (
    SELECT TOP 500 ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS n
    FROM sys.all_objects a CROSS JOIN sys.all_objects b
)
INSERT INTO dbo.Rentals (ClientID, RentalDate, PlannedReturnDate, Status)
SELECT
    (n % 500) + 1,
    DATEADD(day, -n, GETDATE()),
    DATEADD(day, 5, DATEADD(day, -n, GETDATE())),
    CASE WHEN n % 3 = 0 THEN 'Active' ELSE 'Completed' END
FROM Nums;
GO
-- >>> Скриншот №2: «(затронуто записей: 500)».

-- ----------------------------------------------------------------------------
-- БЛОК 4. Замеры ДО индексов.
-- ВАЖНО: SET STATISTICS IO пишет в вкладку «Сообщения», а не в сетку результатов.
-- Для отчёта снимай ОБЕ вкладки: сетку (строка найдена) и сообщения
-- («Table 'Clients'. Scan count 1, logical reads N ...»).
-- План выполнения можно включить кнопкой «Включить Execution Plan с фактическим
-- режимом» или Ctrl+M — до индексов это будет Table Scan / Clustered Index Scan.
-- ----------------------------------------------------------------------------
SET STATISTICS IO ON;

SELECT * FROM dbo.Clients WHERE Phone = '+79990000123';

SELECT * FROM dbo.Rentals WHERE ClientID = 25;

SELECT * FROM dbo.Rentals WHERE ClientID = 25 AND RentalDate >= '2026-01-01';

SET STATISTICS IO OFF;
GO
-- >>> Скриншот №3: Результаты + Сообщения ДО индексов (logical reads).

-- ----------------------------------------------------------------------------
-- БЛОК 5. Создание индексов.
-- ----------------------------------------------------------------------------
CREATE NONCLUSTERED INDEX IX_Clients_Phone
    ON dbo.Clients (Phone);

CREATE NONCLUSTERED INDEX IX_Rentals_Client_Date
    ON dbo.Rentals (ClientID, RentalDate);
GO
-- >>> Скриншот №4: «Выполнение команд успешно завершено».

-- ----------------------------------------------------------------------------
-- БЛОК 6. Замеры ПОСЛЕ индексов — те же запросы.
-- План должен стать Index Seek, а logical reads упасть в разы.
-- Точные числа будут ТВОИ, не учителя: они зависят от объёма данных.
-- ----------------------------------------------------------------------------
SET STATISTICS IO ON;

SELECT * FROM dbo.Clients WHERE Phone = '+79990000123';

SELECT * FROM dbo.Rentals WHERE ClientID = 25;

SELECT * FROM dbo.Rentals WHERE ClientID = 25 AND RentalDate >= '2026-01-01';

SET STATISTICS IO OFF;
GO
-- >>> Скриншот №5: Результаты + Сообщения ПОСЛЕ индексов — сравни с №3.

-- ----------------------------------------------------------------------------
-- БЛОК 7. Финальная проверка.
-- ----------------------------------------------------------------------------
SET STATISTICS IO ON;

SELECT * FROM dbo.Rentals
WHERE ClientID = 25
  AND RentalDate >= '2026-01-01';

SET STATISTICS IO OFF;
GO
-- >>> Скриншот №6: одна строка (аренда клиента 25) + logical reads.

-- ----------------------------------------------------------------------------
-- Вывод для отчёта (своими словами):
-- До создания индексов SQL Server перечитывал таблицу целиком (Table Scan /
-- Clustered Index Scan), логических чтений — десятки страниц. После создания
-- индексов по Clients(Phone) и составного Rentals(ClientID, RentalDate) план
-- изменился на Index Seek, а число логических чтений упало до единиц-двойки
-- страниц: сервер находит строку по дереву индекса, а не перебором всей
-- таблицы. Числа в твоём отчёте будут другими — это нормально.
-- ----------------------------------------------------------------------------
