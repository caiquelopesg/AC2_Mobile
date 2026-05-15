package com.example.ac2mobile;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText editTitulo, editAutor, editAno;
    Spinner spinnerGenero, spinnerStatus, spinnerFiltroGenero;
    CheckBox checkFavorito, checkFiltroFavoritos;
    Button btnSalvar;
    ListView listLivros;
    TextView textQuantidade;

    FirebaseFirestore db;

    ArrayList<String> lista = new ArrayList<>();
    ArrayList<Livro> listaObjetos = new ArrayList<>();
    ArrayList<Livro> listaTodos = new ArrayList<>();

    ArrayAdapter<String> adapter;

    String idSelecionado = "";

    String[] generos = {"Selecione o gênero", "Romance", "Fantasia", "Terror", "Ficção Científica", "Biografia"};
    String[] statusLeitura = {"Selecione o status", "Quero ler", "Lendo", "Concluído"};
    String[] filtros = {"Todos", "Romance", "Fantasia", "Terror", "Ficção Científica", "Biografia"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTitulo = findViewById(R.id.editTitulo);
        editAutor = findViewById(R.id.editAutor);
        editAno = findViewById(R.id.editAno);
        spinnerGenero = findViewById(R.id.spinnerGenero);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        spinnerFiltroGenero = findViewById(R.id.spinnerFiltroGenero);
        checkFavorito = findViewById(R.id.checkFavorito);
        checkFiltroFavoritos = findViewById(R.id.checkFiltroFavoritos);
        btnSalvar = findViewById(R.id.btnSalvar);
        listLivros = findViewById(R.id.listLivros);
        textQuantidade = findViewById(R.id.textQuantidade);

        db = FirebaseFirestore.getInstance();

        ArrayAdapter<String> adapterGenero = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                generos
        );
        adapterGenero.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenero.setAdapter(adapterGenero);

        ArrayAdapter<String> adapterStatus = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statusLeitura
        );
        adapterStatus.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapterStatus);

        ArrayAdapter<String> adapterFiltro = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filtros
        );
        adapterFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltroGenero.setAdapter(adapterFiltro);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                lista
        );
        listLivros.setAdapter(adapter);

        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvar();
            }
        });

        spinnerFiltroGenero.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                aplicarFiltro();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        checkFiltroFavoritos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aplicarFiltro();
            }
        });

        listLivros.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Livro livro = listaObjetos.get(position);

                idSelecionado = livro.getId();

                editTitulo.setText(livro.getTitulo());
                editAutor.setText(livro.getAutor());
                editAno.setText(livro.getAno());
                checkFavorito.setChecked(livro.isFavorito());

                selecionarSpinner(spinnerGenero, livro.getGenero());
                selecionarSpinner(spinnerStatus, livro.getStatus());

                btnSalvar.setText("Atualizar");
            }
        });

        listLivros.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Livro livro = listaObjetos.get(position);

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Excluir livro")
                        .setMessage("Deseja excluir este livro?")
                        .setPositiveButton("Sim", (dialog, which) -> excluirLivro(livro.getId()))
                        .setNegativeButton("Não", null)
                        .show();

                return true;
            }
        });

        carregarListaTempoReal();
    }

    private void salvar() {
        String titulo = editTitulo.getText().toString().trim();
        String autor = editAutor.getText().toString().trim();
        String genero = spinnerGenero.getSelectedItem().toString();
        String ano = editAno.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();
        boolean favorito = checkFavorito.isChecked();

        if (TextUtils.isEmpty(titulo)) {
            editTitulo.setError("Informe o título");
            return;
        }

        if (TextUtils.isEmpty(autor)) {
            editAutor.setError("Informe o autor");
            return;
        }

        if (spinnerGenero.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecione o gênero", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(ano)) {
            editAno.setError("Informe o ano");
            return;
        }

        if (spinnerStatus.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecione o status", Toast.LENGTH_SHORT).show();
            return;
        }

        Livro livro = new Livro(idSelecionado, titulo, autor, genero, ano, status, favorito);

        if (idSelecionado.equals("")) {
            db.collection("livros")
                    .add(livro)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(MainActivity.this, "Livro salvo!", Toast.LENGTH_SHORT).show();
                        limpar();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Erro ao salvar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } else {
            db.collection("livros")
                    .document(idSelecionado)
                    .set(livro)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(MainActivity.this, "Livro atualizado!", Toast.LENGTH_SHORT).show();
                        limpar();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Erro ao atualizar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    private void carregarListaTempoReal() {
        db.collection("livros")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            Toast.makeText(MainActivity.this, "Erro ao carregar: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            return;
                        }

                        listaTodos.clear();

                        if (value != null) {
                            for (DocumentSnapshot doc : value.getDocuments()) {
                                Livro livro = doc.toObject(Livro.class);

                                if (livro != null) {
                                    livro.setId(doc.getId());
                                    listaTodos.add(livro);
                                }
                            }
                        }

                        aplicarFiltro();
                    }
                });
    }

    private void aplicarFiltro() {
        lista.clear();
        listaObjetos.clear();

        if (spinnerFiltroGenero.getSelectedItem() == null) {
            return;
        }

        String filtro = spinnerFiltroGenero.getSelectedItem().toString();
        boolean somenteFavoritos = checkFiltroFavoritos.isChecked();

        for (Livro livro : listaTodos) {
            boolean passaGenero = filtro.equals("Todos") || livro.getGenero().equals(filtro);
            boolean passaFavorito = !somenteFavoritos || livro.isFavorito();

            if (passaGenero && passaFavorito) {
                listaObjetos.add(livro);

                lista.add(
                        livro.getTitulo() + " | " +
                                livro.getAutor() + " | " +
                                livro.getGenero() + " | " +
                                livro.getAno() + " | " +
                                livro.getStatus()
                );
            }
        }

        textQuantidade.setText("Total de livros: " + lista.size());
        adapter.notifyDataSetChanged();
    }

    private void excluirLivro(String id) {
        db.collection("livros")
                .document(id)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this, "Livro excluído!", Toast.LENGTH_SHORT).show();
                    limpar();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Erro ao excluir: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void limpar() {
        editTitulo.getText().clear();
        editAutor.getText().clear();
        editAno.getText().clear();

        spinnerGenero.post(new Runnable() {
            @Override
            public void run() {
                spinnerGenero.setSelection(0);
            }
        });

        spinnerStatus.post(new Runnable() {
            @Override
            public void run() {
                spinnerStatus.setSelection(0);
            }
        });

        checkFavorito.setChecked(false);

        idSelecionado = "";
        btnSalvar.setText("Salvar");

        editTitulo.requestFocus();
    }

    private void selecionarSpinner(Spinner spinner, String valor) {
        ArrayAdapter adapterSpinner = (ArrayAdapter) spinner.getAdapter();

        for (int i = 0; i < adapterSpinner.getCount(); i++) {
            if (adapterSpinner.getItem(i).toString().equals(valor)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
}