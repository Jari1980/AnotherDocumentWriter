# Another Document Writer

Simple Spring Boot service for generating `.odt` documents from templates using placeholder replacement.

## Tech

* Java
* Spring Boot
* ZIP/XML (ODT)

## Setup

* Place template in: templates/report.odt
* Generated files are saved in: output/
* Template placeholders use format: {{key}}

## Endpoint

POST
`http://localhost:8080/api/v1/document/generate`

## Request (Postman)

- Method: `POST`
- Headers:
  - `Content-Type: application/json`
- Body (raw JSON):

```json
{
  "customer_name": "Broccoli Analytics",
  "date": "2026-03-30",
  "description": "Broccoli is good"
}
```
