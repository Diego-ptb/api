-- Insert default roles
INSERT INTO roles (id, name) VALUES
    ('admin', 'ADMINISTRATOR'),
    ('editor', 'EDITOR'),
    ('client', 'CLIENT')
ON CONFLICT (id) DO NOTHING;

-- Insert Item Types
INSERT INTO item_types (id, name, display_name, description) VALUES
    (1, 'Skin', 'Skin', 'Weapon skin'),
    (2, 'Soundtrack', 'Soundtrack', 'Music kit'),
    (3, 'Crate', 'Crate', 'Weapon case'),
    (4, 'Agent', 'Agent', 'Playable character'),
    (5, 'Sticker', 'Sticker', 'Weapon sticker')
ON CONFLICT (id) DO NOTHING;