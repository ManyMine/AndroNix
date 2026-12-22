package com.oreo.ultimate;

import android.Manifest;
import android.app.*;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.*;
import java.io.*;
import java.nio.file.Files;
import java.util.*;

public class FilesActivity extends Activity {
    private final File home = Environment.getExternalStorageDirectory();
    private File dir = home;
    private final List<File> items = new ArrayList<>(), clip = new ArrayList<>();
    private boolean cut, busy;
    private TextView path;
    private ListView list;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        // permite entregar file:// aos visualizadores
        StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(16, 19, 35));
        LinearLayout places = row(root);
        String[][] dirs = {{"Início", ""}, {"Downloads", "Download"}, {"Documentos", "Documents"},
                {"Imagens", "Pictures"}, {"Vídeos", "Movies"}, {"Músicas", "Music"}};
        for (String[] d : dirs) button(places, d[0], () -> open(new File(home, d[1])));
        path = new TextView(this);
        path.setTextColor(Color.rgb(139, 124, 255));
        path.setPadding(24, 12, 24, 12);
        root.addView(path);
        LinearLayout actions = row(root);
        button(actions, "Nova pasta", () -> ask("Nova pasta", "", n -> {
            if (!new File(dir, n).mkdir()) toast("Não foi possível criar");
        }));
        button(actions, "Copiar", () -> mark(false));
        button(actions, "Recortar", () -> mark(true));
        button(actions, "Colar", this::paste);
        button(actions, "Renomear", this::rename);
        button(actions, "Excluir", this::delete);
        list = new ListView(this);
        list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        list.setOnItemClickListener((p, v, i, id) -> {
            // toque longo marca; com algo marcado, o toque também marca
            boolean wasChecked = !list.isItemChecked(i);
            if (list.getCheckedItemCount() - (wasChecked ? 0 : 1) > 0 || wasChecked) return;
            list.setItemChecked(i, false);
            File f = items.get(i);
            if (f.isDirectory()) open(f); else view(f);
        });
        list.setOnItemLongClickListener((p, v, i, id) -> {
            list.setItemChecked(i, !list.isItemChecked(i));
            return true;
        });
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        open(home);
    }

    @Override public void onRequestPermissionsResult(int c, String[] p, int[] r) {
        if (r.length > 0 && r[0] != PackageManager.PERMISSION_GRANTED) toast("Sem acesso ao armazenamento");
        open(dir);
    }

    private LinearLayout row(LinearLayout root) {
        HorizontalScrollView s = new HorizontalScrollView(this);
        LinearLayout l = new LinearLayout(this);
        s.addView(l);
        root.addView(s);
        return l;
    }

    private void button(LinearLayout l, String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> { if (busy) toast("Aguarde..."); else action.run(); });
        l.addView(b);
    }

    private void open(File d) {
        dir = d;
        path.setText(d.getPath());
        items.clear();
        File[] all = d.listFiles();
        if (all != null) items.addAll(Arrays.asList(all));
        items.sort((a, b) -> a.isDirectory() != b.isDirectory() ? (a.isDirectory() ? -1 : 1)
                : a.getName().compareToIgnoreCase(b.getName()));
        List<String> names = new ArrayList<>();
        for (File f : items) names.add((f.isDirectory() ? "📁  " : "📄  ") + f.getName());
        list.clearChoices();
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_activated_1, names));
    }

    private List<File> selected() {
        List<File> s = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) if (list.isItemChecked(i)) s.add(items.get(i));
        if (s.isEmpty()) toast("Toque e segure para selecionar");
        return s;
    }

    private void mark(boolean move) {
        List<File> s = selected();
        if (s.isEmpty()) return;
        clip.clear(); clip.addAll(s); cut = move;
        toast(s.size() + " item(ns) prontos para colar");
        open(dir);
    }

    private void paste() {
        if (clip.isEmpty()) { toast("Nada para colar"); return; }
        List<File> sources = new ArrayList<>(clip);
        File target = dir;
        boolean move = cut;
        work(() -> {
            for (File src : sources) {
                if (move && target.equals(src.getParentFile())) continue;
                if ((target.getCanonicalPath() + "/").startsWith(src.getCanonicalPath() + "/"))
                    throw new IOException("Não é possível colar uma pasta dentro dela mesma");
                File out = new File(target, src.getName()); // nunca sobrescreve
                for (int n = 1; out.exists(); n++) out = new File(target, "(" + n + ") " + src.getName());
                if (move && src.renameTo(out)) continue;
                copy(src, out);
                if (move) remove(src);
            }
        });
        if (move) clip.clear();
    }

    private void copy(File src, File out) throws IOException {
        if (Files.isSymbolicLink(src.toPath())) return;
        if (!src.isDirectory()) { Files.copy(src.toPath(), out.toPath()); return; }
        File[] children = src.listFiles();
        if (children == null || !out.mkdir()) throw new IOException("Falha ao copiar " + src.getName());
        for (File c : children) copy(c, new File(out, c.getName()));
    }

    private void remove(File f) throws IOException {
        if (f.isDirectory() && !Files.isSymbolicLink(f.toPath())) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) remove(c);
        }
        Files.delete(f.toPath());
    }

    private void delete() {
        List<File> s = selected();
        if (s.isEmpty()) return;
        new AlertDialog.Builder(this).setMessage("Excluir " + s.size() + " item(ns) para sempre?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (d, w) -> work(() -> { for (File f : s) remove(f); }))
                .show();
    }

    private void rename() {
        List<File> s = selected();
        if (s.size() != 1) { if (s.size() > 1) toast("Selecione só um item"); return; }
        File f = s.get(0);
        ask("Renomear", f.getName(), n -> {
            File out = new File(f.getParentFile(), n);
            if (out.exists() || !f.renameTo(out)) toast("Não foi possível renomear");
        });
    }

    private interface Name { void use(String name); }
    private interface Job { void run() throws IOException; }

    private void ask(String title, String value, Name action) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setText(value);
        new AlertDialog.Builder(this).setTitle(title).setView(e)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("OK", (d, w) -> {
                    String n = e.getText().toString().trim();
                    if (n.isEmpty() || n.contains("/") || n.equals(".") || n.equals("..")) toast("Nome inválido");
                    else { action.use(n); open(dir); }
                }).show();
    }

    private void work(Job job) {
        busy = true;
        new Thread(() -> {
            String error = null;
            try { job.run(); } catch (IOException e) { error = "Erro: " + e.getMessage(); }
            String msg = error == null ? "Concluído" : error;
            runOnUiThread(() -> { busy = false; toast(msg); open(dir); });
        }).start();
    }

    private void view(File f) {
        String n = f.getName();
        String type = MimeTypeMap.getSingleton()
                .getMimeTypeFromExtension(n.substring(n.lastIndexOf('.') + 1).toLowerCase());
        try {
            startActivity(new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(Uri.fromFile(f), type == null ? "*/*" : type));
        } catch (Exception e) { toast("Nenhum app abre este arquivo"); }
    }

    @Override public void onBackPressed() {
        if (list.getCheckedItemCount() > 0) open(dir);
        else if (!dir.equals(home) && dir.getParentFile() != null) open(dir.getParentFile());
        else super.onBackPressed();
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
