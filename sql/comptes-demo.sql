-- Comptes de démonstration (mots de passe hachés en BCrypt)
-- admin@car-rental.ma / Admin123!   agent@car-rental.ma / Agent123!   client@car-rental.ma / Client123!
USE car_rental;
INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, date_naissance, date_permis) VALUES
    ('Admin', 'Agence', 'admin@car-rental.ma', '$2a$10$EbX1tgZswAWtK9jIcr1wLOCG0n2Al9HAYvbe7/aJUU0dzWODQnswq', 'ADMIN', NULL, NULL),
    ('Agent', 'Comptoir', 'agent@car-rental.ma', '$2a$10$snNBAAl9Z/2csnbMsXdhvOiOVQ/1/npHGbO3Vmwb9Y32aLXcSltw.', 'AGENT', NULL, NULL),
    ('Client', 'Demo', 'client@car-rental.ma', '$2a$10$sNF9Y.sSpzt7kd2zxegzre.rYoNEp7CuHSPS3ZM9eWPBmdO7xwA7a', 'CLIENT', '1995-03-14', '2014-06-02');
