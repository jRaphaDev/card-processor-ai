
# AuthorizationRequest


## Properties

Name | Type
------------ | -------------
`cardId` | string
`accountId` | string
`merchantId` | string
`amount` | number
`currency` | string
`mcc` | string

## Example

```typescript
import type { AuthorizationRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "cardId": null,
  "accountId": null,
  "merchantId": null,
  "amount": null,
  "currency": BRL,
  "mcc": null,
} satisfies AuthorizationRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as AuthorizationRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


