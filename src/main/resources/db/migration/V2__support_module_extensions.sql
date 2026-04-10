ALTER TABLE support_sessions
    ALTER COLUMN ticket_id DROP NOT NULL;

ALTER TABLE support_sessions
    ADD COLUMN IF NOT EXISTS user_id UUID;

ALTER TABLE support_sessions
    ADD COLUMN IF NOT EXISTS order_id UUID;

UPDATE support_sessions
SET user_id = (
    SELECT st.created_by
    FROM support_tickets st
    WHERE st.id = support_sessions.ticket_id
)
WHERE user_id IS NULL;

ALTER TABLE support_sessions
    ALTER COLUMN user_id SET NOT NULL;

ALTER TABLE support_sessions
    ADD CONSTRAINT fk_support_sessions_user FOREIGN KEY (user_id) REFERENCES users(id);

ALTER TABLE support_sessions
    ADD CONSTRAINT fk_support_sessions_order FOREIGN KEY (order_id) REFERENCES escrow_orders(id);

ALTER TABLE support_tickets
    ADD COLUMN IF NOT EXISTS session_id UUID;

ALTER TABLE support_tickets
    ADD COLUMN IF NOT EXISTS order_id UUID;

ALTER TABLE support_tickets
    ADD COLUMN IF NOT EXISTS escalation_reason VARCHAR(500);

ALTER TABLE support_tickets
    ALTER COLUMN description SET DATA TYPE VARCHAR(4000);

ALTER TABLE support_tickets
    ADD CONSTRAINT fk_support_tickets_order FOREIGN KEY (order_id) REFERENCES escrow_orders(id);
