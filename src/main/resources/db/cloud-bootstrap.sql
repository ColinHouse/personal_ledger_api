-- Preserve the budget across restarts, including failed remote requests.
CREATE TABLE IF NOT EXISTS agent_meter (id INT PRIMARY KEY, calls INT NOT NULL);
INSERT INTO agent_meter (id, calls)
    SELECT 1, 0 WHERE NOT EXISTS (SELECT 1 FROM agent_meter WHERE id = 1);
