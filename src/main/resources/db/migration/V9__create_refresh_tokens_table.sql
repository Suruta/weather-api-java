CREATE TABLE refresh_tokens(
	refresh_token_id BIGSERIAL PRIMARY KEY,
	token TEXT,
	created_date TIMESTAMP,
	user_id BIGINT,
	CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);