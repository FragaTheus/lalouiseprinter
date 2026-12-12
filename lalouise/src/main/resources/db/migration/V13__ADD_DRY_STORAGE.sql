ALTER TABLE sector_storages DROP CONSTRAINT chk_storage;
ALTER TABLE sector_storages ADD CONSTRAINT chk_storage
    CHECK (storage IN ('DRY', 'AMBIENT', 'REFRIGERATED', 'FROZEN', 'DEEP_FROZEN'));

ALTER TABLE labels DROP CONSTRAINT chk_label_storage;
ALTER TABLE labels ADD CONSTRAINT chk_label_storage
    CHECK (storage IN ('DRY', 'AMBIENT', 'REFRIGERATED', 'FROZEN', 'DEEP_FROZEN'));
