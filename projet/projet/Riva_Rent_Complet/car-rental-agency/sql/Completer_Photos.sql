-- Riva Rent. Après changement des identifiants, recherche par plaque, marque et modèle.
-- Exécuter dans awd_car_rental (ou sa copie awd_car_rental_test) après la copie des JPEG.
-- Conservation des photos déjà renseignées et des véhicules hors catalogue initial.
UPDATE vehicule AS v
JOIN (
    SELECT 1000 AS id, 'Renault' AS marque, 'Clio' AS modele, 'AWD-100' AS plaque, '12f42cde-0369-5d9f-a50b-ec910666b448.jpg' AS fichier
    UNION ALL
    SELECT 1001 AS id, 'Honda' AS marque, 'Civic' AS modele, 'AWD-101' AS plaque, 'a1006e2b-cfe2-563b-b461-fc3126359130.jpg' AS fichier
    UNION ALL
    SELECT 1002 AS id, 'Dacia' AS marque, 'Duster' AS modele, 'AWD-102' AS plaque, '4bcc21ee-3999-5426-965f-60a13579102e.jpg' AS fichier
    UNION ALL
    SELECT 1003 AS id, 'Dacia' AS marque, 'Sandero' AS modele, 'AWD-103' AS plaque, '1032604c-f5da-5e59-8657-50135962acf5.jpg' AS fichier
    UNION ALL
    SELECT 1004 AS id, 'Toyota' AS marque, 'Corolla' AS modele, 'AWD-104' AS plaque, '28f85cf8-0d31-5b27-828c-ef1ae78f8a92.jpg' AS fichier
    UNION ALL
    SELECT 1005 AS id, 'Hyundai' AS marque, 'Tucson' AS modele, 'AWD-105' AS plaque, 'f18bec09-e3d9-57f3-9e85-d062b0b9ad34.jpg' AS fichier
    UNION ALL
    SELECT 1006 AS id, 'Toyota' AS marque, 'Yaris' AS modele, 'AWD-106' AS plaque, '4baf90d9-eba5-53a8-bee6-85472774771b.jpg' AS fichier
    UNION ALL
    SELECT 1007 AS id, 'Hyundai' AS marque, 'Elantra' AS modele, 'AWD-107' AS plaque, 'f34467bf-834e-5dfb-ab2e-5d6c2c4f8580.jpg' AS fichier
    UNION ALL
    SELECT 1008 AS id, 'Toyota' AS marque, 'RAV4' AS modele, 'AWD-108' AS plaque, 'b624697e-00fd-5e0c-99a2-c08f11ea2129.jpg' AS fichier
    UNION ALL
    SELECT 1009 AS id, 'Peugeot' AS marque, '208' AS modele, 'AWD-109' AS plaque, '239a37ae-e67e-52a3-a283-4546ab7247ca.jpg' AS fichier
    UNION ALL
    SELECT 1010 AS id, 'Skoda' AS marque, 'Octavia' AS modele, 'AWD-110' AS plaque, '1d6208ba-eb36-5376-937d-c2422ce8b460.jpg' AS fichier
    UNION ALL
    SELECT 1011 AS id, 'Kia' AS marque, 'Sportage' AS modele, 'AWD-111' AS plaque, '37768594-7a3b-52bb-9234-c5d8c604c8ed.jpg' AS fichier
    UNION ALL
    SELECT 1012 AS id, 'Renault' AS marque, 'Clio' AS modele, 'AWD-112' AS plaque, '053ac157-f54e-5226-8cb3-d92837ac24a2.jpg' AS fichier
    UNION ALL
    SELECT 1013 AS id, 'Honda' AS marque, 'Civic' AS modele, 'AWD-113' AS plaque, 'c2b6cd57-2de8-596d-8e71-5a0c18a09469.jpg' AS fichier
    UNION ALL
    SELECT 1014 AS id, 'Dacia' AS marque, 'Duster' AS modele, 'AWD-114' AS plaque, '7f32937c-23e5-5d2b-b541-3f8ff2550852.jpg' AS fichier
    UNION ALL
    SELECT 1015 AS id, 'Dacia' AS marque, 'Sandero' AS modele, 'AWD-115' AS plaque, '5fd6650d-bb57-54fc-ace6-6a8e80347657.jpg' AS fichier
    UNION ALL
    SELECT 1016 AS id, 'Toyota' AS marque, 'Corolla' AS modele, 'AWD-116' AS plaque, 'aec86726-2fda-5099-9acd-932bbeed8a96.jpg' AS fichier
    UNION ALL
    SELECT 1017 AS id, 'Hyundai' AS marque, 'Tucson' AS modele, 'AWD-117' AS plaque, 'd6f172b0-51e0-50a0-b375-82c8b6996eb6.jpg' AS fichier
    UNION ALL
    SELECT 1018 AS id, 'Toyota' AS marque, 'Yaris' AS modele, 'AWD-118' AS plaque, '7b0c3d50-4d6c-52c0-9f1f-a95691ce32fb.jpg' AS fichier
    UNION ALL
    SELECT 1019 AS id, 'Hyundai' AS marque, 'Elantra' AS modele, 'AWD-119' AS plaque, 'e66c1d01-8a90-52bb-a95e-26c384fd46bf.jpg' AS fichier
    UNION ALL
    SELECT 1020 AS id, 'Toyota' AS marque, 'RAV4' AS modele, 'AWD-120' AS plaque, '2042f524-3e1c-5cfd-aee9-99852bda33a8.jpg' AS fichier
    UNION ALL
    SELECT 1021 AS id, 'Peugeot' AS marque, '208' AS modele, 'AWD-121' AS plaque, 'b09ccc8c-435d-57a2-ac21-5dc9c5532573.jpg' AS fichier
    UNION ALL
    SELECT 1022 AS id, 'Skoda' AS marque, 'Octavia' AS modele, 'AWD-122' AS plaque, '37098515-0184-5bfd-95d7-dbed8647cd3c.jpg' AS fichier
    UNION ALL
    SELECT 1023 AS id, 'Kia' AS marque, 'Sportage' AS modele, 'AWD-123' AS plaque, '7e0520df-cd8c-5739-9a50-7a10640beb7a.jpg' AS fichier
    UNION ALL
    SELECT 1024 AS id, 'Renault' AS marque, 'Clio' AS modele, 'AWD-124' AS plaque, 'd1a0051d-57bd-570f-ac66-4dd8180bcdb2.jpg' AS fichier
    UNION ALL
    SELECT 1025 AS id, 'Honda' AS marque, 'Civic' AS modele, 'AWD-125' AS plaque, '3883f492-eaae-5c8d-844c-a71e4bb4e326.jpg' AS fichier
    UNION ALL
    SELECT 1026 AS id, 'Dacia' AS marque, 'Duster' AS modele, 'AWD-126' AS plaque, '56250457-c5c5-5c1b-8d94-38c5d9e9b484.jpg' AS fichier
    UNION ALL
    SELECT 1027 AS id, 'Dacia' AS marque, 'Sandero' AS modele, 'AWD-127' AS plaque, 'b705f68d-c4b4-5024-89b9-c70c028e15a1.jpg' AS fichier
    UNION ALL
    SELECT 1028 AS id, 'Toyota' AS marque, 'Corolla' AS modele, 'AWD-128' AS plaque, 'b6e00c25-34c0-5360-8296-49e8b27e7e9f.jpg' AS fichier
    UNION ALL
    SELECT 1029 AS id, 'Hyundai' AS marque, 'Tucson' AS modele, 'AWD-129' AS plaque, '0228d504-2098-5094-9482-2eda763f4ef2.jpg' AS fichier
    UNION ALL
    SELECT 1030 AS id, 'Toyota' AS marque, 'Yaris' AS modele, 'AWD-130' AS plaque, 'bba1dd04-cc33-53ef-929d-774adcce6078.jpg' AS fichier
    UNION ALL
    SELECT 1031 AS id, 'Hyundai' AS marque, 'Elantra' AS modele, 'AWD-131' AS plaque, 'a5aa7027-ab58-5feb-8fc8-50659aaca54a.jpg' AS fichier
    UNION ALL
    SELECT 1032 AS id, 'Toyota' AS marque, 'RAV4' AS modele, 'AWD-132' AS plaque, 'a3fd1419-f126-55b7-8fb6-2be80f309b25.jpg' AS fichier
    UNION ALL
    SELECT 1033 AS id, 'Peugeot' AS marque, '208' AS modele, 'AWD-133' AS plaque, '8ee6a5b7-b663-54a9-9ce3-045b02afb441.jpg' AS fichier
    UNION ALL
    SELECT 1034 AS id, 'Skoda' AS marque, 'Octavia' AS modele, 'AWD-134' AS plaque, '4471a62f-2237-5979-9090-9f3e09d8ce5a.jpg' AS fichier
    UNION ALL
    SELECT 1035 AS id, 'Kia' AS marque, 'Sportage' AS modele, 'AWD-135' AS plaque, 'da4d1f6d-1d45-5bd3-bb7f-9d0e9a87acb9.jpg' AS fichier
    UNION ALL
    SELECT 1036 AS id, 'Renault' AS marque, 'Clio' AS modele, 'AWD-136' AS plaque, 'abe1977d-d2e4-544a-a32c-202e2ff1b849.jpg' AS fichier
    UNION ALL
    SELECT 1037 AS id, 'Honda' AS marque, 'Civic' AS modele, 'AWD-137' AS plaque, '15d2eb19-fc46-59fb-b066-ba1f9e28512c.jpg' AS fichier
    UNION ALL
    SELECT 1038 AS id, 'Dacia' AS marque, 'Duster' AS modele, 'AWD-138' AS plaque, '88f4859f-1a57-5a41-bba4-515a2471d9db.jpg' AS fichier
) AS p ON v.immatriculation = p.plaque
       AND v.marque = p.marque AND v.modele = p.modele
SET v.photo = p.fichier
WHERE DATABASE() IN ('awd_car_rental', 'awd_car_rental_test')
  AND (v.photo IS NULL OR TRIM(v.photo) = '');

SELECT ROW_COUNT() AS nouvelles_associations;
SELECT COUNT(*) AS vehicules_du_jeu,
       COUNT(NULLIF(TRIM(photo), '')) AS avec_photo
FROM vehicule
WHERE immatriculation IN (
    'AWD-100', 'AWD-101', 'AWD-102', 'AWD-103', 'AWD-104', 'AWD-105', 'AWD-106', 'AWD-107', 'AWD-108', 'AWD-109', 'AWD-110', 'AWD-111', 'AWD-112', 'AWD-113', 'AWD-114', 'AWD-115', 'AWD-116', 'AWD-117', 'AWD-118', 'AWD-119', 'AWD-120', 'AWD-121', 'AWD-122', 'AWD-123', 'AWD-124', 'AWD-125', 'AWD-126', 'AWD-127', 'AWD-128', 'AWD-129', 'AWD-130', 'AWD-131', 'AWD-132', 'AWD-133', 'AWD-134', 'AWD-135', 'AWD-136', 'AWD-137', 'AWD-138'
);
