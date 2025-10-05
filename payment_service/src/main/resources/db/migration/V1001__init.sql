CREATE TABLE payment_details
(
    id                            BIGINT AUTO_INCREMENT NOT NULL,
    payment_request_date          datetime              NULL,
    updated_at                    datetime              NULL,
    order_id                      BIGINT                NOT NULL,
    payment_id                    BIGINT                NOT NULL,
    transaction_id                VARCHAR(255)          NOT NULL,
    payment_intent_id             VARCHAR(255)          NULL,
    charge_id                     VARCHAR(255)          NULL,
    balance_transaction_id        VARCHAR(255)          NULL,
    checkout_session_id           VARCHAR(255)          NULL,
    payment_link_id               VARCHAR(255)          NULL,
    customer_id                   VARCHAR(255)          NULL,
    payment_method                VARCHAR(255)          NOT NULL,
    payment_gateway               VARCHAR(255)          NULL,
    payment_link                  VARCHAR(255)          NULL,
    payment_link_date             datetime              NULL,
    payment_link_expiry_date      datetime              NULL,
    amount                        DOUBLE                NULL,
    currency                      VARCHAR(255)          NULL,
    payment_status                VARCHAR(255)          NOT NULL,
    processed_at                  datetime              NULL,
    receipt_url                   VARCHAR(255)          NULL,
    card_brand                    VARCHAR(255)          NULL,
    card_last4                    VARCHAR(4)            NULL,
    failure_code                  VARCHAR(255)          NULL,
    failure_message               VARCHAR(500)          NULL,
    fee_amount                    DECIMAL(12, 2)        NULL,
    fee_currency                  VARCHAR(255)          NULL,
    net_amount                    DECIMAL(12, 2)        NULL,
    net_currency                  VARCHAR(255)          NULL,
    refund_date                   datetime              NULL,
    refund_transaction_id         VARCHAR(255)          NULL,
    refund_amount                 DECIMAL(12, 2)        NULL,
    refund_currency               VARCHAR(255)          NULL,
    refund_balance_transaction_id VARCHAR(255)          NULL,
    refund_reason                 VARCHAR(255)          NULL,
    refund_note                   VARCHAR(255)          NULL,
    webhook_last_event_id         VARCHAR(255)          NULL,
    webhook_last_seen_at          datetime              NULL,
    idempotency_key               VARCHAR(255)          NULL,
    CONSTRAINT pk_payment_details PRIMARY KEY (id)
);

CREATE TABLE refund_details
(
    id                    BIGINT AUTO_INCREMENT NOT NULL,
    payment_details_id    BIGINT                NOT NULL,
    refund_transaction_id VARCHAR(255)          NOT NULL,
    refund_amount         DECIMAL(12, 2)        NOT NULL,
    refund_date           datetime              NOT NULL,
    refund_reason         VARCHAR(255)          NULL,
    refund_currency       VARCHAR(50)           NULL,
    CONSTRAINT pk_refund_details PRIMARY KEY (id)
);

ALTER TABLE payment_details
    ADD CONSTRAINT uc_payment_details_paymentid UNIQUE (payment_id);

ALTER TABLE payment_details
    ADD CONSTRAINT uc_payment_details_transactionid UNIQUE (transaction_id);

ALTER TABLE refund_details
    ADD CONSTRAINT uc_refund_details_refundtransactionid UNIQUE (refund_transaction_id);

ALTER TABLE refund_details
    ADD CONSTRAINT FK_REFUND_DETAILS_ON_PAYMENT_DETAILS FOREIGN KEY (payment_details_id) REFERENCES payment_details (id);