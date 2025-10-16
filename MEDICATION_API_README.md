# 🏥 Sistema de Medicamentos API

API REST para gestión de medicamentos y seguimiento de dosis con **Bitmap Indexing** para optimización de almacenamiento y consultas.

## 🎯 Características Principales

- **Bitmap Indexing**: Optimización de almacenamiento para seguimiento diario de medicamentos
- **CRUD de Medicamentos**: Gestión completa de medicamentos por usuario
- **Registro de Dosis**: Seguimiento de tomas por comida (desayuno, almuerzo, cena)
- **Efectos Secundarios**: Registro y análisis de efectos secundarios
- **Analytics Avanzados**: Estadísticas de adherencia, rachas y análisis de efectos
- **Calendario Mensual**: Vista completa del mes con estado de cada día

## 🗂️ Estructura de Bitmap Indexing

### Concepto Fundamental
Cada estado posible = 1 Bitmap independiente

### Para Medicamentos (3 comidas principales):
```kotlin
// Un bitmap por cada tipo de comida
breakfastBitmap: Long = 0L  // 31 bits para 31 días
lunchBitmap: Long = 0L      // 31 bits para 31 días  
dinnerBitmap: Long = 0L     // 31 bits para 31 días
```

### Interpretación del Bitmap:
```
breakfastBitmap = 1101001011...
                  |||||||||| 
                  ||||||||||-- Día 1: ✅ Tomó desayuno
                  |||||||||--- Día 2: ✅ Tomó desayuno  
                  ||||||||---- Día 3: ❌ NO tomó desayuno
                  |||||||---- Día 4: ✅ Tomó desayuno
                  ||||||------ Día 5: ❌ NO tomó desayuno
                  ...y así sucesivamente
```

### Efectos Secundarios (Múltiples simultáneos):
```kotlin
sideEffectNauseaBitmap: Long = 0L      // Días con náusea
sideEffectDizzinessBitmap: Long = 0L   // Días con mareos
sideEffectFatigueBitmap: Long = 0L     // Días con fatiga
sideEffectHeadacheBitmap: Long = 0L    // Días con dolor de cabeza
```

## 🚀 Endpoints de la API

### Autenticación
Todos los endpoints requieren el header `X-User-ID` para identificar al usuario.

### 1. Gestión de Medicamentos

#### Crear Medicamento
```http
POST /api/medications
Content-Type: application/json
X-User-ID: user123

{
  "name": "Paracetamol",
  "description": "Para dolor de cabeza",
  "dosage": "1 tableta",
  "frequency": "three times daily",
  "instructions": "Tomar con agua",
  "startDate": "2024-01-01T00:00:00",
  "endDate": "2024-12-31T00:00:00"
}
```

#### Obtener Medicamentos del Usuario
```http
GET /api/medications
X-User-ID: user123
```

#### Obtener Medicamento Específico
```http
GET /api/medications/{id}
X-User-ID: user123
```

#### Actualizar Medicamento
```http
PUT /api/medications/{id}
Content-Type: application/json
X-User-ID: user123

{
  "name": "Paracetamol 500mg",
  "dosage": "2 tabletas",
  "isActive": false
}
```

#### Eliminar Medicamento
```http
DELETE /api/medications/{id}
X-User-ID: user123
```

### 2. Registro de Dosis

#### Registrar Dosis
```http
POST /api/medications/dose
Content-Type: application/json
X-User-ID: user123

{
  "medicationId": "med123",
  "date": "2024-01-15",
  "mealType": "BREAKFAST",
  "taken": true,
  "notes": "Tomado a las 8:00 AM"
}
```

#### Registrar Efecto Secundario
```http
POST /api/medications/side-effect
Content-Type: application/json
X-User-ID: user123

{
  "date": "2024-01-15",
  "sideEffect": "nausea",
  "hasEffect": true
}
```

### 3. Calendario y Analytics

#### Obtener Calendario Mensual
```http
GET /api/medications/calendar/2024/1
X-User-ID: user123
```

**Respuesta:**
```json
{
  "userId": "user123",
  "year": 2024,
  "month": 1,
  "days": [
    {
      "day": 1,
      "breakfast": true,
      "lunch": true,
      "dinner": false,
      "adherenceStatus": "TAKEN_LATE",
      "sideEffects": ["nausea", "fatigue"]
    }
  ]
}
```

#### Tasa de Adherencia
```http
GET /api/medications/analytics/adherence/2024/1
X-User-ID: user123
```

#### Estadísticas Mensuales
```http
GET /api/medications/analytics/stats/2024/1
X-User-ID: user123
```

#### Análisis de Rachas
```http
GET /api/medications/analytics/streak/2024/1
X-User-ID: user123
```

#### Análisis de Efectos Secundarios
```http
GET /api/medications/analytics/side-effects/2024/1
X-User-ID: user123
```

#### Días con Adherencia Perfecta
```http
GET /api/medications/analytics/perfect-days/2024/1
X-User-ID: user123
```

#### Días con Efectos Secundarios
```http
GET /api/medications/analytics/side-effect-days/2024/1
X-User-ID: user123
```

## 📊 Ejemplos de Respuestas

### Estadísticas Mensuales
```json
{
  "adherenceRate": 85.5,
  "totalDays": 31,
  "totalExpectedDoses": 93,
  "totalTakenDoses": 79,
  "daysWithSideEffects": [1, 3, 5, 7, 10],
  "perfectAdherenceDays": [2, 4, 6, 8, 9],
  "perfectAdherenceCount": 5
}
```

### Análisis de Rachas
```json
{
  "maxStreak": 7,
  "currentStreak": 3,
  "missedDays": 4,
  "completionRate": 87.1
}
```

### Análisis de Efectos Secundarios
```json
{
  "sideEffectCounts": {
    "nausea": 5,
    "dizziness": 3,
    "fatigue": 8,
    "headache": 2
  },
  "daysWithAnySideEffect": 12,
  "sideEffectFrequency": 38.7
}
```

## 🔧 Operaciones de Bitmap

### Actualizar Bitmap
```kotlin
private fun updateBitmap(bitmap: Long, position: Int, value: Boolean): Long {
    val mask = 1L shl position
    return if (value) {
        bitmap or mask
    } else {
        bitmap and mask.inv()
    }
}
```

### Leer Bit del Bitmap
```kotlin
fun getBitFromBitmap(bitmap: Long, position: Int): Boolean {
    val mask = 1L shl position
    return (bitmap and mask) != 0L
}
```

### Contar Bits Activos
```kotlin
fun countSetBits(bitmap: Long): Int {
    return bitmap.countOneBits()
}
```

## 💾 Ventajas del Bitmap Indexing

### 1. **Eficiencia de Almacenamiento**
- 31 días = 31 bits = 4 bytes por tipo de comida
- Sin necesidad de registros individuales por día

### 2. **Consultas Rápidas**
- Operaciones bit a bit muy eficientes
- Cálculo instantáneo de estadísticas

### 3. **Escalabilidad**
- Un mes completo en un solo registro
- Fácil agregación de datos

### 4. **Flexibilidad**
- Fácil agregar nuevos tipos de estados
- Consultas complejas con operaciones OR/AND

## 🚀 Ejecutar el Proyecto

1. **Iniciar DynamoDB Local:**
```bash
docker-compose up -d
```

2. **Ejecutar la Aplicación:**
```bash
./gradlew run
```

3. **Probar Endpoints:**
```bash
# Crear medicamento
curl -X POST http://localhost:8080/api/medications \
  -H "Content-Type: application/json" \
  -H "X-User-ID: user123" \
  -d '{
    "name": "Paracetamol",
    "dosage": "1 tableta",
    "frequency": "three times daily",
    "startDate": "2024-01-01T00:00:00"
  }'

# Registrar dosis
curl -X POST http://localhost:8080/api/medications/dose \
  -H "Content-Type: application/json" \
  -H "X-User-ID: user123" \
  -d '{
    "medicationId": "med123",
    "date": "2024-01-15",
    "mealType": "BREAKFAST",
    "taken": true
  }'

# Obtener calendario
curl -X GET http://localhost:8080/api/medications/calendar/2024/1 \
  -H "X-User-ID: user123"
```

## 📈 Casos de Uso

### 1. **Seguimiento Diario**
- Registrar si se tomó cada dosis del día
- Ver calendario visual del mes

### 2. **Análisis de Adherencia**
- Calcular porcentaje de cumplimiento
- Identificar patrones de omisión

### 3. **Monitoreo de Efectos Secundarios**
- Registrar síntomas diarios
- Analizar correlaciones

### 4. **Reportes Médicos**
- Generar estadísticas para el médico
- Exportar datos de seguimiento

## 🔮 Extensiones Futuras

1. **Notificaciones**: Recordatorios de dosis
2. **Interacciones**: Alertas de interacciones entre medicamentos
3. **Refills**: Seguimiento de recetas y renovaciones
4. **Múltiples Usuarios**: Gestión familiar de medicamentos
5. **Exportación**: PDF/Excel de reportes
6. **Machine Learning**: Predicción de adherencia

---

**¡El sistema está listo para usar con optimización de bitmap indexing!** 🎉 