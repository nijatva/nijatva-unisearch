# Nijatva UniSearch — push this

One app: the search screen, the 14 settings screens, the widget and the tile.

```powershell
cd $HOME\Downloads
Expand-Archive -Path .\nijatva-unisearch-final-source.zip -DestinationPath .\nijatva-unisearch -Force
cd .\nijatva-unisearch
git init -b main
git add -A
git commit -m "Fix compile: string literal, parser close"
git remote add origin https://github.com/nijatva/nijatva-unisearch.git
git push -f origin main
```

`-f` replaces the earlier Views-based history. The workflow builds a debug APK on every
push and uploads it as `nijatva-unisearch-apk`.
