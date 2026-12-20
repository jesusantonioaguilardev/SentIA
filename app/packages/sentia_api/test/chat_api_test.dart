import 'package:test/test.dart';
import 'package:sentia_api/sentia_api.dart';


/// tests for ChatApi
void main() {
  final instance = SentiaApi().getChatApi();

  group(ChatApi, () {
    //Future<ChatEventsDoc> chatSend(ChatRequestDto chatRequestDto) async
    test('test chatSend', () async {
      // TODO
    });

  });
}
