# Cleanup script to delete build artifacts and duplicate/backup CSVs
# Run in PowerShell with: .\cleanup-delete.ps1

$project = 'C:\Users\ancya\OneDrive\Documents\project'

Write-Output "Removing .class files from $project (recursively)"
Get-ChildItem -Path $project -Filter *.class -Recurse -ErrorAction SilentlyContinue | ForEach-Object {
	Write-Output "Removing: $($_.FullName)"
	Remove-Item -LiteralPath $_.FullName -Force -ErrorAction SilentlyContinue
}

Write-Output "Removing workspace-level backup and log files"
Remove-Item -LiteralPath 'C:\Users\ancya\OneDrive\Documents\students.csv.bak' -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath 'C:\Users\ancya\OneDrive\Documents\students.csv.prev' -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath 'C:\Users\ancya\OneDrive\Documents\ui.log' -Force -ErrorAction SilentlyContinue

Write-Output "Removing duplicate students.csv in project folder (if present)"
Remove-Item -LiteralPath "$project\students.csv" -Force -ErrorAction SilentlyContinue

Write-Output 'Listing remaining files in project folder:'
Get-ChildItem -Path $project -Name

Write-Output 'Listing root files:'
Get-ChildItem -Path 'C:\Users\ancya\OneDrive\Documents' -Name

Write-Output 'Completed cleanup.'
