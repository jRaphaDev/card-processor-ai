# DefaultApi

All URIs are relative to *http://localhost*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**authorizeTransaction**](DefaultApi.md#authorizetransaction) | **POST** /v1/authorizations | Authorize credit card transaction |



## authorizeTransaction

> AuthorizationResponse authorizeTransaction(idempotencyKey, authorizationRequest)

Authorize credit card transaction

### Example

```ts
import {
  Configuration,
  DefaultApi,
} from '';
import type { AuthorizeTransactionRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const api = new DefaultApi();

  const body = {
    // string
    idempotencyKey: idempotencyKey_example,
    // AuthorizationRequest
    authorizationRequest: ...,
  } satisfies AuthorizeTransactionRequest;

  try {
    const data = await api.authorizeTransaction(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **idempotencyKey** | `string` |  | [Defaults to `undefined`] |
| **authorizationRequest** | [AuthorizationRequest](AuthorizationRequest.md) |  | |

### Return type

[**AuthorizationResponse**](AuthorizationResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Authorization decision |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

