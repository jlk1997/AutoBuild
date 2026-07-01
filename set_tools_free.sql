-- 设置所有工具价格为0，实现免费调用
USE ai_diviner;

-- 更新所有工具价格为0
UPDATE tool SET price = 0;

-- 查看更新结果
SELECT id, name, alias, price FROM tool;

-- 确保openTool配置为1（开放状态）
UPDATE core SET content = '1' WHERE name = 'openTool';

-- 查看核心配置
SELECT name, content FROM core WHERE name = 'openTool'; 