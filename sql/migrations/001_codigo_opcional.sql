-- Para bancos criados com a versão antiga do schema.sql:
-- torna o código do produto opcional (o menu permite cadastrar sem código).
USE estoque_loja;
ALTER TABLE produtos MODIFY codigo VARCHAR(100) NULL;
