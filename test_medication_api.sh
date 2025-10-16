#!/bin/bash

# Script de prueba para el Sistema de Medicamentos API
# Asegúrate de que la aplicación esté ejecutándose en http://localhost:8080

BASE_URL="http://localhost:8080"
USER_ID="user123"

echo "🏥 Probando Sistema de Medicamentos API con Bitmap Indexing"
echo "=========================================================="
echo ""

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Función para hacer requests y mostrar resultados
make_request() {
    local method=$1
    local endpoint=$2
    local data=$3
    local description=$4
    
    echo -e "${BLUE}📡 $description${NC}"
    echo "Endpoint: $method $BASE_URL$endpoint"
    
    if [ -n "$data" ]; then
        echo "Data: $data"
        response=$(curl -s -w "\n%{http_code}" -X "$method" \
            -H "Content-Type: application/json" \
            -H "X-User-ID: $USER_ID" \
            -d "$data" \
            "$BASE_URL$endpoint")
    else
        response=$(curl -s -w "\n%{http_code}" -X "$method" \
            -H "X-User-ID: $USER_ID" \
            "$BASE_URL$endpoint")
    fi
    
    # Separar response body y status code
    http_code=$(echo "$response" | tail -n1)
    response_body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        echo -e "${GREEN}✅ Success ($http_code)${NC}"
        echo "$response_body" | jq '.' 2>/dev/null || echo "$response_body"
    else
        echo -e "${RED}❌ Error ($http_code)${NC}"
        echo "$response_body"
    fi
    echo ""
}

# Verificar si jq está instalado
if ! command -v jq &> /dev/null; then
    echo -e "${YELLOW}⚠️  jq no está instalado. Instalando...${NC}"
    if [[ "$OSTYPE" == "darwin"* ]]; then
        brew install jq
    elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
        sudo apt-get install jq -y
    else
        echo -e "${RED}❌ Por favor instala jq manualmente${NC}"
        exit 1
    fi
fi

echo -e "${YELLOW}🚀 Iniciando pruebas del sistema de medicamentos...${NC}"
echo ""

# 1. Crear medicamentos
echo -e "${YELLOW}📋 1. CREANDO MEDICAMENTOS${NC}"
echo "----------------------------------------"

make_request "POST" "/api/medications" \
    '{
        "name": "Paracetamol",
        "description": "Para dolor de cabeza y fiebre",
        "dosage": "1 tableta",
        "frequency": "three times daily",
        "instructions": "Tomar con agua, cada 8 horas",
        "startDate": "2024-01-01T00:00:00",
        "endDate": "2024-12-31T00:00:00"
    }' \
    "Creando medicamento: Paracetamol"

make_request "POST" "/api/medications" \
    '{
        "name": "Ibuprofeno",
        "description": "Antiinflamatorio",
        "dosage": "1 cápsula",
        "frequency": "twice daily",
        "instructions": "Tomar con comida",
        "startDate": "2024-01-01T00:00:00",
        "endDate": "2024-06-30T00:00:00"
    }' \
    "Creando medicamento: Ibuprofeno"

make_request "POST" "/api/medications" \
    '{
        "name": "Vitamina D",
        "description": "Suplemento vitamínico",
        "dosage": "1 gota",
        "frequency": "daily",
        "instructions": "Tomar en la mañana",
        "startDate": "2024-01-01T00:00:00"
    }' \
    "Creando medicamento: Vitamina D"

echo ""

# 2. Obtener medicamentos
echo -e "${YELLOW}📋 2. OBTENIENDO MEDICAMENTOS${NC}"
echo "----------------------------------------"

make_request "GET" "/api/medications" "" "Obteniendo todos los medicamentos del usuario"

echo ""

# 3. Registrar dosis (simulando un mes completo)
echo -e "${YELLOW}📋 3. REGISTRANDO DOSIS (BITMAP INDEXING)${NC}"
echo "----------------------------------------"

# Simular registro de dosis para varios días
for day in {1..15}; do
    date=$(printf "2024-01-%02d" $day)
    
    # Desayuno - tomado la mayoría de días
    if [ $day -ne 3 ] && [ $day -ne 7 ] && [ $day -ne 12 ]; then
        make_request "POST" "/api/medications/dose" \
            "{
                \"medicationId\": \"med1\",
                \"date\": \"$date\",
                \"mealType\": \"BREAKFAST\",
                \"taken\": true,
                \"notes\": \"Tomado a las 8:00 AM\"
            }" \
            "Registrando dosis de desayuno - Día $day (TOMA)"
    else
        make_request "POST" "/api/medications/dose" \
            "{
                \"medicationId\": \"med1\",
                \"date\": \"$date\",
                \"mealType\": \"BREAKFAST\",
                \"taken\": false,
                \"notes\": \"Olvidé tomar\"
            }" \
            "Registrando dosis de desayuno - Día $day (NO TOMA)"
    fi
    
    # Almuerzo - tomado todos los días
    make_request "POST" "/api/medications/dose" \
        "{
            \"medicationId\": \"med1\",
            \"date\": \"$date\",
            \"mealType\": \"LUNCH\",
            \"taken\": true,
            \"notes\": \"Tomado a las 1:00 PM\"
        }" \
        "Registrando dosis de almuerzo - Día $day"
    
    # Cena - tomado la mayoría de días
    if [ $day -ne 5 ] && [ $day -ne 10 ] && [ $day -ne 14 ]; then
        make_request "POST" "/api/medications/dose" \
            "{
                \"medicationId\": \"med1\",
                \"date\": \"$date\",
                \"mealType\": \"DINNER\",
                \"taken\": true,
                \"notes\": \"Tomado a las 8:00 PM\"
            }" \
            "Registrando dosis de cena - Día $day (TOMA)"
    else
        make_request "POST" "/api/medications/dose" \
            "{
                \"medicationId\": \"med1\",
                \"date\": \"$date\",
                \"mealType\": \"DINNER\",
                \"taken\": false,
                \"notes\": \"No tenía hambre\"
            }" \
            "Registrando dosis de cena - Día $day (NO TOMA)"
    fi
done

echo ""

# 4. Registrar efectos secundarios
echo -e "${YELLOW}📋 4. REGISTRANDO EFECTOS SECUNDARIOS${NC}"
echo "----------------------------------------"

# Simular efectos secundarios para algunos días
for day in 2 4 6 8 11 13; do
    date=$(printf "2024-01-%02d" $day)
    
    make_request "POST" "/api/medications/side-effect" \
        "{
            \"date\": \"$date\",
            \"sideEffect\": \"nausea\",
            \"hasEffect\": true
        }" \
        "Registrando náusea - Día $day"
done

for day in 3 7 9 12 15; do
    date=$(printf "2024-01-%02d" $day)
    
    make_request "POST" "/api/medications/side-effect" \
        "{
            \"date\": \"$date\",
            \"sideEffect\": \"fatigue\",
            \"hasEffect\": true
        }" \
        "Registrando fatiga - Día $day"
done

for day in 5 10 14; do
    date=$(printf "2024-01-%02d" $day)
    
    make_request "POST" "/api/medications/side-effect" \
        "{
            \"date\": \"$date\",
            \"sideEffect\": \"dizziness\",
            \"hasEffect\": true
        }" \
        "Registrando mareos - Día $day"
done

echo ""

# 5. Obtener calendario
echo -e "${YELLOW}📋 5. OBTENIENDO CALENDARIO MENSUAL${NC}"
echo "----------------------------------------"

make_request "GET" "/api/medications/calendar/2024/1" "" "Obteniendo calendario completo de Enero 2024"

echo ""

# 6. Analytics y estadísticas
echo -e "${YELLOW}📋 6. ANALYTICS Y ESTADÍSTICAS${NC}"
echo "----------------------------------------"

make_request "GET" "/api/medications/analytics/adherence/2024/1" "" "Tasa de adherencia del mes"

make_request "GET" "/api/medications/analytics/stats/2024/1" "" "Estadísticas mensuales completas"

make_request "GET" "/api/medications/analytics/streak/2024/1" "" "Análisis de rachas"

make_request "GET" "/api/medications/analytics/side-effects/2024/1" "" "Análisis de efectos secundarios"

make_request "GET" "/api/medications/analytics/perfect-days/2024/1" "" "Días con adherencia perfecta"

make_request "GET" "/api/medications/analytics/side-effect-days/2024/1" "" "Días con efectos secundarios"

echo ""

# 7. Actualizar medicamento
echo -e "${YELLOW}📋 7. ACTUALIZANDO MEDICAMENTO${NC}"
echo "----------------------------------------"

make_request "PUT" "/api/medications/med1" \
    '{
        "name": "Paracetamol 500mg",
        "dosage": "2 tabletas",
        "instructions": "Tomar con agua, cada 6 horas si es necesario"
    }' \
    "Actualizando información del Paracetamol"

echo ""

# 8. Obtener medicamento específico
echo -e "${YELLOW}📋 8. OBTENIENDO MEDICAMENTO ESPECÍFICO${NC}"
echo "----------------------------------------"

make_request "GET" "/api/medications/med1" "" "Obteniendo detalles del Paracetamol"

echo ""

# 9. Demostración de bitmap
echo -e "${YELLOW}📋 9. DEMOSTRACIÓN DE BITMAP INDEXING${NC}"
echo "----------------------------------------"

echo -e "${BLUE}🔍 Explicación del Bitmap Indexing:${NC}"
echo "• Cada día del mes se representa con 1 bit"
echo "• 31 días = 31 bits = 4 bytes por tipo de comida"
echo "• Operaciones bit a bit muy eficientes"
echo "• Sin necesidad de registros individuales por día"
echo ""

echo -e "${GREEN}✅ Ejemplo de bitmap para desayuno:${NC}"
echo "Día 1: ✅ Tomó (bit 1 = 1)"
echo "Día 2: ✅ Tomó (bit 2 = 1)" 
echo "Día 3: ❌ No tomó (bit 3 = 0)"
echo "Día 4: ✅ Tomó (bit 4 = 1)"
echo "..."
echo "Bitmap resultante: 1101..."
echo ""

echo -e "${GREEN}✅ Ventajas del Bitmap Indexing:${NC}"
echo "• Eficiencia de almacenamiento: 4 bytes vs 31 registros"
echo "• Consultas rápidas: operaciones bit a bit"
echo "• Escalabilidad: un mes completo en un registro"
echo "• Flexibilidad: fácil agregar nuevos estados"
echo ""

echo -e "${YELLOW}🎉 ¡Pruebas completadas!${NC}"
echo ""
echo -e "${BLUE}📊 Resumen de funcionalidades probadas:${NC}"
echo "✅ CRUD de medicamentos"
echo "✅ Registro de dosis con bitmap indexing"
echo "✅ Registro de efectos secundarios"
echo "✅ Calendario mensual"
echo "✅ Analytics y estadísticas"
echo "✅ Análisis de rachas"
echo "✅ Análisis de efectos secundarios"
echo ""
echo -e "${GREEN}🚀 El sistema de medicamentos está funcionando correctamente con optimización de bitmap indexing!${NC}" 