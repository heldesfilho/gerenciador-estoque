-- Para bancos criados com a versão antiga do schema.sql:
-- ao remover uma categoria, os produtos dela passam a ficar "sem categoria"
-- (antes, o banco bloqueava a remoção com erro de chave estrangeira).
USE estoque_loja;
ALTER TABLE produtos DROP FOREIGN KEY fk_produtos_categoria;
ALTER TABLE produtos
    ADD CONSTRAINT fk_produtos_categoria
    FOREIGN KEY (categoria_id) REFERENCES categorias (id)
    ON DELETE SET NULL;
