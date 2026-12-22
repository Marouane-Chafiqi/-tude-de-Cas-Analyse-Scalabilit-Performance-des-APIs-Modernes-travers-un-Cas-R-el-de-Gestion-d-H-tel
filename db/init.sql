CREATE TABLE client(id SERIAL PRIMARY KEY, nom TEXT, prenom TEXT, email TEXT UNIQUE NOT NULL, telephone TEXT);
CREATE TABLE chambre(id SERIAL PRIMARY KEY, type TEXT, prix NUMERIC, disponible BOOLEAN DEFAULT TRUE);
CREATE TABLE reservation(id BIGSERIAL PRIMARY KEY, client_id INT REFERENCES client, chambre_id INT REFERENCES chambre,
  date_debut DATE, date_fin DATE, preferences TEXT);
INSERT INTO chambre(type,prix) VALUES ('simple',300),('double',500),('suite',900);
