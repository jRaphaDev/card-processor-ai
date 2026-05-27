
# AuthorizationResponse


## Properties

Name | Type
------------ | -------------
`authorizationId` | string
`decision` | string
`reasonCode` | string

## Example

```typescript
import type { AuthorizationResponse } from ''

// TODO: Update the object below with actual values
const example = {
  "authorizationId": null,
  "decision": null,
  "reasonCode": null,
} satisfies AuthorizationResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as AuthorizationResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


