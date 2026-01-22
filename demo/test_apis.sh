#!/bin/bash

# API Testing Script for Multi-tenant Commerce Ingestion API
# Base URL
BASE_URL="http://localhost:8080"

echo "=========================================="
echo "Multi-tenant Commerce API Testing Script"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Wait for application to start
echo -e "${BLUE}Waiting for application to start...${NC}"
sleep 10

# Test if application is running
if ! curl -s "$BASE_URL" > /dev/null 2>&1; then
    echo -e "${RED}Application is not running. Please start it first.${NC}"
    exit 1
fi

echo -e "${GREEN}Application is running!${NC}"
echo ""

# ============================================
# 1. ORGANIZATIONS
# ============================================
echo -e "${BLUE}=== Testing Organizations APIs ===${NC}"

# Create Organization 1
echo "Creating Organization 1..."
ORG1_RESPONSE=$(curl -s -X POST "$BASE_URL/organizations" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Acme Corporation",
    "status": "ACTIVE"
  }')
ORG1_ID=$(echo $ORG1_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Organization 1: $ORG1_ID${NC}"
echo "Response: $ORG1_RESPONSE"
echo ""

# Create Organization 2
echo "Creating Organization 2..."
ORG2_RESPONSE=$(curl -s -X POST "$BASE_URL/organizations" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Tech Solutions Inc",
    "status": "ACTIVE"
  }')
ORG2_ID=$(echo $ORG2_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Organization 2: $ORG2_ID${NC}"
echo "Response: $ORG2_RESPONSE"
echo ""

# List Organizations
echo "Listing all organizations..."
curl -s -X GET "$BASE_URL/organizations?page=0&size=10" | python3 -m json.tool
echo ""

# Get Organization by ID
echo "Getting Organization 1 by ID..."
curl -s -X GET "$BASE_URL/organizations/$ORG1_ID" | python3 -m json.tool
echo ""

# ============================================
# 2. WEBSITES
# ============================================
echo -e "${BLUE}=== Testing Websites APIs ===${NC}"

# Create Website 1 for Organization 1
echo "Creating Website 1 for Organization 1..."
WEBSITE1_RESPONSE=$(curl -s -X POST "$BASE_URL/organizations/$ORG1_ID/websites" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "STORE001",
    "name": "Acme Main Store",
    "platform": "SHOPIFY",
    "domain": "acme-store.com",
    "status": "ACTIVE"
  }')
WEBSITE1_ID=$(echo $WEBSITE1_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Website 1: $WEBSITE1_ID${NC}"
echo "Response: $WEBSITE1_RESPONSE"
echo ""

# Create Website 2 for Organization 1
echo "Creating Website 2 for Organization 1..."
WEBSITE2_RESPONSE=$(curl -s -X POST "$BASE_URL/organizations/$ORG1_ID/websites" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "STORE002",
    "name": "Acme Secondary Store",
    "platform": "MAGENTO",
    "domain": "acme-secondary.com",
    "status": "ACTIVE"
  }')
WEBSITE2_ID=$(echo $WEBSITE2_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Website 2: $WEBSITE2_ID${NC}"
echo "Response: $WEBSITE2_RESPONSE"
echo ""

# List Websites for Organization 1
echo "Listing websites for Organization 1..."
curl -s -X GET "$BASE_URL/organizations/$ORG1_ID/websites?page=0&size=10" | python3 -m json.tool
echo ""

# Get Website by ID
echo "Getting Website 1 by ID..."
curl -s -X GET "$BASE_URL/organizations/$ORG1_ID/websites/$WEBSITE1_ID" | python3 -m json.tool
echo ""

# ============================================
# 3. ORDERS
# ============================================
echo -e "${BLUE}=== Testing Orders APIs ===${NC}"

# Create Order 1
echo "Creating Order 1..."
ORDER1_RESPONSE=$(curl -s -X POST "$BASE_URL/orders" \
  -H "Content-Type: application/json" \
  -d "{
    \"orgId\": \"$ORG1_ID\",
    \"websiteId\": \"$WEBSITE1_ID\",
    \"externalOrderId\": \"ORD-001\",
    \"externalOrderNumber\": \"1001\",
    \"status\": \"CREATED\",
    \"financialStatus\": \"PAID\",
    \"fulfillmentStatus\": \"UNFULFILLED\",
    \"customerEmail\": \"customer1@example.com\",
    \"orderTotal\": 199.99,
    \"currency\": \"USD\",
    \"orderCreatedAt\": \"2024-01-15T10:00:00\",
    \"orderUpdatedAt\": \"2024-01-15T10:00:00\"
  }")
ORDER1_ID=$(echo $ORDER1_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Order 1: $ORDER1_ID${NC}"
echo "Response: $ORDER1_RESPONSE"
echo ""

# Create Order 2
echo "Creating Order 2..."
ORDER2_RESPONSE=$(curl -s -X POST "$BASE_URL/orders" \
  -H "Content-Type: application/json" \
  -d "{
    \"orgId\": \"$ORG1_ID\",
    \"websiteId\": \"$WEBSITE1_ID\",
    \"externalOrderId\": \"ORD-002\",
    \"externalOrderNumber\": \"1002\",
    \"status\": \"CREATED\",
    \"financialStatus\": \"PAID\",
    \"fulfillmentStatus\": \"PARTIAL\",
    \"customerEmail\": \"customer2@example.com\",
    \"orderTotal\": 299.50,
    \"currency\": \"USD\",
    \"orderCreatedAt\": \"2024-01-16T11:00:00\",
    \"orderUpdatedAt\": \"2024-01-16T11:00:00\"
  }")
ORDER2_ID=$(echo $ORDER2_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Order 2: $ORDER2_ID${NC}"
echo "Response: $ORDER2_RESPONSE"
echo ""

# Search Orders
echo "Searching orders for Organization 1..."
curl -s -X GET "$BASE_URL/orders?orgId=$ORG1_ID&page=0&size=10" | python3 -m json.tool
echo ""

# Search Order by External ID
echo "Searching order by external ID..."
curl -s -X GET "$BASE_URL/orders/search?orgId=$ORG1_ID&externalOrderId=ORD-001&page=0&size=10" | python3 -m json.tool
echo ""

# Get Order by ID
echo "Getting Order 1 by ID..."
curl -s -X GET "$BASE_URL/orders/$ORDER1_ID" | python3 -m json.tool
echo ""

# Update Order (Patch)
echo "Updating Order 1 (Partial)..."
curl -s -X PATCH "$BASE_URL/orders/$ORDER1_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "fulfillmentStatus": "FULFILLED"
  }' | python3 -m json.tool
echo ""

# ============================================
# 4. FULFILLMENTS
# ============================================
echo -e "${BLUE}=== Testing Fulfillments APIs ===${NC}"

# Create Fulfillment 1 for Order 1
echo "Creating Fulfillment 1 for Order 1..."
FULFILLMENT1_RESPONSE=$(curl -s -X POST "$BASE_URL/orders/$ORDER1_ID/fulfillments" \
  -H "Content-Type: application/json" \
  -d '{
    "externalFulfillmentId": "FUL-001",
    "status": "SHIPPED",
    "carrier": "UPS",
    "serviceLevel": "GROUND",
    "shippedAt": "2024-01-16T10:00:00"
  }')
FULFILLMENT1_ID=$(echo $FULFILLMENT1_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Fulfillment 1: $FULFILLMENT1_ID${NC}"
echo "Response: $FULFILLMENT1_RESPONSE"
echo ""

# Create Fulfillment 2 for Order 1
echo "Creating Fulfillment 2 for Order 1..."
FULFILLMENT2_RESPONSE=$(curl -s -X POST "$BASE_URL/orders/$ORDER1_ID/fulfillments" \
  -H "Content-Type: application/json" \
  -d '{
    "externalFulfillmentId": "FUL-002",
    "status": "CREATED",
    "carrier": "FEDEX",
    "serviceLevel": "EXPRESS",
    "shippedAt": "2024-01-17T09:00:00"
  }')
FULFILLMENT2_ID=$(echo $FULFILLMENT2_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Fulfillment 2: $FULFILLMENT2_ID${NC}"
echo "Response: $FULFILLMENT2_RESPONSE"
echo ""

# List Fulfillments for Order 1
echo "Listing fulfillments for Order 1..."
curl -s -X GET "$BASE_URL/orders/$ORDER1_ID/fulfillments?page=0&size=10" | python3 -m json.tool
echo ""

# Get Fulfillment by ID
echo "Getting Fulfillment 1 by ID..."
curl -s -X GET "$BASE_URL/orders/$ORDER1_ID/fulfillments/$FULFILLMENT1_ID" | python3 -m json.tool
echo ""

# Update Fulfillment (Patch)
echo "Updating Fulfillment 1 (Partial)..."
curl -s -X PATCH "$BASE_URL/orders/$ORDER1_ID/fulfillments/$FULFILLMENT1_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "DELIVERED",
    "deliveredAt": "2024-01-18T14:00:00"
  }' | python3 -m json.tool
echo ""

# ============================================
# 5. TRACKING
# ============================================
echo -e "${BLUE}=== Testing Tracking APIs ===${NC}"

# Create Tracking 1 for Fulfillment 1
echo "Creating Tracking 1 for Fulfillment 1..."
TRACKING1_RESPONSE=$(curl -s -X POST "$BASE_URL/fulfillments/$FULFILLMENT1_ID/tracking" \
  -H "Content-Type: application/json" \
  -d '{
    "trackingNumber": "1Z999AA10123456784",
    "carrier": "UPS",
    "trackingUrl": "https://www.ups.com/track?tracknum=1Z999AA10123456784",
    "status": "IN_TRANSIT",
    "isPrimary": true
  }')
TRACKING1_ID=$(echo $TRACKING1_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Tracking 1: $TRACKING1_ID${NC}"
echo "Response: $TRACKING1_RESPONSE"
echo ""

# Create Tracking 2 for Fulfillment 1
echo "Creating Tracking 2 for Fulfillment 1..."
TRACKING2_RESPONSE=$(curl -s -X POST "$BASE_URL/fulfillments/$FULFILLMENT1_ID/tracking" \
  -H "Content-Type: application/json" \
  -d '{
    "trackingNumber": "1Z999AA10234567890",
    "carrier": "UPS",
    "trackingUrl": "https://www.ups.com/track?tracknum=1Z999AA10234567890",
    "status": "LABEL_CREATED",
    "isPrimary": false
  }')
TRACKING2_ID=$(echo $TRACKING2_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo -e "${GREEN}Created Tracking 2: $TRACKING2_ID${NC}"
echo "Response: $TRACKING2_RESPONSE"
echo ""

# List Tracking for Fulfillment 1
echo "Listing tracking for Fulfillment 1..."
curl -s -X GET "$BASE_URL/fulfillments/$FULFILLMENT1_ID/tracking?page=0&size=10" | python3 -m json.tool
echo ""

# Get Tracking by ID
echo "Getting Tracking 1 by ID..."
curl -s -X GET "$BASE_URL/fulfillments/$FULFILLMENT1_ID/tracking/$TRACKING1_ID" | python3 -m json.tool
echo ""

# Search Tracking by Number
echo "Searching tracking by number..."
curl -s -X GET "$BASE_URL/fulfillments/$FULFILLMENT1_ID/tracking/search?trackingNumber=1Z999AA10123456784&page=0&size=10" | python3 -m json.tool
echo ""

# Update Tracking (Patch)
echo "Updating Tracking 1 (Partial)..."
curl -s -X PATCH "$BASE_URL/fulfillments/$FULFILLMENT1_ID/tracking/$TRACKING1_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "DELIVERED",
    "lastEventAt": "2024-01-18T14:00:00"
  }' | python3 -m json.tool
echo ""

# ============================================
# SUMMARY
# ============================================
echo -e "${GREEN}=========================================="
echo "API Testing Summary"
echo "==========================================${NC}"
echo "Organization 1 ID: $ORG1_ID"
echo "Organization 2 ID: $ORG2_ID"
echo "Website 1 ID: $WEBSITE1_ID"
echo "Website 2 ID: $WEBSITE2_ID"
echo "Order 1 ID: $ORDER1_ID"
echo "Order 2 ID: $ORDER2_ID"
echo "Fulfillment 1 ID: $FULFILLMENT1_ID"
echo "Fulfillment 2 ID: $FULFILLMENT2_ID"
echo "Tracking 1 ID: $TRACKING1_ID"
echo "Tracking 2 ID: $TRACKING2_ID"
echo ""
echo -e "${GREEN}All API tests completed!${NC}"

