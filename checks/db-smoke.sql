DO $$
BEGIN
    IF (SELECT sum(balance) FROM wallet) <> 210000 THEN
        RAISE EXCEPTION 'Unexpected demo seed';
    END IF;
    BEGIN
        UPDATE wallet SET balance = -1 WHERE id = 1;
        RAISE EXCEPTION 'Negative balance accepted';
    EXCEPTION WHEN check_violation THEN NULL;
    END;
    BEGIN
        INSERT INTO transfer_entry VALUES ('22222222-2222-2222-2222-222222222222', 1, 1, 25, now());
        RAISE EXCEPTION 'Self transfer accepted';
    EXCEPTION WHEN check_violation THEN NULL;
    END;
    BEGIN
        INSERT INTO transfer_entry VALUES ('22222222-2222-2222-2222-222222222222', 1, 999, 25, now());
        RAISE EXCEPTION 'Missing destination accepted';
    EXCEPTION WHEN foreign_key_violation THEN NULL;
    END;
END $$;
BEGIN;
UPDATE wallet SET balance = balance - 1250 WHERE id = 1;
UPDATE wallet SET balance = balance + 1250 WHERE id = 2;
INSERT INTO transfer_entry VALUES ('11111111-1111-1111-1111-111111111111', 1, 2, 1250, now());
COMMIT;
