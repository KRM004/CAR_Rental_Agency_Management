# Contrôle le stock existant et restaure uniquement les copies manquantes.
# -VerifierSeulement fournit un diagnostic sans écriture.
[CmdletBinding()]
param([string]$PhotoDir, [switch]$VerifierSeulement)
$ErrorActionPreference = 'Stop'
& (Join-Path $PSScriptRoot 'Ajouter_Photos.ps1') @PSBoundParameters
if (-not $VerifierSeulement) {
    Write-Output 'Si les identifiants des véhicules ont changé, utilisez sql/Completer_Photos.sql pour les associer par plaque, marque et modèle.'
}
