import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

const ch = MethodChannel('bot');
const defs = {'open': 'open', 'claim': 'claim'};
const labels = {'open': 'نص زر بدء الإعلان', 'claim': 'نص زر Claim'};

void main() => runApp(const App());

class App extends StatelessWidget {
  const App({super.key});
  @override
  Widget build(BuildContext c) => MaterialApp(
        debugShowCheckedModeBanner: false,
        theme: ThemeData(
            useMaterial3: true,
            colorSchemeSeed: Colors.indigo,
            brightness: Brightness.dark),
        builder: (c, w) =>
            Directionality(textDirection: TextDirection.rtl, child: w!),
        home: const Home(),
      );
}

class Home extends StatefulWidget {
  const Home({super.key});
  @override
  State<Home> createState() => _S();
}

class _S extends State<Home> {
  final cs = {for (final k in defs.keys) k: TextEditingController()};
  bool on = false;

  @override
  void initState() {
    super.initState();
    () async {
      for (final k in defs.keys) {
        cs[k]!.text =
            await ch.invokeMethod<String>('get', {'k': k, 'd': defs[k]}) ?? '';
      }
      on = await ch.invokeMethod<bool>('isOn') ?? false;
      setState(() {});
    }();
  }

  @override
  Widget build(BuildContext c) => Scaffold(
        appBar: AppBar(title: const Text('مشاهد الإعلانات التلقائي')),
        body: ListView(padding: const EdgeInsets.all(16), children: [
          FilledButton.tonal(
              onPressed: () => ch.invokeMethod('settings'),
              child: const Text('1) فعّل الخدمة من إمكانية الوصول')),
          const SizedBox(height: 16),
          for (final k in defs.keys)
            Padding(
              padding: const EdgeInsets.only(bottom: 12),
              child: TextField(
                controller: cs[k],
                decoration: InputDecoration(
                    labelText: labels[k], border: const OutlineInputBorder()),
                onChanged: (v) => ch.invokeMethod('set', {'k': k, 'v': v}),
              ),
            ),
          SwitchListTile(
            title: const Text('2) تشغيل'),
            value: on,
            onChanged: (v) {
              setState(() => on = v);
              ch.invokeMethod('on', v);
            },
          ),
        ]),
      );
}
