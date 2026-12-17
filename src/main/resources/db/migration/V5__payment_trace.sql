-- Синтаксис SQL подсмотрен в UI dbeaver
-- На момент до V5 в таблице ledger_entry не было подходящей для FK колонки
-- Создаем ее
ALTER TABLE public.ledger_entry
ADD payment_request_id uuid NULL;
-- Создаем FK на колонку payment_request.id (uuid)
ALTER TABLE public.ledger_entry
ADD CONSTRAINT ledger_entry_payment_request_fk
FOREIGN KEY (payment_request_id) REFERENCES public.payment_request(id);
-- Так как FK автоматически не создает Index на колонку, то создаем ее explicitly
CREATE INDEX ledger_entry_payment_request_id_idx ON public.ledger_entry (payment_request_id);
