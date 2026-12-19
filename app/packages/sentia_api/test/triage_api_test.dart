import 'package:test/test.dart';
import 'package:sentia_api/sentia_api.dart';


/// tests for TriageApi
void main() {
  final instance = SentiaApi().getTriageApi();

  group(TriageApi, () {
    //Future<TriageResultDto> triageTriage(TriageRequestDto triageRequestDto) async
    test('test triageTriage', () async {
      // TODO
    });

  });
}
