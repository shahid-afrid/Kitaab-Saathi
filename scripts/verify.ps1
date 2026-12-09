$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot/../kitab-saathi-frontend"
npm run build
Pop-Location
Write-Host 'Frontend production build passed.'
Write-Host 'Backend verification requires Maven and a configured MySQL instance.'
