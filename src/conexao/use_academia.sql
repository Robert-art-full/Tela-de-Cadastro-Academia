USE academia;

ALTER TABLE aluno MODIFY COLUMN peso DECIMAL(6,2);
ALTER TABLE aluno MODIFY COLUMN altura DECIMAL(5,2);

ALTER TABLE avaliacao_fisica MODIFY COLUMN peso DECIMAL(6,2);
ALTER TABLE avaliacao_fisica MODIFY COLUMN altura DECIMAL(5,2);
ALTER TABLE avaliacao_fisica MODIFY COLUMN imc DECIMAL(5,2);
ALTER TABLE avaliacao_fisica MODIFY COLUMN percentual_gordura DECIMAL(5,2);