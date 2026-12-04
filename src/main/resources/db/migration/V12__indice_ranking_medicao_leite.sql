CREATE INDEX IF NOT EXISTS idx_medicao_leite_periodo_animal
    ON medicao_leite (ano, mes, animal_id);
