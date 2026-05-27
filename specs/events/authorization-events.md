# Authorization Events

## AuthorizationRequested.v1

```json
{
  "eventId": "uuid",
  "eventType": "AuthorizationRequested",
  "version": 1,
  "occurredAt": "iso-date-time",
  "payload": {
    "authorizationId": "uuid",
    "cardId": "uuid",
    "accountId": "uuid",
    "merchantId": "string",
    "amount": "decimal",
    "currency": "BRL",
    "mcc": "string"
  }
}
```

## AuthorizationApproved.v1

```json
{
  "eventId": "uuid",
  "eventType": "AuthorizationApproved",
  "version": 1,
  "occurredAt": "iso-date-time",
  "payload": {
    "authorizationId": "uuid",
    "reservedAmount": "decimal",
    "currency": "BRL"
  }
}
```
