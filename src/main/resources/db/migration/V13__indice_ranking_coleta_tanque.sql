CREATE INDEX IF NOT EXISTS idx_coleta_tanque_ranking_periodo
    ON coleta_tanque (data_coleta, animal_id);
