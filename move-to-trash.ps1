# move-to-trash.ps1
# Moves generated/backup files to a local trash folder so you can review before permanent deletion.
# Usage: run from PowerShell in the workspace root:
#   cd 'C:\Users\ancya\OneDrive\Documents'
#   .\move-to-trash.ps1

$root = 'C:\Users\ancya\OneDrive\Documents'
$project = Join-Path $root 'project'
$trash = Join-Path $root 'trash'

if(-not (Test-Path $trash)) { New-Item -ItemType Directory -Path $trash | Out-Null }
Write-Output "Moving files to: $trash"

# Patterns to move
$patterns = @(
  '*.class',
  '*.bak',
  '*.prev',
  '*.log',
  'desktop.ini',
  'Thumbs.db'
)

# Move root-level matches
foreach($p in $patterns){
  Get-ChildItem -Path $root -Filter $p -File -ErrorAction SilentlyContinue | ForEach-Object {
    $dest = Join-Path $trash $_.Name
    Write-Output "Moving root: $($_.FullName) -> $dest"
    Move-Item -LiteralPath $_.FullName -Destination $dest -Force -ErrorAction SilentlyContinue
  }
}

# Move project-level class files and duplicates
Get-ChildItem -Path $project -Filter '*.class' -Recurse -ErrorAction SilentlyContinue | ForEach-Object {
  $dest = Join-Path $trash ($_.Name)
  Write-Output "Moving class: $($_.FullName) -> $dest"
  Move-Item -LiteralPath $_.FullName -Destination $dest -Force -ErrorAction SilentlyContinue
}

# Move duplicate students.csv inside project if present (keep root copy)
$projCsv = Join-Path $project 'students.csv'
if(Test-Path $projCsv){
  $dest = Join-Path $trash 'project-students.csv'
  Write-Output "Moving duplicate CSV: $projCsv -> $dest"
  Move-Item -LiteralPath $projCsv -Destination $dest -Force -ErrorAction SilentlyContinue
}

Write-Output "Moved files. Listing trash contents:"
Get-ChildItem -Path $trash -Name | ForEach-Object { Write-Output " - $_" }
Write-Output 'Done.'
