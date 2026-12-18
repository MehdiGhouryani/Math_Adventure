import 'package:flame/game.dart';
import 'package:flutter/material.dart';

void main() => runApp(const ArchitectureSmokeApp());

class ArchitectureSmokeApp extends StatefulWidget {
  const ArchitectureSmokeApp({super.key});

  @override
  State<ArchitectureSmokeApp> createState() => _ArchitectureSmokeAppState();
}

class _ArchitectureSmokeAppState extends State<ArchitectureSmokeApp> {
  final FlameGame _game = FlameGame();

  @override
  Widget build(BuildContext context) => MaterialApp(
        home: Scaffold(
          appBar: AppBar(title: const Text('Architecture smoke')),
          body: GameWidget<FlameGame>(game: _game),
        ),
      );
}
