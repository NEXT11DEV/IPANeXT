CREATE TABLE IF NOT EXISTS settings (key TEXT PRIMARY KEY, value TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS channels (id TEXT PRIMARY KEY,name TEXT NOT NULL,group_name TEXT NOT NULL DEFAULT 'عام',url TEXT NOT NULL,enabled INTEGER NOT NULL DEFAULT 1,created_at TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS sessions (token_hash TEXT PRIMARY KEY,created_at INTEGER NOT NULL);
CREATE TABLE IF NOT EXISTS code_classes (id TEXT PRIMARY KEY,name TEXT NOT NULL,count INTEGER NOT NULL,days INTEGER NOT NULL,created_at TEXT NOT NULL,active INTEGER NOT NULL DEFAULT 1);
CREATE TABLE IF NOT EXISTS activation_codes (code_hash TEXT PRIMARY KEY,class_id TEXT NOT NULL,created_at TEXT NOT NULL,FOREIGN KEY(class_id) REFERENCES code_classes(id) ON DELETE CASCADE);
CREATE TABLE IF NOT EXISTS activity_log (id INTEGER PRIMARY KEY AUTOINCREMENT,created_at TEXT NOT NULL,kind TEXT NOT NULL,message TEXT NOT NULL);
INSERT OR IGNORE INTO settings(key,value) VALUES
('app','{"announcement":{"enabled":false,"text":""},"maintenance":{"enabled":false,"title":"صيانة سريعة","message":"التطبيق يرجع بعد شوي."},"update":{"enabled":false,"force":false,"title":"تحديث جديد","message":"","button":"تحديث الآن","url":""},"requireCode":true,"minBuild":1,"latestBuild":4}'),
('player','{"refreshSeconds":45,"sources":[],"tokenUrl":""}'),
('channels','{"epoch":1,"url":""}'),
('site','{"banner":""}');
