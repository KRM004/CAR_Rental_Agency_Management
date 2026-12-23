# Copie locale hors du WAR. Exécuter ensuite sql/Ajouter_Photos.sql dans la base de démonstration.
[CmdletBinding()]
param(
    [string]$PhotoDir,
    [switch]$VerifierSeulement
)
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($PhotoDir)) { $PhotoDir = $env:AWD_PHOTO_DIR }
if ([string]::IsNullOrWhiteSpace($PhotoDir)) {
    $base = $env:CATALINA_BASE
    if (-not $base) { $base = $env:CATALINA_HOME }
    if (-not $base) { $base = Join-Path $HOME 'Downloads/apache-tomcat-9.0.123-windows-x64/apache-tomcat-9.0.123' }
    if (-not (Test-Path -LiteralPath (Join-Path $base 'conf/server.xml') -PathType Leaf)) {
        throw 'Tomcat introuvable. Indiquez -PhotoDir avec le chemin complet du dossier data/car-rental-photos de Tomcat.'
    }
    $PhotoDir = Join-Path $base 'data/car-rental-photos'
}
$PhotoDir = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($PhotoDir)
$sourceDir = Join-Path $PSScriptRoot 'photos'
$liste = @'
Plaque,Source,Cible
AWD-100,renault-clio.jpg,12f42cde-0369-5d9f-a50b-ec910666b448.jpg
AWD-101,honda-civic.jpg,a1006e2b-cfe2-563b-b461-fc3126359130.jpg
AWD-102,dacia-duster.jpg,4bcc21ee-3999-5426-965f-60a13579102e.jpg
AWD-103,dacia-sandero.jpg,1032604c-f5da-5e59-8657-50135962acf5.jpg
AWD-104,toyota-corolla.jpg,28f85cf8-0d31-5b27-828c-ef1ae78f8a92.jpg
AWD-105,hyundai-tucson.jpg,f18bec09-e3d9-57f3-9e85-d062b0b9ad34.jpg
AWD-106,toyota-yaris.jpg,4baf90d9-eba5-53a8-bee6-85472774771b.jpg
AWD-107,hyundai-elantra.jpg,f34467bf-834e-5dfb-ab2e-5d6c2c4f8580.jpg
AWD-108,toyota-rav4.jpg,b624697e-00fd-5e0c-99a2-c08f11ea2129.jpg
AWD-109,peugeot-208.jpg,239a37ae-e67e-52a3-a283-4546ab7247ca.jpg
AWD-110,skoda-octavia.jpg,1d6208ba-eb36-5376-937d-c2422ce8b460.jpg
AWD-111,kia-sportage.jpg,37768594-7a3b-52bb-9234-c5d8c604c8ed.jpg
AWD-112,renault-clio.jpg,053ac157-f54e-5226-8cb3-d92837ac24a2.jpg
AWD-113,honda-civic.jpg,c2b6cd57-2de8-596d-8e71-5a0c18a09469.jpg
AWD-114,dacia-duster.jpg,7f32937c-23e5-5d2b-b541-3f8ff2550852.jpg
AWD-115,dacia-sandero.jpg,5fd6650d-bb57-54fc-ace6-6a8e80347657.jpg
AWD-116,toyota-corolla.jpg,aec86726-2fda-5099-9acd-932bbeed8a96.jpg
AWD-117,hyundai-tucson.jpg,d6f172b0-51e0-50a0-b375-82c8b6996eb6.jpg
AWD-118,toyota-yaris.jpg,7b0c3d50-4d6c-52c0-9f1f-a95691ce32fb.jpg
AWD-119,hyundai-elantra.jpg,e66c1d01-8a90-52bb-a95e-26c384fd46bf.jpg
AWD-120,toyota-rav4.jpg,2042f524-3e1c-5cfd-aee9-99852bda33a8.jpg
AWD-121,peugeot-208.jpg,b09ccc8c-435d-57a2-ac21-5dc9c5532573.jpg
AWD-122,skoda-octavia.jpg,37098515-0184-5bfd-95d7-dbed8647cd3c.jpg
AWD-123,kia-sportage.jpg,7e0520df-cd8c-5739-9a50-7a10640beb7a.jpg
AWD-124,renault-clio.jpg,d1a0051d-57bd-570f-ac66-4dd8180bcdb2.jpg
AWD-125,honda-civic.jpg,3883f492-eaae-5c8d-844c-a71e4bb4e326.jpg
AWD-126,dacia-duster.jpg,56250457-c5c5-5c1b-8d94-38c5d9e9b484.jpg
AWD-127,dacia-sandero.jpg,b705f68d-c4b4-5024-89b9-c70c028e15a1.jpg
AWD-128,toyota-corolla.jpg,b6e00c25-34c0-5360-8296-49e8b27e7e9f.jpg
AWD-129,hyundai-tucson.jpg,0228d504-2098-5094-9482-2eda763f4ef2.jpg
AWD-130,toyota-yaris.jpg,bba1dd04-cc33-53ef-929d-774adcce6078.jpg
AWD-131,hyundai-elantra.jpg,a5aa7027-ab58-5feb-8fc8-50659aaca54a.jpg
AWD-132,toyota-rav4.jpg,a3fd1419-f126-55b7-8fb6-2be80f309b25.jpg
AWD-133,peugeot-208.jpg,8ee6a5b7-b663-54a9-9ce3-045b02afb441.jpg
AWD-134,skoda-octavia.jpg,4471a62f-2237-5979-9090-9f3e09d8ce5a.jpg
AWD-135,kia-sportage.jpg,da4d1f6d-1d45-5bd3-bb7f-9d0e9a87acb9.jpg
AWD-136,renault-clio.jpg,abe1977d-d2e4-544a-a32c-202e2ff1b849.jpg
AWD-137,honda-civic.jpg,15d2eb19-fc46-59fb-b066-ba1f9e28512c.jpg
AWD-138,dacia-duster.jpg,88f4859f-1a57-5a41-bba4-515a2471d9db.jpg
'@ | ConvertFrom-Csv
if ($liste.Count -ne 39 -or ($liste.Cible | Sort-Object -Unique).Count -ne 39) {
    throw 'Liste de correspondance incomplète.'
}

# Vérifier les sources et les collisions avant toute écriture.
$hashes = @{}
$manquants = @()
foreach ($ligne in $liste) {
    if ($ligne.Cible -notmatch '^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}\.jpg$') {
        throw "Nom de destination incorrect : $($ligne.Cible)"
    }
    $src = Join-Path $sourceDir $ligne.Source
    $dst = Join-Path $PhotoDir $ligne.Cible
    if (-not $hashes.ContainsKey($src)) {
        $hashes[$src] = (Get-FileHash -Algorithm SHA256 -LiteralPath $src).Hash
    }
    if (-not (Test-Path -LiteralPath $dst)) {
        $manquants += $ligne
    } elseif ((Get-FileHash -Algorithm SHA256 -LiteralPath $dst).Hash -ne $hashes[$src]) {
        throw "Fichier différent conservé pour $($ligne.Plaque) : $dst. Vérifiez la photo avant de continuer."
    }
}
if ($VerifierSeulement -and $manquants.Count -gt 0) {
    throw "$($manquants.Count) copie(s) absente(s). Relancez sans -VerifierSeulement pour les ajouter."
}
if ($manquants.Count -gt 0) {
    [void][System.IO.Directory]::CreateDirectory($PhotoDir)
    foreach ($ligne in $manquants) {
        $src = Join-Path $sourceDir $ligne.Source
        $dst = Join-Path $PhotoDir $ligne.Cible
        [System.IO.File]::Copy($src, $dst, $false)
        if ((Get-FileHash -Algorithm SHA256 -LiteralPath $dst).Hash -ne $hashes[$src]) {
            throw "Contrôle de copie en échec : $dst"
        }
    }
}
Write-Output "Dossier : $PhotoDir"
Write-Output "$($liste.Count) fichiers vérifiés, $($manquants.Count) ajoutés, aucun écrasé."
if (-not $VerifierSeulement) {
    Write-Output 'Dans phpMyAdmin, sélectionnez awd_car_rental, puis importez sql/Ajouter_Photos.sql.'
}
