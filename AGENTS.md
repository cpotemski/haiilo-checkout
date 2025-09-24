# AGENTS.md

## Objective
Implement a supermarket checkout system that calculates total prices for items, applies discounts, and manages a shopping cart per session. The system must be externally accessible via a REST interface and built with Java using Spring Boot.

## Requirements

### Functional
- Cart Operations
  - Add product
  - Remove product
  - Retrieve cart summary (products, quantities, applied offers, total)

- Pricing
  - Each product has a base price (stored as integers representing whole monetary units).
  - Prices may change (maintained via seed data).
  - Special offers exist in the form of “x items for y price”.
  - Offers apply per product only (at most one active offer per SKU).
  - Calculation must combine offers and unit prices optimally.

- Sessions
  - Each session has its own cart.
  - Simple session handling is sufficient (unique session identifier per user/cart).
  - Sessions are in-memory and expire on service restart.

- Interface
  - Expose a REST API.
  - Endpoints for session management, cart operations, and summary retrieval.

### Non-Functional
- Technology
  - Service implemented with Java 21 and Spring Boot.
  - Follow standard Spring Boot project layout with Gradle build tooling.
  - Tests use the usual Spring/JUnit stack (JUnit 5, AssertJ, MockMvc as needed).
- Data handling
  - The data is stored in an in-memory database.
  - Development profile auto-loads seed data for products and offers.
- Validation & Error Cases
  - Unknown products must be rejected.
  - Quantities less than or equal to zero are invalid.
  - Removing more than available sets the product quantity to zero.
  - Products with quantity zero should be removed from the cart.

## Data Model
```yaml
Product:
  sku: string        # unique identifier
  name: string       # human-readable name
  unitPrice: number  # price for 1 item

Offer:
  sku: string        # product the offer applies to
  type: string       # e.g. MULTI_BUY
  qty: number        # required quantity for the offer
  price: number      # bundle price

Cart:
  items:
    - sku: string
      qty: number

Summary:
  items:
    - sku: string
      name: string
      qty: number
      unitPrice: number
      offer: Offer?
      lineTotal: number
      savings: number
  total: number
```

## REST Endpoints
- POST /session  
  Create a new session, return a session ID.

- POST /checkout/items  
  Add a product to the cart.  
  Input: product identifier, quantity.

- DELETE /checkout/items/{sku}  
  Remove a product from the cart.  
  Input: product identifier, optional quantity.

- GET /checkout/summary  
  Return current cart state including applied offers and total.

## Pricing Logic
- Base: quantity × unit price.
- If offers exist:
  - Calculate the best combination of bundles + remaining items.
- Report savings per product.

## API Contract
- REST interface documented in `api/openapi.yaml` using the OpenAPI specification.

## Test Cases
- Single product without an offer.
- Exact offer quantities (e.g. 2 for 45).
- Offer quantities + remainder (e.g. 5 items with “2 for 45”).
- Multiple different products in the cart.
- Session isolation: multiple users with separate carts.
- Products with quantity < 1 should be removed from cart.
- Invalid inputs (unknown product, invalid quantities).
