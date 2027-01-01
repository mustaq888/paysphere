DO $$
BEGIN
    IF (SELECT balance FROM wallet WHERE id = 1) <> 148750
       OR (SELECT balance FROM wallet WHERE id = 2) <> 41250
       OR (SELECT sum(balance) FROM wallet) <> 210000
       OR (SELECT count(*) FROM transfer_entry WHERE credits = 1250) <> 1 THEN
        RAISE EXCEPTION 'Reopened ledger verification failed';
    END IF;
END $$;
