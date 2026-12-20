# sentia_api.api.ChatApi

## Load the API package
```dart
import 'package:sentia_api/api.dart';
```

All URIs are relative to *http://localhost*

Method | HTTP request | Description
------------- | ------------- | -------------
[**chatSend**](ChatApi.md#chatsend) | **POST** /v1/chat | 


# **chatSend**
> ChatEventsDoc chatSend(chatRequestDto)



### Example
```dart
import 'package:sentia_api/api.dart';

final api = SentiaApi().getChatApi();
final ChatRequestDto chatRequestDto = ; // ChatRequestDto | 

try {
    final response = api.chatSend(chatRequestDto);
    print(response);
} on DioException catch (e) {
    print('Exception when calling ChatApi->chatSend: $e\n');
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatRequestDto** | [**ChatRequestDto**](ChatRequestDto.md)|  | 

### Return type

[**ChatEventsDoc**](ChatEventsDoc.md)

### Authorization

[bearer](../README.md#bearer)

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

