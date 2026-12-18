import 'package:flame/game.dart';
import 'package:flutter/widgets.dart';

void main() => runApp(const ArchitectureSmokeApp());

class ArchitectureSmokeApp extends StatefulWidget {
  const ArchitectureSmokeApp({super.key});

  @override
  State<ArchitectureSmokeApp> createState() => _ArchitectureSmokeAppState();
}

class _ArchitectureSmokeAppState extends State<ArchitectureSmokeApp> {
  final FlameGame _game = FlameGame();

  @override
  Widget build(BuildContext context) => WidgetsApp(
    color: const Color(0xFF124F4B),
    builder: (context, child) => SafeArea(
      child: Column(
        children: [
          const Text('Architecture smoke'),
          Expanded(child: GameWidget<FlameGame>(game: _game)),
        ],
      ),
    ),
  );
}
