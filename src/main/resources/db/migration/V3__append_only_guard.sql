CREATE FUNCTION forbid_ledger_mutation()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
    BEGIN
        raise EXCEPTION 'ledger_entry is append-only';
    END;
$$;

CREATE TRIGGER ledger_append_only
BEFORE UPDATE OR DELETE ON ledger_entry FOR EACH ROW EXECUTE FUNCTION forbid_ledger_mutation();
