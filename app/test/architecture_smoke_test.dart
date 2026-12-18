import 'package:flame/game.dart';
import 'package:flutter/widgets.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:math_adventure/main.dart';

void main() {
  testWidgets('Flutter shell hosts a Flame game', (tester) async {
    await tester.pumpWidget(const ArchitectureSmokeApp());
    await tester.pump();
    expect(find.text('Architecture smoke'), findsOneWidget);
    expect(find.byType(GameWidget<FlameGame>), findsOneWidget);
    await tester.pumpWidget(const SizedBox.shrink());
  });
}

