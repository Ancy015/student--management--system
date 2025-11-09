<#
git-publish.ps1
Interactive helper to publish the cleaned project to GitHub.
Usage:
  # Temporarily allow scripts for this session
  Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope Process -Force
  cd 'C:\Users\ancya\OneDrive\Documents'
  .\git-publish.ps1
#>

function Ensure-GitInstalled {
    try {
        git --version > $null 2>&1
        return $true
    } catch {
        return $false
    }
}

if (-not (Ensure-GitInstalled)) {
    Write-Error "Git does not appear to be installed or on PATH. Install Git (https://git-scm.com/) and re-run this script."
    exit 1
}

$root = Get-Location
Write-Output "Working directory: $root"

# Initialize repository if necessary
$inside = & git rev-parse --is-inside-work-tree 2>$null
if ($LASTEXITCODE -ne 0 -or $inside -ne 'true') {
    Write-Output 'No git repo detected. Initializing git repository.'
    git init
} else {
    Write-Output 'Git repository detected.'
}

# Ask user whether to untrack students.csv
$untrackCsv = Read-Host "Do you want to stop tracking students.csv? (y/N)"
if ($untrackCsv -match '^[yY]') {
    if (Test-Path -LiteralPath students.csv) {
        git rm --cached students.csv -f 2>$null
        if ($LASTEXITCODE -eq 0) { Write-Output 'Stopped tracking students.csv' } else { Write-Output 'students.csv not tracked or already removed from index.' }
    } else {
        Write-Output 'students.csv not present in root.'
    }
    # ensure .gitignore contains students.csv
    if (Select-String -Pattern '^students.csv$' -Path .gitignore -Quiet -ErrorAction SilentlyContinue) {
        Write-Output '.gitignore already ignores students.csv'
    } else {
        Add-Content -Path .gitignore -Value "`nstudents.csv"
        Write-Output 'Appended students.csv to .gitignore'
    }
}

# Stage changes
Write-Output 'Staging files...'
git add .gitignore
git add -A

# Commit
$msg = Read-Host "Enter commit message (default: 'chore: clean project, add .gitignore')"
if ([string]::IsNullOrWhiteSpace($msg)) { $msg = 'chore: clean project, add .gitignore' }

# If no changes to commit, show message
$diff = git status --porcelain
if ([string]::IsNullOrWhiteSpace($diff)) {
    Write-Output 'No changes to commit.'
} else {
    git commit -m "$msg"
}

# Remote
$remoteUrl = Read-Host "Enter remote URL (HTTPS or SSH) for GitHub (or leave blank to skip pushing)"
if (-not [string]::IsNullOrWhiteSpace($remoteUrl)) {
    # add remote if not exists
    $hasOrigin = ($false)
    $remotes = git remote
    if ($remotes -match 'origin') { $hasOrigin = $true }
    if (-not $hasOrigin) {
        git remote add origin $remoteUrl
        Write-Output "Added remote origin -> $remoteUrl"
    } else {
        Write-Output 'Remote origin already exists.'
    }

    # ensure branch name main
    git branch -M main 2>$null

    Write-Output 'Pushing to origin main...'
    git push -u origin main
    if ($LASTEXITCODE -eq 0) { Write-Output 'Push succeeded.' } else { Write-Error 'Push failed; check remote URL and credentials.' }
} else {
    Write-Output 'No remote provided; skipping push.'
}

Write-Output 'Done.'
