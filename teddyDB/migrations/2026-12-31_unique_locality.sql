-- Une ville n'est enregistree qu'une fois par code postal,
-- meme si ses coordonnees changent un peu. Ne supprime aucune donnee.
BEGIN;
ALTER TABLE t_localities
    DROP CONSTRAINT IF EXISTS t_localities_zip_code_city_code_latitude_longitude_key;
ALTER TABLE t_localities
    ADD CONSTRAINT t_localities_zip_code_city_code_key UNIQUE (zip_code, city_code);
COMMIT;
