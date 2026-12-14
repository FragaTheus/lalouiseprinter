INSERT INTO sector_storages (sector_id, storage)
SELECT s.id, st.storage
FROM sectors s
CROSS JOIN (VALUES ('DRY'), ('AMBIENT'), ('REFRIGERATED'), ('FROZEN'), ('DEEP_FROZEN')) AS st (storage)
WHERE NOT EXISTS (SELECT 1
                  FROM sector_storages ss
                  WHERE ss.sector_id = s.id
                    AND ss.storage = st.storage);
