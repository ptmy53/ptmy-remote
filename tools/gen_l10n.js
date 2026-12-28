const fs = require('fs');
const path = require('path');
const root = path.resolve(__dirname, '..');
const data = JSON.parse(fs.readFileSync(path.join(root, 'locales', 'strings.json'), 'utf8'));
const codes = Object.keys(data);
const keys = Object.keys(data.en);

function JavaStr(s) {
  return '"' + s.replace(/\\/g, '\\\\').replace(/"/g, '\\"').replace(/\n/g, '\\n').replace(/\r/g, '') + '"';
}
function SwiftStr(s) {
  return '"' + s.replace(/\\/g, '\\\\').replace(/"/g, '\\"').replace(/\n/g, '\\n').replace(/\r/g, '') + '"';
}

function javaClass(pkg) {
  let out = '';
  out += 'package ' + pkg + ';\n\n';
  out += 'import android.content.Context;\nimport android.content.SharedPreferences;\nimport java.util.HashMap;\nimport java.util.Locale;\nimport java.util.Map;\n\n';
  out += '// AUTO-GENERATED from locales/strings.json — edit that file and run: node tools/gen_l10n.js\n';
  out += 'public final class L {\n';
  out += '    public static final String[] CODES = {' + codes.map(JavaStr).join(', ') + '};\n';
  out += '    private static final Map<String, Map<String, String>> TABLE = new HashMap<String, Map<String, String>>();\n';
  out += '    static {\n';
  out += '        Map<String, String> m;\n';
  for (const code of codes) {
    out += '        m = new HashMap<String, String>();\n';
    for (const k of keys) {
      out += '        m.put(' + JavaStr(k) + ', ' + JavaStr(data[code][k] ?? data.en[k] ?? k) + ');\n';
    }
    out += '        TABLE.put(' + JavaStr(code) + ', m);\n';
  }
  out += '    }\n\n';
  out += '    private static final String PREFS = "ptmy_prefs";\n';
  out += '    private static final String KEY = "lang";\n\n';
  out += '    public static String defaultLang() {\n';
  out += '        String c = Locale.getDefault().getLanguage();\n';
  out += '        for (String code : CODES) { if (code.equals(c)) return code; }\n';
  out += '        return "en";\n';
  out += '    }\n\n';
  out += '    public static String getLanguage(Context c) {\n';
  out += '        try {\n';
  out += '            SharedPreferences sp = c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);\n';
  out += '            String v = sp.getString(KEY, null);\n';
  out += '            if (v != null) return v;\n';
  out += '        } catch (Throwable ignored) {}\n';
  out += '        return defaultLang();\n';
  out += '    }\n\n';
  out += '    public static void setLanguage(Context c, String code) {\n';
  out += '        try {\n';
  out += '            c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, code).apply();\n';
  out += '        } catch (Throwable ignored) {}\n';
  out += '    }\n\n';
  out += '    public static String t(Context c, String key) {\n';
  out += '        return t(c, getLanguage(c), key);\n';
  out += '    }\n\n';
  out += '    public static String t(Context c, String lang, String key) {\n';
  out += '        Map<String, String> m = TABLE.get(lang);\n';
  out += '        String v = m != null ? m.get(key) : null;\n';
  out += '        if (v == null) v = TABLE.get("en").get(key);\n';
  out += '        return v != null ? v : key;\n';
  out += '    }\n\n';
  out += '    public static String name(String code) {\n';
  const nativeNames = { tr: 'Türkçe', en: 'English', de: 'Deutsch', es: 'Español', zh: '中文', hi: 'हिन्दी', ru: 'Русский' };
  out += '        switch (code) {\n';
  for (const code of codes) {
    out += '            case ' + JavaStr(code) + ': return ' + JavaStr(nativeNames[code] || code) + ';\n';
  }
  out += '            default: return code;\n        }\n    }\n';
  out += '}\n';
  return out;
}

function swiftClass() {
  const nativeNames = { tr: 'Türkçe', en: 'English', de: 'Deutsch', es: 'Español', zh: '中文', hi: 'हिन्दी', ru: 'Русский' };
  let out = '';
  out += 'import Foundation\n\n';
  out += '// AUTO-GENERATED from locales/strings.json — edit that file and run: node tools/gen_l10n.js\n';
  out += 'enum L10n {\n';
  out += '    static let codes: [String] = [' + codes.map(SwiftStr).join(', ') + ']\n';
  out += '    static func name(_ code: String) -> String {\n        switch code {\n';
  for (const code of codes) {
    out += '        case ' + SwiftStr(code) + ': return ' + SwiftStr(nativeNames[code] || code) + '\n';
  }
  out += '        default: return code\n        }\n    }\n\n';
  out += '    static func defaultLanguage() -> String {\n';
  out += '        let raw = Locale.preferredLanguages.first ?? "en"\n';
  out += '        let code = String(raw.prefix(2)).lowercased()\n';
  out += '        return codes.contains(code) ? code : "en"\n';
  out += '    }\n\n';
  out += '    private static let table: [String: [String: String]] = [\n';
  for (const code of codes) {
    out += '        ' + SwiftStr(code) + ': [\n';
    for (const k of keys) {
      out += '            ' + SwiftStr(k) + ': ' + SwiftStr(data[code][k] ?? data.en[k] ?? k) + ',\n';
    }
    out += '        ],\n';
  }
  out += '    ]\n\n';
  out += '    static func t(_ key: String, _ lang: String) -> String {\n';
  out += '        if let v = table[lang]?[key] { return v }\n';
  out += '        if let v = table["en"]?[key] { return v }\n';
  out += '        return key\n    }\n';
  out += '}\n';
  return out;
}

fs.writeFileSync(path.join(root, 'android', 'receiver', 'src', 'com', 'ptmy', 'remote', 'L.java'), javaClass('com.ptmy.remote'), 'utf8');
fs.writeFileSync(path.join(root, 'android', 'remote', 'src', 'com', 'ptmy', 'remote', 'control', 'L.java'), javaClass('com.ptmy.remote.control'), 'utf8');
fs.writeFileSync(path.join(root, 'ios', 'Sources', 'L10n.swift'), swiftClass(), 'utf8');
console.log('Generated L.java (receiver, remote) and L10n.swift — languages:', codes.join(','), 'keys:', keys.length);
