# sentia_api.api.TriageApi

## Load the API package
```dart
import 'package:sentia_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**triageEvaluate**](TriageApi.md#triageevaluate) | **POST** /v1/triage | 


# **triageEvaluate**
> TriageResultDto triageEvaluate(triageRequestDto)



### Example
```dart
import 'package:sentia_api/api.dart';

final api = SentiaApi().getTriageApi();
final TriageRequestDto triageRequestDto = ; // TriageRequestDto | 

try {
    final response = api.triageEvaluate(triageRequestDto);
    print(response);
} on DioException catch (e) {
    print('Exception when calling TriageApi->triageEvaluate: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **triageRequestDto** | [**TriageRequestDto**](TriageRequestDto.md)|  | 

### Return type

[**TriageResultDto**](TriageResultDto.md)

### Authorization

[bearer](../README.md#bearer)

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

