# PuntoVenta POS - Firebase Setup Script
# Run this script after enabling the Firestore API

Write-Host "=== PuntoVenta POS Firebase Setup ===" -ForegroundColor Cyan

# Variables
$PROJECT = "puntoventapos"
$POS_APP = "1:855071870450:android:81f3821008fe6553576f6b"
$SHOPPING_APP = "1:855071870450:android:f50a402504d12837576f6b"

Write-Host "`n[1/3] Verificando proyecto..." -ForegroundColor Yellow
firebase projects:list --project $PROJECT 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Proyecto '$PROJECT' existe" -ForegroundColor Green
} else {
    Write-Host "  ✗ Error: Proyecto no encontrado. Usa 'firebase projects:create puntoventapos'" -ForegroundColor Red
    exit 1
}

Write-Host "`n[2/3] Creando base de datos Firestore..." -ForegroundColor Yellow
firebase firestore:databases:create "(default)" --location nam5 --project $PROJECT 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Firestore creada en nam5 (us-central)" -ForegroundColor Green
} else {
    Write-Host "  ⚠ No se pudo crear automáticamente." -ForegroundColor Yellow
    Write-Host "  Abre: https://console.firebase.google.com/project/$PROJECT/firestore" -ForegroundColor White
    Write-Host "  Haz clic en 'Crear base de datos' → Modo nativo → us-central1" -ForegroundColor White
}

Write-Host "`n[3/3] Configuración completada!" -ForegroundColor Green
Write-Host "`nPróximos pasos:" -ForegroundColor Cyan
Write-Host "  1. Abre Android Studio en la carpeta: $PWD" -ForegroundColor White
Write-Host "  2. Espera a que Gradle sincronice las dependencias" -ForegroundColor White
Write-Host "  3. Conecta un dispositivo Android o inicia un emulador" -ForegroundColor White
Write-Host "  4. Ejecuta con: Run (Shift+F10)" -ForegroundColor White
