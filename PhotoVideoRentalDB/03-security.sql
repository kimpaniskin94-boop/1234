-- ============================================================================
-- Задание 2: пользователи, роли и права (принцип минимальных привилегий)
-- Запускать ПОСЛЕ задания 1 (01 и 02 выполнены, скриншоты задания 1 сняты!).
-- Выделяй блоки мышкой и жми F5 по одному; после каждой пометки
-- ">>> Скриншот" — снимай окно.
--
-- ВНИМАНИЕ: тесты оператора и бухгалтера изменяют данные (появится 6-й клиент,
-- у платежа №1 сумма станет 9999) — так и задумано, это доказательства.
-- Поэтому ВСЕ скриншоты задания 1 снимай ДО запуска этого файла.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- БЛОК 0. Уборка за предыдущий запуск (если 03 уже выполнялся)
-- ----------------------------------------------------------------------------
USE PhotoVideoRentalDB;
GO
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'admin_user')      DROP USER admin_user;
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'operator_user')   DROP USER operator_user;
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'technician_user') DROP USER technician_user;
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'accountant_user') DROP USER accountant_user;
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'auditor_user')    DROP USER auditor_user;
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'intern_user')     DROP USER intern_user;
GO

USE master;
GO
IF EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'admin_login')      DROP LOGIN admin_login;
IF EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'operator_login')   DROP LOGIN operator_login;
IF EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'technician_login') DROP LOGIN technician_login;
IF EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'accountant_login') DROP LOGIN accountant_login;
IF EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'auditor_login')    DROP LOGIN auditor_login;
IF EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'intern_login')     DROP LOGIN intern_login;
GO

-- ----------------------------------------------------------------------------
-- БЛОК 1. Логины (уровень сервера), пользователи и роли (уровень БД)
-- ----------------------------------------------------------------------------
-- >>> Скриншот №1: код скрипта + "Выполнение команд успешно завершено."
USE master;
GO

CREATE LOGIN admin_login      WITH PASSWORD = 'Admin123!';
CREATE LOGIN operator_login   WITH PASSWORD = 'Operator123!';
CREATE LOGIN technician_login WITH PASSWORD = 'Tech123!';
CREATE LOGIN accountant_login WITH PASSWORD = 'Acc123!';
CREATE LOGIN auditor_login    WITH PASSWORD = 'Audit123!';
CREATE LOGIN intern_login     WITH PASSWORD = 'Intern123!';
GO

USE PhotoVideoRentalDB;
GO

CREATE USER admin_user      FOR LOGIN admin_login;
CREATE USER operator_user   FOR LOGIN operator_login;
CREATE USER technician_user FOR LOGIN technician_login;
CREATE USER accountant_user FOR LOGIN accountant_login;
CREATE USER auditor_user    FOR LOGIN auditor_login;
CREATE USER intern_user     FOR LOGIN intern_login;
GO

CREATE ROLE administrator;
CREATE ROLE operator;
CREATE ROLE technician;
CREATE ROLE accountant;
CREATE ROLE auditor;
CREATE ROLE intern;
GO

-- ----------------------------------------------------------------------------
-- БЛОК 2. Включаем пользователей в их роли
-- ----------------------------------------------------------------------------
ALTER ROLE administrator ADD MEMBER admin_user;
ALTER ROLE operator      ADD MEMBER operator_user;
ALTER ROLE technician    ADD MEMBER technician_user;
ALTER ROLE accountant    ADD MEMBER accountant_user;
ALTER ROLE auditor       ADD MEMBER auditor_user;
ALTER ROLE intern        ADD MEMBER intern_user;
GO

-- ----------------------------------------------------------------------------
-- БЛОК 3. Права (GRANT) по ролям
-- ----------------------------------------------------------------------------
-- Administrator: полный доступ ко всем семи таблицам
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Clients              TO administrator;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Equipment            TO administrator;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.EquipmentCategories  TO administrator;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Rentals              TO administrator;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.RentalItems          TO administrator;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Payments             TO administrator;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Maintenance          TO administrator;
GO

-- Operator: клиенты/аренды/позиции — чтение+правка, оборудование и платежи — только чтение
GRANT SELECT, INSERT, UPDATE ON dbo.Clients     TO operator;
GRANT SELECT, INSERT, UPDATE ON dbo.Rentals     TO operator;
GRANT SELECT, INSERT, UPDATE ON dbo.RentalItems TO operator;
GRANT SELECT ON dbo.Equipment TO operator;
GRANT SELECT ON dbo.Payments  TO operator;
GO

-- Technician: оборудование и обслуживание — чтение+правка, остальное — только чтение
GRANT SELECT, INSERT, UPDATE ON dbo.Equipment   TO technician;
GRANT SELECT, INSERT, UPDATE ON dbo.Maintenance TO technician;
GRANT SELECT ON dbo.EquipmentCategories TO technician;
GRANT SELECT ON dbo.Rentals         TO technician;
GO

-- Accountant: платежи — чтение+правка, аренды и клиенты — только чтение
GRANT SELECT, INSERT, UPDATE ON dbo.Payments TO accountant;
GRANT SELECT ON dbo.Rentals  TO accountant;
GRANT SELECT ON dbo.Clients  TO accountant;
GO

-- Auditor: только чтение всех таблиц
GRANT SELECT ON dbo.Clients              TO auditor;
GRANT SELECT ON dbo.Equipment            TO auditor;
GRANT SELECT ON dbo.EquipmentCategories  TO auditor;
GRANT SELECT ON dbo.Rentals              TO auditor;
GRANT SELECT ON dbo.RentalItems          TO auditor;
GRANT SELECT ON dbo.Payments             TO auditor;
GRANT SELECT ON dbo.Maintenance          TO auditor;
GO

-- Intern: только чтение оборудования и категорий
GRANT SELECT ON dbo.Equipment           TO intern;
GRANT SELECT ON dbo.EquipmentCategories TO intern;
GO
-- >>> Скриншот №2: код GRANT-ов + "Выполнение команд успешно завершено."

-- ----------------------------------------------------------------------------
-- БЛОК 4. Обозреватель объектов: Безопасность → Пользователи и Роли
-- Открой в обозревателе: PhotoVideoRentalDB → Безопасность → Пользователи
-- (должны появиться admin_user, operator_user, technician_user, accountant_user,
-- auditor_user, intern_user) и Безопасность → Роли → Роли базы данных
-- (administrator, operator, technician, accountant, auditor, intern).
-- >>> Скриншот №3: список пользователей и список ролей.
-- ----------------------------------------------------------------------------

-- ----------------------------------------------------------------------------
-- БЛОК 5. Отчёт по выданным правам (сетка Роль / Таблица / Право / Статус)
-- ----------------------------------------------------------------------------
SELECT
    r.name               AS [Роль],
    OBJECT_NAME(dp.major_id) AS [Таблица],
    dp.permission_name   AS [Право],
    dp.state_desc        AS [Статус]
FROM sys.database_permissions dp
JOIN sys.database_principals r ON dp.grantee_principal_id = r.principal_id
WHERE r.name IN ('administrator', 'operator', 'technician',
                 'accountant', 'auditor', 'intern')
ORDER BY r.name, [Таблица], [Право];
GO
-- >>> Скриншот №4: таблица прав (около 60 строк).

-- ----------------------------------------------------------------------------
-- БЛОК 6. Проверка прав через EXECUTE AS USER
-- ВАЖНО: REVERT вынесен в отдельный пакет намеренно: если команда внутри
-- EXECUTE AS завершится ошибкой (как в тестах 4 и 6), REVERT всё равно
-- выполнится и вернёт нас под администратора.
-- ----------------------------------------------------------------------------

-- ТЕСТ 1 (разрешено): стажёр читает оборудование
EXECUTE AS USER = 'intern_user';
SELECT * FROM dbo.Equipment;
GO
REVERT;
GO
-- >>> Скриншот №5: сетка dbo.Equipment, 5 строк — чтение разрешено.

-- ТЕСТ 2 (разрешено): оператор добавляет клиента
EXECUTE AS USER = 'operator_user';
INSERT INTO dbo.Clients (FirstName, LastName, Phone) VALUES (N'Test', N'Operator', N'123');
GO
REVERT;
GO
-- >>> Скриншот №6: "(затронута 1 запись)" — вставка разрешена.

-- ТЕСТ 3 (разрешено): аудитор читает клиентов
EXECUTE AS USER = 'auditor_user';
SELECT * FROM dbo.Clients;
GO
REVERT;
GO
-- >>> Скриншот №7: сетка dbo.Clients (уже 6 строк — тест 2 добавил шестого).

-- ТЕСТ 4 (ЗАПРЕЩЕНО): оператор пытается удалить клиента — ждём ошибку 229
EXECUTE AS USER = 'operator_user';
DELETE FROM dbo.Clients WHERE ClientID = 1;
GO
REVERT;
GO
-- >>> Скриншот №8: Msg 229 "Запрещено разрешение DELETE на объект Clients".
--     Это НЕ наша ошибка, а результат работы прав — скриншот нужен отчёту.

-- ТЕСТ 5 (разрешено): бухгалтер меняет сумму платежа
EXECUTE AS USER = 'accountant_user';
UPDATE dbo.Payments SET Amount = 9999 WHERE PaymentID = 1;
GO
REVERT;
GO
-- >>> Скриншот №9: "(затронута 1 запись)" — обновление разрешено.

-- ТЕСТ 6 (ЗАПРЕЩЕНО): техник пытается удалить оборудование — ждём ошибку 229
EXECUTE AS USER = 'technician_user';
DELETE FROM dbo.Equipment WHERE EquipmentID = 1;
GO
REVERT;
GO
-- >>> Скриншот №10: Msg 229 "Запрещено разрешение DELETE на объект Equipment".

-- ----------------------------------------------------------------------------
-- ГОТОВО. Вывод для отчёта (своими словами):
-- Пользователь видит базу данных в списке, но его действия внутри неё
-- ограничены выданными правами: он не может выполнять операции, на которые
-- у него нет разрешения (тесты 4 и 6 — ошибки 229). Это и есть принцип
-- минимальных привилегий: пользователь получает ровно столько прав,
-- сколько нужно для его работы, и ни больше.
-- ----------------------------------------------------------------------------
